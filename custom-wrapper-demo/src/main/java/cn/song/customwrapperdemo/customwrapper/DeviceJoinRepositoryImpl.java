package cn.song.customwrapperdemo.customwrapper;

import cn.song.customwrapperdemo.entity.DeviceInfoEntity;
import cn.song.customwrapperdemo.mapper.DeviceInfoMapper;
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