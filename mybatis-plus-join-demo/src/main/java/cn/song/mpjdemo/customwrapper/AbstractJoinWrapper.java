package cn.song.mpjdemo.customwrapper;

/**
 * 自研框架的 join wrapper 抽象基类（复刻用户现场第三层）。
 *
 * <p>用户现场声明：
 * {@code public abstract class AbstractJoinWrapper<T, Children extends AbstractJoinWrapper<T, Children>>
 *   extends Wrapper<T> implements Compare<Children>, CompareStr<Children, String>, Nested<Children, Children> ...}。</p>
 *
 * @param <T>      主表实体类型
 * @param <Children> 子类自身
 * @author SongRenShuo
 */
public abstract class AbstractJoinWrapper<
        T, Children extends AbstractJoinWrapper<T, Children>> extends Wrapper<T> {
}
