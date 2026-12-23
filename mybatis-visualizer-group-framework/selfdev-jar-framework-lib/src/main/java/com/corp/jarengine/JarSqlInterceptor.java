package com.corp.jarengine;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * JAR 态框架 SQL 拦截器（FR-0053 F1 语料，T-SourceFrameAlignment 验收用）。
 *
 * <p>与 {@code selfdev-framework-demo} 里的 {@code com.corp.engine.SqlPrintInterceptor} 行为一致，
 * 但**本类只以依赖 JAR 形态存在**（本模块不在 demo 根聚合 POM 的 modules 里，IDE 工程里没有它的源码），
 * 于是：
 * <ul>
 *   <li>栈帧 {@code com.corp.jarengine.JarSqlInterceptor$StatementHandler#invoke} 在 IDE 里**解析不到源码**；</li>
 *   <li>不带任何业务帧（{@link #probeOnFrameworkThread()}）⇒ 候选里也没有可解析帧
 *       ⇒ 前缀覆盖后应显示 {@code ⚠无源码，不可跳转}（F3 c2）；</li>
 *   <li>带业务帧（{@link #probeOnCallerThread()}，请求线程）⇒ 候选里有可解析业务帧
 *       ⇒ 入库期换帧后「显示 = 跳转」都落业务帧（F1 同源）。</li>
 * </ul>
 *
 * <p>零框架依赖（只用 JDK 的 javax.sql），避免传递依赖把别的栈帧带进来。
 *
 * @author SongRenShuo
 */
public final class JarSqlInterceptor {

    private static final ExecutorService PROBE_EXECUTOR = Executors.newSingleThreadExecutor(new ThreadFactory() {
        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "corp-jar-engine-sql-probe");
            thread.setDaemon(true);
            return thread;
        }
    });

    private static volatile JarSqlInterceptor instance;

    private final DataSource dataSource;

    public JarSqlInterceptor(DataSource dataSource) {
        this.dataSource = dataSource;
        instance = this;
    }

    public static JarSqlInterceptor get() {
        JarSqlInterceptor current = instance;
        if (current == null) {
            throw new IllegalStateException("JarSqlInterceptor 未装配：请检查 EngineConfiguration");
        }
        return current;
    }

    /** 在框架自己的线程上跑探活 SQL：栈上没有任何业务帧。 */
    public void probeOnFrameworkThread() {
        PROBE_EXECUTOR.execute(new Runnable() {
            @Override
            public void run() {
                new StatementHandler().invoke();
            }
        });
    }

    /** 在调用线程（请求线程）上跑探活 SQL：栈上保留业务帧。 */
    public void probeOnCallerThread() {
        new StatementHandler().invoke();
    }

    /** 内部类：栈帧形态 {@code JarSqlInterceptor$StatementHandler#invoke}，与 FR-0053 现场形态一致。 */
    static final class StatementHandler {

        void invoke() {
            try (Connection connection = JarSqlInterceptor.get().dataSource.getConnection();
                 Statement statement = connection.createStatement();
                 ResultSet rs = statement.executeQuery("SELECT 1 FROM DUAL")) {
                if (!rs.next() || rs.getInt(1) != 1) {
                    throw new IllegalStateException("探活失败");
                }
            } catch (RuntimeException e) {
                throw e;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
