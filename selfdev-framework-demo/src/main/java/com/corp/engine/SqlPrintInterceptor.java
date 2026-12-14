package com.corp.engine;

import org.springframework.jdbc.core.JdbcTemplate;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * 模拟自研框架自带的「SQL 打印 / 健康探测」拦截器：**SQL 由框架自己发起**。
 *
 * <p>与 A~E 五组语料的差别：那五组里 SQL 都是「业务代码要数据」才发出来的，调用栈上必有业务帧，
 * 于是登记帧过滤前缀后主位置能上顶到业务行。本类模拟的是框架**自己**跑的 SQL
 * （连接探活、心跳计数一类，真实项目里常见形如 {@code SELECT 1 FROM DUAL}），
 * 调用栈里**没有任何业务帧**——前缀全部登记也没有更上层的业务帧可上顶。
 *
 * <p>实测现场（需求池 FR-0053，2026-12-14，提交人 javalover123）：SQL 日志列表显示
 * {@code [SqlPrintInterceptor.java:196] [SqlPrintInterceptor$StatementHandler#invoke]}，
 * 而点击跳转却落到业务代码。本类用于复现该形态，并对照「显示链停在主位置 /
 * 跳转链按候选回退」两条链的分叉。
 *
 * <p>两个入口的差别就是本次实验的自变量：
 * <ul>
 *   <li>{@link #probeOnFrameworkThread()}：在框架自己的线程上跑 ⇒ 栈上无业务帧（现场形态）；</li>
 *   <li>{@link #probeOnCallerThread()}：在请求线程上跑 ⇒ 栈上保留业务帧（对照组）。</li>
 * </ul>
 *
 * @author SongRenShuo
 */
public final class SqlPrintInterceptor {

    /** 框架自带的探测线程池：真实框架的心跳通常跑在自己的线程里，不在请求线程上。 */
    private static final ExecutorService PROBE_EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "corp-engine-sql-probe");
            thread.setDaemon(true);
            return thread;
        }
    });

    private static volatile SqlPrintInterceptor instance;

    private final JdbcTemplate jdbcTemplate;

    /** 由框架装配期注入（模拟 auto-configuration 从容器里取数据源）。 */
    public SqlPrintInterceptor(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        instance = this;
    }

    /** 静态取用入口（真实框架的静态门面风格）。 */
    public static SqlPrintInterceptor get() {
        SqlPrintInterceptor current = instance;
        if (current == null) {
            throw new IllegalStateException("SqlPrintInterceptor 未装配：请检查 EngineConfiguration");
        }
        return current;
    }

    /** 在框架自己的线程上跑一次探活 SQL：调用栈里**没有**业务帧（FR-0053 现场形态）。 */
    public void probeOnFrameworkThread() {
        PROBE_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                new StatementHandler().invoke();
            }
        });
    }

    /** 在调用线程上跑一次探活 SQL：对照用，栈上保留业务帧。 */
    public void probeOnCallerThread() {
        new StatementHandler().invoke();
    }

    /**
     * 拦截器内部真正的执行单元——**内部类**，栈帧形如
     * {@code com.corp.engine.SqlPrintInterceptor$StatementHandler#invoke}，
     * 与现场截图里的类名形态逐字对齐。
     */
    static final class StatementHandler {

        void invoke() {
            Integer one = SqlPrintInterceptor.get().jdbcTemplate.queryForObject("SELECT 1 FROM DUAL", Integer.class);
            if (one == null || one.intValue() != 1) {
                throw new IllegalStateException("探活失败: " + one);
            }
        }
    }
}
