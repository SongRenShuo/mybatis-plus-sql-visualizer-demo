package cn.song.jarlib.base;

import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 * 共享数量值对象——**在本库内自建**，不引用实体库 {@code jpa-jar-model-lib} 的
 * {@code WmsInventoryQty}（否则实体库反向依赖本库会成环）。
 *
 * <p>**故意不写 {@code @Column} / {@code @AttributeOverride}**：列名由工程隐式命名策略推导，
 * 默认策略下是 {@code base_qty}，component-path 策略下是父类 {@code qty} 段前缀形态
 * {@code qty_base_qty}——与实体库既有夹具同一口径，便于跨格对照。
 *
 * @author SongRenShuo
 */
@Embeddable
public class SharedQty implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 基础数量 */
    private Long baseQty;

    public Long getBaseQty() {
        return baseQty;
    }

    public void setBaseQty(Long baseQty) {
        this.baseQty = baseQty;
    }
}
