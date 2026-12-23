package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;
import java.io.Serializable;

/**
 * 库存数量**组件父类**——与 {@link AbstractWmsMoveTool} 同属 **UI-1203-03 复现形态**：
 * {@code @Embeddable} 具体类 {@link WmsInventoryQty} 是空壳（自身 0 字段），字段全在本抽象父类上。
 *
 * <p>报障原文（客户工程，两个类都在依赖 JAR 里）：
 * <pre>
 * &#64;MappedSuperclass
 * abstract class AbstractWmsInventoryQty {
 *     &#64;Column protected Double packQty;
 *     &#64;Column protected Double baseQty;
 * }
 * </pre>
 *
 * <p>两个字段都是 {@code @Column} **无 name**：列名只能由隐式命名策略推导。客户工程把
 * 「组件路径」语义的策略注入在框架代码里（配置文件查不到），真库列因此是
 * {@code QTY_PACK_QTY} / {@code QTY_BASE_QTY}。
 *
 * <p>字段类型是 {@code Double}（照报障原文），与此前夹具的 {@code Long baseQty} 不同——
 * 类型本身不参与列名判定，但保持与报障原文一致，免得走查时把「类型变了」误读成「夹具改了语义」。
 *
 * <p>字段 {@code protected}：具体类不声明字段，getter/setter 全部继承。
 *
 * @author SongRenShuo
 */
@MappedSuperclass
public abstract class AbstractWmsInventoryQty implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 箱装数量——{@code @Column} **无 name**（真库 {@code QTY_PACK_QTY}） */
    @Column
    protected Double packQty;

    /** 基础数量——{@code @Column} **无 name**（真库 {@code QTY_BASE_QTY}） */
    @Column
    protected Double baseQty;

    public Double getPackQty() {
        return packQty;
    }

    public void setPackQty(Double packQty) {
        this.packQty = packQty;
    }

    public Double getBaseQty() {
        return baseQty;
    }

    public void setBaseQty(Double baseQty) {
        this.baseQty = baseQty;
    }
}
