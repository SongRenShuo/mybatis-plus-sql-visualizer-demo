package cn.song.customwrapperdemo.service;

import cn.song.customwrapperdemo.customwrapper.CustomJoinWrapper;
import cn.song.customwrapperdemo.customwrapper.DeviceJoinRepository;
import cn.song.customwrapperdemo.dto.DeviceStationDTO;
import cn.song.customwrapperdemo.entity.DeviceInfoEntity;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 真实形态的工具类（D264 第二组：真实复杂度）。
 *
 * <p>{@link WrapperFilters} 那一组是「静态方法 + 具体类型 + 单个形参」的最简档，用来隔离
 * 各种<b>调用形状</b>。这一组补的是真实用户代码里工具类常见、但最简档覆盖不到的<b>另一维度</b>：
 * 工具类是一个被注入的 Bean、方法是非静态的、内部自己查库、形参是泛型或框架父类型。</p>
 *
 * <p>与第一组同样遵守「一个方法只加一个新维度」，失败时才能精确归因：</p>
 * <ol>
 *   <li>{@link #applyActiveOnly} —— 实例方法单层追加（对照 {@code WrapperFilters.applyActiveOnly}，
 *       唯一差别是调用方要经字段 resolve 到本类）</li>
 *   <li>{@link #applyVisibilityScope} —— 工具类自己查一次库拿到可见范围，再 {@code in()} 回填</li>
 *   <li>{@link #decorate} —— 实例方法返回处理后的 wrapper</li>
 * </ol>
 *
 * @author SongRenShuo
 */
@Component
public class WrapperRealWorldHelpers {

    @Resource
    private DeviceJoinRepository deviceJoinRepository;

    /** R1：实例方法，单层就地追加。新维度＝实例调用（qualifier 是注入字段而非类名）。 */
    public void applyActiveOnly(CustomJoinWrapper<DeviceInfoEntity> wrapper) {
        wrapper.ne(DeviceInfoEntity::getStationId, 0);
    }

    /**
     * R2：工具类先用注入的 Repository 查一次可见范围，再把结果 {@code in()} 回填到形参上。
     *
     * <p>新维度＝工具类内部自带一次查询，且条件值是<b>运行期</b>才知道的列表。静态预览不可能
     * 算出具体的 id 列表，但必须把 {@code station_id IN (...)} 这个条件结构产出。</p>
     */
    public void applyVisibilityScope(CustomJoinWrapper<DeviceInfoEntity> wrapper, Integer schemeId) {
        CustomJoinWrapper<DeviceInfoEntity> probe = new CustomJoinWrapper<>();
        probe.select(DeviceInfoEntity::getStationId);
        probe.eq(DeviceInfoEntity::getShareSchemeId, schemeId);
        List<DeviceStationDTO> scope = deviceJoinRepository.selectJoinList(DeviceStationDTO.class, probe);
        List<Integer> stationIds = new ArrayList<>();
        if (scope != null && !scope.isEmpty()) {
            for (DeviceStationDTO row : scope) {
                stationIds.add(row.getStationId());
            }
        }
        if (!stationIds.isEmpty()) {
            wrapper.in(DeviceInfoEntity::getStationId, stationIds);
        }
    }

    /** R3：实例方法返回处理后的 wrapper，由调用方重新赋值。新维度＝实例 + 返回值两处叠加。 */
    public CustomJoinWrapper<DeviceInfoEntity> decorate(CustomJoinWrapper<DeviceInfoEntity> wrapper) {
        wrapper.isNotNull(DeviceInfoEntity::getDeviceName);
        return wrapper;
    }
}