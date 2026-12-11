package cn.song.codenaming.entity;

import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 * 库存数量（嵌入值对象，零 {@code @Column}）：component-path 下真实列是 {@code qty_base_qty}。
 */
@Embeddable
public class WmsInventoryQty implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 基础数量 */
    private Long baseQty;

    public Long getBaseQty() {
        return baseQty;
    }
}
