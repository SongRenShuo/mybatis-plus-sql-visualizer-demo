#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mpb-legacy 模块生成器。

和 canonical 的差别全部落在「实体形态」上：这里模拟的是遗留企业系统里那种
注解堆满、字段一半不对应物理列的 MyBatis-Plus 实体。每张表仍产出 5 个 Java 类
+ 1 个 mapper XML，但实体上多了四类插件必须正确处理的注解：

    @TableField(exist = false)    3 个纯瞬态字段（tenantName / tagIdList / extMap），
                                  只在实体里存在，不进 resultMap、不进列清单、
                                  不进 insertBatch 的 values —— 插件跳过它们的依据。
    @TableId(type = ASSIGN_ID)    非自增主键（canonical 是 AUTO），压主键策略分支。
    @TableLogic(value, delval)    带实参的逻辑删除。
    @Version + @TableField        乐观锁字段 revision，它是真实物理列，
                                  必须出现在 resultMap 与 Base_Column_List 里。
    @TableField(fill = ...)       createTime / updateTime 自动填充。

关键约束
--------
sqlgen 是按 t["columns"] 生成 XML 的，所以瞬态字段只写在实体类里，**绝不塞进
t["columns"]**；反过来 revision 是物理列，要在调 sqlgen 之前追加进去 —— 为了不污染
上游共用的表模型，这里用 copy.copy 做浅拷贝，只替换 columns 这一个键。

调用点
------
ServiceImpl 在 canonical 骨架上追加两处遗留写法：
    updateWithVersion  LambdaUpdateWrapper + .eq(Cls::getRevision, ...) + .set(..., +1)
    listWithTags       先 Wrapper 查主列表，再回填瞬态字段 tagIdList
"""

import copy
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent.parent))

from common import (  # noqa: E402
    Col,
    gen_simple_pojo,
    header,
    java_dir,
    java_imports,
    res_dir,
    write_if_changed,
    xml_header,
)
from sqlgen import (  # noqa: E402
    build_specs,
    mapper_imports,
    render_mapper_methods,
    render_mapper_xml,
)

MODULE = "legacy"

# 乐观锁字段：真实物理列，追加进 t["columns"]，因此会进 resultMap / 列清单 / insertBatch
VERSION_COLUMN = Col("revision", "REVISION", "Integer", "INTEGER", "乐观锁版本号")

# 瞬态字段：(Java 类型, 字段名, 注释, 额外 import)
# 只出现在实体类里，不进 t["columns"]，因此不会出现在任何 XML 语句中
TRANSIENT_FIELDS = [
    ("String", "tenantName", "租户名称（非物理列）", ()),
    ("List<Long>", "tagIdList", "标签ID集合（非物理列）", ("java.util.List",)),
    ("Map<String, Object>", "extMap", "扩展属性（非物理列）", ("java.util.Map",)),
]


def legacy_table(t):
    """返回带 revision 列的浅拷贝表模型，原 t 保持不变。"""
    if any(c.field == VERSION_COLUMN.field for c in t["columns"]):
        return copy.copy(t)
    t2 = copy.copy(t)
    t2["columns"] = list(t["columns"]) + [VERSION_COLUMN]
    return t2


def find_col(t, field):
    for c in t["columns"]:
        if c.field == field:
            return c
    return None


# ---------------------------------------------------------------------------
# Java 片段
# ---------------------------------------------------------------------------

def _field_annotations(t, c):
    """按遗留形态给一个物理列挂注解，返回注解行列表（不含字段声明）。"""
    if c.field == "id":
        return ['    @TableId(value = "%s", type = IdType.ASSIGN_ID)' % c.lower_column]
    if c.field == "delFlag":
        return [
            '    @TableLogic(value = "0", delval = "1")',
            '    @TableField("%s")' % c.lower_column,
        ]
    if c.field == VERSION_COLUMN.field:
        return [
            "    @Version",
            '    @TableField("%s")' % c.lower_column,
        ]
    if c.field == "createTime":
        return [
            '    @TableField(value = "%s", fill = FieldFill.INSERT)' % c.lower_column,
        ]
    if c.field == "updateTime":
        return [
            '    @TableField(value = "%s", fill = FieldFill.INSERT_UPDATE)' % c.lower_column,
        ]
    return ['    @TableField("%s")' % c.lower_column]


def gen_entity(t, seed):
    cls = t["cls"]
    cols = t["columns"]
    lines = [header(seed), "package %s.entity;" % t["pkg"], ""]
    lines.append("import com.baomidou.mybatisplus.annotation.FieldFill;")
    lines.append("import com.baomidou.mybatisplus.annotation.IdType;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableField;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableId;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableLogic;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableName;")
    lines.append("import com.baomidou.mybatisplus.annotation.Version;")
    extra = {"java.io.Serializable", "java.util.Date"}
    for _jtype, _field, _label, imps in TRANSIENT_FIELDS:
        extra.update(imps)
    for imp in java_imports({c.jtype for c in cols}, extra):
        lines.append("import %s;" % imp)
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 实体（遗留形态）。" % t["table"].upper())
    lines.append(" *")
    lines.append(" * <p>主键非自增、逻辑删除带实参、乐观锁版本列、时间字段自动填充，")
    lines.append(" * 并额外挂了 %d 个 @TableField(exist = false) 瞬态字段——"
                 % len(TRANSIENT_FIELDS))
    lines.append(" * 它们不对应任何物理列，不应出现在 resultMap 与列清单里。</p>")
    lines.append(" */")
    lines.append('@TableName("%s")' % t["table"])
    lines.append("public class %s implements Serializable {" % cls)
    lines.append("")
    lines.append("    private static final long serialVersionUID = 1L;")
    for c in cols:
        lines.append("")
        lines.append("    /** %s */" % c.label)
        lines.extend(_field_annotations(t, c))
        lines.append("    private %s %s;" % (c.jtype, c.field))
    for jtype, field, label, _imps in TRANSIENT_FIELDS:
        lines.append("")
        lines.append("    /** %s */" % label)
        lines.append("    @TableField(exist = false)")
        modifier = "private transient" if field == "extMap" else "private"
        lines.append("    %s %s %s;" % (modifier, jtype, field))
    getters = [(c.jtype, c.field) for c in cols]
    getters += [(jtype, field) for jtype, field, _label, _imps in TRANSIENT_FIELDS]
    for jtype, field in getters:
        cap = field[:1].upper() + field[1:]
        lines.append("")
        lines.append("    public %s get%s() {" % (jtype, cap))
        lines.append("        return %s;" % field)
        lines.append("    }")
        lines.append("")
        lines.append("    public void set%s(%s %s) {" % (cap, jtype, field))
        lines.append("        this.%s = %s;" % (field, field))
        lines.append("    }")
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


def gen_mapper(t, specs, seed):
    lines = [header(seed), "package %s.mapper;" % t["pkg"], ""]
    for imp in mapper_imports(t, specs):
        lines.append("import %s;" % imp)
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 表 Mapper（遗留形态）。" % t["table"].upper())
    lines.append(" *")
    lines.append(" * <p>继承 BaseMapper 拿到通用 CRUD，另加自定义语句，")
    lines.append(" * 每个都在 %sMapper.xml 里有同名 statement。</p>" % t["cls"])
    lines.append(" */")
    lines.append("@Mapper")
    lines.append("public interface %sMapper extends BaseMapper<%s> {" % (t["cls"], t["cls"]))
    lines.append(render_mapper_methods(t, specs, None))
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


def gen_service(t, seed):
    cls = t["cls"]
    lines = [header(seed), "package %s.service;" % t["pkg"], ""]
    lines.append("import %s.entity.%s;" % (t["pkg"], cls))
    lines.append("import com.baomidou.mybatisplus.core.metadata.IPage;")
    lines.append("import com.baomidou.mybatisplus.extension.plugins.pagination.Page;")
    lines.append("import java.math.BigDecimal;")
    lines.append("import java.util.List;")
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 服务接口（遗留形态的 Wrapper / Page 调用点）。" % t["table"].upper())
    lines.append(" */")
    lines.append("public interface %sService {" % cls)
    lines.append("")
    lines.append("    List<%s> listByTenant(Long tenantId);" % cls)
    lines.append("")
    lines.append("    %s getByCode(String bizCode);" % cls)
    lines.append("")
    lines.append("    List<%s> listByName(String bizName, String status);" % cls)
    lines.append("")
    lines.append("    int updateStatus(Long id, String status);")
    lines.append("")
    lines.append("    long countByTenant(Long tenantId);")
    lines.append("")
    lines.append("    List<%s> pageList(Long tenantId, String keyword);" % cls)
    lines.append("")
    lines.append("    int deleteByCode(String bizCode);")
    lines.append("")
    lines.append("    IPage<%s> pageByTenant(Page<%s> page, Long tenantId);" % (cls, cls))
    lines.append("")
    lines.append("    int saveBatchList(List<%s> records);" % cls)
    lines.append("")
    lines.append("    BigDecimal sumAmount(Long tenantId, List<String> statusList);")
    lines.append("")
    lines.append("    List<%s> selectByWrapperCondition(String bizCode, String status);" % cls)
    lines.append("")
    lines.append("    int updateWithVersion(%s record);" % cls)
    lines.append("")
    lines.append("    List<%s> listWithTags(Long tenantId);" % cls)
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


def gen_service_impl(t, seed):
    cls = t["cls"]
    has_update_time = find_col(t, "updateTime") is not None
    lines = [header(seed), "package %s.service.impl;" % t["pkg"], ""]
    lines.append("import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;")
    lines.append("import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;")
    lines.append("import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;")
    lines.append("import com.baomidou.mybatisplus.core.metadata.IPage;")
    lines.append("import com.baomidou.mybatisplus.extension.plugins.pagination.Page;")
    lines.append("import %s.entity.%s;" % (t["pkg"], cls))
    lines.append("import %s.mapper.%sMapper;" % (t["pkg"], cls))
    lines.append("import %s.service.%sService;" % (t["pkg"], cls))
    lines.append("import java.math.BigDecimal;")
    if has_update_time:
        lines.append("import java.util.Date;")
    lines.append("import java.util.ArrayList;")
    lines.append("import java.util.List;")
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 服务实现（遗留形态）。" % t["table"].upper())
    lines.append(" *")
    lines.append(" * <p>Wrapper 链式续写、Lambda 与字符串列名两种写法混用，两处「一条方法里两次查询」，")
    lines.append(" * 另有乐观锁更新与瞬态字段回填两个遗留系统典型写法。</p>")
    lines.append(" */")
    lines.append("public class %sServiceImpl implements %sService {" % (cls, cls))
    lines.append("")
    lines.append("    private final %sMapper mapper;" % cls)
    lines.append("")
    lines.append("    public %sServiceImpl(%sMapper mapper) {" % (cls, cls))
    lines.append("        this.mapper = mapper;")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public List<%s> listByTenant(Long tenantId) {" % cls)
    lines.append("        LambdaQueryWrapper<%s> wrapper = new LambdaQueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(%s::getTenantId, tenantId)" % cls)
    lines.append('                .eq(%s::getDelFlag, "0")' % cls)
    lines.append("                .orderByDesc(%s::getCreateTime);" % cls)
    lines.append("        return mapper.selectList(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public %s getByCode(String bizCode) {" % cls)
    lines.append("        LambdaQueryWrapper<%s> wrapper = new LambdaQueryWrapper<%s>();" % (cls, cls))
    lines.append('        wrapper.eq(%s::getBizCode, bizCode).eq(%s::getDelFlag, "0");' % (cls, cls))
    lines.append("        return mapper.selectOne(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public List<%s> listByName(String bizName, String status) {" % cls)
    lines.append("        LambdaQueryWrapper<%s> wrapper = new LambdaQueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.like(%s::getBizName, bizName).eq(%s::getStatus, status);" % (cls, cls))
    lines.append("        return mapper.selectList(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public int updateStatus(Long id, String status) {")
    lines.append("        %s entity = new %s();" % (cls, cls))
    lines.append("        entity.setStatus(status);")
    if has_update_time:
        lines.append("        entity.setUpdateTime(new Date());")
    lines.append("        LambdaUpdateWrapper<%s> wrapper = new LambdaUpdateWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(%s::getId, id);" % cls)
    lines.append("        return mapper.update(entity, wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public long countByTenant(Long tenantId) {")
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append('        wrapper.eq("tenant_id", tenantId).eq("del_flag", "0");')
    lines.append("        Long count = mapper.selectCount(wrapper);")
    lines.append("        return count == null ? 0L : count.longValue();")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public List<%s> pageList(Long tenantId, String keyword) {" % cls)
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append('        wrapper.eq("tenant_id", tenantId)')
    lines.append('                .like("biz_name", keyword)')
    lines.append('                .orderByDesc("create_time");')
    lines.append("        return mapper.selectList(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public int deleteByCode(String bizCode) {")
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append('        wrapper.eq("biz_code", bizCode);')
    lines.append("        return mapper.delete(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public IPage<%s> pageByTenant(Page<%s> page, Long tenantId) {" % (cls, cls))
    lines.append("        page.setOptimizeCountSql(false);")
    lines.append("        page.setSearchCount(true);")
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append('        wrapper.eq("tenant_id", tenantId).eq("del_flag", "0");')
    lines.append("        return mapper.selectPage(page, wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public int saveBatchList(List<%s> records) {" % cls)
    lines.append("        return mapper.insertBatch(records);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public BigDecimal sumAmount(Long tenantId, List<String> statusList) {")
    lines.append("        return mapper.sumAmountByStatus(tenantId, statusList);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public List<%s> selectByWrapperCondition(String bizCode, String status) {" % cls)
    lines.append("        %s query = new %s();" % (cls, cls))
    lines.append("        query.setBizCode(bizCode);")
    lines.append("        query.setStatus(status);")
    lines.append("        List<%s> list = mapper.selectByCondition(query.getTenantId(), query);" % cls)
    lines.append("        if (list.isEmpty()) {")
    lines.append("            list = mapper.selectByTenant(query.getTenantId(), bizCode, status, null);")
    lines.append("        }")
    lines.append("        return list;")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public int updateWithVersion(%s record) {" % cls)
    lines.append("        LambdaUpdateWrapper<%s> wrapper = new LambdaUpdateWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(%s::getId, record.getId())" % cls)
    lines.append("                .eq(%s::getRevision, record.getRevision())" % cls)
    lines.append("                .set(%s::getStatus, record.getStatus())" % cls)
    lines.append("                .set(%s::getRevision, record.getRevision() + 1);" % cls)
    lines.append("        return mapper.update(null, wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public List<%s> listWithTags(Long tenantId) {" % cls)
    lines.append("        LambdaQueryWrapper<%s> wrapper = new LambdaQueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(%s::getTenantId, tenantId)" % cls)
    lines.append('                .eq(%s::getDelFlag, "0")' % cls)
    lines.append("                .orderByAsc(%s::getId);" % cls)
    lines.append("        List<%s> records = mapper.selectList(wrapper);" % cls)
    lines.append("        for (%s record : records) {" % cls)
    lines.append("            List<Long> tags = new ArrayList<Long>();")
    lines.append("            tags.add(record.getId());")
    lines.append("            if (record.getTenantId() != null) {")
    lines.append("                tags.add(record.getTenantId());")
    lines.append("            }")
    lines.append("            record.setTagIdList(tags);")
    lines.append('            record.setTenantName("tenant-" + record.getTenantId());')
    lines.append("        }")
    lines.append("        return records;")
    lines.append("    }")
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


def gen_vo(t, seed):
    cls = t["cls"] + "VO"
    cols = [c for c in t["columns"] if c.field != "id"][:5]
    return gen_simple_pojo("%s.vo" % t["pkg"], cls, cols,
                           "%s 页面展示对象。" % t["table"].upper(), seed)


def emit(root, tables, seed, stats):
    for t in tables:
        # 物理列版本（含 revision）用于 XML / Mapper / VO；原 t 不被改动
        tt = legacy_table(t)
        base = t["cls"]
        specs = build_specs(tt)

        write_if_changed(java_dir(root, MODULE, "entity") / ("%s.java" % base),
                         gen_entity(tt, seed))
        write_if_changed(java_dir(root, MODULE, "mapper") / ("%sMapper.java" % base),
                         gen_mapper(tt, specs, seed))
        write_if_changed(java_dir(root, MODULE, "service") / ("%sService.java" % base),
                         gen_service(tt, seed))
        write_if_changed(java_dir(root, MODULE, "service.impl") / ("%sServiceImpl.java" % base),
                         gen_service_impl(tt, seed))
        write_if_changed(java_dir(root, MODULE, "vo") / ("%sVO.java" % base),
                         gen_vo(tt, seed))
        write_if_changed(res_dir(root, MODULE, "mapper") / ("%sMapper.xml" % base),
                         render_mapper_xml(tt, specs, seed, header, xml_header))

        stats["tables"] += 1
        stats["java"] += 5
        stats["xml"] += 1
