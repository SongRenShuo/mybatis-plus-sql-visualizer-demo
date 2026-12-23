# 复现用例：HQL 经泛型 helper 透传后三处锚点全部零图标（T-HqlParamPassthrough，2026-12-09）

## 场景

用户反馈（2026-12-09，代码截图两张，已脱敏）：一段老式自研框架的取数代码，HQL 在私有方法里
多行拼接，然后交给一个泛型 helper 执行：

```java
private BaseLocation getLocation(String code, String field, boolean required, int max, Long orgId) {
    checkText(code, field, required, max);
    if (isBlank(code)) { return null; }
    String hql = "from BaseLocation where updateInfo.beDelete = 0 and code = :code"
            + " and status = 'E'"
            + " and (orgId is null or orgId = :orgId or id in ("
            + " select detail.objId from TFBaseGroupDetail detail"
            + " left join TFBaseGroupEntity entity on detail.groupEntityId = entity.id"
            + " left join TFBaseGroupShare sh on entity.groupId = sh.groupId"
            + " where detail.objType = '...BaseLocation'"
            + " and sh.shareToOrgId = :orgId))"
            + " order by id";
    return getUniqueResult(field + "[" + code + "]", hql,
            new String[]{"code", "orgId"}, new Object[]{trim(code), orgId});
}

private <T> T getUniqueResult(String label, String hql, String[] names, Object[] values) {
    List<T> matches = commonDao.findByQuery(hql, names, values);
    if (matches.isEmpty()) { throw new BusinessException(label + "不存在或不符合查询条件"); }
    if (matches.size() > 1) { throw new BusinessException(label + "匹配到多条记录"); }
    return matches.get(0);
}
```

用户诉求原话：**「没有显示图标」**——这段代码在 IDE 里从方法名行到 DAO 调用行，一枚 SQL 预览图标都没有。

## 复现文件（本仓脱敏版）

`mybatis-visualizer-group-jpa/jpa-hibernate-demo/src/main/java/cn/song/jpademo/service/impl/WmsBookingLookupSupport.java`

| 用户现场 | 复现文件（脱敏） | 说明 |
|---|---|---|
| `BaseLocation` / `TFBaseGroup*` | `WmsDockBooking` / `WmsLocation` | 实体换成本仓既有实体，HQL 结构保留（`from 实体` + 多行拼接 + 子查询 + 命名参数 + `order by`） |
| `getLocation(...)` | `getBooking(...)` | HQL 定义处（拼接 + 交 helper） |
| `getUniqueResult(...)` | `oneOrThrow(...)` | 泛型 helper，**名字刻意不含 Query/Hql**，防方案依赖命名 |
| `commonDao.findByQuery(hql, names, values)` | 同左 | 首参是 helper 形参 → 静态不可求值 |

DAO 侧新增了双数组重载（用户现场就是 `findByQuery(hql, String[], Object[])`）：

- `mybatis-visualizer-group-jpa/jpa-hibernate-demo/src/main/java/cn/song/jpademo/dao/CommonDao.java` → `<T> List<T> findByQuery(String hql, String[] paramNames, Object[] paramValues)`
- 实现：`dao/impl/CommonDaoHibernateImpl.java`（委托 `HibernateTemplate.findByNamedParam`）

## 复现步骤

1. 用装了本插件（v2026.12.10-beta.1 及以前）的 IDE 打开 `WmsBookingLookupSupport.java`；
2. 看三处 gutter：
   - `getBooking` 方法名行；
   - `getBooking` 里 `oneOrThrow(...)` 调用行；
   - `oneOrThrow` 里 `commonDao.findByQuery(hql, names, values)` 调用行；
3. 光标分别停在这三行，按预览快捷键（Alt+Enter / 预览动作）确认也没有入口。

## 现状读数（复现结论）

| 观察点 | 现状 | 期望（修复后） |
|---|---|---|
| `getBooking` 方法名行 | ❌ 0 枚图标 | ✅ 1 枚（HQL 定义处，点击预览 `select … from wms_dock_booking …`） |
| `oneOrThrow(...)` 调用行 | ❌ 0 枚 | ✅ 1 枚（上一层/调用处，预览同一条 SQL） |
| `commonDao.findByQuery(hql, …)` 调用行 | ❌ 0 枚 | ⚠️ 可选：形参静态不可求值，允许仍为 0（不得为了补图标做弱启发） |
| 快捷键在以上三行 | ❌ 无可预览入口 | ✅ 与方法名行图标等价 |

## 反向对照（必须仍然有图标 / 不得误标）

1. **正向对照（同文件）**：`getBookingInline(String, Long)`——HQL 文本与 `getBooking` **逐字相同**，
   唯一差别是 `commonDao.findByQuery(hql, …)` 与 HQL 字面量同处一个方法体。
   现状就**有**图标（`CustomDaoHqlGutterLineMarkerProvider` 认领：qualifier `commonDao` + 方法名 `findByQuery`
   + 首参局部变量初始化式可求值 → 内容匹配 `\bFROM\b\s+[A-Z]…`）。这条是「根因就在 helper 边界」的隔离证据。
2. **不得误标**：任何「方法名含 query 但首参不是 HQL」的调用（如 `entityManager.createQuery(Class)`）仍零图标；
   `oneOrThrow` 这类通用名 helper **不得**仅凭名字认领（必须走「被调方法体内确有 DAO HQL 调用」的行为判定）。
3. **不得双图标**：同一段 HQL 在方法名行与调用行各一枚是对的（不同锚点、不同行），
   但同一行不得出现两枚（`StringSqlMethodGutterLineMarkerProvider` 与新增通道的家族守卫必须互斥）。

## 真机验收口径

- 打开本文件，三处 gutter 数量按上表；点击任一新图标，预览面板 SQL 形如：
  `select … from wms_dock_booking booking where … booking.status = ? … order by booking.id`（参数面板 3 行：
  `status` / `warehouseId` / `zoneId`，值来自调用处实参或占位符）；
- `getBookingInline` 的图标数量、点击结果与修复前**逐字一致**（回归红线）；
- 全程无异常日志（`Help → Show Log in Explorer` 搜 `HqlParamPassthrough`）。
