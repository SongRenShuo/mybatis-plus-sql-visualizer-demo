package cn.song.jarlib.base;

import javax.persistence.Column;
import javax.persistence.Embedded;
import javax.persistence.MappedSuperclass;
import java.io.Serializable;

/**
 * 共享仓储基类——**与子类实体分属两个 JAR**（本库一个，{@code jpa-jar-model-lib} 一个）。
 *
 * <p>存在理由：真实多模块工程里父类常落在公司的公共领域基类库，业务模型库只依赖它。
 * 插件继承矩阵的 E4 格（实体在 jar、父类在**另一个 jar**）此前没有夹具——实体库里的每个
 * 实体的父类都跟自己在同一个 jar，走的是「同 jar 二进制 PSI」那条路；本类把形态补成
 * 「两个独立 jar，父类经跨 jar 依赖解析」。
 *
 * <p>刻意放两个维度，好把「父类整条链没走」和「只是 @Embedded 没认」分开：
 * <ul>
 *   <li>{@code tenantId}——父类普通 {@code @Column} 字段（列名 {@code tenant_id}）；</li>
 *   <li>{@code qty}——父类上的 {@code @Embedded} 值对象，须展平（默认命名 {@code base_qty}，
 *       component-path 下 {@code qty_base_qty}）。</li>
 * </ul>
 *
 * <p>与实体库的 {@code AbstractWmsInventory} 不同，本类**带** {@code @MappedSuperclass}：
 * E4 要验的是「跨 jar 解析」，不是「非注解父类」那条（后者已由 E1 覆盖）。
 *
 * @author SongRenShuo
 */
@MappedSuperclass
public abstract class SharedWmsBase implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 租户ID——父类普通列（对照组：不参与嵌入段路径） */
    @Column(name = "tenant_id", length = 32)
    private String tenantId;

    /** 共享数量（父类上的嵌入对象，路径段 qty；值对象在本库内自建，见 {@link SharedQty}） */
    @Embedded
    private SharedQty qty;

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }

    public SharedQty getQty() {
        return qty;
    }

    public void setQty(SharedQty qty) {
        this.qty = qty;
    }
}
