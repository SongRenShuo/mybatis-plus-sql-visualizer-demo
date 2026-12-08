package cn.song.jpademo.repository;

import cn.song.jpademo.entity.UserEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaDelete;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.CriteriaUpdate;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.List;
import java.util.Map;

/**
 * {@link MapParamsJpaRepository} 的 User 实体实现（demo 最小实现，走 JPA Criteria）。
 * <p>
 * 返回类型在这里写成具体实体（{@code List<UserEntity>}）：
 * 插件侧实体解析在「receiver 泛型」取不到时回退到「方法返回类型 {@code List<Entity>} 的第一个泛型」，
 * 两种持有点（接口泛型 / 具体类）都能落到 {@code UserEntity}。
 *
 * @author SongRenShuo
 */
@Repository
public class UserMapParamsRepository implements MapParamsJpaRepository<UserEntity, Long> {

    private static final Logger log = LoggerFactory.getLogger(UserMapParamsRepository.class);

    @PersistenceContext
    private EntityManager entityManager;

    // ------------------------------------------------------------------
    // 读
    // ------------------------------------------------------------------

    /**
     * 按 Map 条件查询列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserEntity> findAllByParams(Map<String, Object> params) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UserEntity> cq = cb.createQuery(UserEntity.class);
        Root<UserEntity> root = cq.from(UserEntity.class);

        MapParamsConditions.Result result = MapParamsConditions.build(cb, root, params);
        logWarnings("findAllByParams", result);

        cq.select(root);
        if (!result.getWhere().isEmpty()) {
            cq.where(result.getWhere().toArray(new Predicate[0]));
        }
        if (!result.getOrders().isEmpty()) {
            cq.orderBy(result.getOrders());
        }
        return entityManager.createQuery(cq).getResultList();
    }

    /**
     * 按 Map 条件计数
     */
    @Override
    @Transactional(readOnly = true)
    public long countByParams(Map<String, Object> params) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<UserEntity> root = cq.from(UserEntity.class);

        MapParamsConditions.Result result = MapParamsConditions.build(cb, root, params);
        logWarnings("countByParams", result);

        cq.select(cb.count(root));
        if (!result.getWhere().isEmpty()) {
            cq.where(result.getWhere().toArray(new Predicate[0]));
        }
        Long count = entityManager.createQuery(cq).getSingleResult();
        return count == null ? 0L : count;
    }

    /**
     * 按 Map 条件分页查询（LIMIT/OFFSET 由 setFirstResult / setMaxResults 生成）
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserEntity> pageByParams(Map<String, Object> params, int page, int size) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<UserEntity> cq = cb.createQuery(UserEntity.class);
        Root<UserEntity> root = cq.from(UserEntity.class);

        MapParamsConditions.Result result = MapParamsConditions.build(cb, root, params);
        logWarnings("pageByParams", result);

        cq.select(root);
        if (!result.getWhere().isEmpty()) {
            cq.where(result.getWhere().toArray(new Predicate[0]));
        }
        if (!result.getOrders().isEmpty()) {
            cq.orderBy(result.getOrders());
        }
        TypedQuery<UserEntity> query = entityManager.createQuery(cq);
        query.setFirstResult(Math.max(page, 0) * Math.max(size, 0));
        query.setMaxResults(Math.max(size, 1));
        return query.getResultList();
    }

    // ------------------------------------------------------------------
    // 写
    // ------------------------------------------------------------------

    /**
     * 按 Map 条件删除
     */
    @Override
    @Transactional
    public int deleteByParams(Map<String, Object> params) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaDelete<UserEntity> cd = cb.createCriteriaDelete(UserEntity.class);
        Root<UserEntity> root = cd.from(UserEntity.class);

        MapParamsConditions.Result result = MapParamsConditions.build(cb, root, params);
        logWarnings("deleteByParams", result);
        if (result.getWhere().isEmpty()) {
            throw new IllegalArgumentException("deleteByParams: 条件 Map 未产出任何 WHERE，拒绝全表删除");
        }
        cd.where(result.getWhere().toArray(new Predicate[0]));
        return entityManager.createQuery(cd).executeUpdate();
    }

    /**
     * 按 Map 条件更新（WHERE 前、SET 后）
     */
    @Override
    @Transactional
    public int updateByParams(Map<String, Object> whereParams, Map<String, Object> setParams) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaUpdate<UserEntity> cu = cb.createCriteriaUpdate(UserEntity.class);
        Root<UserEntity> root = cu.from(UserEntity.class);

        MapParamsConditions.Result where = MapParamsConditions.build(cb, root, whereParams);
        List<Map.Entry<String, Object>> sets = MapParamsConditions.buildSets(setParams, where.getWarnings());
        logWarnings("updateByParams", where);
        if (sets.isEmpty()) {
            throw new IllegalArgumentException("updateByParams: SET Map 未产出任何赋值列，拒绝空更新");
        }
        if (where.getWhere().isEmpty()) {
            throw new IllegalArgumentException("updateByParams: 条件 Map 未产出任何 WHERE，拒绝全表更新");
        }
        for (Map.Entry<String, Object> set : sets) {
            Path<Object> column = root.get(set.getKey());
            cu.set(column, set.getValue());
        }
        cu.where(where.getWhere().toArray(new Predicate[0]));
        return entityManager.createQuery(cu).executeUpdate();
    }

    // ------------------------------------------------------------------
    // 工具
    // ------------------------------------------------------------------

    private void logWarnings(String method, MapParamsConditions.Result result) {
        if (log.isWarnEnabled()) {
            for (String warning : result.getWarnings()) {
                log.warn("[{}] {}", method, warning);
            }
        }
    }
}