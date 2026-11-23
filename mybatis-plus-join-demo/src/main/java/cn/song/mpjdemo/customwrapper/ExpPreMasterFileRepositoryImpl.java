package cn.song.mpjdemo.customwrapper;

import cn.song.mpjdemo.entity.DeviceInfoEntity;
import cn.song.mpjdemo.mapper.DeviceInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 设备联查 Repository 实现（复刻用户现场的 {@code CommonServiceImpl} 继承形态）。
 *
 * @author SongRenShuo
 */
@Service("expPreMasterFileRepository")
public class ExpPreMasterFileRepositoryImpl
        extends CommonServiceImpl<DeviceInfoMapper, DeviceInfoEntity>
        implements ExpPreMasterFileRepository {
}
