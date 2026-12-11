package cn.song.codenaming.shellparent;

import javax.persistence.Column;
import javax.persistence.MappedSuperclass;

/**
 * 移动器具的**父类**（字段真身都在这里）。
 *
 * <p>报障形态的一半：{@link WmsMoveToolShell} 是零字段的 `@Embeddable` 空壳，真正的
 * {@code boxNo} / {@code palletNo} 全在本类上。两个字段都写 {@code @Column} 但**不给 name**，
 * 列名交给隐式命名策略——本工程是 component-path，所以真实列是
 * {@code move_tool_box_no} / {@code move_tool_pallet_no}。
 *
 * <p>验收时把本文件改名成 {@code .bak} 即造出「类型在、父链断」那一档（T-EmbeddedShellParentUnresolved）。
 */
@MappedSuperclass
public abstract class AbstractWmsMoveTool {

    /** 箱号 */
    @Column
    protected String boxNo;

    /** 托盘号 */
    @Column
    protected String palletNo;

    public String getBoxNo() {
        return boxNo;
    }

    public String getPalletNo() {
        return palletNo;
    }
}
