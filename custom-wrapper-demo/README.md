# custom-wrapper-demo（D256 复现语料）

自研 Wrapper 分层 + Service 封装的独立复现模块，带 HTTP 端点，用于运行时验证插件的
SQL 捕获与「跳转到 Java 源码」行为。

> 结构等价复刻，类名、方法名与业务语义均已脱敏。

## 复刻的结构

1. **四层自研 wrapper 类名，最底层才接 MPJ**：
   `CustomJoinWrapper → AbstractLambdaJoinBaseWrapper → AbstractJoinBaseWrapper → BaseWrapper → MPJLambdaWrapper`
   —— 简单类名白名单一跳都命中不了。
2. **自研 wrapper 公共基接口**：`JoinBase<T> extends MPJBaseJoin<T>`。
3. **Service 封装层**：`FrameworkService<T> extends IService<T>` 声明 `selectJoin*` 全族；
   `FrameworkServiceImpl extends ServiceImpl` 统一 `getBaseMapper().selectJoinList(...)` 转发。
4. **Repository 注入形态**：业务层注入 `DeviceJoinRepository extends FrameworkService<DeviceInfoEntity>`。
5. **分步调用写法**：`wrapper = new CustomJoinWrapper<>(); wrapper.eq(...); wrapper.in(...); wrapper.ne(...);`

## 依赖的库与表

复用 `mybatis-plus-join-demo` 的 `mpj_demo` 库（表 `car_device_info` / `station_info`）。
首次使用先执行它下面的建库脚本：

```
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS mpj_demo DEFAULT CHARSET utf8mb4;"
mysql -uroot -p mpj_demo < ../mybatis-plus-join-demo/src/main/resources/db/schema.sql
```

## 启动

```
mvnd -o -pl custom-wrapper-demo spring-boot:run
# 或 IDEA 里运行 CustomWrapperDemoApplication，端口 8083
```

数据源默认 `localhost:3306/mpj_demo`（root/root），与 join-demo 一致，改 `application.yml` 即可。

## 端点

| 端点 | 调用链 | 用途 |
|---|---|---|
| `GET /custom/device/list?schemeId=1` | Controller → DeviceJoinQueryService → DeviceJoinRepository(Impl) → FrameworkServiceImpl.selectJoinList → MPJ → JDBC | 现场结构原样 |
| `GET /custom/device/withJoin?schemeId=1` | 同上 + `leftJoin/select` | 联表形态 |
| `GET /custom/device/official?schemeId=1` | Controller → Service → DeviceInfoMapper（官方 MPJLambdaWrapper） | 对照组 |
| `GET /custom/device/frameworkDirect?schemeId=1` | Controller → DeviceJoinRepository（跳过业务 Service） | 观察「最深业务帧=框架转发层」时的跳转落点 |

## 与两个帧前缀设置的关系

插件设置 → SQL 日志 →「源码捕获帧过滤前缀」/「JAR 业务帧包名前缀」：

- **源码捕获帧过滤前缀（skip）**：agent 建栈池时跳过；本模块要观察「跳过自研框架转发帧」的效果，
  可以把框架层包加进去：`cn.song.customwrapperdemo.customwrapper.`
  - 不加：`/list` 的跳转落点会停在 `FrameworkServiceImpl.selectJoinList`（离 SQL 最近的自研帧）。
  - 加：跳转直达 `DeviceJoinQueryService.queryDeviceList` 的业务调用行。
- **JAR 业务帧包名前缀（biz）**：本模块业务代码在**源码目录**，L1 来源过滤已把它判为业务帧，
  **不需要配置**。只有业务代码打成 JAR（fat jar / 内部 framework jar 里放业务封装）时才用。
  注意：把源码侧前缀误填进 biz 会让跳转优先指向 JAR（无源码时落不到行）。

## 复现要点（D256）

- 修复前：`CustomJoinWrapper` 声明行无 gutter 图标，`selectJoinList` 调用行点击无反应。
- 修复后：声明行与 `selectJoinList` / `selectJoinOne` / `selectJoinMap` / `selectJoinCount`
  调用行都能直接预览；join 消费族不再输出 `WHERE id IN (?, ...)` 的错误 SQL。