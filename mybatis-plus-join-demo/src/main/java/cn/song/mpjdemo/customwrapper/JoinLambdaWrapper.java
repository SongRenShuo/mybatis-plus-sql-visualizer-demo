package cn.song.mpjdemo.customwrapper;

/**
 * 自研框架的 lambda 联表 wrapper（复刻用户现场第一层）。
 *
 * <p>用户现场声明（2026-11-23 截图）：
 * {@code public class JoinLambdaWrapper<T> extends AbstractLambdaJoinWrapper<T, JoinLambdaWrapper<T>>
 *   implements Query<JoinLambdaWrapper<T>>, Chain<T>, SelectWrapper<T, JoinLambdaWrapper<T>>}。</p>
 *
 * <p>完整链路（四层自研类名 + 最底层才接 MPJ）：
 * {@code JoinLambdaWrapper → AbstractLambdaJoinWrapper → AbstractJoinWrapper → Wrapper → MPJLambdaWrapper → ...}。
 * 插件的简单类名白名单在这一链上一跳都命中不了，正是本次复现的靶点。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public class JoinLambdaWrapper<T>
        extends AbstractLambdaJoinWrapper<T, JoinLambdaWrapper<T>>
        implements BaseJoin<T> {
}
