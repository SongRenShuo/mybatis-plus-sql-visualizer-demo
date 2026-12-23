package cn.song.jpademo.service;

import cn.song.jpademo.entity.UserEntity;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Map 参数（{@code 属性_算子} 键）JPA 用例服务层。
 * <p>
 * 专供插件「Map 后缀算子 SQL 静态预览」用例：方法名命中
 * {@code findAllByParams / countByParams / pageByParams / deleteByParams / updateByParams}，
 * 实参为 Map 字面量（Java 8 下用双括号 {@code HashMap} 或局部变量逐条 {@code put}，
 * 不用 {@code Map.of}）。
 *
 * @author SongRenShuo
 */
public interface MapParamsJpaService {

    /**
     * SELECT：eq / like / in / between / isNull / orderBy 同图覆盖
     */
    List<UserEntity> findAllByParams(String username, Integer status, Integer minAge, Integer maxAge,
                                     Collection<Integer> statuses, Collection<Long> ids);

    /**
     * SELECT + 更多算子：ne / gt / ge / lt / le / likeLeft / likeExact / notIn / isNotNull
     */
    List<UserEntity> findAllByParamsRich(String username, Integer status, Integer minAge, Integer maxAge);

    /**
     * SELECT + 布尔组合条件字面量（HashMap 变量逐条 put 形态）
     */
    List<UserEntity> findAllByParamsByVariables(String username, Integer status, Integer minAge, Integer maxAge);

    /**
     * COUNT
     */
    long countByParams(Integer status, Integer minAge);

    /**
     * PAGE（页码从 0 起）
     */
    List<UserEntity> pageByParams(Integer status, int page, int size);

    /**
     * DELETE：{@code id_in} 为主条件
     */
    int deleteByParams(Collection<Long> ids, Integer status);

    /**
     * UPDATE：WHERE Map + SET Map
     */
    int updateByParams(Integer maxAge, Integer newStatus, String newEmail);
}