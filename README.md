# mybatis-plus-sql-visualizer-demo

[Sql Visualizer](https://gitee.com/SongRenShuo/mybatis-plus-sql-visualizer) 插件的测试用例 Demo 集合项目。

本仓库双平台同步：**Gitee 是主仓**，**GitHub 是镜像**（[github.com/SongRenShuo/mybatis-plus-sql-visualizer-demo](https://github.com/SongRenShuo/mybatis-plus-sql-visualizer-demo)）。两边内容一致，克隆哪个都行；插件仓库的测试脚本默认按 Gitee 地址检出，换镜像时改 clone 命令即可。

这个仓库的用途是给插件测试当语料，不是教程或脚手架：每个子项目都刻意写成「插件应该识别、或曾经识别错」的形态，所以代码里会有一些看起来别扭的写法（比如手工拼接 SQL、把 Wrapper 拆到私有方法里续链）。这些是测试输入，不是推荐用法。

贡献说明与测试门槛见插件仓库的 [CONTRIBUTING.md](https://gitee.com/songrenshuo/mybatis-plus-sql-visualizer/blob/dev/CONTRIBUTING.md)。使用问题与功能建议请走[官网需求池](https://sql-visualizer.jvtools.cn/about/feedback)。

本仓库包含多个相互独立的 Spring Boot 子项目（Maven 多模块仓库，每个子项目可单独构建运行），
外加一个 JAR 态语料子工程（`selfdev-shared-lib`，非 Boot 应用），
覆盖插件支持的各 ORM 主题与 SQL 来源形态，为插件提供真实、丰富的 SQL 预览 / SQL 生成测试场景：

| 子项目 | 端口 / 数据库 | 主题 | 说明 |
|--------|------|------|------|
| [mybatis-plus-demo](mybatis-visualizer-group-orm/mybatis-plus-demo) | 8081 / mp_demo | MyBatis-Plus 3.5.7 | `QueryWrapper` / `LambdaQueryWrapper` / `UpdateWrapper` / `LambdaUpdateWrapper`、`eqSql`/`inSql` 族、Wrappers 工厂 / Db kit / ActiveRecord、XML 动态 SQL、注解 SQL、分页、批量操作；`JdbcTemplate` / `NamedParameterJdbcTemplate` 字符串 SQL、自研 DAO 壳（`DbHelper` / `BeanCruder`） |
| [mybatis-plus-join-demo](mybatis-visualizer-group-orm/mybatis-plus-join-demo) | 8082 / mpj_demo | MyBatis-Plus-Join（MP 3.5.2 + MPJ 1.5.8） | `MPJLambdaWrapper` 多表联查、聚合族、`selectCollection`、子查询条件族、`fill`、`updateJoin` / `deleteJoin`、`MPJQueryWrapper` 字符串链；`/mpj/proxy/trace/jdk` 与 `/cglib` 是调用栈代理帧反解复现端点（手工 JDK 代理业务接口 / `@Transactional` 触发 CGLIB 类代理，验收册 B6 / 插件 D217——栈快照含 `$ProxyN` 与 `$$EnhancerBySpringCGLIB$$` 帧，SQL 日志条目的调用栈弹层应显示业务接口/基类 FQCN） |
| [jpa-hibernate-demo](mybatis-visualizer-group-jpa/jpa-hibernate-demo) | 8083 / jpa_demo | JPA + Hibernate（Spring Boot 2.6.3） | Spring Data JPA 派生查询、`@Query` JPQL、`CriteriaQuery`、Hibernate HQL、`HibernateTemplate` / `HibernateDaoSupport` 通用 DAO、hbm.xml 遗留实体、JPA 写路径（save / `@Modifying` / `CriteriaUpdate`·`Delete` / Specification / QBE / 锁读） |
| [jpa-embedded-prefix-demo](mybatis-visualizer-group-jpa/jpa-embedded-prefix-demo) | 8087 / jpa_demo | JPA + Hibernate（Spring Boot 2.6.3） | `@Embedded` 嵌入列前缀复现用例：命名策略取 Hibernate 组件路径（`component-path`），实体与 `@Embeddable` 上**不写** `@Column`/`@AttributeOverride`，故 `qty.baseQty` → 列 `qty_base_qty`、`moveTool.palletNo` → 列 `move_tool_pallet_no`；配 `CommonDao` 自定义 DAO 的拼接 HQL + 双数组传参调用（用户报障同款），用于验证插件预览列名与真库一致 |
| [mybatis-plus-kotlin-demo](mybatis-visualizer-group-orm/mybatis-plus-kotlin-demo) | 8084 / kotlin_demo | MyBatis-Plus Kotlin（1.9.25 + MP 3.5.7） | `ktQuery()` / `ktUpdate()` 扩展链、Kotlin 直接构造 Wrapper（插件 KtWrapperDetector 语料） |
| [multi-orm-demo](mybatis-visualizer-group-orm/multi-orm-demo) | 8085 / orm_demo | 其它 ORM 四家（插件 M44 识别器） | Querydsl（Q 类表达式树）、MyBatis Dynamic SQL（DSL 构建）、xbatis（Chain 链）、Easy-Query（proxy 链） |
| [selfdev-framework-demo](mybatis-visualizer-group-framework/selfdev-framework-demo) | 8086 / selfdev_demo | 自研框架帧过滤前缀（设置项专用语料） | 模拟不经 MyBatis 的自研数据访问引擎（`com.corp.engine` / `com.corp.meta`），34 端点覆盖 12 种调用形态 × 4 类查询/写形态 × 3 档委托深度 × 2 种帧来源（目录/JAR），用于验证「源码捕获帧过滤前缀」登记前后的跳转落点差异 |
| [selfdev-shared-lib](mybatis-visualizer-group-framework/selfdev-shared-lib) | — / —（非 Boot 应用） | 上面的 JAR 态语料 | 普通 JAR：`com.corp.platform.SqlKernel` + `com.corp.shared.util.PlanTreeQueryBuilder`，与 demo 侧目录态两个类逐行同构，唯一差异是「运行期来自依赖 JAR」——复现「SQL 执行点在 JAR 里的业务工具类 → 跳转上顶到调用方 Service」 |
| [jpa-jar-model-demo](mybatis-visualizer-group-jpa/jpa-jar-model-demo) | 8088 / jpa_demo | 实体/嵌入类来自依赖 JAR 的嵌入列命名复现 | 实体、`@Embeddable`、仓库接口全在依赖 JAR [`jpa-jar-model-lib`](mybatis-visualizer-group-jpa/jpa-jar-model-lib) 里，宿主模块**无实体源码**（模块根不可知，命名约定只能靠工程级信号：`application.yml` 设置键 / Java 源码里的 `ImplicitNamingStrategyComponentPathImpl` 类名）；三个 `@Embedded` 零注解 + 二层嵌套（`itemKey.lotInfo.receivedDate`），配自定义 DAO 的拼接 HQL 与 StringBuffer 两种承载形态 |
| [jpa-jar-model-lib](mybatis-visualizer-group-jpa/jpa-jar-model-lib) | — / —（非 Boot 应用） | 上面的 JAR 态语料 | 普通 JAR：`cn.song.jarlib.entity` 的 `WmsInventoryEntity` + `WmsInventoryQty`/`WmsSku`/`WmsItemKey`（内含静态嵌套 `LotInfo`）+ Spring Data 仓库接口，全部以依赖 JAR 形态加载，宿主无源码 |
| [code-naming-embedded-demo](mybatis-visualizer-group-jpa/code-naming-embedded-demo) | — / H2 占位 | 命名策略写在 Java 代码里的嵌入列语料 | 实体与 `@Embedded` 值对象**全在工程源码**，模块自带 `src/main/resources`（只有普通配置）而命名策略只写在 `CodeNamingConfig` 的 `setImplicitNamingStrategy(…ComponentPathImpl.INSTANCE)` 里，且**刻意不写** `implicit_naming_strategy` 字符串（否则会被插件的配置键词索引顺带命中、失去判别力）；复现「模块已知 + 代码式命名配置」探测漏扫致嵌入列丢段前缀（插件 T-EmbeddedNamingProbeGap），期望 `move_tool_pallet_no` / `qty_base_qty`，与 `jpa-jar-model-demo`（实体在 JAR + 代码式配置）互补成对 |
| [shadow-entity-demo](mybatis-visualizer-group-jpa/shadow-entity-demo) | 8089 / jpa_demo | 同包同名影子实体复现（jar 内宿主） | JAR 版实体 + 自定义 DAO + HQL 方法体全在依赖 JAR [`shadow-entity-lib`](mybatis-visualizer-group-jpa/shadow-entity-lib) 里，宿主源码里**另有**一份同 FQN 影子实体（表 `wms_task_project` vs JAR 版 `wms_task_jar`）；三个调用点（JAR 内 DAO / JAR 内 service / 工程内 service 对照组）复现「实体不可解析，降级为 `task.*`」，README 含 sources jar 附加与无源码反编译视图两种形态的走查步骤与预期读数 |
| [shadow-entity-lib](mybatis-visualizer-group-jpa/shadow-entity-lib) | — / —（非 Boot 应用） | 上面的 JAR 态语料 | 普通 JAR：`com.example.shadow.model.WmsTask`（表 `wms_task_jar`）+ `CommonDao`（双数组 `findByQuery`）+ 带 HQL 字面量的 `WmsTaskJarDao` / `WmsTaskJarService`；配 `maven-source-plugin` 产出 `-sources.jar`（第二形态走查用） |
| [ibatis2-demo](mybatis-visualizer-group-legacy/ibatis2-demo) | — / —（非 Boot 应用） | iBatis 2.x（sqlMap 2.0 DTD） | 原生 iBatis 2.3.4.726 语料（`com.ibatis.*`，非 MyBatis 3）：`sqlmap-config.xml` + `sqlmap/User.xml` 覆盖 `#x#` / `#x:JDBC#` / `#x:JDBC:nullValue#` / `#x,jdbcType=?#` / `$x$` / `##` / `$$`、`<isNotNull>`·`<isNotEmpty>`·`<isEqual>`·`<isGreaterThan>` 条件标签、`<iterate>`+`#ids[]#`、`<selectKey type="pre">`、`parameterMap` 手写 `?` 与「`#` 不转 `?`」分支、`<sql>/<include>`、`<procedure>`、resultMap 与 N+1；`Ibatis2Main` 不连库直接渲染并打印 SQL，作插件 iBatis 静态渲染的人工验收与回归夹具 |
| [ibatis-callsite-demo](mybatis-visualizer-group-legacy/ibatis-callsite-demo) | — / —（非 Boot 应用） | 调用处（上一层）预览 SQL 图标 | 零第三方依赖（不引 iBatis / Spring / MyBatis）的纯语料：`BusiEntity`（空基类）← `LocalEntity`（`protected Object baseDao`）← `R2954Entity`（**零注解**，`qryOpGuideModelByName` 体内 `baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByName", in)`）← `R2954AoImp`（`uOutQModel = r2954Entity.qryOpGuideModelByName(uInQModel);` 即验收锚点）；语句端 `sqlmap/OpGuideModel.xml` 的 `namespace`/`id` 与 Java 字面量逐字符一致。用于验收「**在调用处也显示预览图标（上一层）**」设置项：默认关闭时调用行无图标、定义处有；开启后调用行出图标、点击预览同一条语句，关掉即消失。验收面是 IDE gutter 而非运行输出，模块 README 含开关前后的四步预期与自检脚本 |
| [jdk16-demo](mybatis-visualizer-group-legacy/jdk16-demo) | 8090 / jdk16_demo | JDK 1.6 时代栈（Spring Boot 1.5.22 + 内嵌 Tomcat 7 + MyBatis 3.4） | 真 JDK 1.6（Zulu 6.22 win64）上编译、测试、运行的 user 接口/实现/实体全链路：编译与测试 JVM 均经 Maven toolchains 落在 JDK 6；容器按官方 howto §73.16「Use Tomcat 7」降级 7.0.109；MyBatis 走 2012~2014 手写 `SqlSessionFactoryBean` 形态（starter 自动装配在宿主 JDK 17 下实测起不来）；Connector/J 5.1.49 直连 MySQL 8（账号须 `mysql_native_password`）；jackson 锁 2.7.9（2.8 线是 Java 7 字节码）。构建需 `~/.m2/toolchains.xml` 提供 version=1.6 实体，缺它本模块构建失败（刻意），详见模块 README |
| [gauss-multi-module-a](mybatis-visualizer-group-runtime/gauss-multi-module-a) | 8091 / xc3_test | GaussDB 双模块并行捕获复验（模块 A） | 独立 Spring Boot 模块，表 `gm_item_a`，`/item/*` 五个端点 + `/healthz`；与 B 同时运行时复验「第二个模块启动后第一个模块 SQL 捕获不到」 |
| [gauss-multi-module-b](mybatis-visualizer-group-runtime/gauss-multi-module-b) | 8092 / xc3_test | GaussDB 双模块并行捕获复验（模块 B） | 与 A 结构对称的独立模块，表 `gm_item_b`，接口与 A 一致；复验里扮演第二个启动的进程，日志同走 SLF4J 保留 PID 前缀 |
| [mp-big-demo](repro/mp-big-demo) | 8095 / mpb（H2 内存） | **纯 MyBatis-Plus 大规模性能压测语料**（独立聚合工程，不在根 pom 的 modules 里） | 与 `cust-big-demo` 的多 ORM 语料互补：本工程只深耕 MP 一种形态，把单文件体量与调用点密度拉到插件易卡死的量级。默认 **1524 表 / 7548 Java / 1524 mapper XML / 21792 条 statement**，最大单 XML 5260 行 179 KB、最宽实体 75 列。四套语料：`mpb-canonical`（标准形态 1000 表，Wrapper 全形态调用点）、`mpb-wide`（宽表 300 表，压 resultMap 全列映射与长 `.select()`/`.set()` 链）、`mpb-legacy`（遗留形态 200 表，`@TableField(exist=false)` 瞬态字段 / `@Version` / `FieldFill` / `IdType.ASSIGN_ID`）、`mpb-heavy-xml`（24 表但每表 350+ statement / 5000+ 行 XML，注解 SQL 与 XML 混用）。接口方法与 XML statement 由 `StatementSpec` 同源产出，与 `cust-big-demo` 共用唯一生成器 `tools/gen_big_module.py` 确定性生成（同 seed 重放零 diff），配对 / 重复 id / XML 良构随生成器自检。宿主 `mpb-web` 不 import 任何具体实体类，全量 1524 表真机启动实测 `mapperCount=1524 / statementCount=44775`。默认规模全量编译 BUILD SUCCESS 4:14 min，详见模块 README |

## 环境要求

- JDK 1.8
- Maven 3.6+（或 mvnd）
- MySQL 5.7+ / 8.0（可选，仅运行需要；代码解析类测试不依赖数据库）
- JDK 6 toolchain（仅 `jdk16-demo` 需要：`~/.m2/toolchains.xml` 提供 version=1.6 实体指向本机 JDK 6，
  缺它该模块构建失败——刻意设计；其余模块不依赖）

## 构建

```bash
# 多模块方式：根目录直接构建全部子项目（根 pom 为聚合 POM，各子项目相互独立，无父子继承关系）
mvn clean compile

# 单项目构建
cd mybatis-visualizer-group-orm/mybatis-plus-demo && mvn clean compile
```

> 根目录 `pom.xml` 为**聚合 POM**（packaging=pom，仅含 `<modules>`），作用是让 IDEA 能以多模块形式打开整个目录、以及提供统一的构建入口。
> 各子项目是**独立 Maven 工程**，不继承根 pom 的任何依赖或属性。原有应用与模型库以 `spring-boot-starter-parent` 作为 parent；`shardingsphere-h2-demo` 不使用 Boot parent，避免覆盖其真实传递依赖。
>
> 例外：`selfdev-framework-demo` 以依赖形式引用 `selfdev-shared-lib`（E 组 JAR 态语料）。
> 根目录聚合构建会自动按依赖顺序先建后者；**单模块**构建 demo 前需先 `mvn install -pl selfdev-shared-lib`。

> 注意：各子项目为独立 Maven 工程（非聚合父子结构），根 `pom.xml` 仅作聚合入口；新增 `selfdev-framework-demo` 后为六个 Boot 子项目，
> 2026-09-23 再加其 JAR 态语料子工程 `selfdev-shared-lib`（非 Boot 应用），2026-10-16 再加 JPA 的 JAR 态语料对
> `jpa-jar-model-lib` + `jpa-jar-model-demo`（前者非 Boot 应用），2026-10-22 再加同包同名影子实体复现对
> `shadow-entity-lib` + `shadow-entity-demo`（前者非 Boot 应用），聚合模块共 11 个。
>
> 例外二：`jpa-jar-model-demo` 以依赖形式引用 `jpa-jar-model-lib`（实体/嵌入类/仓库接口都在 JAR 里）。
> 根目录聚合构建会自动按依赖顺序先建后者；**单模块**构建 demo 前需先 `mvn install -pl jpa-jar-model-lib`。
>
> 例外三：`shadow-entity-demo` 以依赖形式引用 `shadow-entity-lib`（**JAR 版实体 + DAO + HQL 方法体**都在 JAR 里，
> 宿主源码另有一份同 FQN 影子实体）。根目录聚合构建会自动按依赖顺序先建后者；
> **单模块**构建 demo 前需先 `mvn install -pl shadow-entity-lib`。

## 数据库初始化

运行（而非仅代码解析）时需要 MySQL；`gauss-multi-module-a/b` 改用 GaussDB（同一 `xc3_test` 库，各用一张表）。
各子项目用独立库/表，建表脚本随仓库维护，与实体类逐列对齐：

| 数据库 | 脚本 | 初始化方式 |
|--------|------|------|
| mp_demo | `mybatis-plus-demo/src/main/resources/db/schema.sql` | 手工执行 |
| mpj_demo | `mybatis-plus-join-demo/src/main/resources/db/schema.sql` | 手工执行 |
| jpa_demo | `jpa-hibernate-demo/src/main/resources/db/schema.sql` | 手工执行 |
| kotlin_demo | `mybatis-plus-kotlin-demo/src/main/resources/db/schema.sql` | 手工执行 |
| orm_demo | `multi-orm-demo/src/main/resources/db/schema.sql` | 手工执行 |
| selfdev_demo | `selfdev-framework-demo/src/main/resources/db/schema.sql` | **自动**（`spring.sql.init`，每次启动重建） |
| jdk16_demo | `jdk16-demo/src/main/resources/db/schema.sql` | **自动**（Boot 1.x `spring.datasource.initialize`，每次启动重建） |
| xc3_test（gm_item_a） | `gauss-multi-module-a/src/main/resources/db/schema-gaussdb.sql` | 手工执行（GaussDB，PG 族口径） |
| xc3_test（gm_item_b） | `gauss-multi-module-b/src/main/resources/db/schema-gaussdb.sql` | 手工执行（GaussDB，PG 族口径） |

脚本可重复执行（自带 DROP TABLE），含初始化数据；实体新增表时须同步维护对应脚本。

> `selfdev-framework-demo` 以「起服务即可 curl」为目标启用了自动初始化，且显式声明 `spring.sql.init.encoding: UTF-8`——
> 不声明时按平台默认字符集读取脚本，Windows 下（GBK）会把脚本里的中文写成乱码。

## GoldenDB 方言 demo 用例（T-GoldenDbDemoCases）

`mybatis-plus-demo` 内置一组 GoldenDB 方言用例（demo 落地面），三个用途：

1. **插件预览演示**：`GoldenDbDialectDemo*` 的 Wrapper 链 / 注解 SQL 覆盖 GoldenDB 方言关键面——
   分页 `LIMIT offset,count`（offset 0 起算 p73）、upsert `ON DUPLICATE KEY UPDATE`（p66）、
   多行 VALUES（p66）、`DELETE ... ORDER BY ... LIMIT n`（p274/p276）、
   反引号 + 保留字列名 `storagedb`/`order`（p320、p351-355）、事务 `START TRANSACTION`（p83）；
   `REPLACE INTO`（p281-282）由对照用例覆盖。真机到位后以
   `--spring.profiles.active=goldendb` 启动（`application-goldendb.yml`，环境变量
   `GOLDENDB_URL`/`GOLDENDB_USER`/`GOLDENDB_PASS` 可覆盖占位端点），插件 attach 增强捕获后走
   `/logFeed/**`、业务端点 `/goldendb/**`。
2. **JUnit 用例族**（`mybatis-plus-demo/src/test/java/cn/song/mybatisplusdemo/goldendb/`）：
   每个方言族至少 1 例，全部走环境变量端点、凭据不落代码——`GOLDENDB_URL`（GoldenDB 真机，
   未设置 ⇒ 整族显式 skip）与 `GOLDENDB_MYSQL_URL`（MySQL 8 对照端点，形态级跑通用）。
   设置了端点但连不上 ⇒ 用例红（假端点不静默绿）。
   GoldenDB 身份断言（连接元数据、保留字行为）按端点类型分叉。
3. **驱动接入**：GoldenDB 自研驱动（`com.goldendb.jdbc.Driver`，vendor jar 托管主仓
   `database-lab/vendor/drivers/`）以 pom `goldendb-driver` profiles（system scope）接入：
   本仓嵌在主仓 `.worktrees` 下时自动按相对路径找到 jar；自由布局传 `-Dgoldendb.jdbc.jar=<绝对路径>`。
   jar 不在位 ⇒ 构建照常、GoldenDB 端点用例 skip，不假绿。

JUnit 用例自建/自拆 `gdb_case_*` 临时表，不依赖 `db/schema.sql`；`gdb_device` 表（含保留字列）是
demo 服务面的持久表，随 `db/schema.sql` 维护。

## 分组构建（物理分层）

25 个语料模块归入 `mybatis-visualizer-group-orm/`、`mybatis-visualizer-group-jpa/`、`mybatis-visualizer-group-legacy/`、`mybatis-visualizer-group-runtime/`、`mybatis-visualizer-group-framework/` 五个目录，各族自带 pom；5 个独立复现工程在 `repro/`。根 `pom.xml` 只聚合 5 族，不向子工程传递依赖/属性，各子项目保留自己的 parent。

```bash
mvn -f pom.xml validate          # 全仓解析，31 个 reactor 工程
mvn -f mybatis-visualizer-group-orm/pom.xml compile       # ORM 族：6 个模块
mvn -f mybatis-visualizer-group-jpa/pom.xml compile       # JPA 族：9 个模块
mvn -f mybatis-visualizer-group-legacy/pom.xml compile    # 老栈族：4 个模块
mvn -f mybatis-visualizer-group-runtime/pom.xml compile   # 运行期族：4 个模块
mvn -f mybatis-visualizer-group-framework/pom.xml compile # 自研框架族：2 个模块
```

`repro/` 下的 5 个工程不在根聚合里，按 [模块登记表](docs/索引/模块登记表.md) §一 的单独命令构建。

## 详细文档索引

详细走查与场景覆盖内容已从本 README 拆出，按下列落点查阅（原内容完整迁移，仅按新落点调整本地链接相对路径）：

- [场景清单](docs/索引/场景清单.md)：独立 UI 验收夹具、目录结构约定，以及 2026-09-10 / 09-18 / 09-22 / 09-23 / 10-10 各轮插件能力对照的场景覆盖清单。
- [版本墙](docs/调研报告/版本墙.md)：javap 本地 jar 实证的 API 版本要求与 demo 基线对照。
- 事故报告：原根目录两份 INCIDENT-REPORT 已迁入 `docs/事故报告/`——[checkout-loss](docs/事故报告/INCIDENT-REPORT-20260928-checkout-loss.md)、[alma-hang](docs/事故报告/INCIDENT-REPORT-20261130-alma-hang.md)。
