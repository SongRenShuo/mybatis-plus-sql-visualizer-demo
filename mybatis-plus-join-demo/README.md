# mybatis-plus-join-demo

## 用途

MyBatis-Plus-Join（MPJ）的 SQL 可视化插件语料应用，pom description 为
「MyBatis-Plus-Join (MPJ) SQL 可视化插件测试 Demo」。根 README 将其登记为端口 8082 / 库 `mpj_demo`，
并以 MP 3.5.2 + MPJ 1.5.8 作为旧版本对照基线（与升级到 3.5.7 的 `mybatis-plus-demo` 成对）。
源码覆盖 join 种类与重载、子查询条件、IfExists 族、聚合族、updateJoin/deleteJoin、
MPJQueryWrapper 字符串链、selectCollection/selectAssociation/from 子查询/逻辑删除/fill，
以及嵌套 Controller、代理追踪、性能探针等专项夹具。

`src/main/resources/sql-reverse/README.md` 是 SQL→Java 反向转换的语料清单（插件走查用），
本模块根目录 README 不替代它，也不改动它。

## 端点清单

controller 注解中的真实路径（类级前缀 + 方法级路径）：

- `/probe`：`/conn-cast`(GET)
- `/mpj/device`：`/rightAlias`(GET)、`/extSub`(GET)、`/fromPage`(GET)、`/one/{id}`(GET)、`/entityList`(GET)
- `/mpj/ext`：`/queryWrapperString`(GET)、`/association`(GET)、`/collectionFilter`(GET)、`/union`(GET)、`/selectSub`(GET)、`/distinctFunc`(GET)、`/customJoin`(GET)、`/logicDelSwitch`(GET)、`/chain`(GET)、`/moreConditions`(GET)
- `/mpj/full`：`/joinKinds`(GET)、`/subquery`(GET)、`/ifExists`(GET)、`/aggregate`(GET)、`/updateJoin`(GET)、`/deleteJoin`(GET)、`/onApply`(GET)、`/queryString`(GET)
- `/mpj/locator`：`/lambdaJoin`(GET)、`/queryJoin`(GET)、`/updateAndNull`(POST)、`/firstOneCount`(GET)、`/mapFamily`(GET)、`/mapPage`(GET)、`/constructorAlias`(GET)、`/joinPlaceholder`(GET)、`/pageSearchCount`(GET)
- `/nested-trace`：`/ping`(GET) —— 定义在 `NestedTraceDemo.Inner` 静态嵌套 `@RestController`，用于验证请求路径/追踪树对嵌套类名的归一化
- `/mpj/perf`：`/slow`(GET)、`/n1`(GET)
- `/mpj/proxy/trace`：`/jdk`(GET)、`/cglib`(GET)
- `/mpj/user`：`/joinList`(GET)、`/joinOn`(GET)、`/collection`(GET)、`/subQuery`(GET)、`/from`(GET)、`/page`(GET)、`/func`(GET)、`/updateJoin`(GET)、`/deleteJoin`(GET)、`/fill`(GET)

## 构建命令

parent 为 `spring-boot-starter-parent` 2.6.3，`java.version=1.8`；根 pom 聚合本模块。按根 README：

```bash
# 仓库根目录聚合编译
mvn clean compile
# 仅本模块编译
mvn -o -f mybatis-plus-join-demo/pom.xml clean compile
```

pom 有 profile：`mysql`（默认激活，对应 `application.yml`）与 `dm`（达梦，对应
`application-dm.yml`），用 `-Pdm` 切换；`application.yml` 中
`spring.profiles.active: "@profiles.active@"` 由 Boot parent 资源过滤注入。pom 中的达梦驱动
`DmJdbcDriver18:8.1.3.140` 不在公开 Maven 仓库的话，离线构建需先把它装到本地仓库（jar 出处待补）。

## 语料边界

- 依赖外部库/JAR：是。MPJ Boot starter 1.5.8 + MP 3.5.2、MySQL Connector/J；达梦 profile 需要
  `DmJdbcDriver18` 厂商 JAR（pom 中版本 8.1.3.140）。`sql-reverse/*.sql` 与清单 README 是
  **静态粘贴语料**，粘贴进插件「SQL → Java」面板走查，不是运行期接口。
- 静态预览不可 curl：`sql-reverse` 清单对应走查在插件面板完成，不能 curl；上节 controller 是真实 HTTP 端点，运行后可访问。
- 数据库：默认 MySQL `localhost:3306/mpj_demo`（root/root），建表脚本
  `src/main/resources/db/schema.sql`；达梦用 `schema-dm.sql`。根 README 标注两脚本均手工执行。
  `sql_mode=ANSI_QUOTES` 用于与达梦 `"user"` 写法共用实体标注。
- JDK：根 README 环境要求 JDK 1.8、Maven 3.6+（或 mvnd）；无 toolchain 要求。
- 端点运行期读数待补：根 README 记录 2026-09-10 有 33 个接口 200 通过的实跑勘误，但未逐项列出每个端点的入参与返回读数；本 README 不补写未取证内容。
