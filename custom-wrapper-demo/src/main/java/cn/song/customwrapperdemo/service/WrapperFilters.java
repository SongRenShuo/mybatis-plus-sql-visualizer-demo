package cn.song.customwrapperdemo.service;

import cn.song.customwrapperdemo.customwrapper.CustomJoinWrapper;
import cn.song.customwrapperdemo.entity.DeviceInfoEntity;

/**
 * 用户现场形态的工具类（复现 2026-11-27 评论）：接收 Wrapper 后按业务规则追加条件。
 *
 * <p>六种形态各自独立，便于在 IDE 里逐个点验预览产出：</p>
 * <ol>
 *   <li>{@link #applyActiveOnly} —— 单层就地追加（插件已支持，对照组）</li>
 *   <li>{@link #applyStationScope} —— 内部再调另一个 helper（两层）</li>
 *   <li>{@link #decorate} —— 返回处理后的 wrapper（链式 return）</li>
 *   <li>{@link #buildQuery} —— 构造并返回 wrapper（return 裸变量）</li>
 *   <li>{@link #applyViaAlias} —— 局部别名接住形参后再追加</li>
 *   <li>{@link #applyStation} —— 普通单层追加（与 if 分支配合）</li>
 * </ol>
 *
 * @author SongRenShuo
 */
public final class WrapperFilters {

    private WrapperFilters() {
    }

    /** 形态 1/6：单层就地追加。 */
    public static void applyActiveOnly(CustomJoinWrapper<DeviceInfoEntity> wrapper) {
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
    }

    /** 形态 2：内部再往下传一层。 */
    public static void applyStationScope(CustomJoinWrapper<DeviceInfoEntity> wrapper) {
        applyActiveOnly(wrapper);
        wrapper.isNotNull(DeviceInfoEntity::getDeviceName);
    }

    /** 形态 3：返回处理后的 wrapper（分步追加后 return 裸变量，真实 API 下链式 return 泛型不兼容）。 */
    public static CustomJoinWrapper<DeviceInfoEntity> decorate(CustomJoinWrapper<DeviceInfoEntity> wrapper) {
        wrapper.isNotNull(DeviceInfoEntity::getStationId);
        return wrapper;
    }

    /** 形态 4：构造并返回 wrapper（分步写法 + return 裸变量）。 */
    public static CustomJoinWrapper<DeviceInfoEntity> buildQuery(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> q = new CustomJoinWrapper<>();
        q.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        q.isNotNull(DeviceInfoEntity::getDeviceName);
        return q;
    }

    /** 形态 5：局部别名接住形参后再追加。 */
    public static void applyViaAlias(CustomJoinWrapper<DeviceInfoEntity> wrapper) {
        CustomJoinWrapper<DeviceInfoEntity> target = wrapper;
        target.ne(DeviceInfoEntity::getStationId, 0);
    }

    /** 形态 6：普通单层追加（供 if 分支调用）。 */
    public static void applyStation(CustomJoinWrapper<DeviceInfoEntity> wrapper, Integer stationId) {
        wrapper.eq(DeviceInfoEntity::getStationId, stationId);
    }
}
