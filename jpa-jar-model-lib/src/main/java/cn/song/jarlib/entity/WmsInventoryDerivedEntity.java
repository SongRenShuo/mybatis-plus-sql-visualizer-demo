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
 * （{@code tenant_id}、{@code qty_base_qty}），而不是只剩本类声明的两列。
 *
 * <p>**UI-1203-02 补格**：父类现在有**两个** {@code @Embedded} 字段（{@code moveTool} + {@code qty}），
 * 与报障原文的字段定义同形。期望列因此是
 * {@code id} / {@code tenant_id} / {@code box_no} / {@code tool_no}（或 component-path 档的
 * {@code move_tool_tool_no}）/ {@code qty_base_qty}（或 {@code base_qty}）/ {@code warehouse_id}——
 * 两个嵌入对象的展开列**都要在** SELECT 全列里，缺任何一个即复现报障。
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
}
