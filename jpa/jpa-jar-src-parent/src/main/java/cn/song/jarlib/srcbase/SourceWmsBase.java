package cn.song.jarlib.srcbase;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.MappedSuperclass;
import java.io.Serializable;

/**
 * 源码侧共享基类——供继承矩阵 E2 格使用：**实体在 jar（{@code jpa-jar-model-lib}），
 * 父类来自本模块的源码根**（IDE 里父类是源码 PSI，不是二进制 PSI）。
 *
 * <p>形态说明：真实工程里父类常跟实体分属不同模块，IDE 里一个来自源码根、另一个来自依赖
 * jar。E2 此前是盲区，因为实体库的每个实体的父类都跟自己同在一个 jar，造不出「父类只在源码」
 * 的制品；本模块的 {@code src/main/java} 就是那份源码根。
 *
 * <p>父类普通列刻意用**另一个列名** {@code src_tenant_id}（不是 E4 的 {@code tenant_id}），
 * 这样从列清单就能直接读出「走的是哪一格」：
 * <ul>
 *   <li>{@code tenantId}——父类普通 {@code @Column} 字段（列名 {@code src_tenant_id}）；</li>
 *   <li>{@code qty}——父类上的 {@code @Embedded} 值对象（{@link SourceQty}），须展平。</li>
 * </ul>
 *
 * @author SongRenShuo
 */
@MappedSuperclass
public abstract class SourceWmsBase implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 租户ID——父类普通列（E2 专属列名，用来区分格位） */
    @Column(name = "src_tenant_id", length = 32)
    private String tenantId;

    /** 共享数量（父类上的嵌入对象，路径段 qty） */
    @Embedded
    private SourceQty qty;

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public SourceQty getQty() {
        return qty;
    }

    public void setQty(SourceQty qty) {
        this.qty = qty;
    }
}
