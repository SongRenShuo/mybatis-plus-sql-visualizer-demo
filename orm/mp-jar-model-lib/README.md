# mp-jar-model-lib

## 用途

普通 JAR 模型库（`packaging=jar`，`artifactId=mp-jar-model-lib`，`version=1.0.0`），只含单个实体
`cn.song.mpjarlib.LegacyBooking`；不是 Spring Boot 应用，也不提供 HTTP 端点。

实体刻意使用不能由类名/驼峰推导的映射：类上 `@TableName("ui_reservation_ledger")`，字段
`referenceCode` 显式映射 `booking_code`，`stateCode` 保持常规 `state_code`。根 README 将它登记为
「MP 依赖 JAR 的非常规映射」夹具：编译/安装后以 JAR 形态被 `mybatis-plus-demo` 的 test scope 引用，
供 `src/test/java/cn/song/previewfixtures/LegacyBookingCases.java` 做静态 SQL 预览验收。
pom 仅依赖 `mybatis-plus-annotation` 3.5.7，且为 `provided` scope。

## 端点清单

无 HTTP 端点（无 controller、无 Spring Boot 启动类）。

## 构建命令

根 pom 聚合了该模块；它不是 Boot 应用，不使用 Boot 重打包。按根 README 的写法：

```bash
# 仓库根目录聚合编译
mvn clean compile
# 或仅编译本模块
mvn -o -f mp-jar-model-lib/pom.xml clean compile
# 供宿主静态预览夹具引用前，先安装到本地仓库
mvn -o -f mp-jar-model-lib/pom.xml -DskipTests install
```

pom 的 parent 为 `spring-boot-starter-parent` 2.6.3，属性 `java.version=1.8`；无额外 profile。
单模块导入 `mybatis-plus-demo` 时须先 install 本 JAR，并保证依赖以 JAR 而非兄弟模块
`target/classes` 目录形态解析，否则失去「实体来自依赖 JAR」的判别力（依据根 README）。

## 语料边界

- 依赖外部库/JAR：是。编译期需要 `mybatis-plus-annotation:3.5.7`（provided）；作为语料需要以
  **普通 JAR** 形态进入宿主的 classpath。本模块自身不绑定任何数据库。
- 静态预览不可 curl：是。验收面在 IDEA / 插件的静态 SQL 预览（宿主 test 源码
  `LegacyBookingCases` 的 select/update/insert 调用），不是运行期 HTTP；表 `ui_reservation_ledger`
  无需实建即可走查（依据根 README）。
- JDK / DB：根 README 环境要求为 JDK 1.8、Maven 3.6+（或 mvnd）；MySQL 仅运行需要，本模块不连库。
- 未见其他说明：本模块没有自带 README 之外的使用文档；`src/test` 与资源目录均不存在，无额外端点或夹具待登记。
