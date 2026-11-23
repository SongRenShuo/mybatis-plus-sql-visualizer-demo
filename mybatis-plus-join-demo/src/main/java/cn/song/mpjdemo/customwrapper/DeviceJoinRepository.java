package cn.song.mpjdemo.customwrapper;

import cn.song.mpjdemo.entity.DeviceInfoEntity;

/**
 * 设备联查 Repository（演示形态，类名已脱敏）。
 *
 * <p>业务层注入的声明类型是这个接口，实际 Bean 是 {@link DeviceJoinRepositoryImpl}；
 * 接口自身只能沿 {@code FrameworkService → IService} 父链识别为 MP Service 家族。</p>
 *
 * @author SongRenShuo
 */
public interface DeviceJoinRepository extends FrameworkService<DeviceInfoEntity> {
}
