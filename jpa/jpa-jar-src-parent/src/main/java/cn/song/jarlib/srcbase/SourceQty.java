package cn.song.jarlib.srcbase;

import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 * 源码侧父类用的数量值对象——在本模块内自建，不引用 {@code jpa-jar-model-lib}（反向依赖会成环）。
 *
 * <p>**故意不写 {@code @Column} / {@code @AttributeOverride}**：列名由工程隐式命名策略推导，
 * 默认策略下是 {@code base_qty}，component-path 下是 {@code qty_base_qty}。
 *
 * @author SongRenShuo
 */
@Embeddable
public class SourceQty implements Serializable {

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
