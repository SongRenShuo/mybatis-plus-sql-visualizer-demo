#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Mapper 方法 + mapper XML 语句的成对生成层。

为什么单独一层
--------------
插件的核心能力是「在 Mapper 接口方法上点开预览、看到 XML 里对应语句展开后的 SQL」。
这要求语料里 **接口方法名与 XML statement id 严格一一对应**，否则插件走的是
「找不到 XML，退化到 BaseMapper 推断」的分支，压不到 XML 解析链路。

所以这里用 StatementSpec 把两边一起描述：一个 spec 同时产出
    - `<select id="...">` 等 XML 块
    - Java 接口方法声明
两边由同一份 spec 生成，天然不会漂移。

规格
----
    kind        : select / selectOne / insert / update / delete
    name        : statement id == 方法名
    params      : [(javaType, 参数名 or None, @Param 值 or None)]
    result      : 返回类型描述（由调用方按 spec.result_kind 决定具体泛型）
    xml         : 已渲染好的 XML 行列表

result_kind
    list        : List<T>
    one         : T
    page        : IPage<T>
    count       : Long
    int         : int
    void        : void
"""

from common import java_imports


def _cols(t):
    return t["columns"]


def _col_list(t, upper=True):
    if upper:
        return ", ".join(c.column for c in _cols(t))
    return ", ".join(c.field for c in _cols(t))


def _result_map(t):
    return "BaseResultMap"


def _table(t):
    return t["table"].upper()


def _type_alias(t):
    return t["cls"]


class StatementSpec(object):
    __slots__ = ("kind", "name", "params", "result_kind", "xml", "doc")

    def __init__(self, kind, name, params, result_kind, xml, doc=""):
        self.kind = kind
        self.name = name
        self.params = params
        self.result_kind = result_kind
        self.xml = xml
        self.doc = doc

    def param_holders(self):
        """把参数还原成 #{...} 里的占位名（@Param 优先）。"""
        holders = []
        for _jtype, pname, pann in self.params:
            holders.append(pann or pname or "value")
        return holders


# ---------------------------------------------------------------------------
# 单条语句构造器：每个都返回 StatementSpec
# ---------------------------------------------------------------------------

def spec_select_by_tenant(t, name="selectByTenant"):
    """最典型的「租户 + 逻辑删除 + 可选状态 + 可选编码集合」查询。

    覆盖 <where>/<if>/<choose>/<foreach> 四类动态标签，
    是插件展开动态 SQL 时最常踩的组合。
    """
    cols = _cols(t)
    xml = []
    xml.append('  <select id="%s" resultMap="%s">' % (name, _result_map(t)))
    xml.append('    select <include refid="Base_Column_List" /> from %s' % _table(t))
    xml.append('    <where>')
    xml.append('      <if test="tenantId != null">')
    xml.append('        and TENANT_ID = #{tenantId,jdbcType=BIGINT}')
    xml.append('      </if>')
    xml.append('      <if test="bizCode != null and bizCode != \'\'">')
    xml.append('        and BIZ_CODE = #{bizCode,jdbcType=VARCHAR}')
    xml.append('      </if>')
    xml.append('      <choose>')
    xml.append('        <when test="status != null">')
    xml.append('          and STATUS = #{status,jdbcType=VARCHAR}')
    xml.append('        </when>')
    xml.append('        <otherwise>')
    xml.append('          and DEL_FLAG = \'0\'')
    xml.append('        </otherwise>')
    xml.append('      </choose>')
    xml.append('      <if test="codes != null and codes.size() > 0">')
    xml.append('        and BIZ_CODE in')
    xml.append('        <foreach collection="codes" item="code" open="(" close=")" separator=",">')
    xml.append('          #{code,jdbcType=VARCHAR}')
    xml.append('        </foreach>')
    xml.append('      </if>')
    xml.append('    </where>')
    xml.append('    order by CREATE_TIME desc')
    xml.append('  </select>')
    params = [
        ("Long", "tenantId", "tenantId"),
        ("String", "bizCode", "bizCode"),
        ("String", "status", "status"),
        ("List<String>", "codes", "codes"),
    ]
    return StatementSpec("select", name, params, "list", xml,
                         "%s 按租户/状态/编码集合查询。" % _table(t))


def spec_select_page(t, name="selectPageByTenant"):
    """分页查询：插件要能在 IPage<T> 返回类型上推回实体。"""
    xml = []
    xml.append('  <select id="%s" resultMap="%s">' % (name, _result_map(t)))
    xml.append('    select <include refid="Base_Column_List" /> from %s' % _table(t))
    xml.append('    <where>')
    xml.append('      <if test="ew != null">')
    xml.append('        ${ew.sqlSegment}')
    xml.append('      </if>')
    xml.append('    </where>')
    xml.append('    order by CREATE_TIME desc')
    xml.append('  </select>')
    params = [
        ("IPage<%s>" % _type_alias(t), "page", "page"),
        ("Wrapper<%s>" % _type_alias(t), "queryWrapper", "ew"),
    ]
    return StatementSpec("select", name, params, "page", xml,
                         "%s 分页查询（Wrapper 条件走 ${ew.sqlSegment}）。" % _table(t))


def spec_select_by_condition(t, name="selectByCondition"):
    """全字段可选等值查询 + bind 变量：压 <bind> 与大量 <if> 的展开。"""
    cols = _cols(t)
    xml = []
    xml.append('  <select id="%s" parameterType="%s" resultMap="%s">'
               % (name, t["entity_fqn"], _result_map(t)))
    xml.append('    <bind name="devicePrefix" value="\'%s-\' + tenantId" />' % t["table"][:6])
    xml.append('    select <include refid="Base_Column_List" /> from %s' % _table(t))
    xml.append('    <trim prefix="where" prefixOverrides="and |or ">')
    for c in cols:
        if c.field == "delFlag":
            continue
        if c.jtype == "String":
            xml.append('      <if test="query.%s != null and query.%s != \'\'">'
                       % (c.field, c.field))
            xml.append('        and %s like concat(\'%%\', #{query.%s,jdbcType=%s}, \'%%\')'
                       % (c.column, c.field, c.jdbc))
            xml.append('      </if>')
        else:
            xml.append('      <if test="query.%s != null">' % c.field)
            xml.append('        and %s = #{query.%s,jdbcType=%s}'
                       % (c.column, c.field, c.jdbc))
            xml.append('      </if>')
    xml.append('    </trim>')
    xml.append('    order by ID asc')
    xml.append('  </select>')
    params = [("Long", "tenantId", "tenantId"), (t["entity_fqn"], "query", "query")]
    return StatementSpec("select", name, params, "list", xml,
                         "%s 全字段可选等值/模糊查询（bind + trim）。" % _table(t))


def spec_select_by_id(t, name="selectDetailById"):
    xml = []
    xml.append('  <select id="%s" parameterType="java.lang.Long" resultMap="%s">'
               % (name, _result_map(t)))
    xml.append('    select <include refid="Base_Column_List" /> from %s' % _table(t))
    xml.append('    where ID = #{id,jdbcType=BIGINT}')
    xml.append('  </select>')
    return StatementSpec("selectOne", name, [("Long", "id", "id")], "one", xml,
                         "%s 按主键查详情。" % _table(t))


def spec_insert_batch(t, name="insertBatch"):
    """批量插入：<foreach> 拼多值 values，插件要能还原出完整列清单。"""
    cols = _cols(t)
    xml = []
    xml.append('  <insert id="%s" parameterType="java.util.List">' % name)
    xml.append('    insert into %s (%s) values' % (_table(t), _col_list(t)))
    xml.append('    <foreach collection="list" item="item" separator=",">')
    xml.append('      (%s)' % ", ".join("#{item.%s,jdbcType=%s}" % (c.field, c.jdbc)
                                        for c in cols))
    xml.append('    </foreach>')
    xml.append('  </insert>')
    return StatementSpec("insert", name, [("List<%s>" % _type_alias(t), "list", "list")],
                         "int", xml, "%s 批量插入。" % _table(t))


def spec_update_selective(t, name="updateByTenant"):
    """<set> + <if> 选择性更新：列数越多，展开后的 SQL 越长。"""
    cols = _cols(t)
    xml = []
    xml.append('  <update id="%s" parameterType="%s">' % (name, t["entity_fqn"]))
    xml.append('    update %s' % _table(t))
    xml.append('    <set>')
    for c in cols:
        if c.field in ("id", "tenantId"):
            continue
        xml.append('      <if test="%s != null">%s = #{%s,jdbcType=%s},</if>'
                   % (c.field, c.column, c.field, c.jdbc))
    xml.append('    </set>')
    xml.append('    where TENANT_ID = #{tenantId,jdbcType=BIGINT}')
    xml.append('    <if test="bizCode != null">')
    xml.append('      and BIZ_CODE = #{bizCode,jdbcType=VARCHAR}')
    xml.append('    </if>')
    xml.append('  </update>')
    params = [(t["entity_fqn"], "record", "record")]
    return StatementSpec("update", name, params, "int", xml,
                         "%s 按租户选择性更新。" % _table(t))


def spec_delete_by_tenant(t, name="deleteByTenant"):
    xml = []
    xml.append('  <delete id="%s" parameterType="java.lang.Long">' % name)
    xml.append('    delete from %s where TENANT_ID = #{tenantId,jdbcType=BIGINT}' % _table(t))
    xml.append('    <choose>')
    xml.append('      <when test="tenantId != null">and DEL_FLAG = \'0\'</when>')
    xml.append('      <otherwise>and 1 = 0</otherwise>')
    xml.append('    </choose>')
    xml.append('  </delete>')
    return StatementSpec("delete", name, [("Long", "tenantId", "tenantId")], "int", xml,
                         "%s 按租户删除。" % _table(t))


def spec_count_by_tenant(t, name="countByTenant"):
    xml = []
    xml.append('  <select id="%s" parameterType="java.lang.Long" resultType="java.lang.Long">'
               % name)
    xml.append('    select count(1) from %s' % _table(t))
    xml.append('    <where>')
    xml.append('      <if test="tenantId != null">')
    xml.append('        and TENANT_ID = #{tenantId,jdbcType=BIGINT}')
    xml.append('      </if>')
    xml.append('      and DEL_FLAG = \'0\'')
    xml.append('    </where>')
    xml.append('  </select>')
    return StatementSpec("select", name, [("Long", "tenantId", "tenantId")], "count", xml,
                         "%s 按租户统计。" % _table(t))


def spec_aggregate_by_status(t, name="sumAmountByStatus"):
    """带聚合函数的查询：插件要能认出 resultType 而非 resultMap 的分支。"""
    cols = _cols(t)
    value_col = next((c for c in cols if c.jtype == "BigDecimal"), None)
    target = value_col.column if value_col else "ID"
    jdbc = value_col.jdbc if value_col else "BIGINT"
    xml = []
    xml.append('  <select id="%s" resultType="java.math.BigDecimal">' % name)
    xml.append('    select coalesce(sum(%s), 0) from %s' % (target, _table(t)))
    xml.append('    <where>')
    xml.append('      <if test="tenantId != null">')
    xml.append('        and TENANT_ID = #{tenantId,jdbcType=BIGINT}')
    xml.append('      </if>')
    xml.append('      <if test="statusList != null and statusList.size() > 0">')
    xml.append('        and STATUS in')
    xml.append('        <foreach collection="statusList" item="st" open="(" close=")" separator=",">')
    xml.append('          #{st,jdbcType=VARCHAR}')
    xml.append('        </foreach>')
    xml.append('      </if>')
    xml.append('      and DEL_FLAG = \'0\'')
    xml.append('    </where>')
    xml.append('  </select>')
    params = [
        ("Long", "tenantId", "tenantId"),
        ("List<String>", "statusList", "statusList"),
    ]
    return StatementSpec("select", name, params, "decimal", xml,
                         "%s 按状态汇总金额（resultType 分支）。" % _table(t))


# ---------------------------------------------------------------------------
# 组装
# ---------------------------------------------------------------------------

# 默认语句集：canonical / wide / legacy 共用这一套 9 条
DEFAULT_SPECS = [
    spec_select_by_tenant,
    spec_select_page,
    spec_select_by_condition,
    spec_select_by_id,
    spec_insert_batch,
    spec_update_selective,
    spec_delete_by_tenant,
    spec_count_by_tenant,
    spec_aggregate_by_status,
]


def build_specs(t):
    return [factory(t) for factory in DEFAULT_SPECS]


def render_mapper_xml(t, specs, seed, header_fn, xml_header_fn):
    """把 specs 渲染成完整 mapper XML 文本。"""
    lines = [xml_header_fn(seed).rstrip("\n")]
    lines.append('<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"'
                 ' "http://mybatis.org/dtd/mybatis-3-mapper.dtd">')
    lines.append('<mapper namespace="%s">' % t["mapper_fqn"])
    lines.append('  <resultMap id="BaseResultMap" type="%s">' % t["entity_fqn"])
    for i, c in enumerate(_cols(t)):
        tag = "id" if i == 0 else "result"
        lines.append('    <%s column="%s" jdbcType="%s" property="%s" />'
                     % (tag, c.column, c.jdbc, c.field))
    lines.append('  </resultMap>')
    lines.append('  <sql id="Base_Column_List">')
    lines.append('    ' + ", ".join(c.column for c in _cols(t)))
    lines.append('  </sql>')
    for spec in specs:
        lines.extend(spec.xml)
    lines.append('</mapper>')
    return "\n".join(lines) + "\n"


def render_mapper_methods(t, specs, import_lines):
    """按 specs 渲染接口方法声明（含 @Param 注解）。"""
    out = []
    for spec in specs:
        if spec.doc:
            out.append("")
            out.append("    /**")
            out.append("     * %s" % spec.doc)
            out.append("     */")
        args = []
        for jtype, pname, pann in spec.params:
            if pann and pann != pname:
                args.append('@Param("%s") %s %s' % (pann, jtype, pname))
            else:
                args.append("%s %s" % (jtype, pname))
        out.append("    %s %s(%s);" % (result_java_type(t, spec), spec.name,
                                       ", ".join(args)))
    return "\n".join(out)


def result_java_type(t, spec):
    cls = _type_alias(t)
    kind = spec.result_kind
    if kind == "list":
        return "List<%s>" % cls
    if kind == "one":
        return cls
    if kind == "page":
        return "IPage<%s>" % cls
    if kind == "count":
        return "Long"
    if kind == "decimal":
        return "BigDecimal"
    if kind == "int":
        return "int"
    return "void"


def mapper_imports(t, specs):
    """按结果类型与参数类型收集接口需要的 import。

    参数侧必须扫全：变体语句会把 Date / BigDecimal / Double 这类类型直接暴露成
    入参（如 startValue/endValue），漏掉就会报「找不到符号 Date」。
    """
    imports = {
        "com.baomidou.mybatisplus.core.mapper.BaseMapper",
        t["entity_fqn"],
        "org.apache.ibatis.annotations.Mapper",
    }
    kinds = {s.result_kind for s in specs}
    if "list" in kinds:
        imports.add("java.util.List")
    if "page" in kinds:
        imports.add("com.baomidou.mybatisplus.core.metadata.IPage")
        imports.add("com.baomidou.mybatisplus.core.conditions.Wrapper")
    if "decimal" in kinds:
        imports.add("java.math.BigDecimal")

    # 参数类型：泛型容器与常见标量都要覆盖
    param_types = [jtype for s in specs for jtype, _p, _a in s.params]
    for jtype in param_types:
        if "List<" in jtype:
            imports.add("java.util.List")
        if "Wrapper<" in jtype:
            imports.add("com.baomidou.mybatisplus.core.conditions.Wrapper")
        if "IPage<" in jtype:
            imports.add("com.baomidou.mybatisplus.core.metadata.IPage")
        if "Map<" in jtype:
            imports.add("java.util.Map")
        # 标量的全限定名（只处理本项目会出现的那几个，避免误加 java.lang.*）
        imports.update(java_imports({jtype}))

    if any(a for _t, _p, a in sum((s.params for s in specs), []) if a):
        imports.add("org.apache.ibatis.annotations.Param")
    return sorted(imports)
