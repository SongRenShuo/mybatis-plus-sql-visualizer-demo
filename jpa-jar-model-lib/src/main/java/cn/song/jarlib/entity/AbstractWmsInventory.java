package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.MappedSuperclass;

/**
 * 抽象父类——**与子类一起打包进依赖 JAR**（复现「实体 extends jar 里的父类」形态）。
 *
 * <p>刻意**不加** {@code @MappedSuperclass}：JPA 规范里非注解父类的字段同样是持久化字段，
 * Hibernate 真机照样映射；插件若靠 {@code @MappedSuperclass} 才认父类，就会漏列。
 * 同时刻意放三个维度：
 * <ul>
 *   <li>{@code tenantId}——普通 {@code @Column} 字段，用来分辨「父类整条链没走」还是「只是 @Embedded 没认」；</li>
 *   <li>{@code moveTool}——{@code @Embedded} 字段（**用户报障：两个 @Embedded 同在抽象父类**），
 *       见 {@link WmsMoveTool}；</li>
 *   <li>{@code qty}——{@code @Embedded} 字段，须展平成 {@code qty_base_qty}（component-path 口径）。</li>
 * </ul>
 *
 * <p>**用户报障（UI-1203-02）**：报障原文的 {@code AbstractWmsInventory} 里两个 {@code @Embedded}
 * 字段（{@code moveTool} + {@code qty}）**同时**声明在这个抽象父类上，而插件预览的 SELECT 全列
 * 里看不到它们展平出来的列（WHERE 里的 {@code inv.moveTool.boxNo} / {@code inv.qty.baseQty}
 * 路径表达式却能翻译）。单个 {@code @Embedded} 的父类形态此前已有夹具（本类只放 {@code qty} 的那一版），
 * 本类现在补的是「两个同在抽象父类」这一格——一个父类上多个嵌入字段是否只有第一个进列，
 * 只有两个同时在场才判得出来。
 *
 * @author SongRenShuo
 */
public abstract class AbstractWmsInventory {

    /** 租户ID——父类普通列（对照组：不参与嵌入段路径） */
    @Column(name = "tenant_id", length = 32)
    private String tenantId;

    /** 移库工具（父类上的嵌入对象，路径段 moveTool）——用户报障：两个 @Embedded 同在抽象父类 */
    @Embedded
    private WmsMoveTool moveTool;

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

    public WmsMoveTool getMoveTool() {
        return moveTool;
    }

    public void setMoveTool(WmsMoveTool moveTool) {
        this.moveTool = moveTool;
    }
}
