# D330 `<selectKey>` UI 验收夹具（合法位）

本目录是 **D330**（MyBatis `<selectKey>` 被判 Unknown element、整条语句预览全空）在 demo 仓的 UI 验收语料，对应插件仓：

- 开发计划 `docs/开发计划/20261211-0950-T-MybatisSelectKey-MyBatis链selectKey被判UnknownElement致预览全空-开发计划.md` §九拍板 4；
- UI 验收文档 `docs/验收文档/20261211-1230-2026.12.11之后主分支增量-UI验收文档.md` §六「UI 验收路径 I」（I1 / I2 / I3 / I5；databaseId 形态见本文第 5 条）。

5 个 XML 均逐字节复制自插件仓 `src/test/resources/fixtures/selectkey/` 的同名文件，namespace / id / 文案保持一致，便于与验收文档逐字对照。

## 为什么只有合法位、且不注册进 `mybatis-config.xml`

- **只放 DTD 合法位**：`<selectKey>` 只能是 `<insert>` / `<update>` 的直接子级。拍板 4 明确：非法位样本（`<sql>` 片段里的 A / E、`<select>` 下的 S、`<if>` 内的 G）**只留在插件仓 `src/test/resources/fixtures/selectkey/`**，不进 demo 仓。
- **不注册 mapper**：`src/main/resources/mybatis-config.xml` 是逐文件 `<mapper resource=…>` 注册（`mapper/NativeUserMapper.xml` 保持原样）。把这些夹具加进 `<mappers>` 会让 demo 启动时因 `#{tenantId}` 等参数绑定的表/环境缺失而出问题。插件预览是**静态读源文件**、不走 SqlSessionFactory，所以不注册也能点 gutter 图标验收。
- 因此把夹具放在 `mapper/selectkey/` 子目录、仅作**源文件语料**使用，不参与运行时 mapper 装载。

## 逐条 UI 走查

前置：IDEA（或 runIde 沙盒）打开 `native-mybatis-demo` 工程；下文的「点第 N 行」指打开文件后，点该行 `<insert>` / `<update>` 语句上的 SQL 可视化 gutter 图标（不是点 `<selectKey>` 那一行）。
横幅判定：合法位摘除 `<selectKey>` 后是 **ℹ 信息级**，不是 ⚠；所有用例都**不得**出现 `Unknown element <selectKey>`，也**不得**面板空白。

### 1. `C-directSelectKeyInsert.xml` —— insert 直接子级、`order="BEFORE"`

- 打开：`mybatis-visualizer-group-legacy/native-mybatis-demo/src/main/resources/mapper/selectkey/C-directSelectKeyInsert.xml`；点**第 4 行** `<insert id="insertWithDirectSelectKey">`。
- 预期主 SQL：`insert into mem_member_account (ID, TENANT_ID) values (?, ?)`
- 预期参数：`id`、`tenantId`（`SELECT NEXT_ID FROM DUAL` 不进主 SQL）。
- ℹ 横幅（zh，逐字）：`已跳过 <insertWithDirectSelectKey!selectKey> 子语句（order=BEFORE，在主语句之前执行）；其 SQL 见源文件，本预览只渲染主语句。`
- ℹ 横幅（en，逐字）：`Skipped the <insertWithDirectSelectKey!selectKey> sub-statement (order=BEFORE, runs before the main statement); its SQL is in the source file (this preview renders the main statement only).`
- 对应验收文档 §I1。

### 2. `D-includeInSelectKey.xml` —— `<selectKey>` 体内再 `<include>`

- 打开：`mybatis-visualizer-group-legacy/native-mybatis-demo/src/main/resources/mapper/selectkey/D-includeInSelectKey.xml`；点**第 5 行** `<insert id="insertWithIncludeInSelectKey">`。
- 预期主 SQL：`insert into mem_member_account (ID, TENANT_ID) values (?, ?)`（与 §I1 逐字相同；片段 `<sql id="nextIdSql">` 只在 selectKey 体内展开，不污染主语句）。
- 预期参数：`id`、`tenantId`；主 SQL 中不得残留 `NEXT_ID`。
- ℹ 横幅（zh，逐字）：`已跳过 <insertWithIncludeInSelectKey!selectKey> 子语句（order=BEFORE，在主语句之前执行）；其 SQL 见源文件，本预览只渲染主语句。`
- ℹ 横幅（en，逐字）：`Skipped the <insertWithIncludeInSelectKey!selectKey> sub-statement (order=BEFORE, runs before the main statement); its SQL is in the source file (this preview renders the main statement only).`
- 对应验收文档 §I3。

### 3. `E3-updateWithSelectKey.xml` —— update 直接子级、`order="AFTER"`

- 打开：`mybatis-visualizer-group-legacy/native-mybatis-demo/src/main/resources/mapper/selectkey/E3-updateWithSelectKey.xml`；点**第 4 行** `<update id="updateWithSelectKey">`。
- 预期主 SQL：`update mem_member_account set STATUS = ? where ID = ?`
- 预期参数：`status`、`id`。
- ℹ 横幅（zh，逐字）：`已跳过 <updateWithSelectKey!selectKey> 子语句（order=AFTER，在主语句之后执行）；其 SQL 见源文件，本预览只渲染主语句。`
- ℹ 横幅（en，逐字）：`Skipped the <updateWithSelectKey!selectKey> sub-statement (order=AFTER, runs after the main statement); its SQL is in the source file (this preview renders the main statement only).`
- 对应验收文档 §I2。

### 4. `F-selectKeyNoOrderInsert.xml` —— 不写 `order`，按 AFTER

- 打开：`mybatis-visualizer-group-legacy/native-mybatis-demo/src/main/resources/mapper/selectkey/F-selectKeyNoOrderInsert.xml`；点**第 4 行** `<insert id="insertWithDefaultOrderSelectKey">`。
- 预期主 SQL：`insert into mem_member_account (ID) values (?)`
- 预期参数：`id`。
- ℹ 横幅（zh，逐字）：`已跳过 <insertWithDefaultOrderSelectKey!selectKey> 子语句（order 未写（按 AFTER），在主语句之后执行）；其 SQL 见源文件，本预览只渲染主语句。`
- ℹ 横幅（en，逐字）：`Skipped the <insertWithDefaultOrderSelectKey!selectKey> sub-statement (order not written (AFTER by default), runs after the main statement); its SQL is in the source file (this preview renders the main statement only).`
- 口径：缺省 `order` 明写「order 未写（按 AFTER）」，**不做** iBatis 式位置推断。对应验收文档 §I5。

### 5. `H-databaseIdSelectKey.xml` —— databaseId 两趟过滤

一个文件两条语句，分别点各自行：

- 打开：`mybatis-visualizer-group-legacy/native-mybatis-demo/src/main/resources/mapper/selectkey/H-databaseIdSelectKey.xml`；点**第 4 行** `<insert id="insertVariant" databaseId="mysql">`。
  - 预期主 SQL：`insert into mem_member_account (ID) values (?)`；参数：`id`。
  - 该 selectKey 的 `databaseId="mysql"` 与语句一致 ⇒ 被收集。
  - ℹ 横幅（zh，逐字）：`已跳过 <insertVariant!selectKey> 子语句（order=BEFORE，在主语句之前执行）；其 SQL 见源文件，本预览只渲染主语句。`
  - ℹ 横幅（en，逐字）：`Skipped the <insertVariant!selectKey> sub-statement (order=BEFORE, runs before the main statement); its SQL is in the source file (this preview renders the main statement only).`
- 点**第 10 行** `<insert id="insertDefault">`。
  - 预期主 SQL：`insert into mem_member_account (ID) values (?)`；参数：`id`。
  - 该 selectKey 的 `databaseId="mysql"` 与无 databaseId 的默认版语句不一致 ⇒ 引擎静默跳过，**不收集、无 ℹ 横幅、无 ⚠ 诊断**（不是错误）。
  - 口径来源：插件测试 `MybatisSelectKeyPreviewTest.databaseId不同的selectKey不与语句配对`（`default.selectKeys == []`、`parsed.errors.isEmpty()`）。

## 文案来源（逐字对照用）

- 英文：`visualizer/src/main/resources/messages/MpSqlVisualizerBundle.properties`
  - `xml.preview.selectKeySkipped.note`、`xml.preview.selectKeyOrder.explicit`、`xml.preview.selectKeyOrder.default`、`xml.preview.selectKeyOrder.before`、`xml.preview.selectKeyOrder.after`
- 中文：`visualizer/src/main/resources/messages/MpSqlVisualizerBundle_zh.properties`（同名键）

横幅由 `note` 模板套「子语句 id（`<语句id>!selectKey`）」与「order 语义短语」拼成：`explicit` = `order={0}，{1}`（en 为 `order={0}, {1}`），`default` = `order 未写（按 AFTER），在主语句之后执行`（en 为 `order not written (AFTER by default), runs after the main statement`），`before` / `after` 为「在主语句之前 / 之后执行」。

## 非法位语料在哪

拍板 4 指定的非法位样本**不在本目录**，请到插件仓 `src/test/resources/fixtures/selectkey/`：
`A-selectKeyInSqlFragment.xml`、`E-selectKeyInSqlFragmentIncludedByInsert.xml`、`S-selectKeyInSelect.xml`、`G-selectKeyNestedInIf.xml`（对应验收文档 §I4 / §I6 / §I7；预期为 ⚠ mapper 级 DTD 非法位诊断、主 SQL 降级渲染）。
