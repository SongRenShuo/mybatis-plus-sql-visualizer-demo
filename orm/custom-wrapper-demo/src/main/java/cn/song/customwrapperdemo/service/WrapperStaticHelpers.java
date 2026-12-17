package cn.song.customwrapperdemo.service;

import cn.song.customwrapperdemo.customwrapper.AbstractLambdaJoinBaseWrapper;
import cn.song.customwrapperdemo.customwrapper.CustomJoinWrapper;
import cn.song.customwrapperdemo.entity.DeviceInfoEntity;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.github.yulichang.wrapper.MPJLambdaWrapper;

import java.util.Arrays;
import java.util.List;

/**
 * 真实形态的静态工具类（D264 第二组：真实复杂度）。
 *
 * <p>补齐「声明侧」的几种真实写法，与 {@link WrapperRealWorldHelpers} 的实例形态互补：</p>
 * <ol>
 *   <li>{@link #applyActiveGeneric} —— 泛型形参（自类型 {@code W}），框架工具类的标准写法</li>
 *   <li>{@link #applyStation(CustomJoinWrapper, Integer)} /
 *       {@link #applyStation(CustomJoinWrapper, Integer, boolean)} —— 同名重载</li>
 *   <li>{@link #applyNotIn} —— 变长参数 + 列对象作为参数传递</li>
 *   <li>{@link #applyNameGroup} —— 工具类内部写嵌套 lambda（{@code and(...)} 分组）</li>
 * </ol>
 *
 * @author SongRenShuo
 */
public final class WrapperStaticHelpers {

    private WrapperStaticHelpers() {
    }

    /**
     * S1：泛型形参，自类型上界。实参是 {@code CustomJoinWrapper<DeviceInfoEntity>}，
     * 形参声明里根本不出现具体子类 —— 插件按「形参类型找方法」的路径会在这里断。
     */
    public static <W extends AbstractLambdaJoinBaseWrapper<DeviceInfoEntity, W>> void applyActiveGeneric(W wrapper) {
        wrapper.isNotNull(DeviceInfoEntity::getStationId);
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
    }

    /** S2：重载（两参数版本）。 */
    public static void applyStation(CustomJoinWrapper<DeviceInfoEntity> wrapper, Integer stationId) {
        wrapper.eq(DeviceInfoEntity::getStationId, stationId);
    }

    /**
     * S3：重载（三参数版本）。与 S2 同名不同签名，只多一个开关分支 ——
     * 用来验证插件按实参个数/类型选对签名，而不是随便挑一个。
     */
    public static void applyStation(CustomJoinWrapper<DeviceInfoEntity> wrapper, Integer stationId, boolean strict) {
        applyStation(wrapper, stationId);
        if (strict) {
            wrapper.isNotNull(DeviceInfoEntity::getDeviceName);
        }
    }

    /**
     * S4：变长参数 + 列对象当参数传。真实工具类里非常常见的 {@code notIn(wrapper, col, 0, -1)} 写法。
     */
    public static void applyNotIn(CustomJoinWrapper<DeviceInfoEntity> wrapper,
                                  SFunction<DeviceInfoEntity, ?> column,
                                  Object... values) {
        if (values != null && values.length > 0) {
            wrapper.notIn(column, Arrays.asList(values));
        }
    }

    /**
     * S5：工具类构造并返回自研 wrapper。
     *
     * <p>注意这里返回的是 {@code CustomJoinWrapper}，但链式方法（{@code eq()} 等）的返回值是
     * {@code MPJLambdaWrapper} —— 四层自研基类在 {@code BaseWrapper} 处没有重新绑定
     * {@code Children} 泛型，所以「自研 wrapper 的链式返回值」不可当 {@code JoinBase} 用。
     * 真实代码因此只能分步写 + return 裸变量，这条也是语料本身要覆盖的形态。</p>
     */
    public static CustomJoinWrapper<DeviceInfoEntity> buildFresh(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper.isNotNull(DeviceInfoEntity::getDeviceName);
        return wrapper;
    }

    /**
     * S6：形参是官方基类型 {@code MPJLambdaWrapper}。
     *
     * <p>为什么需要这条：{@code wrapper.and(nested -> ...)} 的回调形参静态类型是
     * {@code MPJLambdaWrapper<T>}（{@code Nested<Children, Children>} 的 Children 在
     * {@code MPJLambdaWrapper} 声明处就固定了，四层自研基类没重新绑定）。所以回调里能接住
     * 形参的 helper 只能声明成官方基类型 —— 插件若按「实参声明类型 CustomJoinWrapper」找方法，
     * 这里会找不到。</p>
     */
    public static void applyStationOnBase(MPJLambdaWrapper<DeviceInfoEntity> wrapper, Integer stationId) {
        wrapper.eq(DeviceInfoEntity::getStationId, stationId);
    }

    /**
     * S7：工具类内部自建嵌套 lambda 分组 {@code AND ( ... OR ... )}。
     * 这是真实代码里出现频率最高、也最容易在静态展开时被整段丢掉的一类。
     */
    public static void applyNameGroup(CustomJoinWrapper<DeviceInfoEntity> wrapper, List<String> names) {
        wrapper.and(nested -> nested
                .likeRight(DeviceInfoEntity::getDeviceName, "gw-")
                .or()
                .in(DeviceInfoEntity::getDeviceName, names));
    }
}