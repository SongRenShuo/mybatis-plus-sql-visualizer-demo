# 事故报告：Alma 在 mp-big-demo 生成期间窗口「未响应」

- **时间**：2026-11-30 10:14 ~ 10:20（本地，UTC+8），窗口显示 `进行中 · MyBatis-Plus 性能测试大 Demo 创建 — Alma (未响应)`
- **Alma 版本**：0.4.1310（pid 37916，10:56:17 启动）
- **工作区**：`F:\code\Java\Gitee\SongRenShuo\mybatis-plus-sql-visualizer-demo`
- **结论**：不是崩溃、不是死锁，也**不是**"模型卡住不回复"。是**主进程/窗口消息泵被一批同步重活占住**，叠加**文件写入风暴放大**，导致 Windows 判定窗口无响应。任务本身没丢，模型侧也在正常推进。

---

## 1. 结论分层（按置信度）

| 层 | 判断 | 置信度 |
|---|---|---|
| 直接原因 | Electron 主进程（Alma.exe）在 10:14~10:15、10:18 出现**连续 16s / 8s 级的消息泵停顿** | 高（有心跳数据） |
| 放大器 | 两个子代理并行生成 ~200 个文件 → FileWatcher 每分钟上千事件 → 每次事件触发文件树/快照/git 状态刷新 | 高（有事件计数） |
| 背景负载 | 工作区 39,567 个文件、`.alma-snapshots` 65MB、单条 assistant 消息 606KB / 222 个 part | 确定（实测） |
| 非原因 | 模型接口超时/重试、数据库锁、进程崩溃、磁盘打满 | 已排除（无对应日志） |

---

## 2. 时间线（本地时间）

| 时刻 | 事件 |
|---|---|
| 09:56:17 | Alma 启动（v0.4.1310） |
| 09:59:33 | 主线程 `mx2me76sq3gny1ak9xr`（"MyBatis-Plus 性能测试大 Demo 创建"）收到需求 |
| 09:59:38 | **快照首扫：19,218 个文件，耗时 4,994ms**（collect 2,406ms + hash 2,588ms） |
| 10:00:08 | 主代理开始连续工具调用（最终这条消息累计 **222 个 part / 63 次 Bash**） |
| 10:14:14 | `canonical.py` 生成 → **同一秒内 73 个文件事件**，FileWatcher 风暴开始 |
| 10:14:17 → 10:14:49 | **`native-power` 心跳两次连续断档：16.4s、15.5s**（正常 5.0s）← 主进程卡死的直接证据 |
| 10:14:56 | 主线程 Step 53（98,002 tokens） |
| 10:15:15 | 派发 2 个并行子代理：`Build mpb-legacy` / `Build mpb-wide` |
| 10:16:29~10:16:38 | legacy 批量落盘，10 秒桶内 95 个 FileWatcher 事件 |
| 10:18:17 / 10:18:37 | 心跳再断档 8.6s / 8.0s |
| 10:20:41 | legacy 子代理完成，**170KB 结果消息写回主线程** |
| 10:20:44 | wide 子代理批量写入 3 个 ServiceImpl + 3 个 XML |
| 10:20:50 | 用户在这个线程发问（截图时刻） |
| 10:20:52 | 新线程快照：复用 19,218、新 hash 49，耗时 1,983ms |
| 10:22:45 | 主线程 Step 54（102,851 tokens）← **主代理循环恢复**，距 Step 53 已 7m49s |
| 10:22:45 | wide 子代理完成，**206KB 结果消息写回主线程** |
| 10:22:0x | **10 秒桶内 331 个 FileWatcher 事件**（全天峰值） |

---

## 3. 证据

### 3.1 主进程确实停摆过（关键）

`POST /api/native-power` 由主进程每 5s 打一次。全天 415 个样本，间隔分布：**399 次 = 5.0s**，异常只有几处：

```
16.4s  10:14:17 -> 10:14:33
15.5s  10:14:33 -> 10:14:49
 9.1s  10:08:58 -> 10:09:07
 8.6s  10:18:17 -> 10:18:25
 8.0s  10:18:37 -> 10:18:45
```

连续两个 16s 断档 = 主进程消息泵被同步任务按住十几秒，正是 Windows 给窗口打 "(未响应)" 的判据。

### 3.2 渲染层 JS 反而没卡

同一窗口内 `GET /api/pip/state` 平均 **1.51s**、最大 **1.75s**（10:15–10:17 与 10:20:50–10:23:30 两段都测过）。

这条很关键：**说明不是 React 渲染线程把界面锁死**，而是主进程 / 窗口层被占。所以升级渲染优化解决不了这个问题，得动主进程的同步 IO。

### 3.3 文件写入风暴

11-30 全天 FileWatcher 事件 **1,682 条**，几乎全集中在写代码那半小时：

```
10:1x 桶  699 事件
10:2x 桶  832 事件
10:22:0x 单 10 秒  331 事件   ← 峰值
10:16:3x 单 10 秒   95 事件
```

全是 `mp-big-demo/` 下的 `change / unlink / addDir`（生成器先写临时文件再 rename，所以 `unlink` 有 549 条）。

单批写入规模：`canonical.py` 一次 12 张表 × 5 类文件；legacy / wide 同理，一次几十个文件。

### 3.4 放大基数：工作区和快照都很大

| 指标 | 数值 |
|---|---|
| 工作区文件总数（不含 `.git`） | **39,567** |
| git 跟踪文件 | 19,659 |
| `cust-big-demo/`（参照工程） | 19,161 文件 / 134MB |
| `.alma-snapshots/` | **65MB**（`index.json` 3.3MB + 256 个 object） |
| 首扫耗时 | 19,218 文件 → 4,994ms |
| 增量扫耗时 | 19,267 文件 → 1,983ms |

每次 FileWatcher 事件都可能牵动文件树 + 快照索引 + git 状态三样刷新，而每样都要走几万个目录项。**事件频率 × 单次成本 = 主进程被吃满。**

已排除自反馈：FileWatcher 日志里 `alma-snapshots` / `.git` / `target` 命中数 **0**（1,460 条事件全在 `mp-big-demo`），`.alma-snapshots` 也已进 `.gitignore`。所以不是自己监听自己。

### 3.5 上下文体量

主线程那条 assistant 消息：**606,945 字节 / 222 个 part**，其中 63 次 `tool-Bash`、46 个 `reasoning` 块、12 次 `Write`。最大单 part 29KB。

两个子代理并行跑时，各自每步 ~50–61k tokens，每隔 6–10s 就 spawn 一次 `python` / `mvn` / `javac`。加上回写主线程的 170KB + 206KB 消息，这就是 10:20 那一下 UI 压力的来源。

### 3.6 噪声项（非主因，但在拖后腿）

- ActivityRecorder 全天 **678 次 `no screen source available`**，602 条 `captureViaDesktopCapturer` 堆栈 → 截图一直失败却一直重试。会话每 30–150s 就 close 一次，栈追踪会打断图还没抓完。Windows 侧 `frontmost-window poll` 也报了 3 次 `#< CLIXML`。
- 当前常驻进程：Alma.exe 607MB / 累计 658s CPU（此刻仍占 **46.9% 单核**）；alma-server(Go) 244MB / 33.9%；IDEA 的 jdt.ls 500MB / 686s；另有 **7 个 python 进程从 11-4 / 11-8 就挂着**，一直空转不退出。
- 机器 12 逻辑核。两个子代理 + IDEA 语言服务 + `mvn`/`javac` 同时压，余量本来就不宽。

---

## 4. 因果链

```
用户要"大 Demo" → 主代理 63 次工具调用铺开 → 派发 2 个子代理并行
   ↓
子代理每次批量写几十个文件（生成器 + Python + mvn + javac）
   ↓
FileWatcher 事件从 ~1/分钟 飙到 ~330/10秒
   ↓
每事件 → 文件树刷新 + 快照索引更新 + git 状态查询（工作区 39k 文件 / 快照 65MB）
   ↓
这些刷新跑在 Electron 主进程同步路径上 → 消息泵停顿 8~16s
   ↓
Windows 判定窗口无响应 → 标题栏 "(未响应)"
   ↓
（模型侧其实在正常跑：Step 53 → Step 54 之间只是等两个并行子代理回结果，7m49s 属于正常等待）
```

**澄清一个误判**：标题里"进行中 + 未响应"很容易被读成"Alma 卡死了"。实际上任务没停、没丢，两个子代理都在 10:20/10:22 正常收工，产物完整落盘（`mpb-legacy` / `mpb-wide` 各 15 个 Java + 3 个 XML，XML 全部 well-formed、MARKER 校验 18/18 通过）。你感受到的"卡住"是**交互层**卡，不是**执行层**卡。

---

## 5. 处置建议

### 立刻可做（不改代码）

1. **别在主线程里并行派生成型子代理**。改成一个一个来，或者让子代理先把产物写到工作区外的临时目录（如 `~/.config/alma/scratch/<id>/`），收工后一次性 `mv` 进来。文件事件从几千降到几十。
2. **把这个仓库拆出 Alma 工作区**。39k 文件 / 212MB 的 demo 大杂烩（`cust-big-demo` 一个就 19k 文件）不适合作为单一工作区。按子项目开独立工作区，或把历史 demo 归档到仓库外。
3. **关掉 ActivityRecorder**（设置里）。678 次截图失败 + 602 条堆栈，纯噪声，还在跟 UI 抢主进程。
4. **清掉那 7 个僵尸 python 进程**（11-4 / 11-8 起就没退）。顺手把 IDEA 的 jdt.ls 内存上限调小，或者跑 Alma 重活时先关 IDEA 索引。
5. 生成器里**禁止"写临时文件再 rename"**，改成一次性 `write_text`。`unlink` 事件全是这么来的，占了 549/1,682。

### 建议反馈给 Alma 侧的问题

1. **快照/文件树刷新不该跑在主进程同步路径**。19k 文件首扫 5s、增量 2s，这个量级必须放 worker 或 Go 侧，且要能合并（debounce + 批量 diff），而不是每条事件一次刷新。
2. **FileWatcher 缺批量合并**。331 事件/10 秒，直接透传就是灾难。应做 200–500ms 窗口聚合后再推给 UI。
3. **大消息渲染要虚拟化**。606KB / 222 part 的单条消息不该整条进 DOM。
4. **`native-power` 心跳应改为独立线程上报**，否则它一停，就看不出是主进程卡了还是进程死了。这次正是靠它才定位到的。

---

## 6. 复现判据

下次若再出现 "(未响应)"，一分钟内做这三件事就能确认：

```bash
# 1. 主进程是否停顿（正常应严格 5.0s）
grep "POST /api/native-power" "C:/Users/USER/AppData/Roaming/alma/logs/native.log" | tail -20

# 2. 是不是文件事件风暴
grep "FileWatcher" "C:/Users/USER/AppData/Roaming/alma/logs/native.log" | tail -5 \
  | cut -c1-16 | uniq -c

# 3. 模型侧是否还活着（Step N 在涨 = 活着，只是界面卡）
grep "AutoCompact:prepareStep" "C:/Users/USER/AppData/Roaming/alma/logs/native.log" | tail -3
```

---

## 附：本报告数据来源

- `C:\Users\USER\AppData\Roaming\alma\logs\native.log`（33,366 行，本日 09:52 起）
- `C:\Users\USER\AppData\Roaming\alma\lifecycle.log`（启动/退出记录）
- `C:\Users\USER\AppData\Roaming\alma\chat_threads.db`（线程/消息体量）
- `C:\Users\USER\.config\alma\tasks\`（子代理任务与逐步日志）
- 工作区 `.alma-snapshots/`（快照索引与历史）
- 现场进程/CPU 采样（PowerShell `Get-Process`）
