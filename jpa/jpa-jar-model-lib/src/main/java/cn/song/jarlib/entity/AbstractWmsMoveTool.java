package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;
import java.io.Serializable;

/**
 * 移库工具**组件父类**——对应 **UI-1203-03 复现形态**：真实工程里值对象的字段不在
 * {@code @Embeddable} 具体类上，而在一个 {@code @MappedSuperclass} 抽象父类上，
 * 具体类 {@link WmsMoveTool} 只是**空壳**（自身 0 字段）。
 *
 * <p>报障原文（客户工程，本类与具体类都在依赖 JAR 里）：
 * <pre>
 * &#64;MappedSuperclass
 * abstract class AbstractWmsMoveTool extends DomainModel {
 *     &#64;Column(length = 50) protected String palletNo;   // &#64;Column 无 name
 *     &#64;Column(length = 50) protected String boxNo;      // &#64;Column 无 name
 * }
 * </pre>
 *
 * <p>两个字段都**只写 {@code @Column} 不写 {@code name}**——列名完全交给工程的隐式命名策略推导。
 * 客户工程的策略是「组件路径」（component-path）语义，且**注入在框架代码里**
 * （{@code extends ImplicitNamingStrategyJpaCompliantImpl} 自研策略 + 编程式注册），
 * 工程配置文件里查不到任何命名键。真库列因此是
 * {@code MOVE_TOOL_BOX_NO} / {@code MOVE_TOOL_PALLET_NO}（component-path + 全大写物理名）。
 *
 * <p>为什么单独立这一格：此前夹具的 {@code @Embeddable} 都把字段直接写在具体类上，
 * 「字段在 {@code @MappedSuperclass} 父类 + 具体类是空壳」这一形态从未被验过——插件若只读
 * 具体类自身的字段，嵌入列会**整批消失**（不是名字错，而是没有列）。
 *
 * <p>字段刻意 {@code protected}（照报障原文）：具体类不声明字段，只覆写 setter。
 *
 * @author SongRenShuo
 */
@MappedSuperclass
public abstract class AbstractWmsMoveTool implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 托盘号——{@code @Column} **无 name**，列名交给隐式命名策略（真库 {@code MOVE_TOOL_PALLET_NO}） */
    @Column(length = 50)
    protected String palletNo;

    /** 箱号——{@code @Column} **无 name**，列名交给隐式命名策略（真库 {@code MOVE_TOOL_BOX_NO}） */
    @Column(length = 50)
    protected String boxNo;

    public String getPalletNo() {
        return palletNo;
    }

    public void setPalletNo(String palletNo) {
        this.palletNo = palletNo;
    }

    public String getBoxNo() {
        return boxNo;
    }

    public void setBoxNo(String boxNo) {
        this.boxNo = boxNo;
    }
}
