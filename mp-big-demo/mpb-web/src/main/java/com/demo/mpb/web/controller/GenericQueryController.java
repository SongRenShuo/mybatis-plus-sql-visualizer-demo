package com.demo.mpb.web.controller;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 通用调试端点：按「模块名 + 表名」查数据，完全不 import 任何具体实体类 / Mapper 接口。
 *
 * <p><b>为什么必须反射</b>：语料的类名与数量都由生成器按 seed / 规模决定
 * （CanonicalCustomer0001、WideAccount0002 …），宿主一旦写死任何一个类，
 * 语料重生成后就会编不过。所以这里只在运行态从 MyBatis
 * {@link Configuration} 里按包名前缀捞出已注册的 Mapper，再用
 * {@code getGenericInterfaces()} 找到它的 {@code BaseMapper<T>} 反推实体类型，
 * 靠实体上的 {@code @TableName} 反查物理表名。全程只有字符串与反射。</p>
 *
 * <p>它<b>不是</b>业务查询接口，价值在于：给插件造出真实的 HTTP 请求 → Mapper 代理
 * → MyBatis Statement → H2 执行 的完整链路，用来观察 SQL 捕获与预览。</p>
 */
@RestController
@RequestMapping("/api/{module}")
public class GenericQueryController {

    private static final Logger log = LoggerFactory.getLogger(GenericQueryController.class);

    /** 语料模块名 -> 基础包名（不含 .mapper 后缀）。 */
    private static final Map<String, String> MODULE_BASE_PACKAGE = new LinkedHashMap<String, String>();

    static {
        MODULE_BASE_PACKAGE.put("canonical", "com.demo.mpb.canonical");
        MODULE_BASE_PACKAGE.put("wide", "com.demo.mpb.wide");
        MODULE_BASE_PACKAGE.put("legacy", "com.demo.mpb.legacy");
        MODULE_BASE_PACKAGE.put("heavyml", "com.demo.mpb.heavyml");
    }

    private final SqlSessionFactory sqlSessionFactory;

    public GenericQueryController(SqlSessionFactory sqlSessionFactory) {
        this.sqlSessionFactory = sqlSessionFactory;
    }

    /**
     * 列出某个模块下所有已注册的 Mapper 及其物理表名。
     * 不碰数据库，纯元数据视图，用来确认「表名 -> Mapper」这份映射。
     */
    @GetMapping("/tables")
    public ResponseEntity<Map<String, Object>> tables(@PathVariable("module") String module) {
        String basePackage = MODULE_BASE_PACKAGE.get(module);
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        if (basePackage == null) {
            body.put("success", false);
            body.put("message", "未知模块: " + module + "，可选: " + MODULE_BASE_PACKAGE.keySet());
            return ResponseEntity.badRequest().body(body);
        }

        String mapperPackage = basePackage + ".mapper";
        List<Map<String, Object>> tables = new ArrayList<Map<String, Object>>();
        for (Class<?> mapperInterface : sqlSessionFactory.getConfiguration()
                .getMapperRegistry().getMappers()) {
            String pkg = mapperInterface.getPackage() == null
                    ? "" : mapperInterface.getPackage().getName();
            if (!pkg.equals(mapperPackage)) {
                continue;
            }
            Class<?> entityClass = resolveEntityClass(mapperInterface);
            Map<String, Object> row = new LinkedHashMap<String, Object>();
            row.put("mapper", mapperInterface.getName());
            row.put("entity", entityClass == null ? null : entityClass.getName());
            row.put("table", entityClass == null ? null : resolveTableName(entityClass));
            tables.add(row);
        }

        body.put("success", true);
        body.put("module", module);
        body.put("mapperPackage", mapperPackage);
        body.put("count", tables.size());
        body.put("tables", tables);
        return ResponseEntity.ok(body);
    }

    /**
     * 对某张物理表做一次 count。真的走一次 H2，用来验证数据源与 Statement 链路。
     *
     * <p>只用 {@code BaseMapper.selectCount}（其参数是 {@code Wrapper}，传 null 即全表），
     * 这样不依赖语料里自定义方法的签名，也就不会随生成器改动而失效。</p>
     */
    @GetMapping("/{table}/count")
    public ResponseEntity<Map<String, Object>> count(@PathVariable("module") String module,
                                                     @PathVariable("table") String table) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("module", module);
        body.put("table", table);

        String basePackage = MODULE_BASE_PACKAGE.get(module);
        if (basePackage == null) {
            body.put("success", false);
            body.put("message", "未知模块: " + module);
            body.put("modules", MODULE_BASE_PACKAGE.keySet());
            return ResponseEntity.badRequest().body(body);
        }

        String mapperPackage = basePackage + ".mapper";
        Class<?> matchedMapper = null;
        Class<?> matchedEntity = null;
        for (Class<?> mapperInterface : sqlSessionFactory.getConfiguration()
                .getMapperRegistry().getMappers()) {
            String pkg = mapperInterface.getPackage() == null
                    ? "" : mapperInterface.getPackage().getName();
            if (!pkg.equals(mapperPackage)) {
                continue;
            }
            Class<?> entityClass = resolveEntityClass(mapperInterface);
            if (entityClass == null) {
                continue;
            }
            if (table.equalsIgnoreCase(resolveTableName(entityClass))) {
                matchedMapper = mapperInterface;
                matchedEntity = entityClass;
                break;
            }
        }

        if (matchedMapper == null) {
            body.put("success", false);
            body.put("message", "在模块 " + module + " 下找不到物理表 " + table
                    + "（可先访问 /api/" + module + "/tables 查看清单）");
            return ResponseEntity.status(404).body(body);
        }

        body.put("success", true);
        body.put("mapper", matchedMapper.getName());
        body.put("entity", matchedEntity.getName());
        Method selectCount = findSelectCountMethod(matchedMapper);
        if (selectCount == null) {
            body.put("success", false);
            body.put("message", "未在 " + matchedMapper.getName() + " 上找到 selectCount，跳过执行");
            return ResponseEntity.ok(body);
        }
        // 必须用真实 SqlSession 取代理：getMapper(Class, null) 在 mybatis 内部会 NPE。
        // selectCount 跑完即随 session 关闭回滚，本端点只读不写。
        SqlSession session = null;
        try {
            session = sqlSessionFactory.openSession();
            Object mapperProxy = session.getMapper(matchedMapper);
            Object result = selectCount.invoke(mapperProxy, new Object[]{null});
            body.put("rowCount", result);
        } catch (Exception ex) {
            // 表不建（spring.sql.init.mode=never）时 H2 会报 table not found，
            // 这属于预期：端点本身可用、链路已走通，把异常如实回显即可。
            log.warn("count 执行失败 module={} table={}: {}", module, table, ex.toString());
            body.put("success", false);
            body.put("message", "SQL 执行失败（语料表未建，属预期）: " + rootMessage(ex));
        } finally {
            if (session != null) {
                session.close();
            }
        }
        return ResponseEntity.ok(body);
    }

    /**
     * 参数回显 + 已注册 Mapper 统计，最轻量的「容器活着」探针。
     */
    @GetMapping("/ping")
    public ResponseEntity<Map<String, Object>> ping(@PathVariable("module") String module,
                                                    @RequestParam Map<String, String> params) {
        Configuration configuration = sqlSessionFactory.getConfiguration();
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        String basePackage = MODULE_BASE_PACKAGE.get(module);
        if (basePackage == null) {
            body.put("success", false);
            body.put("message", "未知模块: " + module);
            body.put("modules", MODULE_BASE_PACKAGE.keySet());
            return ResponseEntity.badRequest().body(body);
        }
        String mapperPackage = basePackage + ".mapper";
        int moduleMappers = 0;
        for (Class<?> mapperInterface : configuration.getMapperRegistry().getMappers()) {
            String pkg = mapperInterface.getPackage() == null
                    ? "" : mapperInterface.getPackage().getName();
            if (pkg.equals(mapperPackage)) {
                moduleMappers++;
            }
        }
        body.put("success", true);
        body.put("module", module);
        body.put("params", params);
        body.put("registeredMappers", configuration.getMapperRegistry().getMappers().size());
        body.put("registeredStatements", configuration.getMappedStatementNames().size());
        body.put("moduleMappers", moduleMappers);
        return ResponseEntity.ok(body);
    }

    /**
     * 兜底：把路径上的表名当参数接住，避免 404 让人误以为容器没起来。
     * 注意 {@code @RequestMapping} 已带 /api/{module} 前缀。
     */
    @GetMapping("/{table}")
    public ResponseEntity<Map<String, Object>> describe(@PathVariable("module") String module,
                                                        @PathVariable("table") String table) {
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("success", true);
        body.put("module", module);
        body.put("table", table);
        body.put("hint", "可用子路径: count（执行 count）、/api/{module}/tables（列 Mapper）、/api/{module}/ping（回显）");
        return ResponseEntity.ok(body);
    }

    /**
     * 从 Mapper 接口的父接口里找出 {@code BaseMapper<T>} 并返回 T。
     * 只按接口名字符串比较，不 import {@code BaseMapper} 也可以，
     * 但为了让泛型解析更稳，这里仍用 CDI 无关的 Class 名字比对。
     */
    private Class<?> resolveEntityClass(Class<?> mapperInterface) {
        for (java.lang.reflect.Type type : mapperInterface.getGenericInterfaces()) {
            if (!(type instanceof java.lang.reflect.ParameterizedType)) {
                continue;
            }
            java.lang.reflect.ParameterizedType parameterizedType =
                    (java.lang.reflect.ParameterizedType) type;
            java.lang.reflect.Type raw = parameterizedType.getRawType();
            if (!(raw instanceof Class)) {
                continue;
            }
            if (!"com.baomidou.mybatisplus.core.mapper.BaseMapper".equals(
                    ((Class<?>) raw).getName())) {
                continue;
            }
            java.lang.reflect.Type[] args = parameterizedType.getActualTypeArguments();
            if (args.length == 1 && args[0] instanceof Class) {
                return (Class<?>) args[0];
            }
        }
        // 部分语料可能间接继承（例如中间接口），再递归一层父接口。
        for (Class<?> parent : mapperInterface.getInterfaces()) {
            Class<?> resolved = resolveEntityClass(parent);
            if (resolved != null) {
                return resolved;
            }
        }
        return null;
    }

    /** 读实体上的 {@code @TableName}；没有就退化成类名小写。 */
    private String resolveTableName(Class<?> entityClass) {
        TableName tableName = entityClass.getAnnotation(TableName.class);
        if (tableName != null && tableName.value() != null && !tableName.value().isEmpty()) {
            return tableName.value();
        }
        return entityClass.getSimpleName().toLowerCase();
    }

    /**
     * 找 {@code BaseMapper.selectCount(Wrapper)}。用方法名 + 单参数匹配，
     * 不依赖具体实现的签名细节；找不到就返回 null 让上层降级。
     */
    private Method findSelectCountMethod(Class<?> mapperInterface) {
        for (Method method : mapperInterface.getMethods()) {
            if ("selectCount".equals(method.getName()) && method.getParameterTypes().length == 1) {
                return method;
            }
        }
        return null;
    }

    private String rootMessage(Throwable ex) {
        Throwable cause = ex;
        while (cause.getCause() != null && cause.getCause() != cause) {
            cause = cause.getCause();
        }
        return cause.getClass().getSimpleName() + ": " + cause.getMessage();
    }
}
