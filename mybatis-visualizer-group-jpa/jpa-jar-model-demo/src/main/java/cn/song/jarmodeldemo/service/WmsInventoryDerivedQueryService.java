package cn.song.jarmodeldemo.service;

import cn.song.jarmodeldemo.dao.WmsJarCommonDao;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * **UI-1203-02 复现夹具**——父类上两个 {@code @Embedded} 的实体，HQL 同时走两条嵌入路径。
 *
 * <p>报障原文（用户截图）：
 * <pre>
 * String hql = "FROM WmsInventory inv WHERE inv.moveTool.boxNo = :boxNo
 *               AND inv.qty.baseQty &gt; 0 AND inv.warehouseId = :warehouseId";
 * </pre>
 * 现象：SELECT 列表里**看不到** {@code moveTool} / {@code qty} 展平出来的那批列，
 * 而 WHERE 里的 {@code inv.moveTool.boxNo}、{@code inv.qty.baseQty} 都能翻译成
 * {@code inv.box_no = ?}、{@code inv.base_qty > 0} 且参数有值——即「路径表达式认、展平列不进 SELECT」。
 *
 * <p>夹具对应关系（实体在依赖 JAR 里，宿主模块只有本 Service 的 HQL 源码）：
 * <ul>
 *   <li>{@code WmsInventory} → {@link cn.song.jarlib.entity.WmsInventoryDerivedEntity}
 *       （{@code @Entity} + {@code @Table}，字段来自父类）；</li>
 *   <li>{@code AbstractWmsInventory} → 同 jar 的 {@code cn.song.jarlib.entity.AbstractWmsInventory}，
 *       **刻意不加 {@code @MappedSuperclass}**，上面有**两个** {@code @Embedded}：
 *       {@code moveTool}（{@code cn.song.jarlib.entity.WmsMoveTool}）与
 *       {@code qty}（{@code cn.song.jarlib.entity.WmsInventoryQty}）。</li>
 * </ul>
 *
 * <p>参数接线沿用本模块既有语料形态（自定义 DAO + 名字/值双数组，等价于 Spring Data 的
 * {@code @Param} 命名绑定——报障原文是本地 {@code String hql} 变量而非 {@code @Query} 注解，
 * 故不走注解轨）：HQL 里只有 {@code :boxNo} / {@code :warehouseId} 两个命名占位符，
 * 双数组按名字对齐。
 *
 * @author SongRenShuo
 */
@Service
public class WmsInventoryDerivedQueryService {

    private final WmsJarCommonDao wmsJarCommonDao;

    public WmsInventoryDerivedQueryService(WmsJarCommonDao wmsJarCommonDao) {
        this.wmsJarCommonDao = wmsJarCommonDao;
    }

    /**
     * 按箱号 + 仓库查有数量的库存——HQL 逐字取报障原文（只把实体名换成本夹具的实体）。
     *
     * <p>两条嵌入路径（{@code inv.moveTool.boxNo} / {@code inv.qty.baseQty}）都必须能在 WHERE 里
     * 翻译成真列名，同时 {@code moveTool} 与 {@code qty} 的展开列必须出现在 SELECT 全列里。
     */
    public List<?> findByBoxAndQty(String boxNo, String warehouseId) {
        String hql = "FROM WmsInventoryDerivedEntity inv "
                + "WHERE inv.moveTool.boxNo = :boxNo "
                + "AND inv.qty.baseQty > 0 "
                + "AND inv.warehouseId = :warehouseId";
        return wmsJarCommonDao.findByQueryMaxNum(
                hql,
                new String[]{"boxNo", "warehouseId"},
                new Object[]{boxNo, warehouseId},
                0,
                10);
    }
}
