package probe;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import java.util.Arrays;
import java.util.List;

/**
 * FR-0051 / FR-0052 真机复验夹具（一次性工程 mpsv-walk-proj，2026-12-11 第二轮走查）。
 *
 * 每个方法一个复验项，光标落在方法体内 `qw.in(...)` 那一行后 Alt+Shift+Q 出预览：
 *
 * - {@link #a1GenericLiteral()}：B4-A1（FR-0051 主项）——泛型 + 集合字面量 ⇒ 条件有值
 *   （`username IN ('a1', 'b1')`）且条件行**没有**值输入框（字面量已静态展开）；
 * - {@link #a2RawWrapper()}：B4-A2（FR-0051 次因）——raw `new QueryWrapper()` 无实体泛型
 *   ⇒ 面板应出红字警示（D331 前是「什么都不显示」的静默 return null）；
 * - {@link #b2VariableCollection(List)}：B2/B3（FR-0052）——`in(col, codes)` 运行期变量集合
 *   ⇒ 条件行有值输入框 + 旁边一枚「…」按钮，多值写回后 `username IN ('a4', 'b4')`。
 */
public class Fr5152Walk {

    private final WalkMapper mapper = null;

    /** B4-A1：泛型 + 集合字面量（静态可展开）。 */
    public List<User> a1GenericLiteral() {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.in("username", Arrays.asList("a1", "b1"));

        return mapper.selectList(qw);

    }

    /** B4-A2：raw wrapper（无实体泛型）⇒ 期望红字警示。 */
    public List<User> a2RawWrapper() {
        QueryWrapper qw = new QueryWrapper();

        qw.in("Code", Arrays.asList("a", "b"));
        return mapper.selectList(qw);
    }

    /** B2 / B3：运行期变量集合 ⇒ 条件行值框 + 「…」按钮。 */
    public List<User> b2VariableCollection(List<String> codes) {
        QueryWrapper<User> qw = new QueryWrapper<>();
        qw.in("username", codes);

        return mapper.selectList(qw);
    }
}
