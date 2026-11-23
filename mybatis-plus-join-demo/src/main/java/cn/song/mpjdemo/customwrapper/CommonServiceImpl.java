package cn.song.mpjdemo.customwrapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.base.MPJBaseMapper;

import java.util.List;
import java.util.Map;

/**
 * 自研框架的通用 Service 实现（复刻用户现场形态）。
 *
 * <p>现场特征：所有 selectJoin* 方法都转发给 {@code getBaseMapper()}，
 * 也就是把「Service 接口 → Mapper 默认方法」跳了一级。插件的预览链路若只认
 * 直接写在调用点的 mapper 字段，就会在这里断掉。</p>
 *
 * @param <M> MPJ Mapper 类型
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public class CommonServiceImpl<M extends MPJBaseMapper<T>, T>
        extends ServiceImpl<M, T> implements CommonService<T> {

    @Override
    public Long selectJoinCount(BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinCount(wrapper);
    }

    @Override
    public <DTO> DTO selectJoinOne(Class<DTO> clazz, BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinOne(clazz, wrapper);
    }

    @Override
    public Map<String, Object> selectJoinMap(BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinMap(wrapper);
    }

    @Override
    public <DTO> List<DTO> selectJoinList(Class<DTO> clazz, BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinList(clazz, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectJoinMaps(BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinMaps(wrapper);
    }

    @Override
    public <DTO, P extends IPage<DTO>> P selectJoinPage(P page, Class<DTO> clazz, BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinPage(page, clazz, wrapper);
    }

    @Override
    public <P extends IPage<Map<String, Object>>> P selectJoinMapsPage(P page, BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinMapsPage(page, wrapper);
    }
}
