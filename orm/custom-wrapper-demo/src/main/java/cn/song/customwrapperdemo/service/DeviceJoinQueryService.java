package cn.song.customwrapperdemo.service;

import cn.song.customwrapperdemo.customwrapper.CustomJoinWrapper;
import cn.song.customwrapperdemo.customwrapper.DeviceJoinRepository;
import cn.song.customwrapperdemo.dto.DeviceStationDTO;
import cn.song.customwrapperdemo.entity.DeviceInfoEntity;
import cn.song.customwrapperdemo.entity.StationInfoEntity;
import cn.song.customwrapperdemo.mapper.DeviceInfoMapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 业务调用点（演示形态，类名已脱敏）。
 *
 * <p>三个方法分别对应：自研 wrapper + Service 封装（现场结构原样）、带 leftJoin 的联表形态、
 * 官方 MPJLambdaWrapper + Mapper 直调对照组。</p>
 *
 * @author SongRenShuo
 */
@Service
public class DeviceJoinQueryService {

    @Resource
    private DeviceJoinRepository deviceJoinRepository;

    @Resource
    private DeviceInfoMapper deviceInfoMapper;

    /**
     * 自研 wrapper + Repository 封装调用（现场结构原样）。
     */
    public List<DeviceStationDTO> queryDeviceList(Integer schemeId) {
        List<String> deviceNames = new ArrayList<>();
        deviceNames.add("gateway-01");
        deviceNames.add("sensor-02");
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper.in(DeviceInfoEntity::getDeviceName, deviceNames);
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
        List<DeviceStationDTO> rows = deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
        if (rows == null || rows.isEmpty()) {
            throw new IllegalStateException("DEVICE_LIST_EMPTY");
        }
        return rows;
    }

    /**
     * 联表形态：leftJoin + selectAll/select。
     */
    public List<DeviceStationDTO> queryDeviceListWithJoin(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.selectAll(DeviceInfoEntity.class)
                .select(StationInfoEntity::getStationName)
                .leftJoin(StationInfoEntity.class,
                        StationInfoEntity::getStationId, DeviceInfoEntity::getStationId)
                .eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    /**
     * 对照组：官方 MPJLambdaWrapper + Mapper 直调。
     */
    public List<DeviceStationDTO> queryDeviceListOfficialWrapper(Integer schemeId) {
        MPJLambdaWrapper<DeviceInfoEntity> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
        return deviceInfoMapper.selectJoinList(DeviceStationDTO.class, wrapper);
    }
}