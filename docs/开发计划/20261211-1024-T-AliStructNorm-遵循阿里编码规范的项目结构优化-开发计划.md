# 遵循阿里编码规范的项目结构优化-开发计划

- **日期**：2026-12-11 10:24（UTC+8）
- **基线**：demo 仓 `76adeb59`（2026-12-10，master，工作区干净）
- **目标**：在不破坏任何语料可复现性的前提下，统一模块坐标、包命名、资源分层与文档落点；**本轮只产出计划与索引，不改代码、不改构建配置**。
- **范围**：仅本仓目录结构与文档；不动插件仓；不动两个生成器语料模块的语义。
- **依据**：《阿里巴巴 Java 开发手册》工程结构 / 包命名 / 分层规约，结合本仓 `docs/文档命名规范-说明文档.md` 的项目约定。
- **脱敏**：本计划不引用真实项目名、包名、类名与表名，沿用仓内既有 `cn.song.*` / `com.corp.*`。

---

## 一、现状盘点（2026-12-11 实测读数）

| # | 现象 | 证据（可复现命令 / 路径） | 归类 | 治理风险 |
|---|---|---|---|---|
| 1 | 聚合边界不清 | 根 `pom.xml` 有 25 个 `<module>`；另有 5 个带 pom 的目录游离：`agent-premain-hostile-loader-repro/`、`cust-big-demo/`、`jdk21-premain-crash-demo/`、`mp-big-demo/`、`mpsv-walk-proj/` | 真实漂移 | 低 |
| 2 | 目录名 ≠ 坐标 | `mpsv-walk-proj/pom.xml` 的 artifactId 为 `mpsv-walk-probe`（30 个带 pom 模块中唯一不一致） | 真实漂移 | 低 |
| 3 | 后缀与缩写风格混用 | `demo` / `lib` / `proj` / `repro` 并存；`mybatis-plus-*` 与 `mp-*`、`mpsv-*` 并存；`ibatis2-demo`、`jdk16-demo` 数字前缀 | 口径不一 | 低（只统一登记口径，不批量改名） |
| 4 | 顶级包缺组织域反写 | 排除两个生成语料模块后：`cn` 329 / `com` 40 / `probe` 8 / `demo` 2 / `org` 1。违规位：`mpsv-walk-proj/src/main/java/probe/`（8 文件）、`jdk21-premain-crash-demo/src/main/java/demo/`（2 文件） | 真实漂移 | 中（外部引用需同步） |
| 5 | 刻意桩包，禁止盲改 | `jpa-hibernate-demo/src/main/java/org/springframework/data/relational/core/mapping/Embedded.java`（既有计划明确定义的同 FQN 桩）；`agent-premain-hostile-loader-repro/src/main/java/com/mysql/cj/jdbc/StatementImpl.java`（仿驱动栈） | **有意设计，白名单** | 高（误改＝语料失效） |
| 6 | 生成语料不可手改 | `cust-big-demo` 16,804 个 java、`mp-big-demo` 7,557 个 java，合计占全仓源码约 99%；由 `tools/gen_big_module.py` 确定性生成 | **有意设计，生成器管理** | 高（手改无法回放） |
| 7 | 验收夹具 / 产物混入运行期资源 | `jpa-hibernate-demo/src/main/resources/{pages,inline,hbm}/*.xml`、`mybatis-plus-join-demo/src/main/resources/sql-reverse/README.md`、`shadow-entity-demo/src/main/resources/lib/*.jar`（2 个） | 待逐项判定 | 中（可能影响插件扫描语料） |
| 8 | 文档落点与命名不统一 | `docs/` 仅 `调研报告/`、`复现用例/`、`开发计划/`；盘点时 `docs/索引/` 不存在（M0 已新建）；5 个 md 缺 `HHMM` 段（1 份开发计划 + 4 份复现用例） | 真实漂移 | 低 |
| 9 | 根 README 过载且含失效引用 | `README.md` 50,070 字节 / 439 行；`:35` 引用不存在的 `tools/check_corpus.py` 与 `tools/mpbgen/`（`tools/` 实际只有 `gen_big_module.py`）；`:143` 引用不存在的 `docs/开发计划/20261107-0901-T-GoldenDbDialect-*`，共 3 处失效路径文本（Markdown 链接本身无断链） | 真实漂移 | 低 |
| 10 | 测试目录覆盖 | 30 个带 pom 模块中仅 `jdk16-demo`、`mybatis-plus-demo` 有 `src/test`；不因此判定为缺陷，登记现状 | 现状登记 | — |

> 归类说明：「真实漂移」需要治理；「有意设计 / 生成器管理」只登记白名单与来源，不做"规范化"删除。

---

## 二、目标结构与规约

1. **模块坐标**：目录名与 artifactId 严格一致，全小写 + 连字符；语义完整优先于缩写。已存在的缩写名不批量改名，只统一登记口径；新增模块必须遵守。
2. **构建分层**：
   - Tier A（根 pom 聚合，现状 25 个）：日常语料，受根 `mvnd compile` 门禁约束；
   - Tier B（独立复现，现状 5 个）：依赖特殊 JDK / agent / 大内存 / 独立坐标，**默认不进根聚合**，但必须在模块登记表中写明用途与单独构建命令。
3. **包命名**：业务源码使用组织域反写 `cn.song.<模块>.*`；全小写、单数、点分隔，不使用下划线与驼峰。桩包、仿驱动包进白名单，注释标明用途，禁止重命名。
4. **资源分层**：运行期必需资源留 `src/main/resources`；验收夹具 / 说明文档归 `docs/复现用例/` 或 `src/test/resources`；构建产物 jar 不入库，若属复现必需则登记白名单并记录再生成命令。
5. **文档落点**：类型化目录 + `YYYYMMDD-HHMM-T-功能名-类型.md`；索引统一放 `docs/索引/`，条目数必须与目录内文件数一致。

### 2.6 目标态目录树（M0~M6 完成后的样子）

> 示意树，用于对齐"优化后长什么样"。既有模块名不批量改名（见 §二.1），只为新增模块确立骨架；标注「判定」的条目在 M4 逐文件定去留。

```text
visualizer-demo/
├── README.md                          # 总览 + 快速开始，≤20 KB（场景清单/版本墙/事故说明已迁出）
├── pom.xml                            # Tier A 聚合，25 个 <module>，不含 Tier B
├── docs/
│   ├── 索引/
│   │   ├── 开发计划.md                # 条目数 = 开发计划目录内文件数
│   │   ├── 场景清单.md                # 原 README 场景表迁入
│   │   └── 模块登记表.md              # M1 产出：30 模块 Tier / 坐标 / 用途 / 构建命令
│   ├── 开发计划/
│   │   └── 20261211-1024-T-AliStructNorm-…-开发计划.md
│   ├── 复现用例/
│   │   └── YYYYMMDD-HHMM-T-xxx-…-复现用例.md
│   ├── 调研报告/
│   │   ├── YYYYMMDD-HHMM-…-调研报告.md
│   │   └── 版本墙.md                  # 原 README 版本墙迁入
│   ├── 事故报告/                      # 新建：根目录 INCIDENT-REPORT-* 迁入
│   │   ├── INCIDENT-REPORT-20260928-checkout-loss.md
│   │   └── INCIDENT-REPORT-20261130-alma-hang.md
│   └── 文档命名规范-说明文档.md
├── tools/
│   └── gen_big_module.py              # 两个大语料模块的唯一生成器，零手工改动
├── groups/                            # M8 逻辑分层：只加聚合入口，不移动模块目录
│   ├── pom.xml                        # 总入口，聚合 5 个分组；不挂进根 pom 的 <modules>
│   ├── orm/pom.xml                    # 6 个：MP 主线 + Kotlin / 自研 Wrapper / 其它 ORM
│   ├── jpa/pom.xml                    # 9 个：Hibernate / 嵌入列 / JAR 态继承 / 影子实体
│   ├── legacy/pom.xml                 # 4 个：原生 MyBatis / iBatis 2.x / JDK 1.6
│   ├── runtime/pom.xml                # 4 个：方言 / 分片日志 / 并行捕获
│   └── framework/pom.xml              # 2 个：帧过滤前缀 JAR / 目录双态
│
├── 【Tier A · 根 pom 聚合，25 个，受 mvnd compile 门禁】
│   ├── 主语料宿主
│   │   ├── mybatis-plus-demo/         # 含 src/test
│   │   ├── mybatis-plus-join-demo/    # sql-reverse/*.sql 留作语料，其 README.md 迁 docs/复现用例/
│   │   ├── mybatis-plus-kotlin-demo/
│   │   ├── custom-wrapper-demo/
│   │   ├── multi-orm-demo/
│   │   ├── native-mybatis-demo/
│   │   ├── oracle-demo/
│   │   ├── shardingsphere-h2-demo/
│   │   ├── gauss-multi-module-a/
│   │   ├── gauss-multi-module-b/
│   │   ├── ibatis2-demo/
│   │   ├── ibatis-callsite-demo/
│   │   └── code-naming-embedded-demo/
│   ├── JPA 与影子实体族
│   │   ├── jpa-hibernate-demo/        # resources/{pages,inline,hbm} 判定后定去留
│   │   ├── jpa-embedded-prefix-demo/
│   │   ├── jpa-jar-base-lib/
│   │   ├── jpa-jar-src-parent/
│   │   ├── jpa-jar-model-lib/
│   │   ├── jpa-jar-model-demo/
│   │   ├── shadow-entity-lib/
│   │   └── shadow-entity-demo/        # resources/lib/*.jar 白名单 + 再生成命令
│   ├── 自研封装与 JAR 夹具
│   │   ├── selfdev-shared-lib/
│   │   ├── selfdev-framework-demo/
│   │   └── mp-jar-model-lib/
│   └── 版本专项
│       └── jdk16-demo/                # 需 toolchains version=1.6
│
└── 【Tier B · 独立复现，5 个，不进根聚合，登记单独构建命令】
    ├── mpsv-walk-proj/                # artifactId 改为 mpsv-walk-proj（M2，目录不变）
    │   └── src/main/java/cn/song/mpsvwalk/          # 原 probe/，8 文件迁入（M3）
    ├── jdk21-premain-crash-demo/      # 需 JDK 21
    │   └── src/main/java/cn/song/jdk21repro/        # 原 demo/，2 文件迁入（M3）
    ├── agent-premain-hostile-loader-repro/
    │   └── src/main/java/com/mysql/cj/jdbc/         # 白名单：仿驱动栈，禁止迁移
    ├── cust-big-demo/                 # 16,804 java，生成器管理
    └── mp-big-demo/                   # 7,557 java，生成器管理
```

**统一模块骨架**（新增模块必须遵守，存量模块按 M2/M3 逐步对齐）：

```text
<module>/
├── README.md                          # 用途 / 端点 / 构建命令 / 语料边界
├── pom.xml                            # 目录名 == artifactId，全小写 + 连字符
├── src/main/java/cn/song/<module>/
│   ├── controller/
│   ├── service/  +  service/impl/
│   ├── mapper/
│   ├── entity/
│   └── config/
├── src/main/resources/
│   ├── application*.yml
│   ├── db/schema.sql
│   └── mapper/*.xml                   # 仅运行期必需；夹具迁 docs/复现用例/ 或 src/test/resources/
└── src/test/java/cn/song/<module>/    # 按需，不强制全量补齐
```

**白名单 / 例外**（结构规范不适用，必须带注释说明用途）：

- `jpa-hibernate-demo/src/main/java/org/springframework/data/relational/core/mapping/Embedded.java` —— 同 FQN 桩注解
- `agent-premain-hostile-loader-repro/src/main/java/com/mysql/cj/jdbc/StatementImpl.java` —— 仿驱动栈帧
- `jpa-hibernate-demo/src/main/resources/{pages,inline,hbm}/*.xml` —— 插件扫描语料，M4 判定
- `shadow-entity-demo/src/main/resources/lib/*.jar` —— 复现必需产物，登记来源与再生成命令

---

## 三、里程碑（每步 1 次本地提交，不 push / 不 merge）

| 步 | 内容 | 门禁 |
|---|---|---|
| M0 | 本计划 + 新建 `docs/索引/开发计划.md`（登记既有 7 份与本份，共 8 份） | `git status` 仅 2 个新增文件 |
| M1 | 新建 `docs/索引/模块登记表.md`（结构见 §2.6）：30 个模块的 Tier、目录、坐标、用途、README 有无、构建命令；把 3 处失效路径引用 / 5 处文件名 / 6 处缺 README 逐条登记。**不移动任何文件** | 登记表覆盖 30/30 模块；每条问题有路径 |
| M2 | `mpsv-walk-proj/pom.xml` 的 artifactId 改为 `mpsv-walk-proj`（取目录名为准，零链接破坏）；Tier B 是否入根 pom 的决策写入登记表（默认不入） | 目录名=坐标 30/30；根 `mvnd compile` BUILD SUCCESS |
| M3 | `probe` 8 文件 + `demo` 2 文件用 IDE 重构迁至 `cn.song.<模块>`；同步 `jdk21-premain-crash-demo/run.ps1`、`ibatis2-demo/README.md` 等外部引用；白名单 2 处不动 | 全仓 `package (probe\|demo)\.` = 0（白名单除外）；受影响模块编译绿 |
| M4 | 资源逐项判定表：对 §一.7 每个文件给出「运行期必需 / 验收夹具 / 构建产物」结论与理由，只迁移判定为夹具的项；jar 产物改为登记白名单 + 再生成命令 | 判定表条目数 = 实测文件数；迁移后相关模块编译绿；既有端点清单不减少 |
| M5 | README 治理：场景清单迁 `docs/索引/场景清单.md`、版本墙迁 `docs/调研报告/`、事故说明迁新建 `docs/事故报告/`；修 `:35`、`:143` 两行共 3 处失效路径引用；5 个 md 按原日期补 `HHMM` 段 | README ≤ 20,000 字节；失效路径引用 0、Markdown 本地断链 0；文档命名合规 15/15 |
| M6 | 为 6 个无 README 模块补最小 README（用途 / 端点 / 构建命令 / 语料边界） | 30/30 模块有 README |
| M7 | 全仓回归 + 索引一致性核对，提交 | 根 `mvnd compile` BUILD SUCCESS；`docs/开发计划/*.md` 数量 = 索引条目数 |
| M8 | 逻辑分层：新增 `groups/` 下 5 个分组聚合 POM + 总入口，不动模块目录；模块登记表补分组映射，README 补按族构建说明 | `mvn -f groups/pom.xml validate` reactor 31 项 BUILD SUCCESS；`mvn -f groups/framework/pom.xml compile` exit 0 且只构建本族；根 pom 的 `<module>` 仍为 25 个 |

---

## 四、验收标准（可量化）

1. 30/30 带 pom 模块在 `docs/索引/模块登记表.md` 中可查；目录名 = artifactId 达成 30/30。
2. 根 `mvnd compile` BUILD SUCCESS，与基线 `76adeb59` 一致；Tier B 5 模块单独构建命令写明，环境具备时逐个验证，不具备的逐项标注「环境受限未验证」。
3. 违规顶级包 `probe` / `demo` 计数为 0；白名单 2 处例外且有注释说明。
4. 需日期前缀的文档命名合规 15/15（调研报告 2 + 复现用例 5 + 开发计划 8；`docs/索引/` 与无日期前缀的归档文档不计入）；失效路径引用 0、Markdown 本地断链 0；`docs/索引/开发计划.md` 存在且条目数 = 计划文件数（8）。
5. README 体积 ≤ 20 KB。
6. 语料语义零回归：既有端点清单（35 项）路径不变；`cust-big-demo` 与 `mp-big-demo` 的 `git diff --stat` 为 0 行改动。
7. M8 分组门禁：`mvn -f groups/pom.xml validate` reactor 31 项 BUILD SUCCESS；按族构建只含本族模块（framework 组实测 3 项，exit 0）；根 pom 的 `<module>` 数量保持 25，模块目录零移动。

---

## 五、风险与约束

- **硬红线**：merge / push / tag 前必须本人明确同意；默认只做本地提交；未经要求不改代码或配置。
- **生成语料**：24,361 个 java 由生成器管理，本计划不碰；若确需改名，须另立计划改生成器模板并验证同 seed 重放零 diff。
- **桩包白名单**：`org.springframework.data.relational.*` 桩与 `com.mysql.cj.jdbc.StatementImpl` 是有意复现条件，禁止"规范化"迁移。
- **资源迁移**：`pages/` `inline/` `hbm/` 是插件扫描语料，M4 必须先判定后迁移，不得按目录名盲移；迁移前后端点清单做差集。
- **JDK 门禁**：`jdk16-demo` 需 toolchains `version=1.6` 实体，`jdk21-premain-crash-demo` 需 JDK 21；环境缺失时记为「环境受限未验证」，不冒充通过。
- **明确不做**：28 个模块全量补单测；插件仓改动；大语料重新生成；模块后缀大规模改名（收益低、链接破坏面大）。

---

## 六、脱敏

不涉及真实项目名称、机构名称、业务表名与字段名；桩包沿用既有 `cn.song.*` / `com.corp.*` 口径；事故说明归档只搬已有文本，不引入外部信息。

## 七、实施记录

- 2026-12-11 10:24 计划落笔；先提交计划（`ec67d79d`），再建集成分支 `integration/struct-ali-align`。
- 2026-12-11 10:36~10:46 六条 lane 并行实施，均本地提交、零 push / merge / tag：

| lane | 提交 | 结果 |
|---|---|---|
| registry | `c14ae2af` | 新增 `docs/索引/模块登记表.md`，30/30 模块登记，问题 14 条（3 失效引用 + 5 文件名 + 6 缺 README） |
| coord | `5a454dd9` | `mpsv-walk-proj` artifactId 改为与目录一致；Tier B 不入根 pom 的决策写入该模块 README |
| package | `36fabdd0` | `probe` 8 + `demo` 2 文件迁入 `cn.song.mpsvwalk` / `cn.song.jdk21repro`，外部引用同步；白名单 2 处未动 |
| resource | `f92a0ca6` | 判定表 17 条（实测 6 XML + 1 README + 8 SQL + 2 JAR），仅迁 1 个说明文档；语料 SQL 与 jar 留原地 |
| docs | `40e6bd54` | 根 README 50,070 → 18,139 字节；场景清单/版本墙/事故报告归位；7 个文件改名；索引同步 |
| readme | `dd5d49b0` | 6 个模块补 README；README 覆盖 30/30；桩注解在 README 中登记为白名单 |

- 2026-12-11 10:47 六条 lane 以 `--no-ff` 顺序并入集成分支，六次合并全部零冲突。
- 收口补修（集成分支提交）：`BigMapper.xml` 的 namespace/type 从 `probe.perf.*` 改到 `cn.song.mpsvwalk.perf.*`（M3 受"不改资源"约束留下的尾部）；`mpsv-walk-proj/pom.xml` 的 groupId 从 `probe` 改到 `cn.song`（与根 pom 组织域一致）。
- **已知残留**：`mp-big-demo/README.md` 中 13 处 `tools/mpbgen/` 路径引用在当前快照无对应目录（生成器实际为 `tools/gen_big_module.py`），属生成语料模块的既有文档，本轮未改；根 README 范围内失效引用已为 0。开发计划 §一.2 中出现的旧坐标 `mpsv-walk-probe` 是基线历史记录，不是活引用。
- **环境受限未验证**：根聚合 `mvn -q compile` 在 420 秒超时退出（exit 124，无错误输出），**不能记为通过**；改为分模块验证：`mpsv-walk-proj` 收口后 `mvn -q -f …/pom.xml compile` exit 0，`mybatis-plus-join-demo` lane 内 exit 0，`jdk21-premain-crash-demo` 以 JDK 24 + `MAVEN_SKIP_RC=1` exit 0。Tier B 5 模块的完整构建未全量执行（本机缺 JDK 21 / PowerShell / SQL Server 容器）；`jdk16-demo` 需 toolchains `version=1.6`，未在本机验证。
- 2026-12-11 11:20 M8 落地：新增 `groups/{pom.xml,orm,jpa,legacy,runtime,framework}/pom.xml` 共 6 个纯聚合 POM，25 个模块按 6/9/4/4/2 分片且目录零移动；`groups/pom.xml` 刻意不挂进根 pom，避免同一工程声明两次。实测 `mvn -f groups/pom.xml validate` reactor 31 项 BUILD SUCCESS；`mvn -f groups/framework/pom.xml compile` exit 0 且只含 2 模块 + 1 分组 POM。登记表 §四补分组映射，README 补按族构建说明。
