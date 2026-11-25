package cn.song.customwrapperdemo.customwrapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 自研框架的通用 Service 基接口（演示形态，类名已脱敏）。
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public interface FrameworkService<T> extends IService<T> {

    /** 联表计数。 */
    Long selectJoinCount(JoinBase<T> wrapper);

    /** 联表查询单条（DTO 返回）。 */
    <DTO> DTO selectJoinOne(Class<DTO> clazz, JoinBase<T> wrapper);

    /** 联表查询单条（Map 返回）。 */
    Map<String, Object> selectJoinMap(JoinBase<T> wrapper);

    /** 联表查询列表（DTO 返回）。 */
    <DTO> List<DTO> selectJoinList(Class<DTO> clazz, JoinBase<T> wrapper);

    /** 联表查询列表（Map 返回）。 */
    List<Map<String, Object>> selectJoinMaps(JoinBase<T> wrapper);

    /** 联表分页（DTO 返回）。 */
    <DTO, P extends IPage<DTO>> P selectJoinPage(P page, Class<DTO> clazz, JoinBase<T> wrapper);

    /** 联表分页（Map 返回）。 */
    <P extends IPage<Map<String, Object>>> P selectJoinMapsPage(P page, JoinBase<T> wrapper);
}