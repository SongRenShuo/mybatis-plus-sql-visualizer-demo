package cn.song.mpjdemo.customwrapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 自研框架的通用 Service 基接口（复刻用户现场形态）。
 *
 * <p>现场特征：{@code CommonServiceImpl} 继承 MyBatis-Plus 的 {@code ServiceImpl}
 * 并实现本接口，把 MPJ 的 selectJoin* 全家桶再包一层；业务层通过
 * {@code XxxRepository}（本接口的子接口）发起调用。</p>
 *
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public interface CommonService<T> extends IService<T> {

    /** 联表计数。 */
    Long selectJoinCount(BaseJoin<T> wrapper);

    /** 联表查询单条（DTO 返回）。 */
    <DTO> DTO selectJoinOne(Class<DTO> clazz, BaseJoin<T> wrapper);

    /** 联表查询单条（Map 返回）。 */
    Map<String, Object> selectJoinMap(BaseJoin<T> wrapper);

    /**
     * 联表查询列表（DTO 返回）——用户现场「无法触发预览」的那一行。
     */
    <DTO> List<DTO> selectJoinList(Class<DTO> clazz, BaseJoin<T> wrapper);

    /** 联表查询列表（Map 返回）。 */
    List<Map<String, Object>> selectJoinMaps(BaseJoin<T> wrapper);

    /** 联表分页（DTO 返回）。 */
    <DTO, P extends IPage<DTO>> P selectJoinPage(P page, Class<DTO> clazz, BaseJoin<T> wrapper);

    /** 联表分页（Map 返回）。 */
    <P extends IPage<Map<String, Object>>> P selectJoinMapsPage(P page, BaseJoin<T> wrapper);
}
