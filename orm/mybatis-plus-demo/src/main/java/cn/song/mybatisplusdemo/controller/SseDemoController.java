package cn.song.mybatisplusdemo.controller;

// 故意用星号导入：这是「按需包扫描」的触发形态（import a.b.* 时符号找不到会退化成遍历包）。
// 2026-12-04 的 EDT 冻结就是这条路径：isSseEmitter 对每个方法做 PsiClassType.resolve()。
// 冒烟时看 [scan] done 里的 sseResolve：它应当只等于「返回 SseEmitter 的方法数」，与本文件的方法总数无关。
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;

/**
 * SSE 冒烟夹具。
 *
 * <p>给 Cool Request 的扫描做冒烟用，三个判定点：
 * <ol>
 *   <li>{@code /sse/stream} 与 {@code /sse/stream-alias} 是**同一个方法**的两个映射路径：
 *       扫描时只应解析一次返回类型。若 {@code sseResolve} 变成 3（方法数×路径数），说明
 *       「一个方法只判一次」那处改动被回退了。</li>
 *   <li>{@code /sse/once} 是第二个返回 {@code SseEmitter} 的方法，用来把 {@code sseResolve}
 *       的期望值钉成 **2**。</li>
 *   <li>{@code /sse/plain}、{@code /sse/status} 返回普通类型，**一次解析都不该发生**。</li>
 * </ol>
 *
 * <p>不碰数据库，起服务就能用。端口见 application.yml（8081）。
 *
 * @author SongRenShuo
 */
@RestController
@RequestMapping("/sse")
public class SseDemoController {

    /** 推送线程池：守护线程，示例代码不拖住 JVM 退出。 */
    private static final ScheduledExecutorService PUSH = Executors.newSingleThreadScheduledExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "sse-demo-push");
            thread.setDaemon(true);
            return thread;
        }
    });

    /**
     * 持续事件流：每秒推一条 tick，5 条后关闭。同一方法的两个映射路径。
     *
     * <p>插件里发送这个接口应当进入 SSE 模式（响应区持续接收事件），而不是等一次性响应。
     */
    @GetMapping(value = {"/stream", "/stream-alias"}, produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream() {
        final SseEmitter emitter = new SseEmitter(30_000L);
        for (int i = 1; i <= 5; i++) {
            final int seq = i;
            PUSH.schedule(new Runnable() {
                @Override
                public void run() {
                    try {
                        emitter.send(SseEmitter.event().id(String.valueOf(seq)).name("tick").data("tick-" + seq));
                        if (seq == 5) {
                            emitter.complete();
                        }
                    } catch (Exception e) {
                        emitter.completeWithError(e);
                    }
                }
            }, seq, TimeUnit.SECONDS);
        }
        return emitter;
    }

    /** 短连接 SSE：推一条就关，冒烟时最快看到结果。 */
    @GetMapping("/once")
    public SseEmitter once() throws IOException {
        SseEmitter emitter = new SseEmitter(10_000L);
        emitter.send(SseEmitter.event().id("1").name("hello").data("hello-sse"));
        emitter.complete();
        return emitter;
    }

    /** 普通接口做对照：返回 String，扫描时不该解析返回类型。 */
    @GetMapping("/plain")
    public String plain() {
        return "ok";
    }

    /** 普通接口做对照：返回 Map，扫描时同样不该解析。 */
    @GetMapping("/status")
    public Map<String, Object> status() {
        Map<String, Object> result = new LinkedHashMap<String, Object>();
        result.put("ok", Boolean.TRUE);
        result.put("endpoints", new String[]{"/sse/stream", "/sse/once", "/sse/plain"});
        return result;
    }
}
