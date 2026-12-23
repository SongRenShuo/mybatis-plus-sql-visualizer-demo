package cn.song.customwrapperdemo.service;

import cn.song.customwrapperdemo.customwrapper.CustomJoinWrapper;
import cn.song.customwrapperdemo.customwrapper.DeviceJoinRepository;
import cn.song.customwrapperdemo.dto.DeviceStationDTO;
import cn.song.customwrapperdemo.entity.DeviceInfoEntity;
import cn.song.customwrapperdemo.mapper.DeviceInfoMapper;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 工具类真实形态的调用点（D264 第二组：真实复杂度）。
 *
 * <p>与 {@link WrapperToolClassQueryService} 的分工：那边是「最简档 × 调用形状」，这边是
 * 「真实档 × 声明形态」。每条方法下方都写了 {@code expect} —— 插件预览应产出的完整条件集
 * （{@code ?} 表示占位符；标注「结构」的条目值只能在运行期确定，但条件本身必须出现）。</p>
 *
 * <p>这一组的用法是<b>回归基线</b>：插件每改一次，逐条点开预览，把产出和 expect 对齐。</p>
 *
 * @author SongRenShuo
 */
@Service
public class WrapperRealWorldQueryService {

    @Resource
    private DeviceJoinRepository deviceJoinRepository;

    @Resource
    private DeviceInfoMapper deviceInfoMapper;

    @Resource
    private WrapperRealWorldHelpers realWorldHelpers;

    // ==================================================================
    // RQ1：实例工具类 + 单层就地追加
    // 对照 WrapperToolClassQueryService.viaSingleLayerHelper（静态调用），只差「实例调用」一个维度
    // expect: WHERE share_scheme_id = ? AND station_id <> 0
    // ==================================================================
    public List<DeviceStationDTO> viaInstanceHelper(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        realWorldHelpers.applyActiveOnly(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ2：工具类内部先查一次可见范围，再 in() 回填形参
    // expect: WHERE share_scheme_id = ? AND station_id IN (...)
    //         结构必须出现；IN 里的值运行期才有，静态预览给占位即可
    // ==================================================================
    public List<DeviceStationDTO> viaHelperSelfQuery(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        realWorldHelpers.applyVisibilityScope(wrapper, schemeId);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ3：实例工具类返回处理后的 wrapper，调用方重新赋值
    // expect: WHERE share_scheme_id = ? AND device_name IS NOT NULL
    // ==================================================================
    public List<DeviceStationDTO> viaInstanceHelperReturnReassigned(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper = realWorldHelpers.decorate(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ4：内联链直接当实参 —— 连「变量声明行」都不存在
    // expect: WHERE share_scheme_id = ? AND station_id <> 0
    //         另需验证：没有声明行时，gutter 预览挂在哪一行、跳转落到哪
    // 注：这里只能用官方 MPJLambdaWrapper。自研 CustomJoinWrapper 的链式方法返回值是
    //     MPJLambdaWrapper（四层基类没重新绑定 Children），无法当 JoinBase 实参 ——
    //     这是框架事实，不是本用例的取舍。
    // ==================================================================
    public List<DeviceStationDTO> viaInlineChainArgument(Integer schemeId) {
        return deviceInfoMapper.selectJoinList(DeviceStationDTO.class,
                new MPJLambdaWrapper<DeviceInfoEntity>()
                        .eq(DeviceInfoEntity::getShareSchemeId, schemeId)
                        .ne(DeviceInfoEntity::getStationId, 0));
    }

    // ==================================================================
    // RQ5：工具类构造并返回自研 wrapper，直接当实参（自研 wrapper 版的无声明行）
    // expect: WHERE share_scheme_id = ? AND device_name IS NOT NULL
    // ==================================================================
    public List<DeviceStationDTO> viaHelperBuiltInlineArg(Integer schemeId) {
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class,
                WrapperStaticHelpers.buildFresh(schemeId));
    }

    // ==================================================================
    // RQ6：泛型形参的工具方法（形参类型里根本不出现 CustomJoinWrapper）
    // expect: WHERE share_scheme_id = ? AND station_id IS NOT NULL AND station_id <> 0
    // ==================================================================
    public List<DeviceStationDTO> viaGenericHelper(Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperStaticHelpers.applyActiveGeneric(wrapper);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ7：同名重载，两参数版本
    // expect: WHERE share_scheme_id = ? AND station_id = ?
    // ==================================================================
    public List<DeviceStationDTO> viaOverloadTwoArgs(Integer schemeId, Integer stationId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperStaticHelpers.applyStation(wrapper, stationId);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ8：同名重载，三参数版本（strict 走进去还要再展开一层调两参数版本）
    // expect: WHERE share_scheme_id = ? AND station_id = ? AND device_name IS NOT NULL
    // ==================================================================
    public List<DeviceStationDTO> viaOverloadThreeArgs(Integer schemeId, Integer stationId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperStaticHelpers.applyStation(wrapper, stationId, true);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ9：变长参数 + 列对象当参数传（列不是字面量 lambda，而是一个 SFunction 形参）
    // expect: WHERE share_scheme_id = ? AND station_id NOT IN (?, ?)
    // ==================================================================
    public List<DeviceStationDTO> viaVarargsHelper(Integer schemeId) {
        List<Object> excluded = new ArrayList<>(Arrays.asList(0, -1));
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperStaticHelpers.applyNotIn(wrapper, DeviceInfoEntity::getStationId, excluded.toArray());
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ10：工具类内部自建嵌套 lambda 分组
    // expect: WHERE share_scheme_id = ? AND ( device_name LIKE 'gw-%' OR device_name IN (...) )
    //         括号分组必须保留；丢了括号语义就变了（OR 会把外面的 AND 全放开）
    // ==================================================================
    public List<DeviceStationDTO> viaHelperNestedGroup(Integer schemeId, List<String> names) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        WrapperStaticHelpers.applyNameGroup(wrapper, names);
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }

    // ==================================================================
    // RQ11：调用点自己的 lambda 体内再调工具类（lambda → helper 两层叠加）
    // expect: WHERE share_scheme_id = ? AND ( station_id = ? )
    // 注：and() 回调形参的静态类型是官方 MPJLambdaWrapper<DeviceInfoEntity>，不是 CustomJoinWrapper
    //     （Nested<Children, Children> 的 Children 在 MPJLambdaWrapper 声明处固定了）。
    //     所以这里只能调「接受官方基类型」的 helper —— 顺带验证插件是按回调的真实形参类型
    //     找方法，而不是按实参的声明类型猜。
    // ==================================================================
    public List<DeviceStationDTO> viaHelperInsideCallSiteLambda(Integer schemeId, Integer stationId) {
        CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();
        wrapper.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        wrapper.and(nested -> WrapperStaticHelpers.applyStationOnBase(nested, stationId));
        return deviceJoinRepository.selectJoinList(DeviceStationDTO.class, wrapper);
    }
}