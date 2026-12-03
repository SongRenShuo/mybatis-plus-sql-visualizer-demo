package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * 派生实体——**父类 {@link AbstractWmsInventory} 与本单位都在依赖 JAR 里**，
 * 宿主工程只有 HQL 源码、没有这两个类的源码。
 *
 * <p>复现用户报障形态：{@code public class WmsInventory extends AbstractWmsInventory {} }，
 * 字段（含 {@code @Embedded}）全部声明在父类。期望：父类字段也进列映射
 * （{@code tenant_id}、{@code qty_base_qty} / {@code qty_pack_qty}、
 * {@code move_tool_box_no} / {@code move_tool_pallet_no}），而不是只剩本类声明的两列。
 *
 * <p>**UI-1203-03 补格**：本类现在连报障原文里子实体那半边也照做——
 * <ul>
 *   <li>覆写 {@link #getMoveTool()} / {@link #getQty()} 成**含懒初始化逻辑**的 getter
 *       （报障原文：「懒初始化后返回」）。父类带 {@code @Access(AccessType.FIELD)}，
 *       所以 Hibernate 只按字段读映射，getter 里的逻辑不参与列推导；</li>
 *   <li>两个嵌入值对象都是**空壳**（字段在 {@code @MappedSuperclass} 父类上），见
 *       {@link WmsMoveTool} / {@link WmsInventoryQty}。</li>
 * </ul>
 * 插件必须同样按**字段注解**收列：若改成按 getter 收列，这两个方法会把
 * 「懒初始化」误读成持久化属性来源（本类的 getter 返回类型与字段一致，还算幸运；
 * {@link WmsInventory} 那一支的 getter 则根本没有对应字段，直接会造出幻影列）。
 *
 * <p>期望列（默认命名策略）：{@code id}（PK）/ {@code tenant_id} / {@code warehouse_id} /
 * {@code box_no} / {@code pallet_no}（空壳 moveTool 展平）/ {@code base_qty} / {@code pack_qty}
 * （空壳 qty 展平）。component-path 档则是
 * {@code move_tool_box_no} / {@code move_tool_pallet_no} / {@code qty_base_qty} / {@code qty_pack_qty}。
 *
 * @author SongRenShuo
 */
@Entity
@Table(name = "wms_inventory_derived_demo")
public class WmsInventoryDerivedEntity extends AbstractWmsInventory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 仓库ID——子类自有普通列 */
    @Column(name = "warehouse_id", length = 32)
    private String warehouseId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(String warehouseId) {
        this.warehouseId = warehouseId;
    }

    /**
     * 含逻辑的 getter（报障原文形态）：字段为空时先建一个再返回。
     *
     * <p>列映射不受影响——父类 {@code @Access(AccessType.FIELD)} 把整条链钉成字段访问。
     */
    @Override
    public WmsMoveTool getMoveTool() {
        if (moveTool == null) {
            moveTool = new WmsMoveTool();
        }
        return moveTool;
    }

    /**
     * 含逻辑的 getter（报障原文形态）：同上，懒初始化后返回。
     *
     * <p>同样只影响 Java 侧调用，不影响列推导。
     */
    @Override
    public WmsInventoryQty getQty() {
        if (qty == null) {
            qty = new WmsInventoryQty();
        }
        return qty;
    }
}
