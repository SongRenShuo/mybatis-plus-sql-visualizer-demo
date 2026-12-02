package cn.song.jarlib.entity;

import cn.song.jarlib.srcbase.SourceWmsBase;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

/**
 * 继承矩阵 **E2** 夹具：**实体在本 jar、父类在源码模块**
 * （{@link SourceWmsBase} 来自 {@code jpa-jar-src-parent/src/main/java} 源码根）。
 *
 * <p>与 E4 的区别只在父类的**呈现形态**：E4 的父类是第二个 jar 的二进制 PSI，E2 的父类是
 * 源码 PSI（IDE 里父类文件就在工程源码根下）。所以走查 E2 时挂的是实体 jar + 源码根，
 * 走查 E4 时挂的是实体 jar + 基类 jar——同一对实体/父类形态，两种呈现各验一遍。
 *
 * <p>父类普通列是 {@code src_tenant_id}（E2 专属列名，从列清单即可判读格位）。
 *
 * <p>期望列清单（默认命名策略）：{@code id}、{@code box_no}、{@code src_tenant_id}、
 * {@code base_qty}；工程配 component-path 时嵌入列变 {@code qty_base_qty}。
 *
 * @author SongRenShuo
 */
@Entity
@Table(name = "WMS_INVENTORY_SRCBASE")
public class WmsInventoryFromSrcBase extends SourceWmsBase {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 箱号——子类自有普通列 */
    @Column(name = "box_no", length = 64)
    private String boxNo;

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
}
