# jpa-jar-base-lib — 「父类在另一个 jar」的共享基类库（继承矩阵 E4 夹具）

> 非 Boot 应用的普通 JAR（`packaging=jar`），不单独运行。被 `jpa-jar-model-lib` 以 `provided` 依赖引用，
> 走查时由插件测试/IDE 作为**第二个 jar** 挂到库根上。

## 它存在的唯一理由

插件仓 `T-EntityInheritanceMatrix` 的 jar 轨原有三格（E1 实体+父类同 jar、E3 实体在源码），
**E4「实体在 jar、父类在另一个 jar」没有夹具**：`jpa-jar-model-lib` 里每个实体的父类都跟自己在同一个 jar，
造不出「跨 jar 继承」的真实制品。本模块就是那份**第二个 jar**——真实多模块工程里公共领域基类库的形态。

## 类清单

| 类 | 包 | 角色 |
|---|---|---|
| `SharedWmsBase` | `cn.song.jarlib.base` | `@MappedSuperclass` 抽象父类：普通列 `@Column(name="tenant_id")` + `@Embedded SharedQty qty` |
| `SharedQty` | `cn.song.jarlib.base` | `@Embeddable` 值对象，字段 `baseQty`（**零 `@Column`**，列名交给隐式命名策略） |

`SharedQty` 在**本模块内自建**，刻意不复用 `jpa-jar-model-lib` 的 `WmsInventoryQty`——那会形成
「实体库 → 基类库 → 实体库」的循环依赖。

## 对应实体（在 `jpa-jar-model-lib` 里）

`cn.song.jarlib.entity.WmsInventoryFromBase`：`@Entity` + `@Table(name="WMS_INVENTORY_SHARED")`，
自有 `@Id` 与 `@Column(name="warehouse_id")`，父类即本模块的 `SharedWmsBase`。

期望列清单（默认命名策略）：`id`、`warehouse_id`、`tenant_id`、`base_qty`；
工程配 `component-path` 时嵌入列变 `qty_base_qty`。

## 构建与安装

```bash
# 仓库根目录（必须先装本模块，再装实体库）
mvnd -o clean install -DskipTests -pl jpa-jar-base-lib,jpa-jar-src-parent,jpa-jar-model-lib
```

## 插件侧怎么挂（E4）

挂**两个 jar**，缺一不可：

1. `jpa-jar-model-lib/target/jpa-jar-model-lib-1.0.0.jar`（或 `~/.m2/repository/cn/song/jpa-jar-model-lib/1.0.0/` 下的同件）——提供实体；
2. `jpa-jar-base-lib/target/jpa-jar-base-lib-1.0.0.jar`（或 `~/.m2/repository/cn/song/jpa-jar-base-lib/1.0.0/` 下的同件）——提供父类。

只挂第一个 jar 时 `WmsInventoryFromBase.superClass` 解析不到，会退化成「父类不可解析」而不是 E4。
基类在 `jpa-jar-model-lib` 里声明为 `provided`，因此**不会**随实体 jar 传递，两个库根要分别加。

## 边界

- 不引 Hibernate / Spring 实现依赖：`spring-boot-starter-data-jpa` 为 `provided`。
- 不带任何命名策略配置资源：本模块只提供「父类在另一个 jar」这一个变量，命名档位交给宿主工程决定。
