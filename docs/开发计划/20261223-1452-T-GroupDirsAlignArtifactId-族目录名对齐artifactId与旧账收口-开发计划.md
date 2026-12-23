# 族目录名对齐 artifactId 与旧账收口-开发计划

- **日期**：2026-12-23 14:52（UTC+8）
- **基线**：master `da594ae0`（工作区干净）
- **来源**：2026-12-23 14:40 用户看 IDEA 项目树提出「将目录名改成模块名是不是更合适一些」→ 14:45「artifactId 的名字我认为比较好呀」→ 14:49「立项 改」并确认「目录改成 artifactId 名」→ 14:49「旧账也做」。
- **目标**：5 个族聚合目录与各自 Maven `artifactId` 同名；同步现行路径引用；顺带收口 2026-12-11 物理分层遗留的两处旧账。
- **范围**：目录重命名 + 路径引用同步 + 5 个族 pom `<description>` 订正 + 根层 `native-mybatis-demo/` 残留归位；**不改任何语料源码、pom 依赖/属性、资源内容**。
- **不做**：不 merge / 不 push / 不打 tag（硬红线，默认只做本地提交）；不回改历史开发计划中的旧路径（沿用 `20261211-1615-T-PhysicalMavenGroups` §五「历史计划不回改」口径）；不重生成大语料。

---

## 一、目标布局

| 原目录 | 新目录（= artifactId） | 族 pom `<name>` | 子模块数 |
|---|---|---|---|
| `mybatis-visualizer-group-orm/` | `mybatis-visualizer-group-orm/` | `group-orm` | 6 |
| `mybatis-visualizer-group-jpa/` | `mybatis-visualizer-group-jpa/` | `group-jpa` | 9 |
| `mybatis-visualizer-group-legacy/` | `mybatis-visualizer-group-legacy/` | `group-legacy` | 4 |
| `mybatis-visualizer-group-runtime/` | `mybatis-visualizer-group-runtime/` | `group-runtime` | 4 |
| `mybatis-visualizer-group-framework/` | `mybatis-visualizer-group-framework/` | `group-framework` | 2 |

根 `pom.xml` 的 5 个 `<module>` 同步改为新目录名；各族 pom 的 `<module>` 为同级相对路径，内容不变。

## 二、旧账收口

1. **族 pom `<description>` 过时**：5 个族 pom 均写着「纯聚合，模块目录仍在仓库根层」，2026-12-11 物理分层后已不成立，且该文本会被 IDEA 直接显示在 Project 树中。改为「<族>语料分片；纯聚合」。
2. **根层 `native-mybatis-demo/` 残留**：根层仅存 6 个文件（`src/main/resources/mapper/selectkey/` 下 5 个 DTD 合法位 XML + `README.md`），无 `pom.xml`，未进任何聚合；`mybatis-visualizer-group-legacy/native-mybatis-demo/README.md:29` 已把该目录写作模块内 `src/main/resources/mapper/selectkey/`，属分层时漏迁。用 `git mv` 归位到 `mybatis-visualizer-group-legacy/native-mybatis-demo/src/main/resources/mapper/selectkey/`（无同名冲突），并同步 `selectkey/README.md` 内 5 处打开路径。

## 三、影响面（实测盘点）

| # | 引用类型 | 位置 / 读数 | 处理 |
|---|---|---|---|
| 1 | 根 pom `<module>` | 5 行 | `mybatis-visualizer-group-orm/jpa/legacy/runtime/framework` → 5 个 `mybatis-visualizer-group-*` |
| 2 | 族 pom `<description>` | 5 行 | 删「，模块目录仍在仓库根层」 |
| 3 | 根 `README.md` | 25 行路径引用 | 族前缀替换；「分组构建（物理分层）」小节同步命令与目录树说明，路径示例保持 ≤ 20 KB |
| 4 | `docs/索引/模块登记表.md` | 31 行 | 目录列与命令列同步 |
| 5 | `docs/索引/场景清单.md` | 7 行 | 同步 |
| 6 | `docs/复现用例/` 4 份 | 12 行 | 同步现行用例路径 |
| 7 | 3 份模块 README | 9 行 | `mybatis-visualizer-group-jpa/jpa-hibernate-demo/README.md`、`.../code-naming-embedded-demo/README.md`、`repro/mp-big-demo/README.md` |
| 8 | `selectkey/README.md` | 5 行 | 归位后打开路径改新目录 |
| 9 | 历史开发计划 4 份 | 18 行 | **保留原文不回改**（基线事实） |
| 10 | Java 源码 | 55 行匹配 | 全为 HTTP `@RequestMapping("/jpa/...")` / `"/orm/..."` 与插件仓相对路径，**非本仓目录路径，零改动** |
| 11 | `.idea/`（未跟踪） | 37 处路径 | `encodings.xml` 29、`compiler.xml` 3、`workspace.xml` 4、`mp-sql-visualizer-datasource.xml` 1；本地同步以免 IDEA 运行配置失效 |

## 四、里程碑

| 步 | 内容 | 门禁 |
|---|---|---|
| M1 | `git mv` 5 个族目录 + 根层 `native-mybatis-demo/src` 归位 | `git status` 只见 R/D；30 个模块 pom 仍可解析 |
| M2 | 根 pom `<module>` 5 行 + 5 个族 pom `<description>` | `mvn -f pom.xml validate` reactor 31 项 BUILD SUCCESS；各族 `validate` exit 0 |
| M3 | 现行文档路径同步（README / 索引 / 复现用例 / 模块 README / selectkey README） | 现行文档本地断链 0；根 README ≤ 20 KB；历史计划 18 行保持原样 |
| M4 | 本地 `.idea/` 路径同步 + 回填本计划实施记录 + 本地提交 | 旧族目录 `mybatis-visualizer-group-orm/ mybatis-visualizer-group-jpa/ mybatis-visualizer-group-legacy/ mybatis-visualizer-group-runtime/ mybatis-visualizer-group-framework/` 在版本库路径清零 |

## 五、验收标准

1. 根 `mvn -f pom.xml validate` BUILD SUCCESS（25 模块纳入 5 族）；5 个族 pom 独立 `validate` exit 0。
2. 5 个族目录名与各自 artifactId 逐字一致；根层不再有 `native-mybatis-demo/`，`selectkey/` 6 文件归位到 `legacy` 模块内。
3. 现行文档本地链接断链 0；5 个族 pom `<description>` 不再含「模块目录仍在仓库根层」。
4. 语料零改动：除路径移动与文档路径文本外，Java / XML / 配置内容 `git diff` 为 0。
5. 未 merge / 未 push / 未打 tag。

## 六、风险与约束

- **生成器绝不能跑**：`tools/gen_big_module.py` 无 `--help` 分支，误跑会重写语料；本轮不触碰。
- **历史计划不回改**：`docs/开发计划/` 旧路径是基线事实（沿用分层计划 §五）。
- **IDEA 本地配置**：`.idea/` 未纳入版本库，重导入 Maven 也会自动刷新；仍手动同步以免当前会话运行配置失效。
- **硬红线**：merge / push / tag 前本人确认；本轮合流与 push 已获明确点头，未打 tag。

## 七、实施记录

- 2026-12-23 14:52 计划落笔并登记 `docs/索引/开发计划.md`（顺带补登 12-11 遗漏的 2 份计划，使索引条目与目录文件数一致）。
- M1：5 个族目录 `git mv` 对齐 artifactId；`orm` 目录因 IDEA Maven server 占用句柄，改为逐子模块 `git mv` + 清理未跟踪 `.openidea` / 空 `target`，git 识别结果等价。根层 `native-mybatis-demo/` 的 6 个 selectkey 文件归位到 `mybatis-visualizer-group-legacy/native-mybatis-demo/src/main/resources/mapper/selectkey/`，根层目录删除。
- M2：根 pom `<module>` 5 行同步；5 个族 pom `<description>` 删「，模块目录仍在仓库根层」。`mvnd -f pom.xml validate` 31 reactor 工程 BUILD SUCCESS（0.996s）；5 个族 pom 独立 `validate` 均 exit 0。
- M3：现行文档路径同步（README 25 行、`docs/索引/模块登记表.md` 31 行、`docs/索引/场景清单.md` 2 行、复现用例 12 行、selectkey README 5 行）；历史开发计划 18 行按 §五 保留原文。现行文档本地链接 60 检查 / 0 断链；README 19,989 字节 ≤ 20,000。Java / XML 语料内容零改动。
- M4：本地 `.idea/` 34 处路径同步；回填实施记录；本地提交 `b4b5de63`。
- 合流 / 推送 / 清理（2026-12-23 14:59，用户明确点头）：`origin/master` 与 `github/master` 均停在基线 `da594ae0`，`b4b5de63` 干净快进合流；双端 `git push origin/github master` 均 `da594ae0..b4b5de63`；三端 HEAD 一致 `b4b5de63`。IDEA 关闭后删除残留空壳 `orm/mybatis-plus-demo/`（含未跟踪 `.openidea` 2 文件）与 `orm/`，旧族目录根层 0 残留。未打 tag。
- 遗留收口（2026-12-23 15:02，用户「遗留的也改掉」）：`docs/索引/模块登记表.md` §一 `artifactId` 列 30 行订正为各模块 pom 的项目级 artifactId（不含 `<parent>`，30/30 与 pom 一致）；同步订正表头 Tier A/B 口径与 §三登记说明（含指向本计划的链接）。
- 归位收口（2026-12-23 15:08，用户「做」）：`selfdev-jar-framework-lib`（12-14 `5f6501a5` 后补、未赶上 12-11 分层）物理移入 `mybatis-visualizer-group-framework/`，**依旧不列进根/族聚合 `<modules>`**，FR-0053 F1「JAR 态无源码」前提不变；同步订正自身 pom 与 `selfdev-framework-demo/pom.xml` 两处注释及 `mvnd -f` 命令路径。无剩余遗留。
