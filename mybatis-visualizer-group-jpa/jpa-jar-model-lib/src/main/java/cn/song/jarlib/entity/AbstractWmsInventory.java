package cn.song.jarlib.entity;

import javax.persistence.Access;
import javax.persistence.AccessType;
import javax.persistence.Column;
import javax.persistence.Embedded;

/**
 * 抽象父类——**与子类一起打包进依赖 JAR**（复现「实体 extends jar 里的父类」形态）。
 *
 * <p>刻意**不加** {@code @MappedSuperclass}：JPA 规范里非注解父类的字段同样是持久化字段，
 * Hibernate 真机照样映射；插件若靠 {@code @MappedSuperclass} 才认父类，就会漏列。
 * 同时刻意放三个维度：
 * <ul>
 *   <li>{@code tenantId}——普通 {@code @Column} 字段，用来分辨「父类整条链没走」还是「只是 @Embedded 没认」；</li>
 *   <li>{@code moveTool}——{@code @Embedded} 字段（**用户报障：两个 @Embedded 同在抽象父类**），
 *       值对象是空壳 {@link WmsMoveTool}（字段在 {@link AbstractWmsMoveTool}）；</li>
 *   <li>{@code qty}——{@code @Embedded} 字段，值对象是空壳 {@link WmsInventoryQty}
 *       （字段在 {@link AbstractWmsInventoryQty}），须展平成 {@code qty_base_qty} / {@code qty_pack_qty}。</li>
 * </ul>
 *
 * <p><b>UI-1203-03 复现形态</b>（本类本轮改造）：报障原文的抽象父类带
 * {@code @Access(AccessType.FIELD)}，且两个嵌入值对象都是「空壳具体类 + 字段在
 * {@code @MappedSuperclass} 父类」。{@code @Access(AccessType.FIELD)} 的作用是把整条继承链的
 * 访问方式钉成**字段访问**——子类实体 {@link WmsInventoryDerivedEntity} 覆写出来的
 * {@code getMoveTool()} / {@code getQty()} 带懒初始化逻辑，Hibernate 仍只按字段读映射，
 * 不会因为 getter 里有逻辑就多出/改动列。插件同理：**只能按字段注解收列**，
 * 按 getter 收列就会把「方法体里的东西」当成持久化属性。
 *
 * <p>字段可见性从 {@code private} 改成 {@code protected}：报障原文如此，也是子类实体能在
 * getter 里懒初始化并回写字段的前提。
 *
 * <p>**UI-1203-02**（上一轮）在本类补的是「两个 {@code @Embedded} 同在抽象父类」这一格——
 * 一个父类上多个嵌入字段是否只有第一个进列，只有两个同时在场才判得出来。
 *
 * @author SongRenShuo
 */
@Access(AccessType.FIELD)
public abstract class AbstractWmsInventory {

    /** 租户ID——父类普通列（对照组：不参与嵌入段路径） */
    @Column(name = "tenant_id", length = 32)
    protected String tenantId;

    /** 移库工具（父类上的嵌入对象，路径段 moveTool）——用户报障：两个 @Embedded 同在抽象父类 */
    @Embedded
    protected WmsMoveTool moveTool;

    /** 库存数量（父类上的嵌入对象，路径段 qty） */
    @Embedded
    protected WmsInventoryQty qty;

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
