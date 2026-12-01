# code-naming-embedded-demo — 「命名策略写在代码里」的嵌入列语料

> 普通 Spring Boot 依赖模块（`spring-boot-starter-data-jpa`），不提供 HTTP 端点、不连真库；
> 打开即用，靠 `WmsQueryService` 里那条拼接 HQL 触发预览。

## 它存在的唯一理由

`@Embedded` 的嵌入列名由 Hibernate **隐式命名策略**决定，而工程把策略设成 `component-path`
（列名带嵌入段前缀：`qty.baseQty` → `qty_base_qty`）这件事，有两条**互不相同**的声明通道：

| 通道 | 载体 | 插件能否按「模块」看见 |
|---|---|---|
| 配置式 | 模块 `src/main/resources/application.yml` / `bootstrap.yml` / `persistence.xml` | 是（读正文匹配策略标记） |
| **代码式** | Java 类里 `configuration.setImplicitNamingStrategy(ImplicitNamingStrategyComponentPathImpl.INSTANCE)` | **此前只有「实体来自依赖 JAR」（模块不可知）时才靠工程级词索引看见** |

`T-EmbeddedNamingProbeGap`（插件仓 `docs/开发计划/20261201-1755-T-EmbeddedNamingProbeGap-*`）修的正是
第二行：实体在**工程源码**里时，命名策略探测只扫该模块 `application*`，代码式配置与 `bootstrap.yml`
判不出 ⇒ 判定回落「无前缀」⇒ 预览把 `move_tool_pallet_no` 产出成 `pallet_no`，用户读成「@Embedded 没被识别」。

本模块就是那份「模块已知 + 代码式命名配置」的语料，与 `jpa-jar-model-demo`（实体在 JAR + 代码式配置）
互补成对——一个走模块档，一个走工程级档。

## 语料内容

| 类 | 包 | 角色 |
|---|---|---|
| `WmsInventory` | `cn.song.codenaming.entity` | `@Entity`，表 `WMS_INVENTORY`；两个 `@Embedded`（`moveTool` / `qty`）+ 普通列 `warehouseId` / `locationId` |
| `WmsMoveTool` | `cn.song.codenaming.entity` | `@Embeddable`，字段 `palletNo`（**零 `@Column`**） |
| `WmsInventoryQty` | `cn.song.codenaming.entity` | `@Embeddable`，字段 `baseQty`（**零 `@Column`**） |
| `CodeNamingConfig` | `cn.song.codenaming.config` | 代码式命名策略：`setImplicitNamingStrategy(ImplicitNamingStrategyComponentPathImpl.INSTANCE)` |
| `WmsQueryService` | `cn.song.codenaming.dao` | 预览入口：`commonDao.findByQuery(hql, names, values)` 拼接 HQL |

**两个刻意的设计**：

1. `CodeNamingConfig` **不写** `"hibernate.implicit_naming_strategy"` 这个字符串——写了就会被插件的
   配置键词索引顺带命中，把「源码类名词索引」那条路的效果掩盖掉，语料就失去判别力；
2. `application.yml` 只放普通配置（端口 / H2 占位），确保模块档的 resources 扫描**必然 miss**。

## 期望产物（回归判据）

光标落 `inv.moveTool.palletNo`，`Alt+Shift+Q` 预览，应得：

```sql
SELECT
    inv.id,
    inv.warehouse_id,
    inv.location_id,
    inv.move_tool_pallet_no,
    inv.qty_base_qty
FROM WMS_INVENTORY inv
WHERE inv.move_tool_pallet_no = ?
    AND inv.qty_base_qty > 0
    AND inv.warehouse_id = ?
    AND inv.location_id != ?
```

判据两条：**嵌入列带段前缀**（`move_tool_pallet_no` / `qty_base_qty`）、**不出现丢前缀形态**
（`inv.pallet_no` / `inv.base_qty`）。

插件侧同一形态的定向用例是 `EmbeddedValueObjectInJarTest.test实体源码_命名策略写在代码里_应仍判出前缀`；
沙盒日志里应能看到判定档 `naming=COMPONENT_PATH/probe-hit-module-source`（这条标签就是本语料存在的意义）。

## 构建

```bash
cd code-naming-embedded-demo
mvn -q -o compile     # 依赖已在 ~/.m2（spring-boot 2.6.3 系）
```
