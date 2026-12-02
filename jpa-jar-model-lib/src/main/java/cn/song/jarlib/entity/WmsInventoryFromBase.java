package cn.song.jarlib.entity;

import cn.song.jarlib.base.SharedWmsBase;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 继承矩阵 **E4** 夹具：**实体在本 jar、父类在另一个 jar**
 * （{@link SharedWmsBase} 在 {@code jpa-jar-base-lib}）。
 *
 * <p>真实形态：业务模型库（本 jar）只写实体，公共字段与嵌入值对象在公司的领域基类库里
 * （第二个 jar）。插件的继承链解析因此要跨 jar 走——父类不是同 jar 条目，也不是源码 PSI。
 *
 * <p>表名写成**大写物理名** {@code WMS_INVENTORY_SHARED}，与既有 {@code WMS_INVENTORY}
 * 同口径（真实工程里 DDL 常是大写物理名）。
 *
 * <p>期望列清单（默认命名策略）：{@code id}、{@code warehouse_id}、{@code tenant_id}、
 * {@code base_qty}；工程配 component-path 时嵌入列变 {@code qty_base_qty}。
 *
 * @author SongRenShuo
 */
@Entity
@Table(name = "WMS_INVENTORY_SHARED")
public class WmsInventoryFromBase extends SharedWmsBase {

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
