package cn.song.mpjdemo.customwrapper;

import cn.song.mpjdemo.dto.ExpPreMasterFileDTO;
import cn.song.mpjdemo.entity.DeviceInfoEntity;
import cn.song.mpjdemo.entity.StationInfoEntity;
import cn.song.mpjdemo.mapper.DeviceInfoMapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 复刻用户现场「ServiceImpl 是 plus 的，selectJoinList 预览无法触发」的调用点。
 *
 * <p>三组用例，用于区分缺口层级：</p>
 * <ol>
 *   <li>{@link #checkAllFileRead(Long)}：自研 wrapper 子类 {@link JoinLambdaWrapper}
 *       + 自研 Service 封装——用户现场原样（第一张截图）。</li>
 *   <li>{@link #checkAllFileReadWithJoin(Long)}：同上，但 wrapper 链带
 *       {@code leftJoin + select}，验证联表渲染是否被识别。</li>
 *   <li>{@link #checkAllFileReadOfficialWrapper(Long)}：对照组，wrapper 换成 MPJ 官方
 *       {@code MPJLambdaWrapper}，其余不变——用于确认「自定义子类」是不是唯一差异。</li>
 * </ol>
 *
 * @author SongRenShuo
 */
@Service
public class ExpPreMasterFileQueryService {

    @Resource
    private ExpPreMasterFileRepository expPreMasterFileRepository;

    @Resource
    private DeviceInfoMapper deviceInfoMapper;

    /**
     * 用户现场原样：自研 wrapper 子类 + Service 封装调用。
     */
    public List<ExpPreMasterFileDTO> checkAllFileRead(Long preMasterId) {
        List<String> fileTypes = new ArrayList<>();
        fileTypes.add("BATT");
        fileTypes.add("NONHAZ");
        fileTypes.add("AIREXPDECL");
        fileTypes.add("OTHERPREREVIEW");
        JoinLambdaWrapper<DeviceInfoEntity> jwEpmfe = new JoinLambdaWrapper<>();
        jwEpmfe.eq(DeviceInfoEntity::getShareSchemeId, preMasterId);
        jwEpmfe.in(DeviceInfoEntity::getDeviceName, fileTypes);
        jwEpmfe.ne(DeviceInfoEntity::getStationId, 0);
        List<ExpPreMasterFileDTO> lstEpmfd =
                expPreMasterFileRepository.selectJoinList(ExpPreMasterFileDTO.class, jwEpmfe);
        if (lstEpmfd == null || lstEpmfd.isEmpty()) {
            throw new IllegalStateException("EXP_PRE_NOT_ALL_FILE_READ");
        }
        return lstEpmfd;
    }

    /**
     * 联表形态：自研 wrapper 子类 + leftJoin/select，验证 join 段能否进入预览。
     */
    public List<ExpPreMasterFileDTO> checkAllFileReadWithJoin(Long preMasterId) {
        JoinLambdaWrapper<DeviceInfoEntity> jwEpmfe = new JoinLambdaWrapper<>();
        jwEpmfe.selectAll(DeviceInfoEntity.class)
                .select(StationInfoEntity::getStationName)
                .leftJoin(StationInfoEntity.class,
                        StationInfoEntity::getStationId, DeviceInfoEntity::getStationId)
                .eq(DeviceInfoEntity::getShareSchemeId, preMasterId);
        return expPreMasterFileRepository.selectJoinList(ExpPreMasterFileDTO.class, jwEpmfe);
    }

    /**
     * 对照组：官方 MPJLambdaWrapper + Mapper 直调（绕过自研 Service 封装）。
     */
    public List<ExpPreMasterFileDTO> checkAllFileReadOfficialWrapper(Long preMasterId) {
        List<String> fileTypes = new ArrayList<>();
        fileTypes.add("BATT");
        fileTypes.add("NONHAZ");
        MPJLambdaWrapper<DeviceInfoEntity> wrapper = new MPJLambdaWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, preMasterId);
        wrapper.in(DeviceInfoEntity::getDeviceName, fileTypes);
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
        return deviceInfoMapper.selectJoinList(ExpPreMasterFileDTO.class, wrapper);
    }
}
