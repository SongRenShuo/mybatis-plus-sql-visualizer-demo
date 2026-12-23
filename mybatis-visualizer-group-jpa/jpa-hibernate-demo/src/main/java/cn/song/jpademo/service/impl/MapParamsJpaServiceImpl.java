package cn.song.jpademo.service.impl;

import cn.song.jpademo.entity.UserEntity;
import cn.song.jpademo.repository.MapParamsJpaRepository;
import cn.song.jpademo.service.MapParamsJpaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Map 参数 JPA 用例实现：把「属性_算子」形态的条件 Map 送进
 * {@link MapParamsJpaRepository}，供插件在调用点静态还原 SQL。
 * <p>
 * 两种 Map 字面量形态都在本类出现，对应插件 Map 表达式的两条识别路径：
 * <ol>
 *   <li>双括号 {@code new HashMap<String, Object>() {{ put(k, v); }}} —— 调用点内联；</li>
 *   <li>局部变量逐条 {@code put} 后传变量 —— 需要追局部变量初始化。</li>
 * </ol>
 * 本类刻意不用 {@code Map.of}：模块编译目标是 Java 8，{@code Map.of} 自 Java 9 起才有。
 *
 * @author SongRenShuo
 */
@Service("mapParamsJpaService")
public class MapParamsJpaServiceImpl implements MapParamsJpaService {

    /**
     * 持有接口泛型形态（{@code MapParamsJpaRepository<UserEntity, Long>}）：
     * 插件取 receiver 类型第一个泛型实参即得实体 UserEntity。
     */
    private final MapParamsJpaRepository<UserEntity, Long> mapParamsRepository;

    public MapParamsJpaServiceImpl(MapParamsJpaRepository<UserEntity, Long> mapParamsRepository) {
        this.mapParamsRepository = mapParamsRepository;
    }

    // ------------------------------------------------------------------
    // 读：SELECT / COUNT / PAGE
    // ------------------------------------------------------------------

    /**
     * 基础算子：eq / like / in / between / isNull / orderBy
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserEntity> findAllByParams(String username, Integer status, Integer minAge, Integer maxAge,
                                            Collection<Integer> statuses, Collection<Long> ids) {
        return mapParamsRepository.findAllByParams(new HashMap<String, Object>() {{
            put("username_like", username);                      // username LIKE '%v%'
            put("status_eq", status);                             // status = v
            put("status_in", statuses);                           // status IN (…)
            put("age_between", Arrays.asList(minAge, maxAge));    // age BETWEEN v1 AND v2
            put("email_isNull", Boolean.TRUE);                    // email IS NULL
            put("id_in", ids);                                    // id IN (…)
            put("age_orderBy", "desc");                           // ORDER BY age DESC
        }});
    }

    /**
     * 扩展算子：ne / gt / ge / lt / le / likeLeft / likeExact / notIn / isNotNull / asc
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserEntity> findAllByParamsRich(String username, Integer status, Integer minAge, Integer maxAge) {
        return mapParamsRepository.findAllByParams(new HashMap<String, Object>() {{
            put("status_ne", status);                             // status <> v
            put("age_gt", minAge);                                // age > v
            put("age_ge", minAge);                                // age >= v
            put("age_lt", maxAge);                                // age < v
            put("age_le", maxAge);                                // age <= v
            put("username_likeLeft", username);                   // username LIKE '%v'
            put("username_likeRight", username);                   // username LIKE 'v%'
            put("email_likeExact", "demo@example.com");            // email LIKE 'v'
            put("status_notIn", Arrays.asList(0, 9));              // status NOT IN (…)
            put("email_isNotNull", Boolean.TRUE);                  // email IS NOT NULL
            put("id_asc", null);                                   // ORDER BY id ASC
        }});
    }

    /**
     * 形态二：条件 Map 先落局部变量、逐条 put，再传变量调用（插件需追局部变量初始化）
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserEntity> findAllByParamsByVariables(String username, Integer status, Integer minAge,
                                                       Integer maxAge) {
        Map<String, Object> params = new HashMap<>();
        params.put("username_like", username);
        params.put("status_eq", status);
        params.put("age_between", Arrays.asList(minAge, maxAge));
        params.put("email_isNull", Boolean.TRUE);
        params.put("age_orderBy", "asc");
        return mapParamsRepository.findAllByParams(params);
    }

    /**
     * COUNT：聚合方法名含 count
     */
    @Override
    @Transactional(readOnly = true)
    public long countByParams(Integer status, Integer minAge) {
        return mapParamsRepository.countByParams(new HashMap<String, Object>() {{
            put("status_eq", status);
            put("age_ge", minAge);
        }});
    }

    /**
     * PAGE：方法名含 page，末两个实参为页码/页大小
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserEntity> pageByParams(Integer status, int page, int size) {
        return mapParamsRepository.pageByParams(new HashMap<String, Object>() {{
            put("status_eq", status);
            put("age_orderBy", "desc");
        }}, page, size);
    }

    // ------------------------------------------------------------------
    // 写：DELETE / UPDATE
    // ------------------------------------------------------------------

    /**
     * DELETE：{@code id_in} 为主条件，{@code status_ne} 为附加条件
     */
    @Override
    @Transactional
    public int deleteByParams(Collection<Long> ids, Integer status) {
        return mapParamsRepository.deleteByParams(new HashMap<String, Object>() {{
            put("id_in", ids);
            put("status_ne", status);
        }});
    }

    /**
     * UPDATE：第一个 Map 为 WHERE、第二个 Map 为 SET
     */
    @Override
    @Transactional
    public int updateByParams(Integer maxAge, Integer newStatus, String newEmail) {
        return mapParamsRepository.updateByParams(
                new HashMap<String, Object>() {{
                    put("age_lt", maxAge);                        // WHERE age < v
                    put("email_isNull", Boolean.TRUE);            // AND email IS NULL
                }},
                new HashMap<String, Object>() {{
                    put("status_eq", newStatus);                  // SET status = v
                    put("email_eq", newEmail);                    // , email = v
                }});
    }
}