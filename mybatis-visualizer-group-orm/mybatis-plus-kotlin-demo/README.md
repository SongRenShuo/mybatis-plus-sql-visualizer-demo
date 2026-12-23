# mybatis-plus-kotlin-demo

## 用途

Kotlin 语料 Spring Boot 应用，根 README 登记为 Kotlin 1.9.25 + MP 3.5.7、端口 8084 / 库 `kotlin_demo`，
是插件 `KtWrapperDetector`（ktQuery/ktUpdate 扩展链 + Kotlin 直接构造，文本正则 MVP）的专用模块。
主要场景集中在 `src/main/kotlin/cn/song/kotlindemo/scenario/KotlinWrapperScenarios.kt`：
ktQuery 的 eq/ne/gt/le、like 三族、notLike、between、isNull/isNotNull、notIn、多列 select、
groupBy/having、apply、last、布尔开关重载、and/or 嵌套；ktUpdate 的 set/setSql/notIn/update 与链式 remove；
Lambda/字符串列/Kt 系直接构造；以及第二实体 `k_order` 的订单链。另有 `CustomDaoHqlPreviewFixture.kt`、
`DaoQueryProbe.kt`、`KtSFunctionAccessors.kt` 等夹具。

根 README 记有 Kotlin 语料书写约束：链起点与调用须单行、嵌套用带括号 lambda、注释避免包装类名加括号/尖括号、
反引号 `in` / 尾随 lambda / 跨行链是已知 MVP 边界（保留作回归）。

## 端点清单

`KotlinDemoController` 的类级前缀 `/kotlin`，真实路径如下：

- `/kotlin/byUsername`(GET)、`/byAgeRange`(GET)、`/byAgeConditional`(GET)、`/byLikeFamily`(GET)、`/byNotInAndNull`(GET)、`/groupByDept`(GET)、`/byApply`(GET)、`/byOrNesting`(GET)、`/byBacktickIn`(GET)
- `/kotlin/rename`(POST)、`/batchDisable`(POST)、`/removeDisabled`(POST)
- `/kotlin/lambdaDirect`(GET)、`/stringDirect`(GET)、`/ktDirect`(GET)
- `/kotlin/paidOrders`(GET)、`/cancelOrders`(POST)

其余 `scenario/` 文件是语料夹具，不提供 HTTP 端点。

## 构建命令

parent 为 `spring-boot-starter-parent` 2.6.3，`java.version=1.8`，`kotlin.version=1.9.25`；
根 pom 聚合本模块。按根 README：

```bash
# 仓库根目录聚合编译
mvn clean compile
# 仅本模块编译
mvn -o -f mybatis-plus-kotlin-demo/pom.xml clean compile
```

与 Java 模块不同，pom 配 `kotlin-maven-plugin`（`compile` / `test-compile` execution）与
`maven-compiler-plugin` 协同编译 `src/main/kotlin`；无数据源 profile。离线构建需 Kotlin 插件及其
传递依赖已在本地 `~/.m2`（依赖版本以 pom 为准）。

## 语料边界

- 依赖外部库/JAR：是。MyBatis-Plus 3.5.7、Kotlin stdlib 1.9.25、MySQL Connector/J（runtime scope）、
  Boot Web 与 test starter。根 README 明确本模块**不含 MPJ 场景**（MPJ Kotlin 扩展插件侧未立项）。
- 静态预览不可 curl：上节 controller 是真实 HTTP 端点，运行后可访问；KtWrapperDetector 的目标场景
  以 IDEA 内插件预览为主（尤其 `scenario/` 夹具），代码解析类走查不能靠 curl 验证。
- 数据库：默认 MySQL `localhost:3306/kotlin_demo`（root/root），建表脚本
  `src/main/resources/db/schema.sql` 按根 README 手工执行；代码解析类测试不依赖数据库。
- JDK：根 README 环境要求 JDK 1.8、Maven 3.6+（或 mvnd）；无 toolchain 要求。
- 其余端点入参/返回读数待补：源码 controller 只暴露调用，未给出逐项预期输出；本 README 不补写未取证内容。
