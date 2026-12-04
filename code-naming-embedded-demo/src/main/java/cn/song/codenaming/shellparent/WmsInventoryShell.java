package cn.song.codenaming.shellparent;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 库存实体（空壳父链夹具的宿主）。
 *
 * <p>两个 {@code @Embedded} 的值对象都是**零字段空壳**，字段全在各自的 `@MappedSuperclass` 父类上：
 * 父链完整时展平成 6 列（component-path 带嵌入段前缀），父链断掉时退化成 4 列
 * （{@code move_tool} / {@code qty} 单列占位）+ ⚠ 横幅。
 *
 * <p>类名带 `Shell` 后缀、表名带 `_SHELL`，与 {@link cn.song.codenaming.entity.WmsInventory}
 * 那份语料完全隔离（`FROM WmsInventoryShell` 按简单名解析，不能与 `WmsInventory` 撞名）。
 */
@Entity
@Table(name = "WMS_INVENTORY_SHELL")
public class WmsInventoryShell {

    @Id
    private Long id;

    @Column
    private Long warehouseId;

    /** 移动器具（空壳值对象） */
    @Embedded
    protected WmsMoveToolShell moveTool;

    /** 库存数量（空壳值对象） */
    @Embedded
    protected WmsInventoryQtyShell qty;

    public Long getId() {
        return id;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public WmsMoveToolShell getMoveTool() {
        return moveTool;
    }

    public WmsInventoryQtyShell getQty() {
        return qty;
    }
}
