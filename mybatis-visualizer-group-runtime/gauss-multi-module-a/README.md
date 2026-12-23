# gauss-multi-module-a

Gauss 双模块并行捕获复验的模块 A。与 [gauss-multi-module-b](../gauss-multi-module-b) 结构完全对称，两个模块各自独立运行、互不依赖，同连 GaussDB `xc3_test`。

用途：复验「两个模块同时启动、第二个模块启动后第一个模块 SQL 捕获不到」。

- 端口：8091
- 表：`gm_item_a`
- 数据源：GaussDB Kernel 503.1.0 @ `103.36.220.245:25882/xc3_test`

## 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/item/list` | `selectList(null)` |
| GET | `/item/detail/{id}` | `selectById(id)` |
| POST | `/item/create?name=xx` | 插入一条（`item_name=xx`、`status=1`），返回自增 id |
| DELETE | `/item/delete/{id}` | `deleteById(id)` |
| GET | `/item/pulse?times=5` | 循环 `times` 次 `selectList(null)`，每次一条 SQL，返回实际次数与结果行数 |
| GET | `/healthz` | 模块名、端口、当前 `selectCount(null)` 行数 |

## 建表

在 GaussDB 上执行本模块的 [db/schema-gaussdb.sql](src/main/resources/db/schema-gaussdb.sql)（自带 `DROP TABLE`，可重复执行，含三条初始化数据）。

## 启动

```bash
D:/HuanJing/Maven/maven-mvnd-1.0.3/bin/mvnd.cmd -o -f gauss-multi-module-a/pom.xml -DskipTests package
java -jar gauss-multi-module-a/target/gauss-multi-module-a-1.0.0.jar
```

或者在 IDE 里直接运行 `GaussMultiModuleAApplication`。

## 复验步骤

1. 先启动 A，调 `curl http://127.0.0.1:8091/item/pulse?times=5`，确认 A 控制台有 SQL 行，且插件面板能捕获；
2. 保持 A 运行，再启动 B；
3. 再对 A 调 `/item/pulse`，观察 A 的 SQL 是否仍被插件捕获；
4. 两个模块的日志都必须是带 PID 的 Spring Boot 标准格式。`application.yml` 里 `log-impl` 固定为 `Slf4jImpl`，不要改成 `StdOutImpl`——后者直写 System.out，没有 PID 前缀，行级归属判据就不成立了。

## 观察点（判「有没有丢」看哪里）

- 面板底部读数：`增强：已挂载 pid=…` 是在线 agent 会话的目标进程；`控制台：已挂载 N 个，已扫描 M 行｜让位丢弃 SQL 行 K` 是回落通道的读数。
- 两种走法都要跑：
  - 只给 A 点捕获（B 不挂 agent）：A 的行由 agent 产出，B 的行应回落控制台桥解析——两边都该有 SQL。
  - A、B 各点一次捕获：两个 pid 都进健康会话集，控制台行按 PID 归属让位，两条 SQL 都必须由各自的 agent 上报。若 A 的 pid 在会话集里、面板却不收 A 的 SQL，同时 `让位丢弃 SQL 行` 在涨，就是「agent 没产出 + 桥已让位」的双哑形态。
- 本地日志里 SQL 行是否齐全，与插件面板是否收到是两件事：先 grep 各自日志确认 `==>  Preparing:` 三段在场且行首 PID 对得上，再看面板。
