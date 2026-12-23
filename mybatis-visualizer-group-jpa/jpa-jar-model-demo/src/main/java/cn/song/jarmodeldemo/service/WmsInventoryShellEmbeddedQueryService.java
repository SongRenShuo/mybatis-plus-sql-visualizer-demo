package cn.song.jarmodeldemo.service;

import cn.song.jarmodeldemo.dao.WmsJarCommonDao;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * **UI-1203-03 复现夹具**——「空壳嵌入类 + 命名策略只注入在框架代码里」的现场，HQL 与报障原文同形。
 *
 * <p>报障原文：
 * <pre>
 * String hql = "FROM WmsInventory inv WHERE inv.moveTool.boxNo = :boxNo
 *               AND inv.qty.baseQty &gt; 0 AND inv.warehouseId = :warehouseId";
 * </pre>
 * 真库列（客户工程：组件路径命名策略 + 全大写物理名）：
 * {@code MOVE_TOOL_BOX_NO} / {@code MOVE_TOOL_PALLET_NO} / {@code QTY_BASE_QTY} /
 * {@code QTY_PACK_QTY} / {@code WAREHOUSE_ID}。
 *
 * <p>与上一轮 {@link WmsInventoryDerivedQueryService}（UI-1203-02）的 HQL 逐字相同，
 * 差别在**夹具形态**——本格是 UI-1203-03 报障现场的三件套：
 * <ol>
 *   <li>{@code @Embeddable} 具体类 {@code WmsMoveTool} / {@code WmsInventoryQty} 是**空壳**
 *       （自身 0 字段），字段在两个 {@code @MappedSuperclass} 抽象父类上，且 {@code @Column} 全无 {@code name}；</li>
 *   <li>实体父类 {@code AbstractWmsInventory} 带 {@code @Access(AccessType.FIELD)}，
 *       子实体把 {@code getMoveTool()} / {@code getQty()} 覆写成**含懒初始化逻辑**的 getter
 *       ——插件必须按字段注解收列，按 getter 收列就会读错；</li>
 *   <li>隐式命名策略**只在 Java 代码里注入**（{@code config/ComponentPathNamingConfig}，
 *       自研策略 {@code ComponentPathNamingStrategy}），{@code application.yml} 里一个字都没有
 *       ⇒ 插件的模块内配置扫描 / 内置类名扫描都判不出 ⇒ 预览把嵌入列渲染成丢前缀的
 *       {@code box_no} / {@code pallet_no} / {@code base_qty} / {@code pack_qty}。</li>
 * </ol>
 *
 * <p>实体名对应关系沿用本模块既有约定（见 {@link WmsInventoryDerivedQueryService} 的类注释）：
 * 报障原文的 {@code WmsInventory} 由 {@code cn.song.jarlib.entity.WmsInventoryDerivedEntity} 承载
 * ——jar 里那个同名 {@code WmsInventory} 是「一行注解都没有」的空壳夹具（类级注解全在父类），
 * 链上没有 {@code moveTool} 字段，不能拿来跑这条 HQL。
 *
 * <p>参数接线沿用本模块既有语料形态（自定义 DAO + 名字/值双数组，等价于 Spring Data 的
 * {@code @Param} 命名绑定）：HQL 里只有 {@code :boxNo} / {@code :warehouseId} 两个命名占位符。
 *
 * @author SongRenShuo
 */
@Service
public class WmsInventoryShellEmbeddedQueryService {

    private final WmsJarCommonDao wmsJarCommonDao;

    public WmsInventoryShellEmbeddedQueryService(WmsJarCommonDao wmsJarCommonDao) {
        this.wmsJarCommonDao = wmsJarCommonDao;
    }

    /**
     * 按箱号 + 仓库查有数量的库存——HQL 逐字取报障原文（只把实体名换成本夹具的实体）。
     *
     * <p>两条嵌入路径（{@code inv.moveTool.boxNo} / {@code inv.qty.baseQty}）都必须翻译成真列名，
     * 同时两个嵌入对象的**展开列必须出现在 SELECT 全列里**——空壳嵌入类形态下，
     * 插件若只读具体类自身字段，这两段会整段消失。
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
