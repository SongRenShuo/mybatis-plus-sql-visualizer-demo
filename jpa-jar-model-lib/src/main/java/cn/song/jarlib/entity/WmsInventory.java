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
 * @author SongRenShuo
 */
public class WmsInventory extends WmsInventoryBaseEntity {
}
