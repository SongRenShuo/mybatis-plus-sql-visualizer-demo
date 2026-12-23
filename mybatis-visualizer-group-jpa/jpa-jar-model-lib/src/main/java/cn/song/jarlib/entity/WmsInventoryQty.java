package cn.song.jarlib.entity;

import javax.persistence.Embeddable;

/**
 * 库存数量（{@code @Embeddable}，随实体一起打包进 JAR）——**UI-1203-03 复现形态：空壳具体类**。
 *
 * <p>本类**自身 0 字段**：{@code packQty} / {@code baseQty} 全部继承自组件父类
 * {@link AbstractWmsInventoryQty}（{@code @MappedSuperclass}，两个 {@code @Column} 都无 {@code name}）。
 * 报障原文：
 * <pre>
 * &#64;Embeddable
 * class WmsInventoryQty extends AbstractWmsInventoryQty { }   // 0 字段
 * </pre>
 *
 * <p>列名因此只能由隐式命名策略推导；客户工程把「组件路径」策略注入在框架代码里（配置文件查不到），
 * 真库列是 {@code QTY_BASE_QTY} / {@code QTY_PACK_QTY}。
 *
 * <p>与上一版（字段直接写在本类上、只有 {@code baseQty} 一个）的差别：字段上移到父类，
 * 并多出报障原文里的 {@code packQty}——所以凡是嵌入 {@code WmsInventoryQty} 的实体，
 * 展平列从「1 列 {@code base_qty}」变成「2 列 {@code base_qty} + {@code pack_qty}」
 * （component-path 档则是 {@code qty_base_qty} + {@code qty_pack_qty}）。
 *
 * @author SongRenShuo
 */
@Embeddable
public class WmsInventoryQty extends AbstractWmsInventoryQty {

    private static final long serialVersionUID = 1L;
}
