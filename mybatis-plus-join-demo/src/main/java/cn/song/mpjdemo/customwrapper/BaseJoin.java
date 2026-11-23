package cn.song.mpjdemo.customwrapper;

import com.github.yulichang.interfaces.MPJBaseJoin;

/**
 * 自研框架的 wrapper 公共基接口（复刻用户现场形态）。
 *
 * <p>现场特征：业务层只依赖 {@code BaseJoin<T>}，真实实例是子类
 * {@link JoinLambdaWrapper}；Service 基类 {@link CommonService} 的所有
 * selectJoin* 方法都以 {@code BaseJoin<T>} 作为形参类型。</p>
 *
 * <p>该接口本身继承 MPJ 官方 {@code MPJBaseJoin}，因此 PSI 侧仍可沿父链
 * 找到 MPJ 类型——这正是本次复现要验证的识别路径。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public interface BaseJoin<T> extends MPJBaseJoin<T> {
}
