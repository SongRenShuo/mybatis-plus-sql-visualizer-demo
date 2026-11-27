package cn.song.customwrapperdemo.service;

import cn.song.customwrapperdemo.customwrapper.CustomJoinWrapper;
import cn.song.customwrapperdemo.customwrapper.DeviceJoinRepository;
import cn.song.customwrapperdemo.dto.DeviceStationDTO;
import cn.song.customwrapperdemo.entity.DeviceInfoEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

import static cn.song.customwrapperdemo.service.WrapperFilters.applyActiveOnly;

/**
 * 用户反馈复现（2026-11-27 评论）：Wrapper 交给工具类处理后，预览 SQL 少了这部分条件。
 *
 * <p>用户原话：「我写了一个工具类，通过工具类对 MP 的 QueryWrapper 处理之后，最终的 SQL 里少了这一部分。
 * 貌似这个插件只处理简单的 if 判断，对于跳转到其他方法、稍微复杂一点的逻辑，就被舍弃掉了。」</p>
 *
 * <p>本类按「工具类处理 Wrapper」的六种真实写法逐条铺开，每条都是独立可点验的方法。
 * 期望：插件在这些位置都能产出**完整**条件（含工具类内部追加的部分）。</p>
 *
 * @author SongRenShuo
 */
@Service
public class WrapperToolClassQueryService {

    @Resource
    private DeviceJoinRepository deviceJoinRepository;

    // ==================================================================
    // 形态 1：工具类接收 wrapper 实参，就地追加条件（单层）
    // 状态：插件已支持（M19.6 基线）——对照组，证明其余几条的失败不是「整类不支持」
    // ==================================================================
    public List<DeviceStationDTO> viaSingleLayerHelper(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperFilters.applyActiveOnly(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // 形态 2：工具类内部再往下传一层（helper → helper）
    // 状态：插件丢失第二层条件（expandHelperCalls 只展开一层）
    // ==================================================================
    public List<DeviceStationDTO> viaNestedHelperTwoLevels(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperFilters.applyStationScope(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // 形态 3：工具类返回处理后的 wrapper，调用方重新赋值
    // 状态：插件丢失 decorate 内部追加的条件（不是 initializer，工厂展开够不着）
    // ==================================================================
    public List<DeviceStationDTO> viaHelperReturnReassigned(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper = WrapperFilters.decorate(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // 形态 4：工具类构造并返回 wrapper，调用方以变量初始化接收
    // 状态：插件整条链都丢（initializer 是普通方法调用，return 的是裸变量引用而非链）
    // ==================================================================
    public List<DeviceStationDTO> viaHelperBuildsWrapper(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = WrapperFilters.buildQuery(schemeId);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // 形态 5：工具类内部先用局部别名接住形参，再在别名上追加
    // 状态：插件丢失别名上的条件（expandHelperCalls 只认 qualifier resolve 到形参本身）
    // ==================================================================
    public List<DeviceStationDTO> viaHelperLocalAlias(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperFilters.applyViaAlias(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // 形态 6：业务逻辑分支（if/三元/循环）里调用工具类
    // 状态：if 只保留第一个分支（插件既有 P15 语义），循环体与三元是否收全待实测
    // ==================================================================
    public List<DeviceStationDTO> viaConditionalHelper(Integer schemeId, Integer stationId, List<String> names) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        if (stationId != null) {
            WrapperFilters.applyStation(wrapper, stationId);
        } else {
            WrapperFilters.applyActiveOnly(wrapper);
        }
        for (String name : names) {
            wrapper.ne(DeviceInfoEntity::getDeviceName, name);
        }
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // 形态 7：静态导入后裸调工具类（无 qualifier）
    // 状态：插件丢失（expandHelperCalls 依赖 resolve，静态导入形态待复核）
    // ==================================================================
    public List<DeviceStationDTO> viaStaticImportHelper(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        applyActiveOnly(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }
}
