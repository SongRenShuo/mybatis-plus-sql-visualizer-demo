package cn.song.codenaming.shellparent;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;

/**
 * 库存数量的**父类**（字段真身都在这里）。
 *
 * <p>与 {@link AbstractWmsMoveTool} 同形态：{@link WmsInventoryQtyShell} 是零字段空壳，真实字段
 * {@code baseQty} / {@code packQty} 在本类上，{@code @Column} 无 name，component-path 下真实列是
 * {@code qty_base_qty} / {@code qty_pack_qty}。
 *
 * <p>验收时把本文件改名成 {@code .bak} 即造出父链断链那一档。
 */
@MappedSuperclass
public abstract class AbstractWmsInventoryQty {

    /** 基础数量 */
    @Column
    protected Long baseQty;

    /** 件数数量 */
    @Column
    protected Long packQty;

    public Long getBaseQty() {
        return baseQty;
    }

    public Long getPackQty() {
        return packQty;
    }
}
