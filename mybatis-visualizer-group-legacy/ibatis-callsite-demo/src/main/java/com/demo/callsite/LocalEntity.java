package com.demo.callsite;

/**
 * 业务实体中间基类（extends {@link BusiEntity}）。
 *
 * 现场形态照抄：五个业务字段 + 一个 `protected Object baseDao`。
 *
 * - 字段类型刻意写 `String`（现场混用 Date/Integer，与本次验收无关，保持零 import）；
 * - `baseDao` 的静态类型**就是 `Object`**——iBatis 2 时代基类里不引任何 DAO 类型，子类里就地转型后调用。
 *   这是「历史屎山」的关键特征，也是本次要验证的点：插件不能靠 baseDao 的类型或实体类注解来判断，
 *   只能看被调方法体里那个「入口方法名 + 首参语句 id 字面量」的调用。
 * - 类上**没有任何注解**（不是 `@Entity`、不是 `@Table`、不是 `@Data`）。别给它加注解——加了就失去语料价值。
 *
 * 这是测试输入，不是推荐写法。
 */
public class LocalEntity extends BusiEntity {

    /** 登录号。 */
    protected String loginNo;

    /** 操作时间。 */
    protected String opTime;

    /** 操作码。 */
    protected String opCode;

    /** 登录受理标识。 */
    protected String loginAccept;

    /** 更新类型。 */
    protected String updateType;

    /**
     * 数据访问入口（现场原样：`protected Object`）。
     *
     * 本语料不注入、不实例化它——只要求「调用处长得像现场」。
     */
    protected Object baseDao;

    /**
     * 最小 DAO 形状（**不是** iBatis 的 `SqlMapExecutor`，只为让本语料能过 javac）。
     *
     * 为什么需要它：`Object` 上没有 `queryForObject`，`baseDao.queryForObject(...)` 在 Java 里编译不过。
     * 现场靠运行期的 iBatis jar 兜住；本仓零依赖，故用一个两参最小接口把静态类型补齐，
     * 让子类里的 `baseDao.queryForObject("语句id", 入参)` 这一行**字面照抄现场**并且真能编译。
     *
     * 泛型返回值 `<T> T` 是为了让子类 `return` 处不用强转、不产生 unchecked 警告——
     * 对插件无影响（它只看方法名与首参字面量）。
     */
    public interface LocalDao {

        /** 按语句 id 查单条。 */
        <T> T queryForObject(String statementId, Object parameter);
    }
}
