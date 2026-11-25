package cn.song.customwrapperdemo.customwrapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.yulichang.base.MPJBaseMapper;

import java.util.List;
import java.util.Map;

/**
 * 自研框架的通用 Service 实现（演示形态，类名已脱敏）。
 *
 * <p>所有 selectJoin* 方法都转发给 {@code getBaseMapper()}——把「Service 接口 → Mapper
 * 默认方法」跳了一级。运行时调用栈里这一层就是「自研框架转发帧」。</p>
 *
 * @param <M> MPJ Mapper 类型
 * @param <T> 主表实体类型
 * @author SongRenShuo
 */
public class FrameworkServiceImpl<M extends MPJBaseMapper<T>, T>
        extends ServiceImpl<M, T> implements FrameworkService<T> {

    @Override
    public Long selectJoinCount(JoinBase<T> wrapper) {
        return getBaseMapper().selectJoinCount(wrapper);
    }

    @Override
    public <DTO> DTO selectJoinOne(Class<DTO> clazz, JoinBase<T> wrapper) {
        return getBaseMapper().selectJoinOne(clazz, wrapper);
    }

    @Override
    public Map<String, Object> selectJoinMap(JoinBase<T> wrapper) {
        return getBaseMapper().selectJoinMap(wrapper);
    }

    @Override
    public <DTO> List<DTO> selectJoinList(Class<DTO> clazz, JoinBase<T> wrapper) {
        return getBaseMapper().selectJoinList(clazz, wrapper);
    }

    @Override
    public List<Map<String, Object>> selectJoinMaps(JoinBase<T> wrapper) {
        return getBaseMapper().selectJoinMaps(wrapper);
    }

    @Override
    public <DTO, P extends IPage<DTO>> P selectJoinPage(P page, Class<DTO> clazz, JoinBase<T> wrapper) {
        return getBaseMapper().selectJoinPage(page, clazz, wrapper);
    }

    @Override
    public <P extends IPage<Map<String, Object>>> P selectJoinMapsPage(P page, JoinBase<T> wrapper) {
        return getBaseMapper().selectJoinMapsPage(page, wrapper);
    }
}