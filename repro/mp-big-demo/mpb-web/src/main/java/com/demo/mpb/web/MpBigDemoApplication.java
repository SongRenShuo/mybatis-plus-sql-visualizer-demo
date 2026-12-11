package com.demo.mpb.web;

import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * mp-big-demo 宿主启动类。
 *
 * <p>把 mpb-canonical / mpb-wide / mpb-legacy / mpb-heavy-xml 四套语料的 Mapper 接进
 * 真实的 Spring Boot 容器（H2 内存库），给 mybatis-plus-sql-visualizer 插件提供
 * 运行态可触发的 HTTP 入口，用于压 SQL 捕获链路。</p>
 *
 * <p><b>刻意只按包名字符串扫描，不 import 任何具体实体类 / Mapper 接口。</b>
 * 语料的类名（CanonicalXxx0001 / WideXxx0002 / LegacyXxx0003 / HeavymlXxx0012）
 * 由生成器按 seed 与规模产出，数量与名字都会变；这里一旦写死某个类，语料重生成后
 * 宿主就编不过。{@code @MapperScan} 的包名对所有规模都稳定，是唯一安全的写法。</p>
 */
@SpringBootApplication
@MapperScan({
        "com.demo.mpb.canonical.mapper",
        "com.demo.mpb.wide.mapper",
        "com.demo.mpb.legacy.mapper",
        "com.demo.mpb.heavyml.mapper"
})
public class MpBigDemoApplication {

    private static final Logger log = LoggerFactory.getLogger(MpBigDemoApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(MpBigDemoApplication.class, args);
        log.info("========================================================================");
        log.info(" mp-big-demo 宿主已启动");
        log.info("   healthz   : http://localhost:8095/healthz");
        log.info("   h2-console: http://localhost:8095/h2-console");
        log.info("   通用查询  : http://localhost:8095/api/{module}/{table}/count");
        log.info("========================================================================");
    }
}
