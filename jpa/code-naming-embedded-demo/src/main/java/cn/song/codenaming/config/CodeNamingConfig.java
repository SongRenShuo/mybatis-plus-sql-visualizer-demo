package cn.song.codenaming.config;

import org.hibernate.boot.model.naming.ImplicitNamingStrategyComponentPathImpl;
import org.hibernate.cfg.Configuration;

/**
 * 命名策略**写在代码里**（不是 application.yml）——这是 T-EmbeddedNamingProbeGap 的关键语料形态：
 * 模块有自己的 src/main/resources，但命名配置只在 Java 类里，模块档的 resources 扫描看不见它。
 *
 * <p>注意两点，都是刻意的：
 * <ul>
 *   <li>**不写** {@code "hibernate.implicit_naming_strategy"} 这个字符串——否则配置键词索引会顺带
 *       命中，把「源码类名词索引」那条路的效果掩盖掉；</li>
 *   <li>{@code setImplicitNamingStrategy(...)} 返回 void（Hibernate 5.4），所以不链式返回。</li>
 * </ul>
 */
public class CodeNamingConfig {

    public void apply(Configuration configuration) {
        configuration.setImplicitNamingStrategy(ImplicitNamingStrategyComponentPathImpl.INSTANCE);
    }
}
