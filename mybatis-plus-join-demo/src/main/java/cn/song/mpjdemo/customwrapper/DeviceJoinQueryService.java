package cn.song.mpjdemo.customwrapper;

import cn.song.mpjdemo.dto.DeviceStationDTO;
import cn.song.mpjdemo.entity.DeviceInfoEntity;
import cn.song.mpjdemo.entity.StationInfoEntity;
import cn.song.mpjdemo.mapper.DeviceInfoMapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 复刻「ServiceImpl 是 plus 的，selectJoinList 预览无法触发」的调用点（演示形态，类名已脱敏）。
 *
 * <p>三组用例，用于区分缺口层级：</p>
 * <ol>
 *   <li>{@link #queryDeviceList(Integer)}：自研 wrapper 子类 {@link CustomJoinWrapper}
 *       + 自研 Service 封装（现场原样结构）。</li>
 *   <li>{@link #queryDeviceListWithJoin(Integer)}：同上，但 wrapper 链带
 *       {@code leftJoin + select}，验证联表渲染是否被识别。</li>
 *   <li>{@link #queryDeviceListOfficialWrapper(Integer)}：对照组，wrapper 换成 MPJ 官方
 *       {@code MPJLambdaWrapper} + Mapper 直调。</li>
 * </ol>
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
     * 现场结构原样：自研 wrapper 子类 + Service 封装调用。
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
     * 联表形态：自研 wrapper 子类 + leftJoin/select，验证 join 段能否进入预览。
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
     * 对照组：官方 MPJLambdaWrapper + Mapper 直调（绕过自研 Service 封装）。
     */
    public List<DeviceStationDTO> queryDeviceListOfficialWrapper(Integer schemeId) {
        List<String> deviceNames = new ArrayList<>();
        deviceNames.add("gateway-01");
        deviceNames.add("sensor-02");
        MPJLambdaWrapper<DeviceInfoEntity> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper.in(DeviceInfoEntity::getDeviceName, deviceNames);
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
        return deviceInfoMapper.selectJoinList(DeviceStationDTO.class, wrapper);
    }
}
