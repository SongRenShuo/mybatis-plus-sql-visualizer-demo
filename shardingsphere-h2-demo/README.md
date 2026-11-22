# shardingsphere-h2-demo

真实 ShardingSphere 双分片纯内存 SQL 日志验收样本。独立普通 Java 模块，要求 JDK 17，
固定 ShardingSphere 5.5.2、H2 2.2.224、SLF4J 1.7.36、Logback 1.2.13，不继承 Boot 的依赖管理。
入口为 `src/main/java/cn/song/shardingfixture/ShardingH2Demo.java`。

仅使用代码中三个固定 `jdbc:h2:mem:` 库：`ui_shard_0`、`ui_shard_1`、`ui_ss_metadata`。
无外部数据库、端口服务、H2 文件持久化或 Spring 启动；每次新 JVM 从空内存建表，随 JVM 退出释放。
`sql-show=true` 的 `ShardingSphere-SQL` logger 自行产生 Logic/Actual 双段日志，样本代码不拼造 SQL 日志。

## 运行配方（CLI --once）

从仓根执行（PowerShell）：

```powershell
$env:JAVA_HOME = 'C:/Users/USER/.jdks/ms-17.0.19'
& 'D:/HuanJing/Maven/maven-mvnd-1.0.3/bin/mvnd.cmd' -o -T 1 -f shardingsphere-h2-demo/pom.xml -DskipTests compile dependency:build-classpath '-Dmdep.outputFile=target/runtime-classpath.txt' '-Dmdep.includeScope=runtime'
if ($LASTEXITCODE -ne 0) { throw 'Offline compile/dependency resolution failed' }
$cp = 'shardingsphere-h2-demo/target/classes;' + (Get-Content -Raw shardingsphere-h2-demo/target/runtime-classpath.txt).Trim()
& "$env:JAVA_HOME/bin/java.exe" -Xmx384m -cp $cp cn.song.shardingfixture.ShardingH2Demo --once
if ($LASTEXITCODE -ne 0) { throw 'In-memory assertions failed' }
```

`--once` 自动断言 100 单片、101 单片和无分片键跨片返回两行；两个单片查询使用
`BOOK,100` / `BOOK,101` 逗号字符串参数。无参数运行或传 `--interactive` 时，
三项断言完成后阻塞等待控制台输入（`100`/`101`/`all` 重放，`quit`/EOF 退出）。

## 2026-11-22 真实语料采样留痕

按上述配方在本机实测采样（JDK 17.0.19 = `C:/Users/USER/.jdks/ms-17.0.19`，mvnd 1.0.3 离线编译，
`--once` 退出码 0，stderr 无输出）。日志节选原样留存在
[`sample-logic-actual-log.txt`](./sample-logic-actual-log.txt)，关键形态：

- Logic 行：`... ShardingSphere-SQL - Logic SQL: SELECT order_id, reference_code FROM ui_order WHERE ...`
- Actual 行：`... ShardingSphere-SQL - Actual SQL: ds_0 ::: SELECT ... FROM ui_order_0 WHERE ... ::: [100, BOOK,100]`
- 参数以第三段 `::: [ ... ]` 追加在 Actual SQL 同一行内（5.5.2 无独立 `Parameters:` 行）；
  参数列表分隔为「逗号+空格」，字符串参数值内部逗号无空格（`[100, BOOK,100]` 两个参数：`100` 与 `BOOK,100`）——
  naive 按逗号切参会把 `BOOK,100` 拆碎，解析器须按「`, `（带空格）为列表项边界」处理。
- 跨片查询打两条 Actual SQL（ds_0 与 ds_1 各一条），Logic 行只有一条。

该文件为插件仓 V36 留账（真实双段日志语料）的采样载体，销案登记见插件仓
`docs/开发计划/20260929-1400-T-ShardingSphereCompat.md` 与 `docs/开发计划/20260930-1712-*.md`。
