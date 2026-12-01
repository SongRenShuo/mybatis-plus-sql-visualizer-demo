#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mpb-heavy-xml 模块生成器（大文件形态）。

本模块只产出 3 个文件（刻意不出 service / impl / vo）：

    entity/<Cls>.java             @TableName + @TableId + @TableField + @TableLogic
    mapper/<Cls>Mapper.java       extends BaseMapper<Cls>，**200+ 个方法**
    resources/mapper/<Cls>Mapper.xml
                                  **4000+ 行**、200~260 条 statement

它是整个语料工程里最吃性能的一组：模拟真实客户那种「一个 Mapper 接口 200+ 方法、
一个 mapper XML 4000+ 行」的巨石文件，专门复现插件在超大文件下
「点开预览就卡死」「Ctrl+B 跳转延迟数秒」的症状。压力点集中在三处：

    1. XML 整体解析：4000+ 行、resultMap 全列映射、Base_Column_List 全列展开；
    2. statement 索引：200+ 条同名规则、id 各不相同的 statement；
    3. 接口方法 → XML statement 跳转：接口 200+ 方法，每个都要精确命中一条 statement。

生成策略
--------
不手写 200 个模板，而是用一个**按真实列展开的变体矩阵**批量产出 spec：

    默认 9 条（sqlgen.build_specs）打底
      selectByTenant / selectPageByTenant / selectByCondition / selectDetailById /
      insertBatch / updateByTenant / deleteByTenant / countByTenant / sumAmountByStatus

    再按列生成 8 类变体（都带 Eq/Range/Like/In 等后缀，与默认 9 条不撞名）
      每列   : selectBy<Col>Eq     / countBy<Col>Eq
      文本列 : selectBy<Col>Range  / countBy<Col>Range   （between）
      文本列 : selectLike<Col>     / countLike<Col>      （like concat）
      非文本 : selectIn<Col>       / countIn<Col>        （foreach in）
      两列对 : selectBy<A>And<B>   / countBy<A>And<B>    （相邻列两两组合）

    变体数量按「XML 行数预算」自适应：先用列变体估行数，剩下的预算铺两列对，
    窄表（<17 列）两列对的天花板不够时再叠三列组合。实测每张表稳定落在
    350 条左右 statement / 4900~5300 行，既满足「200+ 方法」也满足「4000+ 行」，
    且不随表宽掉出区间。

    另加 10 个注解 SQL 方法（@Select / @Update / @Delete 直接写在接口上，不走 XML），
    模拟真实项目里 XML 与注解 SQL 混用的形态——插件两条链路都能识别。

命名唯一性
----------
- 默认 9 条保持 sqlgen 的原始方法名，不撞名；
- 变体一律带 Eq/Range/Like/In 后缀，且两列对用 `And` 连接两个**不同**列；
- 同一张表内用 seen 集合兜底去重，重复的变体直接跳过（不会产出两条同 id 的 statement）。

确定性：本模块**不用随机数**，变体完全由 t["columns"] 决定，同一 seed / 同一表
两次生成逐字节一致，与其它模块无关。

所有表名 / 类名 / 列名一律从表模型 t 推导，不写死；tables 支持 1~50 张。
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent.parent))

from common import (  # noqa: E402
    header,
    java_dir,
    java_imports,
    quote,
    res_dir,
    write_if_changed,
    xml_header,
)
from sqlgen import (  # noqa: E402
    StatementSpec,
    build_specs,
    mapper_imports,
    render_mapper_methods,
    render_mapper_xml,
)

MODULE = "heavyml"

# ---------------------------------------------------------------------------
# 规模参数
# ---------------------------------------------------------------------------

# 每条 statement 大约占多少行 XML（实测回填口径，用于反向校准变体数量）。
# 文本列出 6 条变体（Eq / countEq / Range / countRange / Like / countLike）共 ~78 行，
# 非文本列出 5 条（Eq / countEq / In / Range / countRange）共 ~69 行；
# 一对两列/三列组合（select + count）共 ~30 行。
# 这些常量是「按真实产出量回填」的——调小会让 XML 掉出 4000 行，调大则白跑循环。
LINES_PER_TEXT_COL = 78
LINES_PER_OTHER_COL = 69
LINES_PER_PAIR = 30
LINES_TARGET = 5000
LINES_MAX = 6000

# 注解 SQL 方法数量（题目要求 8~12）
ANNOTATED_SQL_TARGET = 10

# 不出现在「等值/区间」变体里的列：逻辑删除列由框架接管，主键单独有 selectDetailById
VARIANT_SKIP = ("id", "delFlag")


def _cols(t):
    return t["columns"]


def _table(t):
    return t["table"].upper()


def _type_alias(t):
    return t["cls"]


def _result_map():
    return "BaseResultMap"


# ---------------------------------------------------------------------------
# 变体 spec 工厂
#
# 每个工厂返回 StatementSpec，xml 是「已渲染好的 XML 行列表」，方法与 XML 同源，
# 与 sqlgen 的 DEFAULT_SPECS 保持同一形态，避免两边漂移。
# ---------------------------------------------------------------------------

def spec_column_eq(t, col):
    """按单列等值查：<if> 可选条件 + 租户隔离 + 逻辑删除。"""
    name = "selectBy%sEq" % col.cap
    xml = [
        '  <select id="%s" resultMap="%s">' % (name, _result_map()),
        '    select <include refid="Base_Column_List" /> from %s' % _table(t),
        '    <where>',
        '      <if test="tenantId != null">',
        '        and TENANT_ID = #{tenantId,jdbcType=BIGINT}',
        '      </if>',
        '      <if test="%s != null">' % col.field,
        '        and %s = #{%s,jdbcType=%s}' % (col.column, col.field, col.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '    order by CREATE_TIME desc',
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("Long", "tenantId", "tenantId"),
                          (col.jtype, col.field, col.field)],
                         "list", xml,
                         "%s 按 %s 等值查询。" % (_table(t), col.column))


def spec_column_range(t, col):
    """按单列区间查（between）：start/end 同类型入参。"""
    name = "selectBy%sRange" % col.cap
    xml = [
        '  <select id="%s" resultMap="%s">' % (name, _result_map()),
        '    select <include refid="Base_Column_List" /> from %s' % _table(t),
        '    <where>',
        '      <if test="tenantId != null">',
        '        and TENANT_ID = #{tenantId,jdbcType=BIGINT}',
        '      </if>',
        '      <if test="startValue != null">',
        '        and %s &gt;= #{startValue,jdbcType=%s}' % (col.column, col.jdbc),
        '      </if>',
        '      <if test="endValue != null">',
        '        and %s &lt;= #{endValue,jdbcType=%s}' % (col.column, col.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '    order by %s asc' % col.column,
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("Long", "tenantId", "tenantId"),
                          (col.jtype, "startValue", "startValue"),
                          (col.jtype, "endValue", "endValue")],
                         "list", xml,
                         "%s 按 %s 区间查询。" % (_table(t), col.column))


def spec_column_like(t, col):
    """按单列模糊查（like concat）：只对文本列生成。"""
    name = "selectLike%s" % col.cap
    xml = [
        '  <select id="%s" resultMap="%s">' % (name, _result_map()),
        '    select <include refid="Base_Column_List" /> from %s' % _table(t),
        '    <where>',
        '      <if test="tenantId != null">',
        '        and TENANT_ID = #{tenantId,jdbcType=BIGINT}',
        '      </if>',
        '      <if test="keyword != null and keyword != \'\'">',
        '        and %s like concat(\'%%\', #{keyword,jdbcType=VARCHAR}, \'%%\')'
        % col.column,
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '    order by %s asc' % col.column,
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("Long", "tenantId", "tenantId"),
                          ("String", "keyword", "keyword")],
                         "list", xml,
                         "%s 按 %s 模糊查询。" % (_table(t), col.column))


def spec_column_in(t, col):
    """按单列 in 查（foreach）：入参是集合。"""
    name = "selectIn%s" % col.cap
    item = "itemValue"
    xml = [
        '  <select id="%s" resultMap="%s">' % (name, _result_map()),
        '    select <include refid="Base_Column_List" /> from %s' % _table(t),
        '    <where>',
        '      <if test="tenantId != null">',
        '        and TENANT_ID = #{tenantId,jdbcType=BIGINT}',
        '      </if>',
        '      <if test="valueList != null and valueList.size() > 0">',
        '        and %s in' % col.column,
        '        <foreach collection="valueList" item="%s" open="(" close=")" separator=",">'
        % item,
        '          #{%s,jdbcType=%s}' % (item, col.jdbc),
        '        </foreach>',
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '    order by ID asc',
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("Long", "tenantId", "tenantId"),
                          ("List<%s>" % _boxed(col.jtype), "valueList", "valueList")],
                         "list", xml,
                         "%s 按 %s 集合查询。" % (_table(t), col.column))


def spec_count_column_eq(t, col):
    name = "countBy%sEq" % col.cap
    xml = [
        '  <select id="%s" resultType="java.lang.Long">' % name,
        '    select count(1) from %s' % _table(t),
        '    <where>',
        '      <if test="tenantId != null">',
        '        and TENANT_ID = #{tenantId,jdbcType=BIGINT}',
        '      </if>',
        '      <if test="%s != null">' % col.field,
        '        and %s = #{%s,jdbcType=%s}' % (col.column, col.field, col.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("Long", "tenantId", "tenantId"),
                          (col.jtype, col.field, col.field)],
                         "count", xml,
                         "%s 按 %s 等值统计。" % (_table(t), col.column))


def spec_count_column_range(t, col):
    name = "countBy%sRange" % col.cap
    xml = [
        '  <select id="%s" resultType="java.lang.Long">' % name,
        '    select count(1) from %s' % _table(t),
        '    <where>',
        '      <if test="startValue != null">',
        '        and %s &gt;= #{startValue,jdbcType=%s}' % (col.column, col.jdbc),
        '      </if>',
        '      <if test="endValue != null">',
        '        and %s &lt;= #{endValue,jdbcType=%s}' % (col.column, col.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [(col.jtype, "startValue", "startValue"),
                          (col.jtype, "endValue", "endValue")],
                         "count", xml,
                         "%s 按 %s 区间统计。" % (_table(t), col.column))


def spec_count_column_like(t, col):
    name = "countLike%s" % col.cap
    xml = [
        '  <select id="%s" resultType="java.lang.Long">' % name,
        '    select count(1) from %s' % _table(t),
        '    <where>',
        '      <if test="keyword != null and keyword != \'\'">',
        '        and %s like concat(\'%%\', #{keyword,jdbcType=VARCHAR}, \'%%\')'
        % col.column,
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("String", "keyword", "keyword")],
                         "count", xml,
                         "%s 按 %s 模糊统计。" % (_table(t), col.column))


def spec_two_columns(t, left, right):
    """两列组合等值查：同时压 <if> 组合与多入参映射。"""
    name = "selectBy%sAnd%s" % (left.cap, right.cap)
    xml = [
        '  <select id="%s" resultMap="%s">' % (name, _result_map()),
        '    select <include refid="Base_Column_List" /> from %s' % _table(t),
        '    <where>',
        '      <if test="tenantId != null">',
        '        and TENANT_ID = #{tenantId,jdbcType=BIGINT}',
        '      </if>',
        '      <if test="%s != null">' % left.field,
        '        and %s = #{%s,jdbcType=%s}' % (left.column, left.field, left.jdbc),
        '      </if>',
        '      <if test="%s != null">' % right.field,
        '        and %s = #{%s,jdbcType=%s}' % (right.column, right.field, right.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '    order by %s, %s' % (left.column, right.column),
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("Long", "tenantId", "tenantId"),
                          (left.jtype, left.field, left.field),
                          (right.jtype, right.field, right.field)],
                         "list", xml,
                         "%s 按 %s + %s 组合查询。"
                         % (_table(t), left.column, right.column))


def spec_count_two_columns(t, left, right):
    name = "countBy%sAnd%s" % (left.cap, right.cap)
    xml = [
        '  <select id="%s" resultType="java.lang.Long">' % name,
        '    select count(1) from %s' % _table(t),
        '    <where>',
        '      <if test="%s != null">' % left.field,
        '        and %s = #{%s,jdbcType=%s}' % (left.column, left.field, left.jdbc),
        '      </if>',
        '      <if test="%s != null">' % right.field,
        '        and %s = #{%s,jdbcType=%s}' % (right.column, right.field, right.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [(left.jtype, left.field, left.field),
                          (right.jtype, right.field, right.field)],
                         "count", xml,
                         "%s 按 %s + %s 组合统计。"
                         % (_table(t), left.column, right.column))


def spec_three_columns(t, a, b, c):
    """三列组合等值查：窄表用来把 statement 数顶到目标区间。

    比两列对多一个 <if>，展开后的 SQL 与动态分支都更长；
    MySQL 侧仍是精确匹配，注解与 XML 一致。
    """
    name = "selectBy%sAnd%sAnd%s" % (a.cap, b.cap, c.cap)
    xml = [
        '  <select id="%s" resultMap="%s">' % (name, _result_map()),
        '    select <include refid="Base_Column_List" /> from %s' % _table(t),
        '    <where>',
        '      <if test="tenantId != null">',
        '        and TENANT_ID = #{tenantId,jdbcType=BIGINT}',
        '      </if>',
        '      <if test="%s != null">' % a.field,
        '        and %s = #{%s,jdbcType=%s}' % (a.column, a.field, a.jdbc),
        '      </if>',
        '      <if test="%s != null">' % b.field,
        '        and %s = #{%s,jdbcType=%s}' % (b.column, b.field, b.jdbc),
        '      </if>',
        '      <if test="%s != null">' % c.field,
        '        and %s = #{%s,jdbcType=%s}' % (c.column, c.field, c.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '    order by %s, %s, %s' % (a.column, b.column, c.column),
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [("Long", "tenantId", "tenantId"),
                          (a.jtype, a.field, a.field),
                          (b.jtype, b.field, b.field),
                          (c.jtype, c.field, c.field)],
                         "list", xml,
                         "%s 按 %s + %s + %s 组合查询。"
                         % (_table(t), a.column, b.column, c.column))


def spec_count_three_columns(t, a, b, c):
    name = "countBy%sAnd%sAnd%s" % (a.cap, b.cap, c.cap)
    xml = [
        '  <select id="%s" resultType="java.lang.Long">' % name,
        '    select count(1) from %s' % _table(t),
        '    <where>',
        '      <if test="%s != null">' % a.field,
        '        and %s = #{%s,jdbcType=%s}' % (a.column, a.field, a.jdbc),
        '      </if>',
        '      <if test="%s != null">' % b.field,
        '        and %s = #{%s,jdbcType=%s}' % (b.column, b.field, b.jdbc),
        '      </if>',
        '      <if test="%s != null">' % c.field,
        '        and %s = #{%s,jdbcType=%s}' % (c.column, c.field, c.jdbc),
        '      </if>',
        '      and DEL_FLAG = \'0\'',
        '    </where>',
        '  </select>',
    ]
    return StatementSpec("select", name,
                         [(a.jtype, a.field, a.field),
                          (b.jtype, b.field, b.field),
                          (c.jtype, c.field, c.field)],
                         "count", xml,
                         "%s 按 %s + %s + %s 组合统计。"
                         % (_table(t), a.column, b.column, c.column))


def _boxed(jtype):
    """基本类型装箱 —— 变体只覆盖 Long/Integer/String/Date/BigDecimal/Double，
    没有原生基本类型，这里保持原样但留了分支便于未来加 int/long 列。"""
    return {"int": "Integer", "long": "Long", "double": "Double",
            "boolean": "Boolean"}.get(jtype, jtype)


# ---------------------------------------------------------------------------
# 变体矩阵
# ---------------------------------------------------------------------------

def plan_variants(t):
    """按列的形态与表宽，决定本次生成哪些变体。

    返回 (full_cols, pair_cols, pairs, triples)：
        full_cols : 出满变体（Eq / Range / Like 或 In）的列
        pair_cols : 参与两列对组合的锚点列（目前等于 full_cols）
        pairs     : [(left_col, right_col)] 两列对清单
        triples   : [(a, b, c)] 三列组合清单，只有窄表才非空
    """
    cols = _cols(t)
    usable = [c for c in cols if c.field not in VARIANT_SKIP]

    # 核心列优先：租户 / 业务编码 / 业务名称 / 状态排在最前，保证每张表都有它们
    priority = ["tenantId", "bizCode", "bizName", "status", "createTime", "updateTime"]
    usable.sort(key=lambda c: priority.index(c.field) if c.field in priority else 99)

    # 带 tenantId 入参的变体（单列 Eq / Range / In / Like、两列对、三列组合）里，
    # tenantId 已经占了参数名，若再用 tenantId 列做条件会撞名（javac 直接报
    # 「已在方法中定义了变量 tenantId」）。这类变体统一跳过 tenantId 列。
    usable = [c for c in usable if c.field != "tenantId"]

    # 每覆盖一个列出 5~6 条 statement（Eq / countEq / Range|In / countRange / Like），
    # 两列对出 2 条。每张表只有 15~19 列，所以**所有可用列都出满变体**，
    # 再靠两列对把总数顶到目标：列少的表多铺两列对，列多的表少铺。
    full_cols = usable

    # 反向校准：先用列变体估行数，剩下的行数预算交给两列对。
    # 文本列多出 Like/countLike 两条，必须按类型分别计价，否则文本列多的表会超上限。
    # pair 上限是「无向配对」数 n*(n-1)/2，不是 n*(n-1)——按后者算会白扩一圈。
    est_lines = sum(LINES_PER_TEXT_COL if c.jtype == "String" else LINES_PER_OTHER_COL
                    for c in full_cols)
    max_pairs = len(full_cols) * (len(full_cols) - 1) // 2
    pair_count = 0
    while (pair_count < max_pairs
           and est_lines < LINES_TARGET
           and est_lines + LINES_PER_PAIR <= LINES_MAX):
        pair_count += 1
        est_lines += LINES_PER_PAIR

    # 用「相邻 + 跨列」组合铺满 pair_count 个两列对，保证 (left, right) 不重复
    pairs = []
    pair_seen = set()
    span = 1
    while len(pairs) < pair_count and span < len(full_cols):
        for idx in range(len(full_cols)):
            right_idx = (idx + span) % len(full_cols)
            left, right = full_cols[idx], full_cols[right_idx]
            if left is right:
                continue
            key = (left.field, right.field)
            if key in pair_seen:
                continue
            pair_seen.add(key)
            pairs.append((left, right))
            if len(pairs) >= pair_count:
                break
        span += 1

    # 窄表（<17 列）两列对的天花板太低，铺满也只有 3200~3700 行。
    # 这里再叠一层三列组合，把窄表补进 4000~6000 行区间；
    # 三列组合按「滑动窗口 + 跨度增长」产出，保证三元组不重复。
    triples = []
    if len(full_cols) >= 3:
        est_lines = (sum(LINES_PER_TEXT_COL if c.jtype == "String" else LINES_PER_OTHER_COL
                         for c in full_cols)
                     + len(pairs) * LINES_PER_PAIR)
        triple_seen = set()
        span = 1
        while est_lines < LINES_TARGET and est_lines + LINES_PER_PAIR <= LINES_MAX:
            added = False
            for idx in range(len(full_cols)):
                if est_lines >= LINES_TARGET:
                    break
                a = full_cols[idx]
                b = full_cols[(idx + span) % len(full_cols)]
                c = full_cols[(idx + 2 * span) % len(full_cols)]
                if len({a.field, b.field, c.field}) < 3:
                    continue
                key = (a.field, b.field, c.field)
                if key in triple_seen:
                    continue
                triple_seen.add(key)
                triples.append((a, b, c))
                est_lines += LINES_PER_PAIR
                added = True
            if not added:
                break
            span += 1

    return full_cols, full_cols, pairs, triples


def build_variant_specs(t):
    """产出全部变体 spec（不含默认 9 条），按 seen 去重保证 statement id 唯一。"""
    full_cols, _pair_cols, pairs, triples = plan_variants(t)
    seen = set()
    specs = []

    def push(spec):
        if spec.name in seen:
            return
        seen.add(spec.name)
        specs.append(spec)

    for col in full_cols:
        push(spec_column_eq(t, col))
        push(spec_count_column_eq(t, col))
        if col.jtype == "String":
            push(spec_column_range(t, col))
            push(spec_count_column_range(t, col))
            push(spec_column_like(t, col))
            push(spec_count_column_like(t, col))
        else:
            push(spec_column_in(t, col))
            push(spec_column_range(t, col))
            push(spec_count_column_range(t, col))

    for left, right in pairs:
        push(spec_two_columns(t, left, right))
        push(spec_count_two_columns(t, left, right))

    for a, b, c in triples:
        push(spec_three_columns(t, a, b, c))
        push(spec_count_three_columns(t, a, b, c))

    return specs


# ---------------------------------------------------------------------------
# 注解 SQL 方法（不走 XML，直接写在接口上）
# ---------------------------------------------------------------------------

def annotated_methods(t):
    """返回 10 个注解 SQL 方法的 (文本行, 额外 import) 对。

    真实项目里 XML 与注解 SQL 常常混用：老代码留在 XML，新加的统计/批量小语句
    直接 @Select / @Update / @Delete 写在接口上。插件必须两条链路都能识别，
    所以这里两种都放，且注解方法名统一带 Anno 后缀，与 XML statement 不重名。
    """
    cls = _type_alias(t)
    table = _table(t)
    cols = _cols(t)
    id_col = cols[0]

    def text_col(name):
        return next((c for c in cols if c.field == name), None)

    biz = text_col("bizCode") or cols[min(2, len(cols) - 1)]
    status = text_col("status") or cols[min(4, len(cols) - 1)]
    name_col = text_col("bizName") or biz
    update_col = text_col("updateTime") or cols[-1]

    lines = []
    lines.append("")
    lines.append("    // ---------------------------------------------------------------")
    lines.append("    // 以下是注解 SQL 方法（不走 XML，与上面的 XML statement 并存）。")
    lines.append("    // 真实项目里 XML 与注解 SQL 混用很常见，两条链路插件都要能识别。")
    lines.append("    // ---------------------------------------------------------------")
    lines.append("")

    def block(annotations, signature, doc):
        lines.append("    /**")
        lines.append("     * %s" % doc)
        lines.append("     */")
        for ann in annotations:
            lines.append("    " + ann)
        lines.append("    %s" % signature)
        lines.append("")

    # 1. 按租户查（列清单显式列出，压「注解 SQL 里的列清单 → 实体字段」映射）
    block(['@Select("select " + ALL_COLUMNS + " from " + TABLE',
           '        + " where TENANT_ID = #{tenantId,jdbcType=BIGINT}'
           ' and DEL_FLAG = \'0\' order by CREATE_TIME desc")'],
          "List<%s> selectByTenantAnno(@Param(\"tenantId\") Long tenantId);" % cls,
          "%s 注解版租户查询（显式列清单）。" % table)

    # 2. 按业务编码取单条
    block(['@Select("select " + ALL_COLUMNS + " from " + TABLE',
           '        + " where %s = #{%s,jdbcType=%s} and DEL_FLAG = \'0\' limit 1")'
           % (biz.column, biz.field, biz.jdbc)],
          "%s selectBy%sAnno(@Param(\"%s\") %s %s);"
          % (cls, biz.cap, biz.field, biz.jtype, biz.field),
          "%s 注解版按 %s 取单条。" % (table, biz.column))

    # 3. 名称模糊 + 状态精确
    block(['@Select("select " + ALL_COLUMNS + " from " + TABLE',
           '        + " where %s like concat(\'%%\', #{%s,jdbcType=VARCHAR}, \'%%\')"'
           % (name_col.column, name_col.field),
           '        + " and %s = #{%s,jdbcType=%s} and DEL_FLAG = \'0\'")'
           % (status.column, status.field, status.jdbc)],
          "List<%s> selectByNameAnd%sAnno(@Param(\"%s\") String %s,"
          " @Param(\"%s\") %s %s);"
          % (cls, status.cap, name_col.field, name_col.field,
             status.field, status.jtype, status.field),
          "%s 注解版名称模糊 + 状态精确。" % table)

    # 4. 主键批量取
    block(['@Select("<script>select " + ALL_COLUMNS + " from " + TABLE',
           '        + " where %s in " ' % id_col.column,
           '        + "<foreach collection=\'ids\' item=\'id\' open=\'(\' close=\')\'"',
           '        + " separator=\',\'>#{id}</foreach></script>")'],
          "List<%s> selectByIdsAnno(@Param(\"ids\") List<Long> ids);" % cls,
          "%s 注解版主键批量查询（&lt;script&gt; + foreach）。" % table)

    # 5. 计数
    block(['@Select("select count(1) from " + TABLE',
           '        + " where TENANT_ID = #{tenantId} and DEL_FLAG = \'0\'")'],
          "long countByTenantAnno(@Param(\"tenantId\") Long tenantId);",
          "%s 注解版按租户计数。" % table)

    # 6. 状态更新
    block(['@Update("update " + TABLE + " set %s = #{%s,jdbcType=%s}, "'
           % (status.column, status.field, status.jdbc),
           '        + "%s = now() where %s = #{id,jdbcType=BIGINT}")'
           % (update_col.column, id_col.column)],
          "int update%sAnno(@Param(\"id\") Long id, @Param(\"%s\") %s %s);"
          % (status.cap, status.field, status.jtype, status.field),
          "%s 注解版状态更新。" % table)

    # 7. 主键删除
    block(['@Delete("delete from " + TABLE + " where %s = #{id,jdbcType=BIGINT}")'
           % id_col.column],
          "int deleteByIdAnno(@Param(\"id\") Long id);",
          "%s 注解版按主键物理删除。" % table)

    # 8. 插入单条（@Options 拿自增主键，压注解里多注解并存的解析）
    insert_cols = [c for c in cols if c.field != id_col.field]
    block(['@Insert("insert into " + TABLE',
           '        + " (%s) values (%s)")'
           % (", ".join(c.column for c in insert_cols),
              ", ".join("#{%s,jdbcType=%s}" % (c.field, c.jdbc)
                        for c in insert_cols)),
           '@Options(useGeneratedKeys = true, keyProperty = "%s")' % id_col.field],
          "int insertSelectiveAnno(%s record);" % cls,
          "%s 注解版插入（useGeneratedKeys 回填主键）。" % table)

    # 9. 最大排序号（聚合 + coalesce）
    block(['@Select("select coalesce(max(%s), 0) from " + TABLE'
           % id_col.column,
           '        + " where TENANT_ID = #{tenantId} and DEL_FLAG = \'0\'")'],
          "Long selectMaxIdAnno(@Param(\"tenantId\") Long tenantId);",
          "%s 注解版取租户内最大主键。" % table)

    # 10. 存在性判断
    block(['@Select("select count(1) > 0 from " + TABLE',
           '        + " where %s = #{%s,jdbcType=%s} and DEL_FLAG = \'0\'")'
           % (biz.column, biz.field, biz.jdbc)],
          "boolean existsBy%sAnno(@Param(\"%s\") %s %s);"
          % (biz.cap, biz.field, biz.jtype, biz.field),
          "%s 注解版存在性判断。" % table)

    imports = {
        "org.apache.ibatis.annotations.Delete",
        "org.apache.ibatis.annotations.Insert",
        "org.apache.ibatis.annotations.Options",
        "org.apache.ibatis.annotations.Select",
        "org.apache.ibatis.annotations.Update",
        "java.util.List",
    }
    return lines, imports


# ---------------------------------------------------------------------------
# 三个文件
# ---------------------------------------------------------------------------

def gen_entity(t, seed):
    """与 canonical 的实体同形态：@TableName + @TableId + @TableField + @TableLogic。"""
    cls = t["cls"]
    cols = t["columns"]
    lines = [header(seed), "package %s.entity;" % t["pkg"], ""]
    lines.append("import com.baomidou.mybatisplus.annotation.IdType;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableField;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableId;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableLogic;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableName;")
    for imp in java_imports({c.jtype for c in cols}, {"java.io.Serializable"}):
        lines.append("import %s;" % imp)
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 实体（MyBatis-Plus 标准形态）。" % _table(t))
    lines.append(" *")
    lines.append(" * <p>配套 %sMapper.java（200+ 方法）与 %sMapper.xml（4000+ 行），"
                 % (cls, cls))
    lines.append(" * 用于压测插件在超大 Mapper 文件下的预览与跳转性能。</p>")
    lines.append(" */")
    lines.append('@TableName("%s")' % t["table"])
    lines.append("public class %s implements Serializable {" % cls)
    lines.append("")
    lines.append("    private static final long serialVersionUID = 1L;")
    for c in cols:
        lines.append("")
        lines.append("    /** %s */" % c.label)
        if c.field == "id":
            lines.append('    @TableId(value = "%s", type = IdType.AUTO)' % c.lower_column)
        elif c.field == "delFlag":
            lines.append("    @TableLogic")
            lines.append('    @TableField("%s")' % c.lower_column)
        else:
            lines.append('    @TableField("%s")' % c.lower_column)
        lines.append("    private %s %s;" % (c.jtype, c.field))
    for c in cols:
        lines.append("")
        lines.append("    public %s get%s() {" % (c.jtype, c.cap))
        lines.append("        return %s;" % c.field)
        lines.append("    }")
        lines.append("")
        lines.append("    public void set%s(%s %s) {" % (c.cap, c.jtype, c.field))
        lines.append("        this.%s = %s;" % (c.field, c.field))
        lines.append("    }")
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


def gen_mapper(t, specs, seed, annotated_count):
    """Mapper 接口：extends BaseMapper<Cls>，XML statement 方法 + 注解 SQL 方法。"""
    cls = t["cls"]
    cols = t["columns"]
    col_list = ", ".join(c.column for c in cols)

    imports = set(mapper_imports(t, specs))
    anno_lines, anno_imports = annotated_methods(t)
    imports |= anno_imports

    # 变体把 Date / BigDecimal 等列类型直接暴露成入参（startValue / endValue 等），
    # 而 sqlgen.mapper_imports() 只按 result_kind 补 import——result_kind 是 list/count
    # 时它不会管参数类型，所以这里按实际出现的 jtype 补齐，避免「找不到符号 Date」。
    jtypes = set()
    for spec in specs:
        for jtype, _pname, _pann in spec.params:
            jtypes.add(jtype.replace("List<", "").replace(">", "").strip())
    imports |= set(java_imports(jtypes))

    lines = [header(seed), "package %s.mapper;" % t["pkg"], ""]
    for imp in sorted(imports):
        lines.append("import %s;" % imp)
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 表 Mapper（大文件形态）。" % _table(t))
    lines.append(" *")
    lines.append(" * <p>继承 BaseMapper 拿到通用 CRUD；另有 %d 个自定义语句方法，"
                 % len(specs))
    lines.append(" * 每个都在 %sMapper.xml 里有同名 statement，以及 %d 个注解 SQL 方法"
                 % (cls, annotated_count))
    lines.append(" * （@Select / @Update / @Delete / @Insert 直接写在接口上，不走 XML）。</p>")
    lines.append(" *")
    lines.append(" * <p>这个接口故意做到 200+ 方法 / 4000+ 行 XML，用于复现插件在超大")
    lines.append(" * Mapper 文件下「点开预览就卡死」「Ctrl+B 跳转延迟数秒」的问题。</p>")
    lines.append(" */")
    lines.append("@Mapper")
    lines.append("public interface %sMapper extends BaseMapper<%s> {" % (cls, cls))
    lines.append("")
    lines.append("    /** 物理表名（注解 SQL 里拼接用，避免多张表各写一遍字面量）。 */")
    lines.append('    String TABLE = "%s";' % _table(t))
    lines.append("")
    lines.append("    /** 全列清单（注解 SQL 的 select 列表）。 */")
    lines.append('    String ALL_COLUMNS = "%s";' % quote(col_list))
    lines.append(render_mapper_methods(t, specs, None))
    lines.extend(anno_lines)
    lines.append("}")
    return "\n".join(lines) + "\n"


def gen_xml(t, specs, seed):
    return render_mapper_xml(t, specs, seed, header, xml_header)


# ---------------------------------------------------------------------------
# 入口
# ---------------------------------------------------------------------------

def emit(root, tables, seed, stats):
    for t in tables:
        cls = t["cls"]

        base_specs = build_specs(t)
        variant_specs = build_variant_specs(t)

        # 默认 9 条与变体保证不重名：变体带 Eq/Range/Like/In 后缀，且两列对用不同列
        seen = set()
        specs = []
        for spec in list(base_specs) + list(variant_specs):
            if spec.name in seen:
                continue
            seen.add(spec.name)
            specs.append(spec)

        write_if_changed(java_dir(root, MODULE, "entity") / ("%s.java" % cls),
                         gen_entity(t, seed))
        write_if_changed(java_dir(root, MODULE, "mapper") / ("%sMapper.java" % cls),
                         gen_mapper(t, specs, seed, ANNOTATED_SQL_TARGET))
        write_if_changed(res_dir(root, MODULE, "mapper") / ("%sMapper.xml" % cls),
                         gen_xml(t, specs, seed))

        stats["tables"] += 1
        stats["java"] += 2
        stats["xml"] += 1
