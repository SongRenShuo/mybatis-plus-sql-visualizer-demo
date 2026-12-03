package cn.song.jarmodeldemo.config;

import org.hibernate.cfg.AvailableSettings;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 把组件路径隐式命名策略**只从 Java 代码**注入持久化单元——**UI-1203-03 复现形态**。
 *
 * <p>客户工程的命名策略不在 {@code application.yml} / {@code bootstrap.yml} /
 * {@code persistence.xml} 里，而是框架代码里编程式设进去的
 * （{@code extends ImplicitNamingStrategyJpaCompliantImpl} 的自研策略 +
 * {@code MetadataSources#setImplicitNamingStrategy(...)}）。Spring Boot 侧的等价写法就是本类：
 * 用 {@link HibernatePropertiesCustomizer} 在 Hibernate 属性表里塞
 * {@link AvailableSettings#IMPLICIT_NAMING_STRATEGY}。
 *
 * <p><b>本模块的 application.yml 一个字都不许出现命名配置</b>（连注释里也不写）——这是本格的
 * 判别前提：
 * <ul>
 *   <li>写了 → 插件的模块内配置文件扫描直接命中，「代码式注入」这条路的判定效果被掩盖；</li>
 *   <li>不写 → 插件只能靠「模块内 Java 源码里的命名策略类名」判，而客户用的是**自研类**，
 *       内置类名信号同样不命中 ⇒ 判成「无前缀」⇒ 复现报障。</li>
 * </ul>
 * 自查口径：{@code grep -ri naming jpa-jar-model-demo/src/main/resources/} 必须 0 命中。
 *
 * <p>为什么值放 {@code Class} 而不是短名字符串：Hibernate 只给**内置**实现注册了短名，
 * 自研类没有短名；放 {@code Class} 由 Hibernate 自己实例化，
 * 与 {@code setImplicitNamingStrategy(new ComponentPathNamingStrategy())} 等价。
 *
 * <p>回显：{@code GET /jar-model/naming} 会打出这个属性值的类型（应为
 * {@code java.lang.Class}），是「命名配置只在代码里」的运行时自证。
 *
 * @author SongRenShuo
 */
@Configuration
public class ComponentPathNamingConfig {

    /**
     * 编程式注册自研组件路径策略（{@code spring.jpa.properties} 里不出现任何命名键）。
     */
    @Bean
    public HibernatePropertiesCustomizer componentPathImplicitNamingStrategyCustomizer() {
        return props -> props.put(
                AvailableSettings.IMPLICIT_NAMING_STRATEGY,
                ComponentPathNamingStrategy.class);
    }
}
