# mybatis-plus-demo

## 用途

MyBatis-Plus 3.5.7 的主语料 Spring Boot 应用，供 SQL 可视化插件验收（pom description:
「MyBatis-Plus SQL 可视化插件测试 Demo」）。根 README 将其登记为端口 8081 / 库 `mp_demo`。
源码覆盖 Wrapper 全形态（`WrapperFullCoverage*`、`WrapperExt*`、`WrapperFactoryCoverage*`、
`WrapperAdvancedCoverage*`）、JdbcTemplate 与命名参数字符串 SQL、自研 DAO 壳 `DbHelper`、
Provider 注解 SQL、自研 `pages`/`inline-xml` 语料，以及 GoldenDB 方言、D254 实体字段识别等专项复现；
专项说明见同目录 `D254-REPRO.md` 与根 README 场景覆盖清单。

## 端点清单

以下为 controller 中 `@RequestMapping` + `@GetMapping`/`@PostMapping`/`@PutMapping`/`@DeleteMapping` 的真实路径（类级前缀 + 方法级路径；无方法路径的映射以类级路径表示），共 13 个 controller：

- `/goldendb`：`/page`(GET)、`/upsert`(POST)、`/insertBatch`(POST)、`/deleteNewest`(POST)、`/tx`(GET)
- `/jdbc`：`/queryForList`(GET)、`/queryForListNamed`(GET)、`/queryForObject/{id}`(GET)、`/dynamicSql`(GET)、`/dynamicIn`(GET)、`/multiJoin`(GET)、`/complexJoin`(GET)、`/exists`(GET)、`/inSubquery`(GET)、`/groupBy`(GET)、`/caseWhen`(GET)、`/pagination`(GET)、`/pageWithTotal`(GET)、`/insert`(POST)、`/update/{id}`(PUT)、`/delete/{id}`(DELETE)、`/batchInsert`(POST)、`/complexBusiness`(GET)、`/nestedSubquery`(GET)、`/union`(GET)、`/queryForMap/{id}`(GET)、`/queryForRowSet`(GET)、`/queryForStream`(GET)、`/executeDdl`(POST)
- `/logFeed`：`/n1`(GET)、`/sqlError`(GET)、`/heartbeat`(GET)、`/storm`(GET)、`/dateParam`(GET)、`/shardingSphere`(GET)、`/ssCommaParam`(GET)
- `/order`：`/list`(GET)、`/sum`(GET)、`/discount`(GET)
- `/pageSim`：`/annotationPage`(GET)、`/xmlPage`(GET)、`/xmlLimitPage`(GET)、`/xmlLimitNonFirstPage`(GET)、`/noCountPage`(GET)、`/countOnPage`(GET)、`/fourArgPage`(GET)、`/selectListPage`(GET)、`/selectMapsPage`(GET)
- `/runtimeConcat`：`/loopTernary`(GET)、`/ternaryBranch`(GET)、`/optionalIf`(GET)
- `/sse`：`/stream`(GET, text/event-stream)、`/stream-alias`(GET, text/event-stream)、`/once`(GET)、`/plain`(GET)、`/status`(GET)
- `/stringSqlDao`：`/scheduleList`(GET)、`/pagination`(POST)、`/summary`(GET)
- `/user`：`/list`(GET)、`/setEntity`(GET)、`/nested`(GET)、`/group`(GET)、`/page`(GET)、`/{id}`(GET)、类级 `/user`(POST)、类级 `/user`(PUT)、`/updateByWrapper`(PUT)、`/{id}`(DELETE)
- `/wrappedJdbc`：`/queryList`(GET)、`/queryOne/{id}`(GET)、`/dynamicQuery`(GET)、`/pagination`(GET)、`/insert`(POST)、`/update/{id}`(PUT)、`/delete/{id}`(DELETE)、`/batchInsert`(POST)、`/complexJoin`(GET)、`/groupBy`(GET)
- `/wrapperAdvanced`：`/factoryChain`(GET)、`/helperModified`(GET)、`/clearRebuild`(GET)、`/exclusiveBranch`(GET)、`/stringToLambda`(GET)、`/stepByStep`(GET)、`/selectPredicate`(GET)、`/allEqNullableOff`(POST)、`/updateEntitySet`(POST)、`/updateWrapperEntity`(POST)、`/notLikeFamily`(GET)、`/batchInsertSome`(POST)
- `/user/ext`：`/sqlFragment`(GET)、`/inSql`(GET)、`/applyExists`(GET)、`/allEq`(GET)、`/notNested`(GET)、`/selectObjs`(GET)、`/chainCount`(GET)、`/chainUpdate`(GET)、`/chainRemove`(GET)、`/lambdaDelete`(GET)、`/iservice`(POST)、`/getOneSilent`(GET)、`/xmlWithOrders`(GET)、`/xmlPage`(GET)、`/xmlMultiParam`(GET)、`/xmlMapParam`(GET)
- `/config/factory`：`/wrappers`(GET)、`/chain`(GET)、`/db`(GET)、`/simpleQuery`(GET)、`/activeRecord`(POST)、`/mapperMore`(GET)、`/bareChainExists`(GET)
- `/user/full`：`/likeFamily`(GET)、`/range`(GET)、`/sqlFragmentExt`(GET)、`/incrDecr`(GET)、`/orNesting`(GET)、`/func`(GET)、`/applyParams`(GET)、`/firstCommentLast`(GET)、`/groupOrder`(GET)、`/updateFull`(GET)、`/delete`(GET)

路径只来自源码注解；各端点是否需要真实数据库、预期 SQL 读数以根 README 场景清单和专项文档为准。

## 构建命令

parent 为 `spring-boot-starter-parent` 2.6.3（`java.version=1.8`），根 pom 聚合本模块。按根 README：

```bash
# 仓库根目录聚合编译
mvn clean compile
# 仅本模块编译（IDEA 静态预览夹具的 test-compile 命令）
mvn -o -f mybatis-plus-demo/pom.xml -DskipTests test-compile
```

pom 有 profile：`mysql`（默认激活）、`pg`、`gaussdb`、`panwei-gaussdb`、`panwei`，用
`-P<id>` 切换数据源；另有 GoldenDB 厂商驱动的两个互斥条件 profile
`goldendb-driver-vendored`（默认路径存在时自动激活）与 `goldendb-driver-custom`
（传 `-Dgoldendb.jdbc.jar=<绝对路径>` 时激活）。未装 JAR 时 GoldenDB 用例按环境变量显式 skip。

单模块引用 test scope 的 `mp-jar-model-lib:1.0.0` 前，先
`mvn -o -f mp-jar-model-lib/pom.xml -DskipTests install`；以根聚合 `-am` 构建时按依赖顺序先建模型库。

## 语料边界

- 依赖外部库/JAR：是。除 Boot/MP 3.5.7/MySQL 驱动外，静态预览夹具依赖 `mp-jar-model-lib:1.0.0`
  （JAR 形态，test scope）；GoldenDB 方言用例依赖厂商 JDBC jar `gdb_mysql-connector-java-oracle:5.1.46.99`
  （主仓 `database-lab/vendor/drivers/`，system scope，非公开渠道）；`panweidb-jdbc`、
  `gaussdbjdbc`、`postgresql` 随相应 profile 使用。版本细节以 pom 注释为准。
- 静态预览不可 curl：部分是。`FillProbeCases` / `LegacyBookingCases` 等是纯 PSI / 静态预览夹具
  （在 `src/test`，不注册 Bean、不连库、不启动宿主），必须用 IDEA 打开预览，不能靠 curl 验证；
  上节列出的 controller 则是真实 HTTP 端点，运行应用后可访问。
- 数据库：默认 `application.yml` 指向 MySQL `localhost:3306/mp_demo`（root/root），库表脚本
  `src/main/resources/db/schema.sql` 按根 README 手工执行；代码解析类测试不依赖数据库。
  GoldenDB 例句/事务等专项用例依赖真实环境，缺失时 skip，细节待补（见 `D254-REPRO.md` 与测试类注释）。
- JDK：根 README 环境要求 JDK 1.8、Maven 3.6+（或 mvnd）；本模块不要求 JDK 6 toolchain（那是 `jdk16-demo`）。
