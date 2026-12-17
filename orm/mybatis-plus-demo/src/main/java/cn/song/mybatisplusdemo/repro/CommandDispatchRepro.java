package cn.song.mybatisplusdemo.repro;

import cn.song.mybatisplusdemo.common.DbHelper;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * T-JdbcNonSqlLiteral 复现语料：内部封装的命令派发方法被 JDBC 模板通道误标为 SQL。
 *
 * <p>对应用户工程 2026-12-08 报障形态（源码原样，变量名与命令名一字未改）：
 * <pre>
 * JSONObject update = process(model, history, complete);
 * if (!removed.isEmpty()) {
 *     execute("deleteTasks", identity(model, ...));
 * }
 * execute("pushProcess", update);
 * </pre>
 * {@code execute(String operation, Object payload)} 是本类内部封装的命令派发方法，与 JDBC 无关；
 * 首参 {@code "deleteTasks"} / {@code "pushProcess"} 是命令名，不是 SQL。
 *
 * <p>修复前：两行 {@code execute} 各出现 1 枚 SQL 预览 gutter 图标——JDBC 模板通道只判
 * 「方法名 ∈ 白名单（{@code execute} 在）+ 存在字符串实参」，完全不看字符串内容；
 * 点开还会渲染一条伪 SQL {@code deleteTasks;}（点击期 {@code isLikelySql} 的裸
 * {@code startsWith("delete")} 命中了 {@code delete}）。
 *
 * <p>修复后预期（按方法逐个核对，走查步骤见本仓
 * {@code docs/复现用例/20261208-T-JdbcNonSqlLiteral-内部封装命令派发被误标SQL-复现用例.md}）：
 * <ul>
 *   <li>{@link #handle} 里两行 {@code execute("命令名", …)} → <b>零图标</b>；</li>
 *   <li>{@link #handle} 的<b>方法定义行</b>（方法名行）→ <b>零图标</b>（方法体内只有命令名派发时，
 *       方法定义行入口 T-DaoSql-04 同样让位；这个方法名行是 2026-12-08 验收时发现的漏修点）；</li>
 *   <li>{@link #sqlPositiveControl} / {@link #sqlQueryPositiveControl} 的真 SQL 字面量 → 各 1 枚图标；</li>
 *   <li>{@link #concatPositiveControl}（拼接形态）→ 1 枚图标（非字面量走原乐观口径）。</li>
 * </ul>
 *
 * <p>刻意做成普通类：不连库、不注册 Controller，只保留判定需要的调用形态
 * （与 {@code WrapperReuseRepro} 同惯例）。构造器注入 {@link DbHelper} 只为编译期形态完整，
 * 本类不会被 Spring 装配，也不会被执行。
 *
 * @author SongRenShuo
 */
public class CommandDispatchRepro {

    private final DbHelper dbHelper;

    public CommandDispatchRepro(DbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * 用户现场同构：工作流命令派发。两行 {@code execute} 的行首<b>不应</b>出现 SQL 预览图标。
     *
     * <p>注意命令名 {@code deleteTasks} 与 {@code pushProcess} 必须保留：带 {@code delete} 前缀
     * 正是点击期关键字误命中的触发条件，换成别的名字就复现不出来。
     */
    public Map<String, Object> handle(Map<String, Object> model,
                                      List<String> history,
                                      boolean complete,
                                      List<Object> removed) {
        Map<String, Object> update = process(model, history, complete);
        if (!removed.isEmpty()) {
            execute("deleteTasks", identity(model));
        }
        execute("pushProcess", update);
        return update;
    }

    /**
     * 对照（一）：真 JDBC 模板 SQL 字面量，<b>应保留</b> 1 枚预览图标。
     */
    public int sqlPositiveControl(String id) {
        Map<String, Object> params = Collections.singletonMap("id", id);
        return dbHelper.update("DELETE FROM user WHERE id = :id", params);
    }

    /**
     * 对照（二）：查询语句字面量，<b>应保留</b> 1 枚预览图标。
     */
    public List<Map<String, Object>> sqlQueryPositiveControl() {
        return dbHelper.queryForList("SELECT id, name FROM user WHERE status = 1", Collections.emptyMap());
    }

    /**
     * 对照（三）：拼接形态（非字面量），仍走原有乐观口径，<b>应保留</b> 1 枚预览图标。
     */
    public List<Map<String, Object>> concatPositiveControl(String column) {
        String sql = "SELECT id, " + column + " FROM user WHERE status = 1";
        return dbHelper.queryForList(sql, Collections.emptyMap());
    }

    // ------------------------------------------------------------------
    // 内部封装的命令层（故意与 JDBC 无关：方法名撞白名单、首参是命令名）
    // ------------------------------------------------------------------

    /** 内部命令派发：{@code operation} 是命令名，不是 SQL。 */
    private Object execute(String operation, Object payload) {
        return payload == null ? operation : payload;
    }

    /** 与用户现场的 {@code identity(model)} 同构的原样回传。 */
    private Object identity(Object payload) {
        return payload;
    }

    /** 与用户现场的 {@code process(model, history, complete)} 同构的业务处理占位。 */
    private Map<String, Object> process(Map<String, Object> model, List<String> history, boolean complete) {
        if (complete) {
            history.clear();
        }
        return model;
    }
}
