package cn.song.mpjdemo.customwrapper;

/**
 * 自研框架的 lambda 联表 wrapper（演示形态，类名已脱敏）。
 *
 * <p>完整链路（四层自研类名 + 最底层才接 MPJ）：
 * {@code CustomJoinWrapper → AbstractLambdaJoinBaseWrapper → AbstractJoinBaseWrapper
 * → BaseWrapper → MPJLambdaWrapper → ...}。插件的简单类名白名单在这一链上一跳都命中不了，
 * 正是本 demo 的复现靶点。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public class CustomJoinWrapper<T>
        extends AbstractLambdaJoinBaseWrapper<T, CustomJoinWrapper<T>>
        implements JoinBase<T> {
}
