package cn.song.jpademo.repository;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Order;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Map 后缀算子 → JPA Criteria 条件构建器（demo 侧消费端最小实现）。
 * <p>
 * 算子别名表与插件 {@code psi/jpa/MapSuffixOperator.kt} 的 {@code MapSuffixOp} 对齐，
 * 便于把「插件静态预览产出的 SQL」与「Hibernate 真机执行的条件」逐条对读。
 * <p>
 * 支持算子：{@code _eq _ne _gt _ge _lt _le _like _likeLeft _likeRight _likeExact
 * _notLike _in _notIn _isNull _isNotNull _between _notBetween _orderBy/_sort _asc _desc}；
 * 无 {@code _} 后缀视为等值；{@code _} 之后不认识的后缀只记 warning 并跳过，不抛异常。
 *
 * @author SongRenShuo
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class MapParamsConditions {

    // ------------------------------------------------------------------
    // 算子别名表（大小写不敏感，切分点为 key 的最后一个下划线）
    // ------------------------------------------------------------------

    private static final Set<String> EQ = aliases("eq", "equal", "is");
    private static final Set<String> NE = aliases("ne", "neq", "noteq");
    private static final Set<String> GT = aliases("gt", "greaterthan");
    private static final Set<String> GE = aliases("ge", "gte");
    private static final Set<String> LT = aliases("lt", "lessthan");
    private static final Set<String> LE = aliases("le", "lte");
    private static final Set<String> LIKE = aliases("like", "contains", "contain");
    private static final Set<String> LIKE_LEFT = aliases("likeleft", "endswith", "endwith");
    private static final Set<String> LIKE_RIGHT = aliases("likeright", "startswith", "startwith");
    private static final Set<String> LIKE_EXACT = aliases("likeexact", "streq");
    private static final Set<String> NOT_LIKE = aliases("notlike", "notcontains");
    private static final Set<String> IN = aliases("in");
    private static final Set<String> NOT_IN = aliases("notin");
    private static final Set<String> IS_NULL = aliases("isnull", "null");
    private static final Set<String> IS_NOT_NULL = aliases("isnotnull", "notnull");
    private static final Set<String> BETWEEN = aliases("between");
    private static final Set<String> NOT_BETWEEN = aliases("notbetween");
    private static final Set<String> ORDER_BY = aliases("orderby", "sort");
    private static final Set<String> ASC = aliases("asc");
    private static final Set<String> DESC = aliases("desc");

    private MapParamsConditions() {
    }

    private static Set<String> aliases(String... names) {
        return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(names)));
    }

    // ------------------------------------------------------------------
    // 构建入口
    // ------------------------------------------------------------------

    /**
     * 构建结果：WHERE 条件 + ORDER BY + 跳过的 key 告警
     */
    public static final class Result {

        private final List<Predicate> where = new ArrayList<>();

        private final List<Order> orders = new ArrayList<>();

        private final List<String> warnings = new ArrayList<>();

        public List<Predicate> getWhere() {
            return where;
        }

        public List<Order> getOrders() {
            return orders;
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    /**
     * 把条件 Map 逐条翻译为 Criteria；空 Map 返回空结果（不生成 WHERE）。
     */
    public static Result build(CriteriaBuilder cb, Root<?> root, Map<String, Object> params) {
        Result result = new Result();
        if (params == null || params.isEmpty()) {
            result.warnings.add("条件 Map 为空，未生成 WHERE");
            return result;
        }
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            apply(cb, root, entry.getKey(), entry.getValue(), result);
        }
        return result;
    }

    /**
     * 把 SET 赋值 Map（键为 {@code 属性_算子}）翻译为 属性 → 值 的映射；
     * 本 demo 只在 SET 侧接受 {@code _eq}（SET 语义即等值赋值），其余后缀记 warning 跳过。
     */
    public static List<Map.Entry<String, Object>> buildSets(Map<String, Object> setParams, List<String> warnings) {
        List<Map.Entry<String, Object>> sets = new ArrayList<>();
        if (setParams == null || setParams.isEmpty()) {
            return sets;
        }
        for (Map.Entry<String, Object> entry : setParams.entrySet()) {
            String key = entry.getKey();
            String property = propertyOf(key);
            int idx = key.lastIndexOf('_');
            if (idx < 0) {
                sets.add(entry);
                continue;
            }
            String suffix = key.substring(idx + 1).toLowerCase(Locale.ROOT);
            if (EQ.contains(suffix)) {
                sets.add(new java.util.AbstractMap.SimpleEntry<>(property, entry.getValue()));
            } else {
                warnings.add("SET 侧仅支持等值赋值，已跳过: " + key);
            }
        }
        return sets;
    }

    // ------------------------------------------------------------------
    // 单条翻译
    // ------------------------------------------------------------------

    private static void apply(CriteriaBuilder cb, Root<?> root, String key, Object value, Result result) {
        if (key == null || key.isEmpty()) {
            result.warnings.add("空 key，已跳过");
            return;
        }
        int idx = key.lastIndexOf('_');
        // key 形如 name（无后缀）→ 按等值处理
        if (idx < 0) {
            addEqual(cb, root, key, value, result);
            return;
        }
        String property = key.substring(0, idx);
        String suffix = key.substring(idx + 1).toLowerCase(Locale.ROOT);
        if (property.isEmpty()) {
            result.warnings.add("属性名为空，已跳过: " + key);
            return;
        }

        if (EQ.contains(suffix)) {
            addEqual(cb, root, property, value, result);
        } else if (NE.contains(suffix)) {
            if (hasValue(value, result, key)) {
                result.where.add(cb.notEqual(path(root, property), value));
            }
        } else if (GT.contains(suffix)) {
            addCompare(cb, root, property, value, key, ">", result);
        } else if (GE.contains(suffix)) {
            addCompare(cb, root, property, value, key, ">=", result);
        } else if (LT.contains(suffix)) {
            addCompare(cb, root, property, value, key, "<", result);
        } else if (LE.contains(suffix)) {
            addCompare(cb, root, property, value, key, "<=", result);
        } else if (LIKE.contains(suffix)) {
            addLike(cb, root, property, value, key, "%", "%", false, result);
        } else if (LIKE_LEFT.contains(suffix)) {
            addLike(cb, root, property, value, key, "%", "", false, result);
        } else if (LIKE_RIGHT.contains(suffix)) {
            addLike(cb, root, property, value, key, "", "%", false, result);
        } else if (LIKE_EXACT.contains(suffix)) {
            addLike(cb, root, property, value, key, "", "", false, result);
        } else if (NOT_LIKE.contains(suffix)) {
            addLike(cb, root, property, value, key, "%", "%", true, result);
        } else if (IN.contains(suffix)) {
            addIn(cb, root, property, value, key, false, result);
        } else if (NOT_IN.contains(suffix)) {
            addIn(cb, root, property, value, key, true, result);
        } else if (IS_NULL.contains(suffix)) {
            // 值语义：Boolean.FALSE 表示 IS NOT NULL，其余（含 Boolean.TRUE / null）表示 IS NULL
            result.where.add(Boolean.FALSE.equals(value)
                    ? cb.isNotNull(path(root, property))
                    : cb.isNull(path(root, property)));
        } else if (IS_NOT_NULL.contains(suffix)) {
            result.where.add(Boolean.FALSE.equals(value)
                    ? cb.isNull(path(root, property))
                    : cb.isNotNull(path(root, property)));
        } else if (BETWEEN.contains(suffix)) {
            addBetween(cb, root, property, value, key, false, result);
        } else if (NOT_BETWEEN.contains(suffix)) {
            addBetween(cb, root, property, value, key, true, result);
        } else if (ORDER_BY.contains(suffix)) {
            boolean asc = value == null || !"desc".equalsIgnoreCase(String.valueOf(value));
            result.orders.add(asc ? cb.asc(path(root, property)) : cb.desc(path(root, property)));
        } else if (ASC.contains(suffix)) {
            result.orders.add(cb.asc(path(root, property)));
        } else if (DESC.contains(suffix)) {
            result.orders.add(cb.desc(path(root, property)));
        } else {
            result.warnings.add("不支持的后缀，已跳过: " + key + "（后缀=" + suffix + "）");
        }
    }

    private static void addEqual(CriteriaBuilder cb, Root<?> root, String property, Object value, Result result) {
        if (hasValue(value, result, property)) {
            result.where.add(cb.equal(path(root, property), value));
        }
    }

    private static void addCompare(CriteriaBuilder cb, Root<?> root, String property, Object value,
                                   String key, String op, Result result) {
        if (!hasValue(value, result, key)) {
            return;
        }
        Expression path = path(root, property);
        Comparable comparable = (Comparable) value;
        if (">".equals(op)) {
            result.where.add(cb.greaterThan(path, comparable));
        } else if (">=".equals(op)) {
            result.where.add(cb.greaterThanOrEqualTo(path, comparable));
        } else if ("<".equals(op)) {
            result.where.add(cb.lessThan(path, comparable));
        } else {
            result.where.add(cb.lessThanOrEqualTo(path, comparable));
        }
    }

    private static void addLike(CriteriaBuilder cb, Root<?> root, String property, Object value, String key,
                                String prefix, String suffix, boolean not, Result result) {
        if (!hasValue(value, result, key)) {
            return;
        }
        Expression<String> text = path(root, property).as(String.class);
        String pattern = prefix + value + suffix;
        result.where.add(not ? cb.notLike(text, pattern) : cb.like(text, pattern));
    }

    private static void addIn(CriteriaBuilder cb, Root<?> root, String property, Object value, String key,
                              boolean not, Result result) {
        List<Object> values = toList(value);
        if (values.isEmpty()) {
            // 空集合：NOT IN 恒真、IN 恒假，与插件条件构建器口径一致
            result.warnings.add("IN 族算子取值为空，已按恒真/恒假处理: " + key);
            result.where.add(not ? cb.conjunction() : cb.disjunction());
            return;
        }
        Path<Object> path = path(root, property);
        CriteriaBuilder.In<Object> in = cb.in(path);
        for (Object v : values) {
            in.value(v);
        }
        result.where.add(not ? cb.not(in) : in);
    }

    private static void addBetween(CriteriaBuilder cb, Root<?> root, String property, Object value, String key,
                                   boolean not, Result result) {
        List<Object> values = toList(value);
        if (values.size() != 2) {
            result.warnings.add("BETWEEN 族算子需要 2 个值，已跳过: " + key + "（实得 " + values.size() + "）");
            return;
        }
        Expression path = path(root, property);
        Comparable lower = (Comparable) values.get(0);
        Comparable upper = (Comparable) values.get(1);
        Predicate between = cb.between(path, lower, upper);
        result.where.add(not ? cb.not(between) : between);
    }

    // ------------------------------------------------------------------
    // 工具
    // ------------------------------------------------------------------

    /**
     * 属性路径 → Criteria Path；{@code user.name} 形态按下划线以外的 {@code .} 逐段 get。
     */
    private static Path<Object> path(Root<?> root, String propertyPath) {
        Path<Object> path = null;
        for (String segment : propertyPath.split("\\.")) {
            path = path == null ? root.get(segment) : path.get(segment);
        }
        return path;
    }

    private static String propertyOf(String key) {
        int idx = key.lastIndexOf('_');
        return idx < 0 ? key : key.substring(0, idx);
    }

    private static boolean hasValue(Object value, Result result, String key) {
        if (value == null) {
            result.warnings.add("算子取值为空，已跳过: " + key);
            return false;
        }
        if (value instanceof String && ((String) value).isEmpty()) {
            result.warnings.add("算子取值为空串，已跳过: " + key);
            return false;
        }
        return true;
    }

    private static List<Object> toList(Object value) {
        if (value == null) {
            return Collections.emptyList();
        }
        if (value instanceof Collection) {
            return new ArrayList<>((Collection<?>) value);
        }
        if (value instanceof Object[]) {
            return new ArrayList<>(Arrays.asList((Object[]) value));
        }
        return Collections.singletonList(value);
    }
}