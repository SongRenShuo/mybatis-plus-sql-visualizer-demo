package cn.song.mpjdemo.customwrapper;

import com.github.yulichang.interfaces.MPJBaseJoin;

/**
 * 自研框架的 wrapper 公共基接口（演示形态，类名已脱敏）。
 *
 * <p>结构等价于现场：业务层只依赖本接口，真实实例是子类 {@link CustomJoinWrapper}；
 * 本接口 extends MPJ 官方 {@code MPJBaseJoin}，父链可回到 MPJ 包。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public interface JoinBase<T> extends MPJBaseJoin<T> {
}
