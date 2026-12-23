# jpa-hibernate-demo

## 用途

JPA + Hibernate 的 SQL 可视化插件语料应用，根 README 登记为端口 8083 / 库 `jpa_demo`，
parent 为 `spring-boot-starter-parent` 2.6.3。源码覆盖派生查询关键字扩展、`@Query` 构造器表达式、
Criteria / Specification / QBE / 悲观锁、JPA 写路径（`UserWriteServiceImpl`，方法注释挂 T-J1/T-J2/T-J5/T-J6/T-J20）、
HibernateTemplate/HibernateDaoSupport 老式 DAO、遗留 `hbm.xml` 映射与命名查询、Map 参数 JPA，
以及嵌入式（`@Embedded`）派生/查询深度覆盖与参数顺序复现。

**同 FQN 桩注解白名单**：`src/main/java/org/springframework/data/relational/core/mapping/Embedded.java`
是**有意保留的语料桩**，形态对齐 Spring Data Relational 3.1 的同名注解（含 `prefix`、`OnNotFound`、
嵌套 `Empty`/`Nullable`），用于 T-Embedded G1 的「注解可解析走全名判定」轨 1 验收。
Boot 2.6.3 线的 spring-data-relational 2.3 没有这些捷径注解，引入真实 3.x 需 Java 17 且与 BOM 冲突。
该桩属于开发计划白名单，**禁止当成规范违规删除或重命名**；仅当宿主未来升级 Boot 3 线时才按源码注释替换为真实依赖。

## 端点清单

controller 注解中的真实路径（类级前缀 + 方法级路径）：

- `/embedded`：`/derivedNestedZip`(GET)、`/derivedPrefixStreet`(GET)、`/queryNestedArea`(GET)、`/all`(GET)
- `/jpa/hib`：`/headData`(GET)、`/byStatus`(GET)、`/activeByWarehouse`(GET)、`/updateStatus`(POST)、`/deleteAsn`(POST)、`/byIdList`(GET)、`/byStatusPositional`(GET)、`/nativeCount`(GET)、`/crud`(POST)、`/bulkUpdate`(POST)、`/namedQueryLegacy`(GET)、`/byNoAliasEmbedded`(GET)、`/touchEmbedded`(POST)、`/deleteByEmbeddedCreatedTime`(POST)、`/byEmbeddedCreatedTimeAndWarehouse`(GET)
- `/jpa/deep`：`/criteriaExists`(GET)、`/criteriaFunctions`(GET)、`/criteriaFetch`(GET)、`/specCombinators`(GET)、`/procedureCount`(GET)、`/namedQueryContainer`(GET)、`/liteProjection`(GET)、`/criteriaEmbedded`(GET)、`/specEmbedded`(GET)
- `/jpa/full`：`/named`(GET)、`/native`(GET)、`/hqlLegacy`(GET)、`/iterate`(GET)、`/derivedExt`(GET)、`/lite`(GET)、`/derivedEmbedded`(GET)、`/queryEmbedded`(GET)
- `/jpa/paramOrder`：`/occupyEmptyTcLocation`(GET)
- `/jpa/user`：`/derived`(GET)、`/jpql`(GET)、`/jpqlJoinFetch`(GET)、`/criteria/basic`(GET)、`/criteria/grouped`(GET)、`/criteria/join`(GET)、`/criteria/aggregate`(GET)、`/criteria/paged`(GET)、`/hql`(GET)、`/hqlJoinFetch`(GET)、`/hqlAggregate`(GET)、`/native`(GET)、`/departments`(GET)、`/specification`(GET)、`/criteria/subquery`(GET)、`/criteria/joinOn`(GET)、`/criteria/case`(GET)、`/criteria/tuple`(GET)、`/hqlMore`(GET)、`/hqlExists`(GET)、`/hqlJoinFetchDistinct`(GET)、`/derivedPaged`(GET)
- `/jpa/map-params`：`/findAllByParams`(GET)、`/findAllByParamsRich`(GET)、`/findAllByParamsByVariables`(GET)、`/countByParams`(GET)、`/pageByParams`(GET)、`/deleteByParams`(GET)、`/updateByParams`(GET)
- `/jpa/user-write`：`/save`(GET)、`/saveAll`(GET)、`/findById`(GET)、`/exists`(GET)、`/count`(GET)、`/deleteById`(GET)、`/delete`(GET)、`/deleteAllInBatch`(GET)、`/findAllByCreateTimeDesc`(GET)、`/updateStatusByJpql`(GET)、`/persist`(GET)、`/merge`(GET)、`/remove`(GET)、`/find`(GET)、`/criteriaUpdate`(GET)、`/criteriaDelete`(GET)、`/specification`(GET)、`/example`(GET)、`/findWithLock`(GET)

部分写端点用 GET 触发（源码即如此），上文按注解原样登记。

## 构建命令

parent 为 `spring-boot-starter-parent` 2.6.3，`java.version=1.8`；根 pom 聚合本模块。按根 README：

```bash
# 仓库根目录聚合编译
mvn clean compile
# 仅本模块编译
mvn -o -f jpa-hibernate-demo/pom.xml clean compile
```

无额外 profile；`spring-boot-maven-plugin` 用于打包，排除 Lombok。

## 语料边界

- 依赖外部库/JAR：是。Spring Boot 2.6.3 / `spring-boot-starter-data-jpa` / MySQL Connector/J，
  另有 commons-lang3、hutool-core 5.8.48、Lombok、validation。**同 FQN 的 `Embedded.java` 不是外部
  JAR，而是本模块刻意内置的桩**（见「用途」），这是本模块的必要复现条件，不是构建残留。
- 静态预览不可 curl：上节 controller 是真实 HTTP 端点，运行应用后可访问；插件侧 HQL/JPQL 预览与
  `hbm.xml` / `pages` / `inline` 下的扫描语料走查在 IDEA 内完成，不能靠 curl 验证。
- 数据库：默认 MySQL `localhost:3306/jpa_demo`（root/root），脚本
  `src/main/resources/db/schema.sql` 按根 README 手工执行；`application.yml` 设 `ddl-auto: update`
  （源码注释说明仅演示环境使用）。`resources/hbm/`、`resources/inline/`、`resources/pages/` 下的 XML
  是插件扫描语料，去留由开发计划 M4 逐文件判定，本 README 不迁移也不改动它们。
- JDK：根 README 环境要求 JDK 1.8、Maven 3.6+（或 mvnd）；本模块不要求 JDK 6 toolchain。
- 同 FQN 桩一旦删除，T-Embedded G1 语料失效；`org.springframework.data.relational.core.mapping.Embedded`
  为白名单，禁止按包命名规范「修正」。
