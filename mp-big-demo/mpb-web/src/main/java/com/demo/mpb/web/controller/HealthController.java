package com.demo.mpb.web.controller;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 运行态健康检查端点。
 *
 * <p>给插件（或人工）一个「容器确实起来了、H2 确实连上了、Mapper 确实扫描进了
 * MyBatis Configuration」的确定信号。返回值只依赖 MyBatis 公共 API，不碰任何
 * 具体实体类 / Mapper 接口，所以语料规模变化不影响本类编译。</p>
 *
 * <p>注意这里刻意用 {@link SqlSessionFactory} 而不是注入某个 Mapper：
 * {@code getConfiguration().getMapperRegistry().getMappers()} 在 mybatis 3.5.x
 * 上返回 {@code Collection<Class<?>>}，是统计「注册了多少个 Mapper 接口」最直接的读法，
 * 并且顺带能拿到 4 个语料模块各自的 Mapper 数量分布。</p>
 */
@RestController
@RequestMapping("/healthz")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    /**
     * 语料模块 -> mapper 包前缀。用于把已注册 Mapper 按模块分组统计。
     * 用包名前缀匹配，同样不依赖任何具体类名。
     */
    private static final Map<String, String> MODULE_PACKAGES = new LinkedHashMap<String, String>();

    static {
        MODULE_PACKAGES.put("canonical", "com.demo.mpb.canonical.mapper");
        MODULE_PACKAGES.put("wide", "com.demo.mpb.wide.mapper");
        MODULE_PACKAGES.put("legacy", "com.demo.mpb.legacy.mapper");
        MODULE_PACKAGES.put("heavyml", "com.demo.mpb.heavyml.mapper");
    }

    private final SqlSessionFactory sqlSessionFactory;

    public HealthController(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("status", "UP");
        body.put("application", "mpb-web");
        body.put("timestamp", System.currentTimeMillis());
        body.put("jvm", jvmInfo());
        body.put("mybatis", mybatisInfo());
        return ResponseEntity.ok(body);
    }

    private Map<String, Object> jvmInfo() {
        Runtime runtime = Runtime.getRuntime();
        long total = runtime.totalMemory();
        long free = runtime.freeMemory();
        long used = total - free;
        Map<String, Object> jvm = new LinkedHashMap<String, Object>();
        jvm.put("javaVersion", System.getProperty("java.version"));
        jvm.put("maxMemoryBytes", runtime.maxMemory());
        jvm.put("totalMemoryBytes", total);
        jvm.put("usedMemoryBytes", used);
        jvm.put("freeMemoryBytes", free);
        jvm.put("usedMemoryMb", used / (1024L * 1024L));
        jvm.put("availableProcessors", runtime.availableProcessors());
        return jvm;
    }

    /**
     * 从已装配的 SqlSessionFactory 统计 Mapper 与 Statement 数量。
     *
     * <p>注意：能走到这里说明 SqlSessionFactory 已经被创建，也就说明 H2 数据源建连成功
     * （MyBatis-Plus 自动装配会先解析 mapper-locations 再构造 Configuration），
     * 所以这个接口同时充当「H2 连通性」的探针。</p>
     */
    private Map<String, Object> mybatisInfo() {
        Map<String, Object> info = new LinkedHashMap<String, Object>();
        Configuration configuration = sqlSessionFactory.getConfiguration();

        Collection<Class<?>> mappers = configuration.getMapperRegistry().getMappers();
        info.put("mapperCount", mappers.size());
        info.put("statementCount", configuration.getMappedStatementNames().size());

        Map<String, Integer> perModule = new LinkedHashMap<String, Integer>();
        List<String> unclassified = new ArrayList<String>();
        for (String module : MODULE_PACKAGES.keySet()) {
            perModule.put(module, 0);
        }
        for (Class<?> mapper : mappers) {
            String mapperPackage = mapper.getPackage() == null ? "" : mapper.getPackage().getName();
            String matched = null;
            for (Map.Entry<String, String> entry : MODULE_PACKAGES.entrySet()) {
                if (mapperPackage.equals(entry.getValue())
                        || mapperPackage.startsWith(entry.getValue() + ".")) {
                    matched = entry.getKey();
                    break;
                }
            }
            if (matched == null) {
                unclassified.add(mapper.getName());
            } else {
                perModule.put(matched, perModule.get(matched) + 1);
            }
        }
        info.put("mapperCountByModule", perModule);
        if (!unclassified.isEmpty()) {
            // 理论上不会有：这里只是兜底，方便发现多扫/漏扫。
            info.put("unclassifiedMappers", unclassified);
        }
        log.debug("healthz: mappers={}, statements={}, byModule={}",
                mappers.size(), configuration.getMappedStatementNames().size(), perModule);
        return info;
    }
}
