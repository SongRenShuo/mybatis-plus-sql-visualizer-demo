package cn.song.mpjdemo.customwrapper;

import cn.song.mpjdemo.entity.DeviceInfoEntity;
import cn.song.mpjdemo.mapper.DeviceInfoMapper;
import org.springframework.stereotype.Service;

/**
 * 设备联查 Repository 实现（演示形态，类名已脱敏）。
 *
 * @author SongRenShuo
 */
@Service("deviceJoinRepository")
public class DeviceJoinRepositoryImpl
        extends FrameworkServiceImpl<DeviceInfoMapper, DeviceInfoEntity>
        implements DeviceJoinRepository {
}
