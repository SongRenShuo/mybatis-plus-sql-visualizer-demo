# gauss-multi-module-b

Gauss 双模块并行捕获复验的模块 B。与 [gauss-multi-module-a](../gauss-multi-module-a) 结构完全对称，两个模块各自独立运行、互不依赖，同连 GaussDB `xc3_test`。

用途：复验「两个模块同时启动、第二个模块启动后第一个模块 SQL 捕获不到」。本模块在复验里通常扮演第二个启动的进程。

- 端口：8092
- 表：`gm_item_b`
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
D:/HuanJing/Maven/maven-mvnd-1.0.3/bin/mvnd.cmd -o -f gauss-multi-module-b/pom.xml -DskipTests package
java -jar gauss-multi-module-b/target/gauss-multi-module-b-1.0.0.jar
```

或者在 IDE 里直接运行 `GaussMultiModuleBApplication`。

## 复验步骤

1. 先启动 A，调 `curl http://127.0.0.1:8091/item/pulse?times=5`，确认 A 控制台有 SQL 行，且插件面板能捕获；
2. 保持 A 运行，再启动 B（本模块），用 `curl http://127.0.0.1:8092/item/pulse?times=5` 确认 B 自己的 SQL 正常；
3. 再对 A 调 `/item/pulse`，观察 A 的 SQL 是否仍被插件捕获；
4. 两个模块的日志都必须是带 PID 的 Spring Boot 标准格式。`application.yml` 里 `log-impl` 固定为 `Slf4jImpl`，不要改成 `StdOutImpl`——后者直写 System.out，没有 PID 前缀，行级归属判据就不成立了。

观察点（面板读数、两种挂载走法、日志与面板分开看）见 [模块 A 的 README](../gauss-multi-module-a/README.md#观察点判有没有丢看哪里)，两边口径一致。
