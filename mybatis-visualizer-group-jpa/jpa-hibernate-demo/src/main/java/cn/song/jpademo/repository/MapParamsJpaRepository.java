package cn.song.jpademo.repository;

import java.util.List;
import java.util.Map;

/**
 * Map 参数 Repository 契约（demo 最小基座，专供「Map 后缀算子 SQL 预览」用例）。
 * <p>
 * 刻意<b>不</b>继承 {@code org.springframework.data.jpa.repository.JpaRepository}：
 * Spring Data 启动时会对继承它的接口逐个方法做派生查询解析（PartTree），
 * {@code findAllByParams} 会被解析成属性 {@code params}，宿主启动即报
 * PropertyReferenceException；本接口仅作插件静态识别锚点用，运行时由
 * {@link UserMapParamsRepository} 以 Criteria 实现。
 * <p>
 * 泛型形参 {@code T} 为实体类型、{@code ID} 为主键类型：
 * 插件侧实体解析优先取 receiver 类型的第一个泛型实参，
 * 因此 service 层应以 {@code MapParamsJpaRepository<UserEntity, Long>} 形态持有本接口。
 *
 * @author SongRenShuo
 */
public interface MapParamsJpaRepository<T, ID> {

    /**
     * 按 Map 条件查询列表（SELECT）
     * <p>
     * key 形如 {@code 属性_算子}：{@code username_like} / {@code status_eq} /
     * {@code age_between} / {@code status_in} / {@code email_isNull} / {@code age_orderBy}。
     *
     * @param params 条件 Map，值类型可为字符串、数字、集合、Boolean（IS NULL 类算子）
     */
    List<T> findAllByParams(Map<String, Object> params);

    /**
     * 按 Map 条件计数（COUNT）
     */
    long countByParams(Map<String, Object> params);

    /**
     * 按 Map 条件分页查询（PAGE + LIMIT）
     *
     * @param page 页码，从 0 起
     * @param size 每页条数
     */
    List<T> pageByParams(Map<String, Object> params, int page, int size);

    /**
     * 按 Map 条件删除（DELETE）
     *
     * @return 影响行数
     */
    int deleteByParams(Map<String, Object> params);

    /**
     * 按 Map 条件更新（UPDATE）
     *
     * @param whereParams WHERE 条件 Map（前）
     * @param setParams   SET 赋值 Map（后，键同样为 {@code 属性_算子} 形态，一般只用 {@code _eq}）
     * @return 影响行数
     */
    int updateByParams(Map<String, Object> whereParams, Map<String, Object> setParams);
}