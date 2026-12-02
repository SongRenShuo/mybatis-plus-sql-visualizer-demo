package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.MappedSuperclass;

/**
 * 抽象父类——**与子类一起打包进依赖 JAR**（复现「实体 extends jar 里的父类」形态）。
 *
 * <p>刻意**不加** {@code @MappedSuperclass}：JPA 规范里非注解父类的字段同样是持久化字段，
 * Hibernate 真机照样映射；插件若靠 {@code @MappedSuperclass} 才认父类，就会漏列。
 * 同时刻意放两个维度：
 * <ul>
 *   <li>{@code tenantId}——普通 {@code @Column} 字段，用来分辨「父类整条链没走」还是「只是 @Embedded 没认」；</li>
 *   <li>{@code qty}——{@code @Embedded} 字段，须展平成 {@code qty_base_qty}（component-path 口径）。</li>
 * </ul>
 *
 * @author SongRenShuo
 */
public abstract class AbstractWmsInventory {

    /** 租户ID——父类普通列（对照组：不参与嵌入段路径） */
    @Column(name = "tenant_id", length = 32)
    private String tenantId;

    /** 库存数量（父类上的嵌入对象，路径段 qty） */
    @Embedded
    private WmsInventoryQty qty;

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public WmsInventoryQty getQty() {
        return qty;
    }

    public void setQty(WmsInventoryQty qty) {
        this.qty = qty;
    }
}
