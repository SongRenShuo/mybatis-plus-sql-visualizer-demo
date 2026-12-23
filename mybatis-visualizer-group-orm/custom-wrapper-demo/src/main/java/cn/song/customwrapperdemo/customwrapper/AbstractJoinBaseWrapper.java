package cn.song.customwrapperdemo.customwrapper;

/**
 * 自研框架的 join wrapper 抽象基类（演示形态，类名已脱敏）。
 *
 * @param <T>        主表实体类型
 * @param <Children> 子类自身
 * @author SongRenShuo
 */
public abstract class AbstractJoinBaseWrapper<
        T, Children extends AbstractJoinBaseWrapper<T, Children>> extends BaseWrapper<T> {
}