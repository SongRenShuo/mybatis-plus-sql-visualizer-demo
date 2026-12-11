package cn.song.jdk16demo.service;

import cn.song.jdk16demo.entity.User;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

import java.util.Map;

/**
 * 验收夹具（UI acceptance fixture）：2026-11-29 补齐的 15 项官方方法。
 *
 * 只用于 gutter 预览走查，可删除。`groupByStr` / `orderByStr` / `applyFunc`
 * 是 MPJ 侧的形态，写在 LambdaQueryWrapper 上会报红，不影响文本渲染。
 */
public class BMethodAcceptanceFixture {

    /** B1：notLike 三兄弟，方向应与 like 系镜像。 */
    public LambdaQueryWrapper<User> b1NotLike(String kw) {
        return new LambdaQueryWrapper<User>()
                .notLike(User::getName, kw)
                .notLikeLeft(User::getName, kw)
                .notLikeRight(User::getName, kw);
    }

    /** B2：notBetween。 */
    public LambdaQueryWrapper<User> b2NotBetween(Integer lo, Integer hi) {
        return new LambdaQueryWrapper<User>().notBetween(User::getAge, lo, hi);
    }

    /** B3：inSql / notInSql 子查询。 */
    public LambdaQueryWrapper<User> b3InSql() {
        return new LambdaQueryWrapper<User>()
                .inSql(User::getId, "select id from t_account where state = 1")
                .notInSql(User::getId, "select id from t_block");
    }

    /** B4：apply / applyFunc 片段。 */
    public LambdaQueryWrapper<User> b4Apply() {
        return new LambdaQueryWrapper<User>()
                .apply("create_time >= now() - interval 1 day")
                .applyFunc("date_format({0}, '%Y') = {1}", "create_time", "2026");
    }

    /** B5/B7：allEq 变量 Map —— 应出带括号的一组等式 + 占位。 */
    public LambdaQueryWrapper<User> b5AllEq(Map<String, Object> query) {
        return new LambdaQueryWrapper<User>().allEq(query);
    }

    /** B6：allEq 条件形态 + null2IsNull。 */
    public LambdaQueryWrapper<User> b6AllEqWithNull(Map<String, Object> query) {
        return new LambdaQueryWrapper<User>().allEq(true, query, true);
    }

    /** B8：setEntity 展开全列。 */
    public LambdaUpdateWrapper<User> b8SetEntity(User user) {
        return new LambdaUpdateWrapper<User>()
                .setEntity(user)
                .eq(User::getId, user.getId());
    }

    /** B9：nested / not / func 分组三种形态。 */
    public LambdaQueryWrapper<User> b9Nested(Integer status, Integer age) {
        return new LambdaQueryWrapper<User>()
                .nested(w -> w.eq(User::getStatus, status).or().eq(User::getAge, age))
                .not(w -> w.eq(User::getStatus, 0));
    }

    /** B10：orderBy(condition, isAsc, R...)，双布尔前缀。 */
    public LambdaQueryWrapper<User> b10OrderBy(boolean asc) {
        return new LambdaQueryWrapper<User>()
                .orderBy(true, asc, User::getAge, User::getName);
    }

    /** B11：orderByStr / groupByStr 字符串列原样。 */
    public LambdaQueryWrapper<User> b11Str() {
        return new LambdaQueryWrapper<User>()
                .groupByStr("status")
                .orderByStr("age");
    }

    /** B12：first 在 SELECT 前，comment 在语句末尾。 */
    public LambdaQueryWrapper<User> b12FirstComment() {
        return new LambdaQueryWrapper<User>()
                .first("/*+ index(user idx_name) */")
                .eq(User::getStatus, 1)
                .comment("验收注释");
    }
}
