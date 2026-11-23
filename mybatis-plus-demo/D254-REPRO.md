# D254 实体字段识别复现语料（T-EntityFieldStaticHidden）

对应插件侧修复：`8b2b15e13`（实施）+ `0a6ac4137`（计划册/教训回填）。

语料位置：`mybatis-plus-demo/src/main/java/cn/song/mybatisplusdemo/repro/d254/`
（父类/子类/Mapper/触发点四个类）+ `src/main/resources/repro-d254/D254UserMapper.xml`。

全部是**纯 PSI 语料**：不进 `@MapperScan` 的 `mapper` 包、XML 也不在 `mapper-locations` 目录，
不会注册 Bean、不连库、不影响 demo 启动。

## 复现什么

| 复现点 | 语料 | 旧版现象 | 新版预期 |
|---|---|---|---|
| 静态字段被当列 | `D254BaseEntity.TABLE_NAME` / `LOG_TAG` / `serialVersionUID`、`D254UserEntity.VERSION_TAG` | SELECT 全列与 INSERT 出现 `table_name` / `log_tag` / `serial_version_uid` / `version_tag` | 四个都不产列 |
| 父子同名字段重复 | `createTime`（父 `@TableField(fill)`、子 `@TableField("created_at")`） | `create_time` 与 `created_at` 各出现一次 | 只有 `created_at`，一次 |
| 注解取父类 | `version`（父 `@Version`）、`deleted`（父 `@TableLogic`），子类两份都没注解 | UPDATE 追加乐观锁片段、SELECT/UPDATE 追加 `deleted = 0` | 两条都不再出现 |

## 五个触发点（`D254EntityFieldsRepro`）

1. `selectAll()` → SELECT 全列
   - 新版列序：`id, created_at, version, deleted, username, nickname`
   - 判据：`created_at` 只 1 次；没有 `create_time`；没有四个静态列
2. `insertOne()` → INSERT 列清单 / 批量面板：无静态列、无同名重复行
3. `selectByUsername()` → Wrapper 预览：WHERE 里没有 `deleted = 0`
4. `selectByXml()` → XML 预览与补全：resultMap 的 `column`/`property`、`#{item.|}` 候选无静态字段；
   `@java.lang.Integer@MAX_VALUE` 这类「`@类@` 静态成员」补全仍可用（刻意保留）
5. `updateOne()` → UPDATE 预览：无 `version = version + 1` / `AND version = ?`

## 反向对照（防「把父类字段整体丢弃」式的误修）

临时在 `D254UserEntity` 里删掉 `createTime` / `version` / `deleted` 三个重写字段，重新预览：

- `createTime` 恢复父类语义：列名 `create_time`，带 `fill=INSERT`（出现在批量面板的 fill 模拟区）；
- `version` 恢复乐观锁（UPDATE 追加 `version + 1` 与 `AND version = ?`）；
- `deleted` 恢复逻辑删除（追加 `deleted = 0`）。

## 最短判据

预览 `selectAll()` 的产物里：`created_at` 出现 1 次、`create_time` 0 次、四个静态列名 0 次；
再看 `selectByUsername()` 的 WHERE 没有 `deleted = 0`。
