# 验收夹具（不参与编译，可随时删）

2026-11-29 插件全功能验收时用的输入素材。**故意放在源码树外面**：

- `*Fixture.java` 用了 MyBatis-Plus 的 `LambdaQueryWrapper`，而本模块是纯 MyBatis 3.4
  （`mybatis` + `mybatis-spring`），依赖里没有 MP。放进 `src/main/java` 会直接编不过；
- `AcceptanceMapper.xml` 故意写了重复的 statement id 与悬空 `<include>`（给「检查 SQL」「Mapper 检查」
  当靶子），放进 `src/main/resources/mapper` 会让应用启动时 MyBatis 抛重复 id。

插件的 Wrapper 渲染是**纯文本解析**，所以这些文件不需要能编译——把它们临时拷回源码树，
就能用 gutter 图标 / 命令面板重跑那批走查，跑完再挪回来。

| 文件 | 用途 |
| --- | --- |
| `RuntimeFlagAcceptanceFixture.java` | 运行时布尔首参（`name != null && !name.isEmpty()` / `name == null` / `status != null`）、字面量三档（`true`/`false`）、字符串列名防过度修复、note 去重 |
| `BMethodAcceptanceFixture.java` | 2026-11-29 补齐的 15 项官方方法（notLike 系 / notBetween / inSql / apply / allEq / setEntity / nested / orderBy / orderByStr / first / comment） |
| `AcceptanceMapper.xml` | mapper 渲染、检查 SQL、性能建议、Mapper 检查（含重复 id 与悬空 include） |
| `acceptance.log` | 导出的控制台日志，给 `capture-open-log` / 「日志 → SQL」当输入 |

重跑方式（临时拷回）：

```bash
cp acceptance-fixtures/*Fixture.java  src/main/java/cn/song/jdk16demo/service/
cp acceptance-fixtures/AcceptanceMapper.xml src/main/resources/mapper/
```

跑完记得挪回来，否则模块编译/启动会失败。
