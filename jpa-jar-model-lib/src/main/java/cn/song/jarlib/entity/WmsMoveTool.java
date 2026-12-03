package cn.song.jarlib.entity;

import javax.persistence.Embeddable;

/**
 * 移库工具（{@code @Embeddable}，随实体一起打包进 JAR）——**UI-1203-03 复现形态：空壳具体类**。
 *
 * <p>本类**自身 0 字段**：{@code palletNo} / {@code boxNo} 全部继承自组件父类
 * {@link AbstractWmsMoveTool}（{@code @MappedSuperclass}，两个 {@code @Column} 都无 {@code name}）。
 * 报障原文里具体类只做一件事——覆写父类的 {@code setBoxNo}：
 * <pre>
 * &#64;Embeddable
 * class WmsMoveTool extends AbstractWmsMoveTool {
 *     &#64;Override public void setBoxNo(String boxNo) { ... }
 * }
 * </pre>
 *
 * <p>为什么这个形态要单独立一格：字段不在 {@code @Embeddable} 具体类上时，插件若只读具体类
 * 自身的字段，{@code moveTool} 展平出来会是**零列**（不是列名错，是整段消失）；而真库列是
 * {@code MOVE_TOOL_BOX_NO} / {@code MOVE_TOOL_PALLET_NO}（客户工程的组件路径策略 + 全大写物理名）。
 *
 * <p>本类此前（UI-1203-02 那一版）把 {@code boxNo}（显式 {@code @Column(name="box_no")}）与
 * {@code toolNo}（零注解）直接写在自己身上，用来分辨「显式注解轨」与「命名策略轨」；UI-1203-03
 * 换成报障原文的空壳形态后这两条轨由父类的两个零 name {@code @Column} 承担，
 * {@code toolNo} 随之下线（报障原文没有这个字段）。
 *
 * @author SongRenShuo
 */
@Embeddable
public class WmsMoveTool extends AbstractWmsMoveTool {

    private static final long serialVersionUID = 1L;

    /**
     * 覆写父类 setter（报障原文唯一留在具体类里的东西）。
     *
     * <p>做法本身对列名没有影响（列在父类字段上），保留它是为了坐实「具体类只有方法、没有字段」
     * 这一形态——插件若把方法体当成字段声明来读，就会凭空多出列。
     */
    @Override
    public void setBoxNo(String boxNo) {
        super.setBoxNo(boxNo == null ? null : boxNo.trim());
    }
}
