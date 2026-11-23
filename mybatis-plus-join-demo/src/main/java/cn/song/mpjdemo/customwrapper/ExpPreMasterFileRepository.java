package cn.song.mpjdemo.customwrapper;

import cn.song.mpjdemo.entity.DeviceInfoEntity;

/**
 * 设备联查 Repository（复刻用户现场的 {@code XxxRepository} 形态）。
 *
 * <p>业务层注入的声明类型是这个接口，实际 Bean 是
 * {@link ExpPreMasterFileRepositoryImpl}；接口自身不带任何 MP 类型实参之外的线索，
 * 只能沿 {@code CommonService → IService} 父链识别为 MP Service 家族。</p>
 *
 * @author SongRenShuo
 */
public interface ExpPreMasterFileRepository extends CommonService<DeviceInfoEntity> {
}
