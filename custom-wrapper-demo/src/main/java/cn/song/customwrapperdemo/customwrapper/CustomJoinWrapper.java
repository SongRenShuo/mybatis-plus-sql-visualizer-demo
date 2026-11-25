package cn.song.customwrapperdemo.customwrapper;

/**
 * 自研框架的 lambda 联表 wrapper（演示形态，类名已脱敏）。
 *
 * <p>四层自研链：{@code CustomJoinWrapper → AbstractLambdaJoinBaseWrapper
 * → AbstractJoinBaseWrapper → BaseWrapper → MPJLambdaWrapper}。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public class CustomJoinWrapper<T>
        extends AbstractLambdaJoinBaseWrapper<T, CustomJoinWrapper<T>>
        implements JoinBase<T> {
}