package cn.song.jarmodeldemo.config;

import org.hibernate.boot.model.naming.ImplicitNamingStrategyJpaCompliantImpl;
import org.hibernate.boot.model.source.spi.AttributePath;

/**
 * 客户工程自研的**组件路径隐式命名策略**——**UI-1203-03 复现形态**的骨架。
 *
 * <p>报障原文（客户框架代码里）：
 * <pre>
 * class XxxComponentPathNamingStrategy extends ImplicitNamingStrategyJpaCompliantImpl {
 *     &#64;Override protected String transformAttributePath(AttributePath attributePath) { ... }
 * }
 * </pre>
 * 语义与 Hibernate 官方那个组件路径实现一致：把**整条属性链**
 * 用 {@code _} 连起来当列名（{@code qty.baseQty} → 隐式名 {@code qty_baseQty}，
 * 再由物理命名策略转成 {@code qty_base_qty}）。
 *
 * <p>为什么本类不直接复用 Hibernate 内置的那个实现：本 demo 要复现的是
 * **「命名策略注入在框架代码里、工程配置文件里查不到」** 这一现场。插件目前的命名探测在
 * 「实体所在模块已知」这一档只看两样东西——模块内配置文件的命名键、模块内 Java 源码里的
 * <b>内置实现类名</b>（Hibernate 官方组件路径实现 / 它的 Hibernate 4 前身）。客户用的是
 * **自研类**，两个信号都不命中 ⇒ 判定回落「无前缀」⇒ 预览把 {@code qty_pack_qty} 产出成
 * {@code pack_qty}。用内置类名写这份语料，探测就会命中，现场立刻消失——本模块任何文件
 * （含注释）因此都不出现那两个内置类名。
 *
 * <p>本类由 {@link ComponentPathNamingConfig} 以**编程式**注册（等价于
 * {@code MetadataSources#setImplicitNamingStrategy(...)}）——整条链上没有任何配置文件参与。
 *
 * @author SongRenShuo
 */
public class ComponentPathNamingStrategy extends ImplicitNamingStrategyJpaCompliantImpl {

    private static final long serialVersionUID = 1L;

    /**
     * 把属性路径的**每一段**（含父段）用 {@code _} 连接。
     *
     * <p>与官方组件路径实现同形：递归到 {@link AttributePath#getParent()}，父段先写、再补一个
     * {@code _}、最后写本段属性名。**父段属性名为空时不递归**——路径链的根节点是一个空属性名的
     * 哨兵段，把它当普通段会在列名最前面多出一个 {@code _}（实测：不加这条判断，
     * {@code qty.baseQty} 会产出 {@code __qty_base_qty}，{@code id} 会产出 {@code _id}）。
     * 非嵌入字段（无有效父段）走的就是父类 JPA 默认口径。
     */
    @Override
    protected String transformAttributePath(AttributePath attributePath) {
        StringBuilder sb = new StringBuilder();
        return appendPath(attributePath, sb).toString();
    }

    /** 递归拼路径：父段在前、`_` 分隔（`qty.baseQty` → `qty_baseQty`）。 */
    private static StringBuilder appendPath(AttributePath attributePath, StringBuilder sb) {
        AttributePath parent = attributePath.getParent();
        if (parent != null && parent.getProperty() != null && !parent.getProperty().isEmpty()) {
            appendPath(parent, sb);
            sb.append('_');
        }
        return sb.append(attributePath.getProperty());
    }
}
