package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 继承矩阵 **E6** 夹具（jar 态）：**子类重声明父类同名字段**——父子同名共存。
 *
 * <p>客户真实形态：「新增字段时把类拷贝出来、在子类上加字段」，于是父类那份 {@code boxNo} 还在，
 * 子类又声明了一个同名的 {@code boxNo}（换了列名 {@code box_no_v2}）。JPA / Hibernate 与
 * MyBatis-Plus 的口径都是**子类声明胜**：{@code box_no_v2} 出列，父类的 {@code box_no} 被排除，
 * 且同名字段只出**一列**（不是父子各出一列）。
 *
 * <p>{@link WmsInventoryBaseEntity} 的 {@code boxNo} 是 {@code private}：子类重声明**不构成 Java
 * 覆盖**（只是同名字段），这正是 JPA 里「同名字段」的真实语义——刻意不改父类可见性去制造真覆盖，
 * 否则验的就不是客户形态了。
 *
 * <p>另加一个父类没有的 {@code extraFlag}（{@code extra_flag}），用来证明「子类新字段也进列」，
 * 而不是「子类一加字段父类就整体失联」。
 *
 * <p>期望列清单（默认命名策略，共 4 列）：{@code id}（父类 {@code @Id}，主键）、
 * {@code base_qty}（父类 {@code @Embedded qty} 展平）、{@code box_no_v2}（子类声明胜）、
 * {@code extra_flag}（子类新字段）。**不含** {@code box_no}（父类同名被排除）。
 *
 * <p>注意父类 {@link WmsInventoryBaseEntity} 只有 {@code id} / {@code boxNo} / {@code qty} 三个字段，
 * **没有** {@code tenantId}（{@code tenant_id} 是 {@link AbstractWmsInventory} 那一支父类的字段）——
 * 所以本格的「父类其它字段不受影响」由 {@code id} 与 {@code base_qty} 见证。
 *
 * @author SongRenShuo
 */
@Entity
@Table(name = "WMS_INVENTORY_DUP")
public class WmsInventoryDupEntity extends WmsInventoryBaseEntity {

    private static final long serialVersionUID = 1L;

    /** 刻意与父类同名字段（客户「拷贝出来再加字段」的形态）——列名换成 box_no_v2，子类声明胜 */
    @Column(name = "box_no_v2", length = 64)
    private String boxNo;

    /** 另加一个父类没有的字段，证明子类新字段也进列 */
    @Column(name = "extra_flag", length = 8)
    private String extraFlag;

    @Override
    public String getBoxNo() {
        return boxNo;
    }

    @Override
    public void setBoxNo(String boxNo) {
        this.boxNo = boxNo;
    }

    public String getExtraFlag() {
        return extraFlag;
    }

    public void setExtraFlag(String extraFlag) {
        this.extraFlag = extraFlag;
    }
}
