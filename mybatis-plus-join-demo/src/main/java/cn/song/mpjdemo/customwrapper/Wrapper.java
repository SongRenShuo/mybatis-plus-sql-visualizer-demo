package cn.song.mpjdemo.customwrapper;

import com.github.yulichang.wrapper.MPJLambdaWrapper;

/**
 * 自研框架最底层的 wrapper 抽象基类（复刻用户现场第四层）。
 *
 * <p>用户现场声明（2026-11-23 截图）：
 * {@code public abstract class AbstractJoinWrapper<T, Children extends AbstractJoinWrapper<T, Children>>
 *   extends Wrapper<T> implements Compare<Children>, CompareStr<Children, String>, Nested<Children, Children> ...}。</p>
 *
 * <p>注意：这里的 `Wrapper` 是**类**（{@code extends Wrapper<T>}），而 MyBatis-Plus 的
 * {@code com.baomidou.mybatisplus.core.conditions.Wrapper} 是接口——说明现场这套类名是把
 * MPJ 整套复制改名后的自研分层，最底层还自有 `Wrapper` 抽象类。demo 用一个同样叫
 * {@code Wrapper} 的自研抽象类承接，并让它继承 MPJ 基类，复刻「多层未知类名 → MPJ」的链路。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public abstract class Wrapper<T> extends MPJLambdaWrapper<T> {
}
