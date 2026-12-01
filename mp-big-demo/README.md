# mp-big-demo — MyBatis-Plus 专属性能压测语料

给 [Sql Visualizer](https://gitee.com/SongRenShuo/mybatis-plus-sql-visualizer) 插件造的大规模
**纯 MyBatis-Plus** 语料，专门用来复现「打开预览卡死」「Ctrl+B 跳转延迟数秒」
「大 XML 解析拖慢索引」这类规模问题。

与仓内 [`cust-big-demo`](../cust-big-demo) 的分工：

| | cust-big-demo | mp-big-demo（本工程） |
| --- | --- | --- |
| ORM 形态 | 4 种混用（原生 MyBatis / MyBatis-Plus / iBatis 2 / JPA） | **只有 MyBatis-Plus** |
| 语料重心 | MBG 三件套的 Example/Criteria 类爆炸 | **mapper XML 体积 + Statement 数量 + Wrapper 调用点密度** |
| 单文件规模 | 最大 XML 290 行 | **最大 XML 5260 行 / 179 KB** |
| 运行态 | 无（纯静态） | **有**，Spring Boot + H2 真跑 |
| 依赖性质 | 非 Boot 裸构件 | 裸构件 + boot-starter 双轨 |

一句话：cust-big-demo 压的是「多 ORM 识别广度」，本工程压的是
「MP 单链路上的深度与单文件体量」。

本工程是**独立 Maven 聚合工程**，不在 demo 仓根 `pom.xml` 的 modules 里
（全量构建要 4 分钟，按需单独打开即可）。

## 模块与语料形态

| 模块 | 默认表数 | 语料形态 | 每表产物 | 压什么 |
| --- | --- | --- | --- | --- |
| `mpb-common` | — | 手写共享库（5 类） | 共享 | 跨模块 DTO 引用、短名多候选解析 |
| `mpb-canonical` | 1000 | 标准 MP | entity / mapper / service / service.impl / vo / mapper XML | 主体：Wrapper 调用点、XML 动态标签全组合 |
| `mpb-wide` | 300 | 宽表 MP（**最宽 75 列**） | 同上 | `resultMap` 全列映射、`Base_Column_List` 展开、长 `.select()` / `.set()` 链 |
| `mpb-legacy` | 200 | 遗留 MP | 同上 | `@TableField(exist=false)` 瞬态字段、`@Version`、`FieldFill`、`IdType.ASSIGN_ID` |
| `mpb-heavy-xml` | 24 | 巨型文件 | entity / mapper / mapper XML（无 service） | **每表 350+ Statement / 5000+ 行 XML**，注解 SQL 与 XML 混用 |
| `mpb-web` | — | Spring Boot 宿主 | 手写 | 运行态 SQL 捕获、容器装配、H2 真跑全部 Statement |

### 为什么 heavy-xml 只有 24 张表

它的表数少但单表体量极大：24 张表产出 8292 条 statement、12.1 万行 XML，
占全工程 statement 总数的 38%。这是刻意设计的——真实客户那种「一个模块
20 个巨型 Mapper，每个 5000 行」的形态，和「1000 个 100 行的小 Mapper」
是两种不同的性能瓶颈，两种都要有。

### 为什么每表 9 条基线 statement 是成对生成的

插件的核心能力是「在 Mapper 接口方法上点开预览、看到 XML 里对应语句展开后的 SQL」。
这要求**接口方法名与 XML statement id 严格一一对应**，否则插件会走
「找不到 XML，退化到 BaseMapper 推断」的分支，根本压不到 XML 解析链路。

所以 `tools/mpbgen/sqlgen.py` 用 `StatementSpec` 把两边一起描述：一个 spec
同时产出 XML 块和 Java 方法声明。两边同源，天然不会漂移。全量校验脚本见下文。

## 生成器（脚本化、可重放、可参数化）

```
tools/mpbgen/
├── main.py            CLI 入口
├── common.py          模型 / 命名 / 写盘 / 清理（地基）
├── sqlgen.py          Mapper 方法与 XML 语句的成对生成层
└── modules/
    ├── canonical.py
    ├── wide.py
    ├── legacy.py
    ├── heavyml.py
    └── web.py         空占位（宿主是手写的）
```

纯 Python 标准库，不联网。所有随机性来自 `random.Random("<seed>|<module>")`，
同一 seed 两次生成逐字节一致。

```bash
# 全量（默认 canonical=1000, wide=300, legacy=200, heavyml=24）
python tools/mpbgen/main.py --root .

# 快速验证（几十个文件，秒级）
python tools/mpbgen/main.py --root . \
    --tables-per-module "canonical=5,wide=2,legacy=2,heavyml=1"

# 只重生成某几个模块
python tools/mpbgen/main.py --root . --modules canonical,heavyml

# 只打印规模分配，不写文件
python tools/mpbgen/main.py --root . --print-plan

# 删除生成物（只删 src/ 下带生成标记的文件，不碰手写代码与 pom.xml）
python tools/mpbgen/main.py --root . --clean
python tools/mpbgen/main.py --root . --clean --modules canonical   # 只清一个模块
```

> ⚠️ `--clean` 只扫 `<模块>/src` 下的 `.java` / `.xml`，且必须正文含生成标记才删。
> 早期版本无条件 rmdir 目录，会连带删掉模块根的 `pom.xml`（已修，见 `common.clean()` 的
> docstring）。生成物每个文件头部都带 `tools/mpbgen/main.py` 标记。

`tools/generated-summary.json` 记录本次生成的表数与文件数，可用于比对重放结果。

## 依赖口径（离线可编）

- `mpb-common`：`com.baomidou:mybatis-plus-core:3.5.7`（只为复用 `Page`）
- `mpb-canonical` / `mpb-wide` / `mpb-legacy` / `mpb-heavy-xml`：
  `com.baomidou:mybatis-plus:3.5.7`（非 boot-starter，避免拖 spring-boot 依赖链）
- `mpb-web`：`spring-boot-starter-web` + `mybatis-plus-boot-starter:3.5.7` +
  `h2:2.2.224`（runtime）

关于 h2 版本：Spring Boot 2.6.3 的 BOM 管理 `h2:1.4.200`，本机 `~/.m2` 只有
`2.2.224` / `2.3.232`，所以 `mpb-web/pom.xml` **显式锁定 2.2.224**。不锁的话
`compile` 能过（runtime scope 编译期不解析），但 `package` 会报
`The POM for com.h2database:h2:jar:1.4.200 is missing` 而失败。

以上均为本机 `~/.m2/repository` 已有构件，`mvn -o` 离线可解析。

## 构建

```bash
# 全量 1524 表（约 4 分钟，canonical 单模块就占 2 分钟）
JAVA_HOME=D:/HuanJing/Java/jdk1.8.0_181 \
MAVEN_OPTS="-Xmx1536m -XX:+UseSerialGC -XX:CICompilerCount=2" \
  D:/HuanJing/Maven/maven-mvnd-1.0.3/mvn/bin/mvn.cmd -o -DskipTests compile
```

`MAVEN_OPTS` 不是可选项。本工程单模块五千个类，默认堆会被 C2 编译线程的原生内存
吃穿（cust-big-demo 实测过同款 OOM）。注意不要把 `-Xmx` 写进 pom 的
`compilerArgs`——`-J` 前缀只在 `fork=true` 时生效，写错反而编不过。

单独编译某个模块（语料模块依赖 mpb-common，一起带上）：

```bash
... mvn.cmd -o -DskipTests -pl mpb-common,mpb-canonical compile
```

## 运行宿主应用

```bash
... mvn.cmd -o -DskipTests package
D:/HuanJing/Java/jdk1.8.0_181/bin/java -jar mpb-web/target/mpb-web-1.0.0.jar
```

端点：

| 端点 | 用途 |
| --- | --- |
| `GET /healthz` | 运行状态、JVM 内存、已注册 Mapper 数、Statement 数、按模块分布 |
| `GET /api/{module}/tables` | 反射列出该模块下的表名（不依赖具体实体类） |
| `GET /api/{module}/{table}/count` | 反射统计 |
| `GET /h2-console` | H2 控制台（`jdbc:h2:mem:mpb`） |

`mpb-web` **刻意不 import 任何具体实体类 / Mapper 接口**——那些类名随 seed 与规模变化。
只按包名字符串做 `@MapperScan`。这是「语料规模怎么变，宿主都能编过」的唯一写法。

## 规模自检

```bash
# 一键自检：接口方法 ↔ XML statement 配对 + 重复 id + XML 良构
python tools/check_corpus.py --root .

# 各模块 Java / XML 数量
find mpb-canonical -name '*.java' | wc -l
find mpb-*/src/main/resources/mapper -name '*.xml' | wc -l

# 最大单文件
find . -name '*.xml' -path '*mapper*' | xargs wc -l | sort -n | tail -1

# 重放一致性
find mpb-*/src -type f \( -name '*.java' -o -name '*.xml' \) | sort | xargs md5sum | md5sum
python tools/mpbgen/main.py --root .
# ↑ 再跑一次，两次 md5 必须相同
```

`tools/check_corpus.py` 检查四条前提：

1. **接口方法 ↔ XML statement 一一对应** —— XML 里每条语句在接口里都要有同名方法，
   否则插件会退化到 `BaseMapper` 推断，压不到 XML 解析链路；
2. **无重复 statement id** —— 重复会让 MyBatis 启动期直接抛异常；
3. **XML 良构** —— `<bind ... />` 少个斜杠这种错 DOM 解析器会拒，MyBatis 也会拒；
4. **无残留模板占位符** —— 生成器里某个 `lines.append` 漏了 `%` 格式化，会在
   正文里留下字面的 `%s` / `%d`。这种文件 javac 报的列号毫无意义，极难定位，
   所以在自检里提前拦。这条守卫抓到过一次真实 bug（`canonical.py` 某行的
   `.eq(%s::getDelFlag, ...)` 漏了 `% cls`）。

退出码 0 = 全部通过。

## 实测规模（seed=20261130，2026-11-30）

| 模块 | 表数 | Java | mapper XML | Statement | XML 行数 |
| --- | --- | --- | --- | --- | --- |
| mpb-canonical | 1000 | 5000 | 1000 | 9000 | 148935 |
| mpb-wide | 300 | 1500 | 300 | 2700 | 132750 |
| mpb-legacy | 200 | 1000 | 200 | 1800 | 30610 |
| mpb-heavy-xml | 24 | 48 | 24 | 8292 | 121298 |
| **合计** | **1524** | **7548** | **1524** | **21792** | **433593** |

- 源码总量 46.0 MB（不含 `target/`）
- 最大单 XML：`HeavymlAudit0023Mapper.xml` — **5260 行 / 179 KB**
- 最大单 Java：`HeavymlShipment0006Mapper.java` — 1880 行（364 个方法）
- 最宽实体：**75 列**
- 跨模块同名解析面：`canonical/wide/legacy/heavyml` 四套语料有大量同构类名
  （`*Service` / `*ServiceImpl` / `*Mapper` / `*VO`），短名多候选

### 验收证据

| 项 | 结果 |
| --- | --- |
| `mvn -o -DskipTests compile`（全量 1524 表，清空 target 后） | **BUILD SUCCESS**，1:43 min，7 个 reactor 模块全绿 |
| `mvn -o -DskipTests package` | **BUILD SUCCESS** |
| `python tools/check_corpus.py` | **全部通过**（配对 0 失配 / 0 重复 id / XML 全良构 / 0 残留占位符） |
| 重放一致性（同 seed 连跑两次 md5） | **完全一致** |
| 宿主真机启动（全量 1524 表） | `Started in 101.8s`，**mapperCount=1524，statementCount=44775** |
| `/healthz` 实测返回 | `{"status":"UP","mybatis":{"mapperCount":1524,"statementCount":44775,...}}` |

`statementCount=44775` 比 21792 多，是因为 MyBatis 还要注册 `BaseMapper` 自带的
通用 CRUD（每表约 15 条）以及 `@Select` 注解语句。这个数字是**真机加载成功**的旁证：
只要有一个 XML 语法不合法，`SqlSessionFactory` 创建就会直接失败。

## 各模块语料的细节形态

### mpb-common

5 个手写类，语料模块真实引用它们（不是只写在 pom 里的空依赖）：

- `api/ApiResult` — 统一响应体
- `api/PageResult` — 分页响应，含 `of(IPage<T>)` 静态工厂
- `constant/CommonConstants` — 逻辑删除 / 租户 / 业务列的列名常量
- `enums/BizStatus` — 5 个状态 + `of(String)` 反查
- `util/PageParamUtil` — 页码页大小归一化 + `buildPage` + `isEmpty(IPage)`

`canonical` 的 ServiceImpl 里 `pageForApi(...)` 方法串起
`PageParamUtil.buildPage` → `pageByTenant` → `PageParamUtil.isEmpty` →
`ApiResult.ok(PageResult.of(...))`，是本模块与共享库之间真实的方法调用链。

### mpb-canonical

每表 5 类 + 1 XML。实体带 `@TableName` / `@TableId(IdType.AUTO)` / `@TableField` / `@TableLogic`。
ServiceImpl 里刻意混用 `LambdaQueryWrapper`、`QueryWrapper` 字符串列名、
`LambdaUpdateWrapper`、`Page`，并保留「一条方法里两次查询」的分支调用点
（`selectByWrapperCondition` 里先查 `selectByCondition`，空了再查 `selectByTenant`）。
字符串列名那几处引用 `CommonConstants.COL_*` 常量，而不是硬编码 `"tenant_id"`。

### mpb-wide

单表 64~75 列。实体每列都显式 `@TableField("物理列名")` 不省略。
额外两个长链方法：`selectWideColumns` 用 `.select()` 显式列 24 个列引用，
`updateWideColumns` 用 `.set()` 显式设 18 个列。

### mpb-legacy

实体额外含 3 个 `@TableField(exist = false)` 瞬态字段
（`tenantName` / `tagIdList` / `extMap`），**它们不进 resultMap、不进列清单**——
这是插件必须正确跳过的情形。主键 `IdType.ASSIGN_ID`，`@TableLogic(value="0", delval="1")`，
`@Version revision`（进了 resultMap），`createTime`/`updateTime` 带 `FieldFill`。

### mpb-heavy-xml

每表 350+ statement：9 条基线 + 按真实列展开的 Eq/Range/Like/In/count 变体
+ 两列/三列组合查询。另含 **10 个注解 SQL 方法**（`@Select`/`@Update`/`@Delete`/`@Insert`）
与 XML 混用，模拟真实项目两种 SQL 承载形态并存。

## 已知限制

- **未在 runIde 沙盒里做过插件侧的计时**。本工程交付的是语料与「可编译、可启动、
  可解析」的证据；「预览是否真被大 XML 打到卡死」「Ctrl+B 延迟几秒」需要在插件仓
  用 runIde 打开本目录实测。
- 语料是模板化生成，SQL 语义不针对某个真实库调优，也不建表。`mpb-web`
  起得来、能加载全部 statement，但 `/api/*` 端点是反射式调试端点，
  不是可跑通的业务查询。
- 列类型只用 `Long/Integer/String/Date/BigDecimal/Double` 六种，
  没有覆盖 `LocalDateTime`、枚举、JSON 列等新式映射。
- `mybatis-plus-boot-starter:3.5.7` 在本机 `~/.m2` 是**残缺构件**（6 KB，0 个 class，
  无 `spring.factories`）。实测 `package` + `java -jar` 仍能正常启动
  （自动装配走的是 `mybatis-plus-spring-boot-autoconfigure:3.5.7`，那个是完好的 23 个 class），
  但如果换机器构建遇到「自动装配不生效」，先把该 starter 重下。
