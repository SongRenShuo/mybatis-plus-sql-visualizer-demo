# 复现：ServiceImpl 是 plus 的，selectJoinList 预览无法触发

对应插件仓开发计划：`docs/开发计划/20261123-1305-T-ServiceJoinWrapperPreview-Service封装的联表查询预览不触发-开发计划.md`（D256）。

## 现场形态（用户 2026-11-23 截图）

```java
// 业务层
JoinLambdaWrapper<ExpPreMasterFileEntity> jwEpmfe = new JoinLambdaWrapper<>();
jwEpmfe.eq(...); jwEpmfe.in(...); jwEpmfe.ne(...);
List<ExpPreMasterFileDTO> list = expPreMasterFileRepository.selectJoinList(ExpPreMasterFileDTO.class, jwEpmfe);
```

```java
// 自研封装层
public class CommonServiceImpl<M extends CommonMapper<T>, T> extends ServiceImpl<M, T> implements CommonService<T> {
    public <DTO> List<DTO> selectJoinList(Class<DTO> clazz, BaseJoin<T> wrapper) {
        return getBaseMapper().selectJoinList(clazz, wrapper);
    }
}
```

## 本 demo 的复刻文件

| 文件 | 对应现场 |
|---|---|
| `cn/song/mpjdemo/customwrapper/BaseJoin.java` | 自研 wrapper 公共基接口（`extends MPJBaseJoin`） |
| `cn/song/mpjdemo/customwrapper/Wrapper.java` | 自研最底层抽象基类（用户第四层 `extends Wrapper<T>` 里的那层，demo 让它 `extends MPJLambdaWrapper`） |
| `cn/song/mpjdemo/customwrapper/AbstractJoinWrapper.java` | 自研 join 抽象基类（用户第三层） |
| `cn/song/mpjdemo/customwrapper/AbstractLambdaJoinWrapper.java` | 自研 lambda 中间基类（用户第二层） |
| `cn/song/mpjdemo/customwrapper/JoinLambdaWrapper.java` | 自研 wrapper 子类（用户第一层：`extends AbstractLambdaJoinWrapper<T, JoinLambdaWrapper<T>>`） |
| `cn/song/mpjdemo/customwrapper/CommonService.java` | 自研 Service 基接口（`extends IService`，包 `selectJoin*`） |
| `cn/song/mpjdemo/customwrapper/CommonServiceImpl.java` | 自研 Service 实现（`extends ServiceImpl`，转发 `getBaseMapper()`） |
| `cn/song/mpjdemo/customwrapper/ExpPreMasterFileRepository.java` / `...Impl.java` | 业务层注入的 Repository 形态 |
| `cn/song/mpjdemo/dto/ExpPreMasterFileDTO.java` | 联查结果 DTO |
| `cn/song/mpjdemo/customwrapper/ExpPreMasterFileQueryService.java` | 三个调用点（见下） |

## 三个验证入口

1. `checkAllFileRead`：自研 wrapper + Service 封装（**用户现场原样**，预期当前无法预览）
2. `checkAllFileReadWithJoin`：同上 + `leftJoin/select`（验证联表渲染）
3. `checkAllFileReadOfficialWrapper`：官方 `MPJLambdaWrapper` + Mapper 直调（**对照组**，预期当前可预览）

## 怎么点验

1. 在 IDEA 打开本 demo 工程（Maven 依赖已就绪）
2. 打开 `ExpPreMasterFileQueryService`
3. 光标放到 `selectJoinList(...)` 行 → `Ctrl+Enter`（或右键菜单「预览 SQL / 转换为 SQL」）
4. 观察左侧 gutter 是否有预览图标、是否能弹出 SQL

修复后预期：

- 三个方法都能预览；方法 2 的 SQL 含 `LEFT JOIN station_info`
- `JoinLambdaWrapper<...> jwEpmfe = new JoinLambdaWrapper<>();` 声明行也有 gutter 图标
- 方法 3 行为与修复前一致（无回归）
