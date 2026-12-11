# demo 仓物理 Maven 分层-开发计划

- **日期**：2026-12-11 16:15（UTC+8）
- **基线**：集成分支 `integration/struct-ali-align` `e95f9f8`（结构治理 M1~M8 + stress-test 收编）
- **目标**：把 25 个 Tier A 模块从仓库根层物理移入 5 个族目录（orm/jpa/legacy/runtime/framework），5 个 Tier B 游离工程移入 `repro/`；删除 `groups/`（分组聚合 POM 由各族目录自带的 pom 取代）。
- **范围**：目录布局 + 全部路径引用同步；**不改任何语料源码、pom 依赖/属性、资源内容**。
- **用户拍板**：2026-12-11 16:15「改」——在看过分层的目录树预览后明确要求执行。
- **不做**：不合并到 master、不 push（除非另行点头）；不重新生成大语料；不改包结构。

---

## 一、目标布局

```text
visualizer-demo/
├── pom.xml                    # 5 个 <module>：orm / jpa / legacy / runtime / framework
├── orm/          pom + 6 模块   # mybatis-plus{,-join,-kotlin}-demo, custom-wrapper-demo, mp-jar-model-lib, multi-orm-demo
├── jpa/          pom + 9 模块   # jpa-hibernate-demo, jpa-embedded-prefix-demo, jpa-jar-*, shadow-entity-*, code-naming-embedded-demo
├── legacy/       pom + 4 模块   # native-mybatis-demo, ibatis2-demo, ibatis-callsite-demo, jdk16-demo
├── runtime/      pom + 4 模块   # oracle-demo, shardingsphere-h2-demo, gauss-multi-module-{a,b}
├── framework/    pom + 2 模块   # selfdev-shared-lib, selfdev-framework-demo
├── repro/        5 个独立工程   # agent-premain-*, cust-big-demo, jdk21-premain-crash-demo, mp-big-demo, mpsv-walk-proj
├── docs/ · tools/ · stress-test/
└── （groups/ 删除）
```

各族 pom 为纯聚合：继承原 `groups/<族>/pom.xml` 的内容，`<module>` 从 `../../x` 改为 `x`。根 pom 的 `<module>` 从 25 个模块名改为 5 个族目录名。

## 二、影响面（实测盘点）

| # | 引用类型 | 位置 / 读数 | 处理 |
|---|---|---|---|
| 1 | 根 pom `<module>` | 25 行 | 替换为 5 行族目录 |
| 2 | groups/*/pom.xml `<module>` | 25 行 `../../x` | 随目录迁入各族，改为 `x`；`groups/pom.xml` 删除 |
| 3 | 根 README 相对链接 | 24 个 `](模块名)` | 加族前缀，如 `](orm/mybatis-plus-demo)`；命令行 `cd` 示例同步 |
| 4 | 模块 README 兄弟链接 | 8 处 `](../兄弟模块)` | 同族内保持 `../` 不变；跨族改为 `../../族/模块` |
| 5 | docs 文档裸路径 | 111 处（复现用例/开发计划/登记表） | 历史计划册保留原文不回改（基线事实）；复现用例与登记表按新路径更新 |
| 6 | `docs/索引/场景清单.md` | 2 处 `](../../selfdev-*)` | selfdev 两模块进 framework/，深度不变，`../../` 仍对；但落点改为 `../../framework/selfdev-*` |
| 7 | 生成器 `tools/gen_big_module.py` | `DEMO_ROOT / "cust-big-demo"` | 改为 `DEMO_ROOT / "repro" / "cust-big-demo"`；`LEGACY_DIR` 不变 |
| 8 | `mp-big-demo/README.md:7` | `](../cust-big-demo)` | 两模块同在 repro/，`../cust-big-demo` 不变 |
| 9 | Tier B README / run.ps1 | 写死 Windows 绝对路径 | 路径本就与仓库布局无关（指向插件仓/jar），不改 |
| 10 | `.gitignore` / `.zcodeignore` | `target/` 等通配 | 无路径依赖，不改 |

## 三、里程碑

| 步 | 内容 | 门禁 |
|---|---|---|
| M1 | `git mv` 25 个 Tier A 模块进 5 族目录；5 个 Tier B 进 `repro/`；`git mv groups/<族>/pom.xml` 到各族目录，`git rm groups/pom.xml` | `git status` 只见 R/D；30 个模块 pom 仍可解析 |
| M2 | 根 pom `<module>` 改 5 行；各族 pom `<module>` 去掉 `../../` | `mvn -f pom.xml validate` reactor 31 项 BUILD SUCCESS |
| M3 | 生成器路径改用 `repro/cust-big-demo`；根 README 24 链接 + cd 示例；模块 README 8 处兄弟链接；场景清单 2 处；登记表与复现用例路径 | 文档链接本地断链 0；生成器 `PROJECT_DIR` 指向新位置且不执行生成 |
| M4 | 收口：`docs/索引/模块登记表.md` 改为新路径口径；本计划回填实测 | 30/30 模块路径可解析；README ≤ 20 KB；根 pom 5 module + 各族 pom 模块数 6/9/4/4/2 |

## 四、验收标准

1. 根 `mvn -f pom.xml validate` BUILD SUCCESS（25 模块全部纳入 5 族）；各族 `mvn -f <族>/pom.xml validate` 独立 BUILD SUCCESS。
2. 30 个带 pom 模块路径与登记表 30/30 对齐；目录树与 §一一致；`groups/` 不存在。
3. 全仓 Markdown 本地链接断链 0；根 README 体积 ≤ 20,000 字节。
4. 语料零改动：18,804 个生成 java 的 `git diff --stat` 为 0；BigMapper.xml、桩包、jar 产物路径随目录整体迁移但内容不变。
5. 生成器 `PROJECT_DIR` = `<root>/repro/cust-big-demo`（只核路径常量，不执行生成）。

## 五、风险与约束

- **生成器绝不能跑**：`tools/gen_big_module.py` 无 `--help` 分支，误跑会重写语料；M3 只改路径常量，用静态 grep 验证，不执行。
- **历史计划不回改**：`docs/开发计划/` 里旧路径是基线事实，保留原文；只更新现行文档（README / 复现用例 / 登记表）。
- **硬红线**：merge / push / tag 前本人确认；本轮只做本地提交。
- **回退**：全程 `git mv`，任一门禁失败可 `git reset --hard HEAD` 回到 `e95f9f8`。

## 六、实施记录

- 2026-12-11 16:15 计划落笔（`1cd2cac6`）；用户拍板物理分层后开写。
- M1：30 个模块 `git mv` 入 5 族 + `repro/`，`groups/*/pom.xml` 迁到各族、`groups/pom.xml` 删除；28821 个文件整体重命名，零内容改动。
- M2：根 pom `<module>` 25→5；各族 pom `<module>` 从 `../../x` 改为 `x`；根 reactor `mvn -f pom.xml validate` 31 项 BUILD SUCCESS。
- M3：生成器 `PROJECT_DIR` 改为 `<root>/repro/cust-big-demo`（只核常量不执行）；根 README 24 链接 + cd 示例、模块 README 兄弟链接、场景清单、登记表、复现用例路径全部同步。
- M4：5 个族 pom 独立 `validate` 均 exit 0；全仓 Markdown 本地断链 0（示意计划册除外）；生成语料内容零改动；README 19,094 字节 ≤20 KB；`groups/` 引用清零。
- 提交：M1~M4 合并为一次本地提交（目录整体重命名 + 引用同步）。未 merge / 未 push。
