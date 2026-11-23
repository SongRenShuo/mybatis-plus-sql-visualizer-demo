package cn.song.mpjdemo.customwrapper;

import com.github.yulichang.wrapper.MPJLambdaWrapper;

/**
 * 自研框架最底层的 wrapper 抽象基类（演示形态，类名已脱敏）。
 *
 * <p>现场链路是「四层自研类名 + 最底层才接 MPJ」，本类承担第四层并继承 MPJ 基类。
 * 现场的第四层基类名叫 `Wrapper`（是**类**），与 MyBatis-Plus 的 `Wrapper` 接口同名，
 * demo 这里改名 `BaseWrapper` 避免歧义。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public abstract class BaseWrapper<T> extends MPJLambdaWrapper<T> {
}
