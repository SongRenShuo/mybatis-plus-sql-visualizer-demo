package cn.song.mpjdemo.customwrapper;

/**
 * 自研框架的 lambda 联表中间基类（复刻用户现场第二层）。
 *
 * <p>用户现场声明：
 * {@code public abstract class AbstractLambdaJoinWrapper<T, Children extends AbstractLambdaJoinWrapper<T, Children>>
 *   extends AbstractJoinWrapper<T, Children> implements QueryJoin<Children, T>}。</p>
 *
 * @param <T>        主表实体类型
 * @param <Children> 子类自身
 * @author SongRenShuo
 */
public abstract class AbstractLambdaJoinWrapper<
        T, Children extends AbstractLambdaJoinWrapper<T, Children>>
        extends AbstractJoinWrapper<T, Children> {
}
