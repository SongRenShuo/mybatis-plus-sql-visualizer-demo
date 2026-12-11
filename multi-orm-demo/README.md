# multi-orm-demo

## 用途

插件 M44「其它 ORM 第一批」识别器的专用语料模块，根 README 登记为端口 8085 / 库 `orm_demo`
（Boot 2.6.3 + JDK 1.8）。四家 ORM 共用 `orm_member` 表与同一 JPA 实体：

- Querydsl 5.0.0（javax 线）：Q 类表达式树 selectFrom/where/orderBy/fetch、BooleanBuilder、
  聚合 groupBy、JPAUpdateClause / JPADeleteClause（`QuerydslServiceImpl`）。
- MyBatis Dynamic SQL 1.5.2：SqlTable/SqlColumn 常量、SelectDSL/UpdateDSL/DeleteDSL、
  `render(SPRING_NAMED_PARAMETER)` 后经 `NamedParameterJdbcTemplate` 执行（`MdsServiceImpl`）。
- xbatis 1.10.9（原 mybatis-mp）：`QueryChain.of(mapper)` / `of(mapper, entityClass)`、
  `gte/lte`、`like(LikeMode, ...)`、`andNested` 嵌套组、UpdateChain/DeleteChain（`XbatisServiceImpl`）。
- Easy-Query 3.2.16：`easyEntityQuery.queryable(X.class).where(o -> o.xxx().eq(...))` proxy 链、
  语句块 lambda 多条件、insertable / updatable(entity)+setColumns / deletable（`EasyQueryServiceImpl`）。

根 README 记有落地勘误：easy-query 的 sql-processor 只监听 `@EntityProxy`、主键须
`@Column(primaryKey = true)`；生成物为 `entity/proxy/MemberEntityProxy`；xbatis count 须用
`of(mapper, entityClass)`；MDS 的 `:p1` 命名参数必须经 `NamedParameterJdbcTemplate` 执行。

## 端点清单

`MultiOrmController` 的类级前缀为 `/orm`，真实路径如下：

- Querydsl（`/orm` + 下列路径）：`/querydsl/byStatus`(GET)、`/querydsl/booleanBuilder`(GET)、`/querydsl/groupByCity`(GET)、`/querydsl/disable`(POST)、`/querydsl/deleteDisabled`(POST)
- MyBatis Dynamic SQL：`/mds/byStatus`(GET)、`/mds/disable`(POST)、`/mds/deleteDisabled`(POST)
- xbatis：`/xbatis/activeAdults`(GET)、`/xbatis/nested`(GET)、`/xbatis/countEnabled`(GET)、`/xbatis/disable`(POST)、`/xbatis/deleteDisabled`(POST)
- Easy-Query：`/easy/enabled`(GET)、`/easy/byCityAndAge`(GET)、`/easy/insert`(POST)、`/easy/disable`(POST)、`/easy/deleteDisabled`(POST)

## 构建命令

parent 为 `spring-boot-starter-parent` 2.6.3，`java.version=1.8`；根 pom 聚合本模块。按根 README：

```bash
# 仓库根目录聚合编译
mvn clean compile
# 仅本模块编译
mvn -o -f multi-orm-demo/pom.xml clean compile
```

pom 在 `annotationProcessorPaths` 中配置 Querydsl `querydsl-apt` 与 `javax.persistence-api`
（生成 Q 类），并含 `maven-compiler-plugin`；Easy-Query 的 `sql-springboot-starter` 作为依赖提供
注解处理器。无额外 profile；离线构建需上述依赖及传递依赖已在本地 `~/.m2`。

## 语料边界

- 依赖外部库/JAR：是。Querydsl、MyBatis Dynamic SQL、xbatis、Easy-Query 四套外部库均由 Maven
  依赖引入（版本属性见 pom）；Q 类与 Easy-Query proxy 是构建期注解处理器生成的源码，不入库。
- 静态预览不可 curl：上节 controller 是真实 HTTP 端点，运行后可访问；插件对四家 ORM 的识别/预览
  走查在 IDEA 内完成，代码解析类验收不能靠 curl 替代。
- 数据库：默认 MySQL `localhost:3306/orm_demo`（root/root），建表脚本
  `src/main/resources/db/schema.sql` 按根 README 手工执行，四家 ORM 共用 `orm_member` 表。
- 注解处理器约束：根 README 的落地勘误指出 Easy-Query 只监听 `@EntityProxy`、且不能与 Lombok 同轮处理，
  故本模块实体显式写 getter/setter；这些是源码现状，改动时需保留。
- JDK：根 README 环境要求 JDK 1.8、Maven 3.6+（或 mvnd）；本模块不要求 JDK 6/21 toolchain。
- 各端点返回读数待补：根 README 只列实现位置，未给出逐端点预期 SQL/输出；本 README 不补写未取证内容。
