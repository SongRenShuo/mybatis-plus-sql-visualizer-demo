# jpa-jar-src-parent — 「父类在源码模块」的基类模块（继承矩阵 E2 夹具）

> 打成 JAR 只是为了让 `jpa-jar-model-lib` 能按坐标编译依赖并 install 进本地仓；
> **走查 E2 时挂的是本模块的 `src/main/java` 源根，不是它的 jar**。

## 它存在的唯一理由

插件仓 `T-EntityInheritanceMatrix` 的 jar 轨原有三格（E1 实体+父类同 jar、E3 实体在源码），
**E2「实体在 jar、父类在源码模块」没有夹具**：`jpa-jar-model-lib` 里每个实体的父类都在同一个 jar 里，
没有「父类只以源码形态存在」的制品。本模块就是那份源码根——IDE 里父类来自源码，是源码 PSI，
不是二进制 PSI，继承链解析走的是另一条路。

## 类清单

| 类 | 包 | 角色 |
|---|---|---|
| `SourceWmsBase` | `cn.song.jarlib.srcbase` | `@MappedSuperclass` 抽象父类：普通列 `@Column(name="src_tenant_id")` + `@Embedded SourceQty qty` |
| `SourceQty` | `cn.song.jarlib.srcbase` | `@Embeddable` 值对象，字段 `baseQty`（**零 `@Column`**） |

父类普通列刻意叫 `src_tenant_id`（E4 那份是 `tenant_id`）——从列清单即可判读走的是哪一格。
`SourceQty` 同样在本模块内自建，不引用实体库（避免循环依赖）。

## 对应实体（在 `jpa-jar-model-lib` 里）

`cn.song.jarlib.entity.WmsInventoryFromSrcBase`：`@Entity` + `@Table(name="WMS_INVENTORY_SRCBASE")`，
自有 `@Id` 与 `@Column(name="box_no")`，父类即本模块的 `SourceWmsBase`。

期望列清单（默认命名策略）：`id`、`box_no`、`src_tenant_id`、`base_qty`；
工程配 `component-path` 时嵌入列变 `qty_base_qty`。

## 构建与安装

```bash
# 仓库根目录
mvnd -o clean install -DskipTests -pl jpa-jar-base-lib,jpa-jar-src-parent,jpa-jar-model-lib
```

## 插件侧怎么挂（E2）

挂**一个 jar + 一个源码根**：

1. `jpa-jar-model-lib/target/jpa-jar-model-lib-1.0.0.jar`（或 `~/.m2` 下同件）——提供实体；
2. 本模块的 `src/main/java` 目录作为**源码根**（`PsiTestUtil.addSourceRoot` / IDE 里加 Source Root）
   ——提供父类 `cn.song.jarlib.srcbase.SourceWmsBase` 的源码 PSI。

判定断言：`WmsInventoryFromSrcBase.superClass` 应可解析，且其 `containingFile.virtualFile.path`
落在源码根下（**不含 `.jar`**）——与 E3 正好相反（E3 断言父类路径含 `.jar`）。
若误挂了本模块的 jar 而不是源根，形态就退化成 E4/E1，测的就不是 E2 了。

## 边界

- 不引 Hibernate / Spring 实现依赖：`spring-boot-starter-data-jpa` 为 `provided`。
- 不带命名策略配置资源，命名档位由宿主工程决定。
