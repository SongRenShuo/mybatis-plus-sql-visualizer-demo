package cn.song.jarlib.entity;

/**
 * 用户原文形态的**空壳子类**：{@code public class WmsInventory extends AbstractWmsInventory {} }。
 *
 * <p>本类一行注解都没有——`@Entity` / `@Table` / `@Id` / 字段全部在父类
 * {@link WmsInventoryBaseEntity} 上。用来验证插件是否沿继承链读**类级**注解（表名、主键），
 * 而不只是沿继承链读字段。
 *
 * <p>两个类同在一个 jar 里（用户 2026-12-02 明确：jar 是同一个）。
 *
 * <p><b>UI-1203-03 补格（getter 陷阱）</b>：报障原文的实体覆写了
 * {@code getMoveTool()} / {@code getQty()} 成「懒初始化后返回」。本类的父类链上**只有
 * {@code qty} 字段、没有 {@code moveTool} 字段**（{@code moveTool} 在
 * {@link AbstractWmsInventory} 那一支，由 {@link WmsInventoryDerivedEntity} 承载），
 * 所以这里刻意做成一对「一真一幻」的 getter：
 * <ul>
 *   <li>{@link #getQty()}——**真覆写**：字段在父类 {@link WmsInventoryBaseEntity} 上，懒初始化后回写；</li>
 *   <li>{@link #getMoveTool()}——**没有对应字段**的 getter：本类链上没有 {@code moveTool}。
 *       插件若按 getter 收列，本实体会凭空多出 {@code box_no} / {@code pallet_no}
 *       （component-path 档则是 {@code move_tool_box_no} / {@code move_tool_pallet_no}）两列，
 *       而本实体对应的表里根本没有这两列；按字段注解收列则一列不增。这是「插件走字段注解
 *       而不是 getter」最直接的判别读数。</li>
 * </ul>
 * 两个方法都**不加注解**（本类一行注解都没有这条契约不变）；Hibernate 侧因为
 * {@code @Id} 落在字段上而按字段访问，同样忽略这两个方法。
 *
 * @author SongRenShuo
 */
public class WmsInventory extends WmsInventoryBaseEntity {

    /**
     * 含逻辑的 getter（报障原文形态）——{@code qty} 字段在父类
     * {@link WmsInventoryBaseEntity} 上，这里懒初始化后经父类 setter 回写。
     */
    @Override
    public WmsInventoryQty getQty() {
        WmsInventoryQty current = super.getQty();
        if (current == null) {
            current = new WmsInventoryQty();
            super.setQty(current);
        }
        return current;
    }

    /**
     * **幻影 getter**（getter 陷阱）：本类链上没有 {@code moveTool} 字段。
     *
     * <p>存在只为判别「插件按 getter 收列还是按字段收列」——按 getter 收列会在这里多出
     * {@code box_no} / {@code pallet_no} 两列（表里没有），按字段注解收列则无影响。
     */
    public WmsMoveTool getMoveTool() {
        return new WmsMoveTool();
    }
}
