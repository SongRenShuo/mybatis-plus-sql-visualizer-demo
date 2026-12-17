# stress-test（附属脚本目录）

非 Maven 模块，不进根 `pom.xml`，也不进 `groups/` 分组。这里只放插件增强捕获的**压测 / 取证脚本**，不产出可构建工程。

| 脚本 | 用途 | 前置条件 |
|---|---|---|
| `stress_capture.py` | 对 `mybatis-plus-join-demo`（`127.0.0.1:8082`）发并发请求，制造日志风暴喂增强捕获；只读为主 + 少量 `updateJoin` 写路径，排除会 500 的 `/page`、`/mapFamily` | 启动 `mybatis-plus-join-demo`；本机直连，绕过代理 |
| `verify_capture.py` | 从沙盒 `idea.log` 提取刷新拍耗时分布、追赶徽章事件、插件异常，替代肉眼走查 | 传入 `idea.log` 路径，或用 `--since "YYYY-MM-DD HH:MM:SS"` 限定起点 |

用法：

```bash
python stress_capture.py                     # 在 8082 上跑压测
python verify_capture.py <idea.log> --since "2026-11-07 13:40:00"
```

已知限制：`verify_capture.py` 的日志自动探测目前写死 Windows 路径（`F:/code/Java/Gitee/...`），Linux 上需显式传入日志路径。
