package cn.song.jarlib.entity;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;

/**
 * 移库工具（嵌入对象，随实体一起打包进 JAR）。
 *
 * <p>用户报障（UI-1203-02）里的第二个 {@code @Embedded} 值对象：报障原文的
 * {@code AbstractWmsInventory} 同时持有 {@code moveTool} 与 {@code qty} 两个嵌入字段，
 * 而插件预览的 SELECT 全列里看不到它们的展开列——本类就是那个 {@code moveTool}。
 *
 * <p>两个字段刻意走**两条不同的列名轨道**，好在一次读数里分开判：
 * <ul>
 *   <li>{@link #boxNo}——**显式** {@code @Column(name = "box_no")}。用户截图里 WHERE 出现的是
 *       {@code inv.box_no = ?}（而不是 {@code move_tool_box_no}），说明该工程的隐式命名策略
 *       不给嵌入段加前缀，且这一列的名字由注解钉死；</li>
 *   <li>{@link #toolNo}——**故意不写** {@code @Column}，列名只能由工程的隐式命名策略推导
 *       （{@code tool_no} / {@code move_tool_tool_no} 两档，取决于是否配 component-path）。
 *       显式注解轨与命名策略轨因此可以在同一份预览读数里分别核对。</li>
 * </ul>
 *
 * @author SongRenShuo
 */
@Embeddable
public class WmsMoveTool implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 箱号——显式 {@code @Column}（用户 WHERE 里是 {@code box_no}，不是 {@code move_tool_box_no}） */
    @Column(name = "box_no", length = 32)
    private String boxNo;

    /** 工具编号——**不写** {@code @Column}，列名交给隐式命名策略（区分「显式注解」与「命名策略」两条轨） */
    private String toolNo;

    public String getBoxNo() {
        return boxNo;
    }

    public void setBoxNo(String boxNo) {
        this.boxNo = boxNo;
    }

    public String getToolNo() {
        return toolNo;
    }

    public void setToolNo(String toolNo) {
        this.toolNo = toolNo;
    }
}
