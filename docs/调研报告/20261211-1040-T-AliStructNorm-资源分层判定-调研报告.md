# 资源分层判定-调研报告

- **日期**：2026-12-11 10:40（UTC+8）
- **范围**：开发计划 `docs/开发计划/20261211-1024-T-AliStructNorm-遵循阿里编码规范的项目结构优化-开发计划.md` §一.7、§二.4、§2.6 白名单、§三 M4、§五「资源迁移」列出的资源
- **判定口径**：运行期必需 = 应用启动/业务调用直接读取；验收夹具 = 插件 IDE 走查或复现用例输入，不参与应用运行；构建产物 = 由源码构建生成但本用例需固定版本留档。
- **计数口径说明**：任务门禁写「14 个」，但其逐项列出的实测文件为 6 个 XML + 1 份 README + 8 个 SQL + 2 个 JAR = **17 个**；本报告按更具体的「每个文件给结论」要求逐文件列出 17 行，并在文末记录该数字冲突，未合并或省略任何文件。

## 一、逐文件判定表

| # | 文件 | 结论 | 处置 | 理由（证据） |
|---:|---|---|---|---|
| 1 | `jpa-hibernate-demo/src/main/resources/pages/user-data-value.xml` | 验收夹具 | 留原地，登记白名单 | 文件头自称「T-PagesHql 夹具 2」，`docs/复现用例/20261105-maintainPage-HQL识别-复现用例.md`「变体二」明确按该路径走 IDE 预览，应用代码未读取该 XML。 |
| 2 | `jpa-hibernate-demo/src/main/resources/pages/user-maintain-hql.xml` | 验收夹具 | 留原地，登记白名单 | 文件头自称「T-PagesHql 夹具」且复现用例「复现文件」直接引用该路径，属于 IDE 插件扫描语料而非 Spring Boot 运行期配置。 |
| 3 | `jpa-hibernate-demo/src/main/resources/inline/hq-widget.xml` | 验收夹具 | 留原地，登记白名单 | 文件注释标明「通用 XML 内嵌 HQL 载体语料（插件 T-XmlInlineSql/O-72）」，`20261010` 语料补齐计划 M3 明确要求加该文件喂 O-72。 |
| 4 | `jpa-hibernate-demo/src/main/resources/inline/jp-widget.xml` | 验收夹具 | 留原地，登记白名单 | 文件注释标明「通用 XML 内嵌 JPQL 载体语料（插件 T-XmlInlineSql/O-72）」，与 `hq-widget.xml` 构成命名参数对照，计划 M3 将其列为 O-72 语料。 |
| 5 | `jpa-hibernate-demo/src/main/resources/hbm/LegacyItem.hbm.xml` | 运行期必需 | 留原地，登记白名单（双重身份） | `jpa-hibernate-demo/src/main/resources/application.yml` 以 `spring.jpa.mapping-resources: hbm/LegacyItem.hbm.xml` 注册，`LegacyItemRepository` 与 `JpaFullCoverageServiceImpl` 的命名查询依赖它；同时是插件 HbmXmlEntityResolver 扫描语料。 |
| 6 | `jpa-hibernate-demo/src/main/resources/hbm/test.xml` | 验收夹具 | 留原地，登记白名单 | 根元素是异根 `RFListPage`，文件只在 `20261010` 计划中作为 O-72 兜底通道既有语料被点名，且仓库根目录 README 的 hbm 运行期条目只登记 `LegacyItem.hbm.xml`。 |
| 7 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/README.md` | 验收夹具（说明文档） | `git mv` 到 `docs/复现用例/20261010-1010-T-SqlToJavaPromote-sql-reverse语料清单-复现用例.md` | 内容是「SQL → Java 面板」的预期生成清单，`20261010` 计划 M2 称其为「预期生成形态清单文档」，不参与编译或运行，只服务人工走查。 |
| 8 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/01-groupby-having.sql` | 验收夹具 | 留原地 | 文件头注明 GROUP BY + HAVING 预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 9 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/02-distinct-forupdate.sql` | 验收夹具 | 留原地 | 文件头注明 DISTINCT + FOR UPDATE 预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 10 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/03-union.sql` | 验收夹具 | 留原地 | 文件头注明 UNION / UNION ALL 预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 11 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/04-apply-param.sql` | 验收夹具 | 留原地 | 文件头注明 `DATE_FORMAT` 参数化与降级预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 12 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/05-dialect-tolerant.sql` | 验收夹具 | 留原地 | 文件头注明方言宽容解析预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 13 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/06-join-multi-delete.sql` | 验收夹具 | 留原地 | 文件头注明 JOIN 双形态与多表 DELETE 预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 14 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/07-insert-null.sql` | 验收夹具 | 留原地 | 文件头注明 INSERT NULL → Java `null` 预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 15 | `mybatis-plus-join-demo/src/main/resources/sql-reverse/08-return-family.sql` | 验收夹具 | 留原地 | 文件头注明三种返回类型派生预期，计划 M2 明确将其列为 SQL → Java 面板的粘贴语料。 |
| 16 | `shadow-entity-demo/src/main/resources/lib/shadow-entity-lib-1.0.0.jar` | 构建产物 | 留原地，登记白名单 | 来源是 `shadow-entity-lib/target/` 的 Maven 主 JAR，`shadow-entity-demo/pom.xml` 以 system scope 的 `systemPath` 直接指向它；再生成命令：仓库根执行 `mvnd.cmd -pl shadow-entity-lib install -DskipTests`，再把新 JAR 从 `shadow-entity-lib/target/shadow-entity-lib-1.0.0.jar` 覆盖到本目录。 |
| 17 | `shadow-entity-demo/src/main/resources/lib/shadow-entity-lib-1.0.0-sources.jar` | 构建产物 | 留原地，登记白名单 | 来源是 `shadow-entity-lib` 的 `maven-source-plugin:jar-no-fork` 产物，用于 README 的「sources jar 附加」走查形态；再生成命令同上（`mvnd.cmd -pl shadow-entity-lib install -DskipTests`，从 `shadow-entity-lib/target/shadow-entity-lib-1.0.0-sources.jar` 覆盖过来），加 `-Dmaven.source.skip=true` 则刻意不产出。 |

## 二、迁移与白名单登记

### 2.1 实际迁移

仅迁移第 7 项说明文档，使用 `git mv` 保留历史：

```text
mybatis-plus-join-demo/src/main/resources/sql-reverse/README.md
  → docs/复现用例/20261010-1010-T-SqlToJavaPromote-sql-reverse语料清单-复现用例.md
```

`sql-reverse/01-*.sql` ~ `08-*.sql` 是面板粘贴语料，按计划 §2.6 与任务约束留在原地，文件名和内容不变。

### 2.2 留原地并登记白名单

| 白名单路径 | 登记理由 |
|---|---|
| `jpa-hibernate-demo/src/main/resources/pages/*.xml` | T-PagesHql / T-PagesHql 变体二的插件扫描语料；移出 `resources` 会改变 IDE 走查入口，开发计划 §2.6 与 §五明确不得盲迁。 |
| `jpa-hibernate-demo/src/main/resources/inline/*.xml` | T-XmlInlineSql/O-72 的 HQL/JPQL 内嵌语料，计划要求留在 `resources/inline/`。 |
| `jpa-hibernate-demo/src/main/resources/hbm/*.xml` | `LegacyItem.hbm.xml` 由 `application.yml` 注册，是运行期映射；`test.xml` 是异根 RFListPage 扫描语料，两者共同构成 hbm 白名单。 |
| `shadow-entity-demo/src/main/resources/lib/*.jar` | system scope 本地 JAR 与 sources JAR 是「非依赖场景」复现必需产物；来源为 `shadow-entity-lib` 构建输出，再生成命令见判定表第 16、17 项。 |

## 三、门禁核对

- **判定表条目数**：17（逐文件覆盖任务列出的全部文件）。任务括号中的「14 个」与实际逐项清单的 17 个不一致，未删减条目以规避冲突。
- **迁移后编译**：`mvn -q -f mybatis-plus-join-demo/pom.xml compile` 实测退出码 0（无错误输出），通过。
- **端点清单/语料核对**：端点清单位于 `selfdev-framework-demo/README.md`「端点清单（34 个用例 + 1 个索引）」，编号 1~34 加 `/selfdev/index` 共 35 项；`git diff --exit-code -- selfdev-framework-demo/README.md` 为空，8 个 SQL 语料 `git diff --exit-code -- mybatis-plus-join-demo/src/main/resources/sql-reverse` 为空，迁移前后差集均为空。本轮不改 java/pom/README 内容。
