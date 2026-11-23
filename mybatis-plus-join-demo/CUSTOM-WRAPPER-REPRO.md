# 复现：自研 Service 封装的联表查询预览不触发（D256）

对应插件仓开发计划：`docs/开发计划/20261123-1305-T-ServiceJoinWrapperPreview-Service封装的联表查询预览不触发-开发计划.md`（D256）。

> 本 demo 是**结构等价复刻**，类名、方法名、字段与业务语义均已脱敏，不代表任何真实项目的命名。

## 要复刻的结构（不是具体代码）

1. **四层自研 wrapper 类名，最底层才接 MPJ**：
   `CustomJoinWrapper → AbstractLambdaJoinBaseWrapper → AbstractJoinBaseWrapper → BaseWrapper → MPJLambdaWrapper`
   —— 简单类名白名单一跳都命中不了。
2. **自研 wrapper 公共基接口**：`JoinBase<T> extends MPJBaseJoin<T>`，Service 方法都以它为形参类型。
3. **Service 封装层**：`FrameworkService<T> extends IService<T>` 声明 `selectJoin*` 全族；
   `FrameworkServiceImpl extends ServiceImpl` 统一 `getBaseMapper().selectJoinList(...)` 转发。
4. **Repository 注入形态**：业务层注入 `DeviceJoinRepository extends FrameworkService<DeviceInfoEntity>`，
   调用 `repository.selectJoinList(DeviceStationDTO.class, wrapper)`。
5. **分步调用写法**：`wrapper = new CustomJoinWrapper<>(); wrapper.eq(...); wrapper.in(...); wrapper.ne(...);`
   （链在后续语句，不在初始化表达式里）。

## 文件

| 文件 | 角色 |
|---|---|
| `customwrapper/JoinBase.java` | 自研 wrapper 公共基接口（`extends MPJBaseJoin`） |
| `customwrapper/BaseWrapper.java` | 自研最底层抽象基类（`extends MPJLambdaWrapper`） |
| `customwrapper/AbstractJoinBaseWrapper.java` | 自研 join 抽象基类 |
| `customwrapper/AbstractLambdaJoinBaseWrapper.java` | 自研 lambda 中间基类 |
| `customwrapper/CustomJoinWrapper.java` | 自研 wrapper 子类（第一层） |
| `customwrapper/FrameworkService.java` | 自研 Service 基接口（`extends IService`，包 `selectJoin*`） |
| `customwrapper/FrameworkServiceImpl.java` | 自研 Service 实现（`extends ServiceImpl`，转发 `getBaseMapper()`） |
| `customwrapper/DeviceJoinRepository.java` / `...Impl.java` | 业务层注入的 Repository 形态 |
| `dto/DeviceStationDTO.java` | 联查结果 DTO |
| `customwrapper/DeviceJoinQueryService.java` | 三个调用点（见下） |

## 三个验证入口

1. `queryDeviceList`：自研 wrapper + Service 封装（**现场结构原样**）
2. `queryDeviceListWithJoin`：同上 + `leftJoin/select`（验证联表渲染）
3. `queryDeviceListOfficialWrapper`：官方 `MPJLambdaWrapper` + Mapper 直调（**对照组**）

## 怎么点验

1. 在 IDEA 打开本 demo 工程（Maven 依赖已就绪）
2. 打开 `DeviceJoinQueryService`
3. 光标放到 `selectJoinList(...)` 行 → `Ctrl+Enter`（或右键菜单「预览 SQL / 转换为 SQL」）
4. 观察左侧 gutter 是否有预览图标、是否能弹出 SQL

修复后预期：

- 三个方法都能预览；方法 2 的 SQL 含 `LEFT JOIN station_info`
- `CustomJoinWrapper<DeviceInfoEntity> wrapper = new CustomJoinWrapper<>();` 声明行也有 gutter 图标
- 方法 3 行为与修复前一致（无回归）
