package cn.song.jarmodeldemo.controller;

import cn.song.jarmodeldemo.service.WmsInventoryJarQueryService;
import org.hibernate.cfg.AvailableSettings;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.PersistenceContext;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 「实体/嵌入类来自依赖 JAR」复现用例的 HTTP 入口（端口 8088）。
 *
 * <p>走查时先跑一遍，确认「真库列名确实带嵌入段前缀」——插件预览产物必须与这里一致：
 * <ul>
 *   <li>{@code GET /jar-model/columns} 读 information_schema，直接打印真库列名；</li>
 *   <li>{@code GET /jar-model/query}   真跑一次查询（列名不对会直接报 Unknown column），
 *       {@code ?mode=buffer} 走 StringBuffer 承载形态；</li>
 *   <li>{@code GET /jar-model/naming}  回显生效的隐式命名策略**值与其类型**——UI-1203-03 现场里
 *       它只能来自 Java 代码（类型应为 {@code java.lang.Class}），配置文件里没有任何命名键。</li>
 * </ul>
 *
 * <p>（待预览的 HQL 原文就在 {@link WmsInventoryJarQueryService} 的两个方法体里——
 * 在 IDE 里直接预览那两个调用即可，故不另设 hql 端点。）
 *
 * @author SongRenShuo
 */
@RestController
@RequestMapping("/jar-model")
public class JarModelReproController {

    private static final String DEMO_TABLE = "wms_inventory_jar_demo";

    private final WmsInventoryJarQueryService queryService;

    @PersistenceContext
    private EntityManager entityManager;

    public JarModelReproController(WmsInventoryJarQueryService queryService) {
        this.queryService = queryService;
    }

    /** 真库列名（复现的判据来源）。 */
    @GetMapping("/columns")
    @SuppressWarnings("unchecked")
    public Map<String, Object> columns() {
        List<String> names = entityManager.createNativeQuery(
                        "select column_name from information_schema.columns "
                                + "where table_schema = database() and table_name = :table order by ordinal_position")
                .setParameter("table", DEMO_TABLE)
                .getResultList();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("table", DEMO_TABLE);
        body.put("columns", names);
        body.put("expectation",
                "应含 qty_base_qty / sku_inventory_status / item_key_lot_info_received_date（组件路径命名策略的产物）");
        return body;
    }

    /** 真跑一次查询：列名不对会报 Unknown column。`mode` 选承载形态：plain / buffer。 */
    @GetMapping("/query")
    public Map<String, Object> query(@RequestParam(defaultValue = "W01") String warehouseId,
                                     @RequestParam(defaultValue = "IN_STOCK") String inventoryStatus,
                                     @RequestParam(defaultValue = "plain") String mode) {
        final List<?> rows;
        switch (mode) {
            case "buffer":
                rows = queryService.findAvailableJarInventoryByBuffer(warehouseId, inventoryStatus);
                break;
            default:
                rows = queryService.findAvailableJarInventory(warehouseId, inventoryStatus);
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("mode", mode);
        body.put("warehouseId", warehouseId);
        body.put("inventoryStatus", inventoryStatus);
        body.put("rowCount", rows.size());
        body.put("rows", rows);
        return body;
    }

    /**
     * 回显生效的隐式命名策略**值与其类型**——UI-1203-03 现场的运行时自证。
     *
     * <p>本模块的命名策略只从 Java 代码注入（{@code HibernatePropertiesCustomizer}），所以：
     * <ul>
     *   <li>{@code valueType} 必须是 {@code java.lang.Class}（自研策略类由 Hibernate 实例化）；</li>
     *   <li>{@code fromConfigFile} 必须是 {@code false}——配置文件里查不到任何命名键，
     *       这正是插件当前判不出前缀的现场条件。</li>
     * </ul>
     *
     * <p>属性键用 {@link AvailableSettings#IMPLICIT_NAMING_STRATEGY} 常量而不是字面量：
     * 本模块任何文件里都不出现那个设置键的字面写法，免得插件的「设置键词索引」那条路顺带命中
     * （命中了现场就消失，复现也就不成立）。
     */
    @GetMapping("/naming")
    public Map<String, Object> naming() {
        EntityManagerFactory emf = entityManager.getEntityManagerFactory();
        Object hibernateValue = emf.getProperties().get(AvailableSettings.IMPLICIT_NAMING_STRATEGY);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("hibernateProperty", String.valueOf(hibernateValue));
        body.put("valueType", hibernateValue == null ? "null" : hibernateValue.getClass().getName());
        body.put("fromConfigFile", hibernateValue instanceof String);
        body.put("expectation",
                "valueType=java.lang.Class 且 fromConfigFile=false —— 命名策略只在 Java 代码里（UI-1203-03 现场）");
        return body;
    }
}
