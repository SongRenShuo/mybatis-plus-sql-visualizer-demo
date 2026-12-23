package cn.song.codenaming.entity;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 库存实体（验收语料）。
 *
 * <p>三个 {@code @Embedded} 字段的值对象都在本工程源码里，命名策略由
 * {@link cn.song.codenaming.config.CodeNamingConfig}（Java 代码）设成 component-path。
 * 期望列名：{@code move_tool_pallet_no} / {@code qty_base_qty}。
 */
@Entity
@Table(name = "WMS_INVENTORY")
public class WmsInventory {

    @Id
    private Long id;

    @Column(name = "warehouse_id")
    private String warehouseId;

    @Column(name = "location_id")
    private String locationId;

    /** 移动器具 */
    @Embedded
    protected WmsMoveTool moveTool;

    /** 库存数量 */
    @Embedded
    protected WmsInventoryQty qty;

    public Long getId() {
        return id;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public String getLocationId() {
        return locationId;
    }

    public WmsMoveTool getMoveTool() {
        return moveTool;
    }

    public WmsInventoryQty getQty() {
        return qty;
    }
}
