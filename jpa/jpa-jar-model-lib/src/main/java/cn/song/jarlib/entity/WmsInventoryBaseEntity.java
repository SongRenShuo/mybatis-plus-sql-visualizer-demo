package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;

/**
 * **类级注解也落在父类**的实体根——复现用户原文形态：
 * {@code public class WmsInventory extends AbstractWmsInventory {} }（**空壳子类**）。
 *
 * <p>若 {@code @Entity} / {@code @Table} / {@code @Id} 都写在父类、子类一行没有，插件按子类读
 * 类级注解就会读空：表名退化成「按子类名推断」、`@Id` 主键丢失、列归属判断失据——观感正是
 * 「字段（都在父类里）没被识别」。
 *
 * <p>表名刻意写成**大写物理名** {@code WMS_INVENTORY}：用户原文 {@code FROM WMS_INVENTORY inv}
 * 用的就是这个写法，用来核对「表名大小写/物理名 → 实体」这条反向映射。
 *
 * @author SongRenShuo
 */
@Entity
@Table(name = "WMS_INVENTORY")
public abstract class WmsInventoryBaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 箱号——用户原文 {@code inv.box_no} */
    @Column(name = "box_no", length = 64)
    private String boxNo;

    /** 基础数量（嵌入对象，路径段 qty；用户原文 {@code inv.base_qty} 是叶子段列名） */
    @Embedded
    private WmsInventoryQty qty;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBoxNo() {
        return boxNo;
    }

    public void setBoxNo(String boxNo) {
        this.boxNo = boxNo;
    }

    public WmsInventoryQty getQty() {
        return qty;
    }

    public void setQty(WmsInventoryQty qty) {
        this.qty = qty;
    }
}
