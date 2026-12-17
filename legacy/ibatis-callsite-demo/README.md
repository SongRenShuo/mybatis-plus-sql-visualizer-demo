# ibatis-callsite-demo

「**调用处（上一层）预览 SQL 图标**」的人工验收语料：无注解实体 + 历史屎山写法，**零第三方依赖**（不引 iBatis / Spring / MyBatis）。

本模块不是可运行应用，也没有 `main`：验收面在 IDE 的编辑器左侧 gutter，不是控制台输出。
它只需要**能编译 + XML 合法**（见文末自检），价值全在「插件在这几行上该出什么图标」。

> 与同仓 [`ibatis2-demo`](../ibatis2-demo) 的分工：那边是 iBatis 2 语法覆盖（`#x#` 各种形态、动态标签、`parameterMap`），
> 有 iBatis jar、能离线渲染；这边只钉**一个交互能力**——调用行上该不该有图标。

## 场景

现场（脱敏后照抄）：业务类 `R2954AoImp` 调实体类 `R2954Entity` 的查询方法，实体方法体里落一条 iBatis 语句。

```
R2954AoImp#sOpGuideQry(Map)
  └─ r2954Entity.qryOpGuideModelByName(uInQModel)        ← 验收锚点：这一行应出「调用处」预览图标
       └─ R2954Entity#qryOpGuideModelByName(Map)
            └─ baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByName", in)
                 └─ sqlmap/OpGuideModel.xml: <sqlMap namespace="cQOpGuideModelByName@basemng"> / <select id="qOpGuideModelByName">
```

现场的关键特征（语料刻意保留，别「顺手续」）：

- 实体类**一个注解都没有**（不是 `@Entity`/`@Table`/`@Data`），基类 `BusiEntity` 是空的；
- `baseDao` 的静态类型就是 `protected Object`（iBatis 2 时代基类不引 DAO 类型，子类里就地转型）；
- 类名 `R2954Entity` / `R2954AoImp` 是现场单据编号与随机串，**没有任何命名规律**；
- 方法名与语句 id **没有词面关系**：`qryOpGuideModelByName` vs `qOpGuideModelByName`，还隔着 `@basemng`。

所以插件不能靠「类名像实体」「字段上有注解」「方法名能对上语句 id」来判——只能解析被调方法体、看里面那个首参字面量。

## 文件清单

| 文件 | 角色 |
|---|---|
| `src/main/java/com/demo/callsite/BusiEntity.java` | 空业务基类（对应现场「110 inheritors」的基类）；零注解、零字段 |
| `src/main/java/com/demo/callsite/LocalEntity.java` | `extends BusiEntity`；字段 `loginNo`/`opTime`/`opCode`/`loginAccept`/`updateType` + `protected Object baseDao`；内含最小 `LocalDao` 接口（仅为让 `queryForObject(...)` 能过 javac） |
| `src/main/java/com/demo/callsite/R2954Entity.java` | `extends LocalEntity`；**定义处**：`qryOpGuideModelByName(Map)` 体内 `baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByName", in)`；另有 `qryOpGuideModels(Map)` 体内两条不同 id 调用（**多候选语料**，见第 5 步） |
| `src/main/java/com/demo/callsite/R2954AoImp.java` | 调用方；**单候选锚点**在 `sOpGuideQry(Map)` 第 36 行 `r2954Entity.qryOpGuideModelByName(uInQModel)`；**多候选锚点**在 `sOpGuideQryMulti(Map)` 里 `r2954Entity.qryOpGuideModels(uInQModel)` |
| `src/main/resources/sqlmap/OpGuideModel.xml` | 语句端：`<sqlMap namespace="cQOpGuideModelByName@basemng">` + `<select id="qOpGuideModelByName">` + `<select id="qOpGuideModelByStatus">`（后者为多候选第二条） |
| `src/main/resources/sqlmap-config.xml` | iBatis 2 风格配置入口（`useStatementNamespaces="true"` + 一行 `<sqlMap resource>`）；纯语料，不会被解析 |
| `src/main/java/com/demo/callsite/BigCaller.java` | **性能复测语料**：单方法 800 个 `r2954Entity.qryOpGuideModelByName(in)` 调用点，专门用来读插件的 `[gutter-perf]` 行（见文末「性能复测」） |

Java 侧字面量与 XML 的 `namespace` / `id` **逐字符一致**（含 `@basemng`）：`cQOpGuideModelByName@basemng` + `.` + `qOpGuideModelByName`。

## 走查前置

1. 用 IDEA 打开**本模块自己的 `pom.xml`**（或根聚合 POM 也行——本模块没有跨模块依赖，不存在「依赖还原成兄弟模块 target/classes」的坑）。
2. 等索引建完；打开 `R2954AoImp.java`。
3. 确认 iBatis 相关总闸是开的：`Settings → Tools → SQL Visualizer →` 里 **gutter 图标总开关** 与 **iBatis 预览** 保持勾选（默认开启），图标分组里 `mapperXml` 组不要隐藏（默认可见）。
   - 插件对 iBatis 工程的判定是「根元素 / DTD / classpath 线上有 `SqlMapClient`」三选二，本模块命中前两条（`<sqlMap>` + iBatis 2.0 DTD），**不需要** iBatis jar。

## 验收步骤与预期

### 第 1 步：确认默认关闭时的基线（这是反向证据，别跳过）

打开设置：`Settings → Tools → SQL Visualizer →` 左侧分区 **「界面与操作」**（英文界面 `UI and Actions`）→ **「在调用处也显示预览图标（上一层）」**，确认它**默认未勾选**（不要勾）。

回到 `R2954AoImp.java` / `R2954Entity.java`，预期：

| 位置 | 预期 |
|---|---|
| `R2954AoImp.java` 第 36 行 `uOutQModel = r2954Entity.qryOpGuideModelByName(uInQModel);` | **没有**图标（调用行不出图标） |
| `R2954Entity.java` 里 `baseDao.queryForObject("cQOpGuideModelByName@basemng.qOpGuideModelByName", in)` 那一行 | **有** SQL 预览图标（定义处，不受本开关影响） |
| `sqlmap/OpGuideModel.xml` 的 `<select id="qOpGuideModelByName">` 行 | **有**图标（XML 语句行，不受本开关影响） |

定义处图标点开，SQL 内容与下面第 2 步写的一致——先记住它，后面用来证明「调用处的产物与定义处同源」。

### 第 2 步：打开开关

`Settings → Tools → SQL Visualizer →` 左侧分区 **「界面与操作」**（英文界面 `UI and Actions`）→ 勾选 **「在调用处也显示预览图标（上一层）」** → `Apply`（无需重启或重开文件）。

### 第 3 步：调用行出图标

| 项 | 预期 |
|---|---|
| 图标位置 | `R2954AoImp.java` 第 36 行**行首 gutter**（与定义处、XML 语句行同一枚图标，垂直居中） |
| hover tooltip | `SQL Visualizer：预览该调用处所达语句 cQOpGuideModelByName@basemng.qOpGuideModelByName 的 SQL`（与插件 `MpSqlVisualizerBundle_zh.properties` 的 `gutter.callSitePreview.tooltip` 逐字一致；真机实测 2026-12-09 确认） |
| 点击后弹出的预览 | SQL：`SELECT MODEL_NAME, MODEL_DESC, MODEL_CODE FROM bs_OpGuideModel_bict WHERE MODEL_NAME = ?` |
| 参数行 | `#MODEL_NAME`（无值；调用点传的是变量 `uInQModel`，运行期才有值） |

判据补充：`R2954Entity` 那行定义处图标**仍然只有一枚**（同一行不会出两个图标）；XML 那行也不变。
本模块所有方法体都远小于插件的「单方法体预算」，「大方法不出图标」的兜底分支不应被触发。

### 第 4 步：反向预期

回到设置，把 **「在调用处也显示预览图标（上一层）」取消勾选** → `Apply`：

| 项 | 预期 |
|---|---|
| `R2954AoImp.java` 第 36 行 | 图标**消失**（无需重开文件；设置页变更会主动刷新已打开文件的 gutter） |
| `R2954Entity.java` 定义处 | 图标**还在**，行为不变 |
| `OpGuideModel.xml` 语句行 | 图标**还在**，行为不变 |
| 再勾回来 | 第 36 行图标**重新出现**（同一个描述、同一份 SQL） |

有任何一项不符，就是缺陷：把「第 1/3/4 步实际看到什么」连同 IDEA 版本、插件版本一起记下来。

### 第 5 步：多候选选择列表（FR-0061 / T3 补测，2026-12-15 新增）

开辟**独立锚点**，不与上面单候选步骤互相干扰（开关保持"在调用处也显示预览图标"勾选）：

| 项 | 预期 |
|---|---|
| 位置 | `R2954AoImp.java` 的 `sOpGuideQryMulti(Map)` 里 `uOutQModel = r2954Entity.qryOpGuideModels(uInQModel);` 那一行，行首 gutter |
| hover tooltip | `SQL Visualizer：该调用处可达 2 条语句，点击选择`（`gutter.callSitePreview.tooltip.multi`，**条数=2**） |
| 点击后弹框 | "选择要预览的 SQL"对话框，列出 2 条：`qOpGuideModelByName` 与 `qOpGuideModelByStatus`（详情行是各自 `<select>` 首行片段） |
| 选中 `qOpGuideModelByName` 确定 | SQL：`SELECT MODEL_NAME, MODEL_DESC, MODEL_CODE FROM bs_OpGuideModel_bict WHERE MODEL_NAME = ?` |
| 选中 `qOpGuideModelByStatus` 确定 | SQL：`SELECT MODEL_NAME, MODEL_DESC, MODEL_CODE FROM bs_OpGuideModel_bict WHERE MODEL_STATUS = ?` |

这条路径专门覆盖插件 `IbatisCallSitePreviewLineMarkerProvider.showSelection` 的**弹框前锚点 `isValid` 复核 + 选中回调二次复核**（FR-0061 / T3）：正常情况下两条锚点都有效，弹框与预览必须逐字正确、不被有效性门误伤。语料出处：`R2954Entity#qryOpGuideModels` 方法体内两条不同 id 的 `queryForObject`，对应 `OpGuideModel.xml` 里的两条 `<select>`。

### 附：已知的非目标（不要误判为缺陷）

- 本模块**不测**多层反查：`b() → c() → baseDao` 里 `b()` 的调用行**不出**图标（插件只反查一层，刻意设计）。
- ~~本模块不测「一个方法体内多条语句」~~ → **已补测**：见第 5 步（`sOpGuideQryMulti` 双候选锚点）。原单候选锚点（`sOpGuideQry`）仍保持一条方法一条语句。
- 本模块**不测**裸调用（`qryXxx(...)` 不带 `object.` 前缀）：插件只认带限定符的跨对象调用。

## 自检（机器可跑）

```bash
cd ibatis-callsite-demo

# 1) 编译（零依赖，直接 javac；有 Maven 也可 mvn -q -pl ibatis-callsite-demo -am compile）
javac -encoding UTF-8 -source 8 -target 8 -Xlint:all -d target/probe-javac $(find src/main/java -name "*.java")

# 2) XML 良构（两份 XML + pom）
python -c "import xml.dom.minidom as m,sys; [print('OK', f, m.parse(f).documentElement.tagName) for f in ['src/main/resources/sqlmap/OpGuideModel.xml','src/main/resources/sqlmap-config.xml','pom.xml']]"

# 3) Java 字面量与 XML 的 namespace/id 逐字符一致
#    （应输出 2：方法体 1 处 + Javadoc 里引用的同一串 1 处；若改成只认方法体可用 -v '^\s*\*' 过滤注释行）
NS=$(grep -o 'namespace="[^"]*"' src/main/resources/sqlmap/OpGuideModel.xml | head -1 | sed 's/namespace="//; s/"$//')
ID=$(grep -o '<select id="[^"]*"' src/main/resources/sqlmap/OpGuideModel.xml | head -1 | sed 's/.*id="//; s/"$//')
# grep -F 走定长串匹配：字面量里带 @，不走正则才不会把它当量词/锚点
grep -cF "\"$NS.$ID\"" src/main/java/com/demo/callsite/R2954Entity.java

# 4) 实体类无注解（只允许命中注释/Javadoc 里的 @）
#    「方法上的注解」= 行首缩进 + @ 开头；把注释行滤掉后应为 0
sed -n 's/^[[:space:]]*\(@[A-Za-z]\)/\1/p' src/main/java/com/demo/callsite/*.java | wc -l
#    辅助判据：@ 只出现在注释与字符串字面量里（下面每条命中都应落在 `*` / `//` / 字面量内）
grep -nF '@' src/main/java/com/demo/callsite/R2954Entity.java
```

注意第 3 步的拼法就是 iBatis 运行期全名（`namespace + "." + id`），它必须与
`R2954Entity` 里那个字符串字面量**逐字符**相同，含 `@`。

## 性能复测（大文件耗时）

`BigCaller.java` 是**固定**的大文件语料（800 调用点 / 1 个 callee）。插件的调用处 provider 只在
**候选 ≥ 50 或单趟 ≥ 10ms** 时打一行日志，所以打开这个文件就能直接读耗时，不用临时造文件：

```
INFO - ...IbatisCallSitePreviewLineMarkerProvider - [gutter-perf] call-site pass: file=BigCaller.java candidates=769 markers=769 elapsed=8ms
```

跑法：

1. 沙盒启动 `./gradlew runIde --args="<本模块路径> <本模块>/src/main/java/com/demo/callsite/BigCaller.java"`（带上文件参数会直接打开它）；
2. `idea.log` 里应出现两趟：`candidates=31 …`（可见区）+ `candidates=769 …`（全文件），合计 **800** 与文件内调用数一致；
3. 随便改一个字触发重算，再读一行 `elapsed=` —— 那是**暖态稳态**读数。

参考读数（2026-12-10，IU-2024.3.7.1，本机）：首开 159ms / 100ms（冷 JVM/冷索引），暖态 **8ms**。
判据：稳态 ≤ 30ms 且 `markers=800`、无 `slow operations` / `Plugin … is causing slow` 告警。
