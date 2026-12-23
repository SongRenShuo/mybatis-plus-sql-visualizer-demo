# 复现用例：内部封装的命令派发被误标成 SQL 出图标（T-JdbcNonSqlLiteral，2026-12-08）

## 现象

用户工程里一个**内部封装的命令派发方法**被插件当成 JDBC 模板 SQL 调用，调用行左侧出现 SQL 预览图标：

```java
JSONObject update = process(model, history, complete);
if (!removed.isEmpty()) {
    execute("deleteTasks", identity(model, ...));   // ← 行首出现 SQL 预览图标
}
execute("pushProcess", update);                     // ← 同样出现
```

`execute(String operation, Object payload)` 与 JDBC 无关，首参 `"deleteTasks"` / `"pushProcess"` 是命令名。
更误导的是**点开图标**：点击期 `isLikelySql` 用裸 `startsWith("delete")`，`deleteTasks` 命中 `delete`，
面板里真的渲染出一条伪 SQL `deleteTasks;`。

## 复现文件

| 文件 | 位置 | 内容 |
|---|---|---|
| `mybatis-visualizer-group-orm/mybatis-plus-demo/src/main/java/cn/song/mybatisplusdemo/repro/CommandDispatchRepro.java` | L56-L66 | 现场同构入口 `handle(model, history, complete, removed)`：`process(...)` → `if (!removed.isEmpty()) execute("deleteTasks", identity(model));` → `execute("pushProcess", update);` |
| 同上 | L96-L98 | 内部命令派发 `private Object execute(String operation, Object payload)`（方法名撞 JDBC 白名单，首参是命令名、不是 SQL） |
| 同上 | L71-L89 | 三条对照：`dbHelper.update("DELETE FROM user WHERE id = :id", …)`、`dbHelper.queryForList("SELECT … FROM user …")`、拼接形态 `String sql = "SELECT id, " + column + " FROM user …"` |

两处刻意形态，别顺手改：命令名 `deleteTasks` 必须带 `delete` 前缀（点击期关键字误命中的触发条件），
内部方法必须叫 `execute`（JDBC 模板方法名白名单成员）。

## 复现步骤

1. 用装了本插件的 IDE 打开 demo 工程，定位到 `mybatis-visualizer-group-orm/mybatis-plus-demo` 模块；
2. 打开 `CommandDispatchRepro.java`，看 `handle(...)` **方法名行**与**方法体里两行 `execute("命令名", …)`** 的行首
   （两条入口：方法定义行 T-DaoSql-04 / 调用行 JDBC 通道）；
3. 对照三条 `*PositiveControl` 方法：真 SQL 字面量与拼接形态的行首；
4. 光标停进 `execute("deleteTasks", …)` 的字符串里，按 `Alt+Shift+Q`；再点一次 gutter 图标。

## 预期

| 位置 | 修复前 | 修复后 |
|---|---|---|
| `handle` **方法定义行**（方法名 `handle`） | 1 枚图标（方法体内只要有候选调用就亮） | **0 枚图标**（方法体内只有命令名派发；二轮修复前此处仍亮一枚） |
| `execute("deleteTasks", …)` 行 | 1 枚 SQL 预览图标；点开渲染伪 SQL `deleteTasks;` | **0 枚图标**；`Alt+Shift+Q` 提示未找到可预览 SQL 源 |
| `execute("pushProcess", …)` 行 | 1 枚图标 | **0 枚图标** |
| `dbHelper.update("DELETE FROM user WHERE id = :id", …)` | 1 枚图标 | 1 枚图标（不回归） |
| `dbHelper.queryForList("SELECT … FROM user …")` | 1 枚图标 | 1 枚图标（不回归） |
| 拼接形态 `"SELECT id, " + column + " FROM user …"` | 1 枚图标 | 1 枚图标（非字面量仍乐观放行） |

## 根因与修复口径（本用例只做回归）

三层：

1. **gutter 热路径**只看「方法名 ∈ JDBC 模板白名单 ∪ 自研 DAO select 族」+「存在字符串形态实参」，
   完全不看字符串内容；原 iBatis 让位门只覆盖 8 个 iBatis 入口名，`execute` 不在其中。
2. **点击期** `isLikelySql` 的 `startsWith` / `contains` 无词边界。
3. **方法定义行**入口（`StringSqlMethodGutterLineMarkerProvider`，T-DaoSql-04）：按「方法体内是否存在候选调用」
   判定，候选口径同样不看字符串内容——只修调用行时，`handle` 方法名行仍会亮 1 枚（2026-12-08 验收现场）；
   方法定义点击的候选收集 `collectMethodCandidates` 也会列出 `[deleteTasks, pushProcess]` 两条伪 SQL。

修复后：首参是**字面量**且去空白后无空白、无 SQL 结构字符（`( ) * ? ; , ' " ` = < > / |`）
→ 判为「裸命令名」，**调用行与方法定义行同口径**零图标（候选收集一并剔除）；单关键字语句
（`BEGIN` / `COMMIT` / `ROLLBACK` / `CALL` 等）白名单放行；
`isLikelySql` 改为整词匹配（`deleteTasks` / `updated rows` 不再命中，`delete from` 照旧命中）。

## 环境备注

不连库也能核对——gutter 与预览都是静态渲染，只解析 Java 源码，不建立 JDBC 连接。
`CommandDispatchRepro` 不会被 Spring 装配、也不会被执行（不注册 Controller、无 `@Component`）；
构造器注入 `DbHelper` 只为编译期形态完整。

## 与主执行链的关系

本类不参与 `mybatis-plus-demo` 的任何端点与启动链，只作插件判定的人工验收与回归夹具
（与 `WrapperReuseRepro` 同惯例）。
