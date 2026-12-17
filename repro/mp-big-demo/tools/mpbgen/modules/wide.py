#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mpb-wide 模块生成器（宽表形态）。

每张表产出 5 个 Java 类 + 1 个 mapper XML，骨架与 canonical 一致：

    entity/<Cls>.java             @TableName + @TableId + @TableField + @TableLogic
    mapper/<Cls>Mapper.java       extends BaseMapper<Cls> + 9 个自定义语句方法
    service/<Cls>Service.java     服务接口
    service/impl/<Cls>ServiceImpl.java
    vo/<Cls>VO.java               页面展示对象（前 8 个非主键列）
    resources/mapper/<Cls>Mapper.xml

与 canonical 的唯一实质差别是「特别宽」：build_columns("wide", rng) 给出基础 9 列
外加 55~65 个扩展列，单表 64~74 列。所以本模块刻意把宽表才有的压力点做足：

    1. 实体里**每一列**都写 @TableField("物理列名")，一个不省——列越多，注解索引越重；
    2. resultMap 全列 <result>/<id> 映射 + Base_Column_List 全列展开（由 sqlgen 产出）；
    3. ServiceImpl 里多一个 selectWideColumns(Long tenantId)，用 LambdaQueryWrapper
       的 .select(...) 显式列出 20+ 个列引用；
    4. ServiceImpl 里多一个 updateWideColumns(Cls record)，用 LambdaUpdateWrapper
       的 .set(...) 显式设置 15+ 个列——这两处是插件「Lambda 方法引用 → 物理列名」
       反查在宽表上最容易漏列/错列的调用点。

所有表名、类名、列名一律从表模型 t 推导，不写死；tables 支持 1~N 张。
"""

import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent.parent))

from common import (  # noqa: E402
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

MODULE = "wide"

# 宽表压力点规模（题目要求 20+ / 15+）。select 清单取 4 的倍数，
# 正好铺满 4 行、每行 6 个方法引用，不出半行。
WIDE_SELECT_MIN = 24
WIDE_UPDATE_MIN = 18

# select 的 .select(...) 每行放多少个方法引用
SELECT_REFS_PER_LINE = 6

# VO 取前 N 个非主键列
VO_COLUMN_LIMIT = 8

# 实体里必须打 @TableId / @TableLogic 的列名。列集与 canonical 同源（BASE_COLUMNS），
# 但万一将来列集裁剪掉了 delFlag，逻辑删除注解也不会挂到别的列上。
ID_FIELD = "id"
LOGIC_DELETE_FIELD = "delFlag"


# ---------------------------------------------------------------------------
# 列挑选工具：只依赖 t，不依赖具体列名
# ---------------------------------------------------------------------------

def _wide_columns(t, limit):
    """按表内列顺序取前 limit 个列，主键优先排最前。

    .select(...) / .set(...) 用到的列必须来自 t["columns"] 本身，
    这样 getter 一定存在，宽表上不会因为列集差异编译不过。
    """
    cols = t["columns"]
    head = [c for c in cols if c.field == ID_FIELD]
    rest = [c for c in cols if c.field != ID_FIELD]
    return (head + rest)[:limit]


def _chunk(items, size):
    for i in range(0, len(items), size):
        yield items[i:i + size]


# ---------------------------------------------------------------------------
# 实体
# ---------------------------------------------------------------------------

def gen_entity(t, seed):
    cls = t["cls"]
    cols = t["columns"]
    lines = [header(seed, ["宽表：单表 %d 列，每列都显式映射物理列名。" % len(cols)]),
             "package %s.entity;" % t["pkg"], ""]
    lines.append("import com.baomidou.mybatisplus.annotation.IdType;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableField;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableId;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableLogic;")
    lines.append("import com.baomidou.mybatisplus.annotation.TableName;")
    for imp in java_imports({c.jtype for c in cols}, {"java.io.Serializable"}):
        lines.append("import %s;" % imp)
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 实体（宽表形态，共 %d 列）。" % (t["table"].upper(), len(cols)))
    lines.append(" */")
    lines.append('@TableName("%s")' % t["table"])
    lines.append("public class %s implements Serializable {" % cls)
    lines.append("")
    lines.append("    private static final long serialVersionUID = 1L;")
    for c in cols:
        lines.append("")
        lines.append("    /** %s */" % c.label)
        if c.field == ID_FIELD:
            lines.append('    @TableId(value = "%s", type = IdType.AUTO)' % c.lower_column)
        elif c.field == LOGIC_DELETE_FIELD:
            lines.append("    @TableLogic")
            lines.append('    @TableField("%s")' % c.lower_column)
        else:
            # 宽表口径：每一列都写 @TableField，不省略、不靠驼峰推断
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


# ---------------------------------------------------------------------------
# Mapper 接口
# ---------------------------------------------------------------------------

def gen_mapper(t, specs, seed):
    lines = [header(seed), "package %s.mapper;" % t["pkg"], ""]
    for imp in mapper_imports(t, specs):
        lines.append("import %s;" % imp)
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 宽表 Mapper。" % t["table"].upper())
    lines.append(" *")
    lines.append(" * <p>继承 BaseMapper 拿到通用 CRUD，另加 %d 个自定义语句，"
                 % len(specs))
    lines.append(" * 每个都在 %sMapper.xml 里有同名 statement；" % t["cls"])
    lines.append(" * XML 侧 resultMap 与 Base_Column_List 都按 %d 列全量展开。</p>"
                 % len(t["columns"]))
    lines.append(" */")
    lines.append("@Mapper")
    lines.append("public interface %sMapper extends BaseMapper<%s> {" % (t["cls"], t["cls"]))
    lines.append(render_mapper_methods(t, specs, None))
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


# ---------------------------------------------------------------------------
# 服务接口
# ---------------------------------------------------------------------------

def gen_service(t, seed):
    cls = t["cls"]
    select_cols = _wide_columns(t, WIDE_SELECT_MIN)
    update_cols = _wide_columns(t, WIDE_UPDATE_MIN)
    lines = [header(seed), "package %s.service;" % t["pkg"], ""]
    lines.append("import %s.entity.%s;" % (t["pkg"], cls))
    lines.append("import com.baomidou.mybatisplus.core.metadata.IPage;")
    lines.append("import com.baomidou.mybatisplus.extension.plugins.pagination.Page;")
    lines.append("import java.math.BigDecimal;")
    lines.append("import java.util.List;")
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 服务接口（宽表 Wrapper / Page 调用点）。" % t["table"].upper())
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
    lines.append("    /**")
    lines.append("     * 显式列清单查询：只查 %d 列，压「长 select 清单」的 SQL 预览。"
                 % len(select_cols))
    lines.append("     */")
    lines.append("    List<%s> selectWideColumns(Long tenantId);" % cls)
    lines.append("")
    lines.append("    /**")
    lines.append("     * 显式列清单更新：只 set %d 列，压「长 set 清单」的 SQL 预览。"
                 % len(update_cols))
    lines.append("     */")
    lines.append("    int updateWideColumns(%s record);" % cls)
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


# ---------------------------------------------------------------------------
# 服务实现
# ---------------------------------------------------------------------------

def _append_wide_select(lines, t):
    """LambdaQueryWrapper.select(...) 显式列清单，每条链一批方法引用。"""
    cls = t["cls"]
    cols = _wide_columns(t, WIDE_SELECT_MIN)
    lines.append("    @Override")
    lines.append("    public List<%s> selectWideColumns(Long tenantId) {" % cls)
    lines.append("        LambdaQueryWrapper<%s> wrapper = new LambdaQueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.select(")
    refs = ["%s::get%s" % (cls, c.cap) for c in cols]
    chunks = list(_chunk(refs, SELECT_REFS_PER_LINE))
    for i, chunk in enumerate(chunks):
        tail = ")" if i == len(chunks) - 1 else ","
        lines.append("                " + ", ".join(chunk) + tail)
    lines.append("                .eq(%s::getTenantId, tenantId)" % cls)
    lines.append('                .eq(%s::getDelFlag, "0")' % cls)
    lines.append("                .orderByDesc(%s::getId);" % cls)
    lines.append("        return mapper.selectList(wrapper);")
    lines.append("    }")
    lines.append("")


def _append_wide_update(lines, t):
    """LambdaUpdateWrapper.set(...) 显式列清单，从 record 取值回写。

    每个 .set(列引用, 值) 是一条独立调用（MP 的 set 是三参 condition 重载），
    一条列清单铺开来就是一串 .set，反查链路一目了然。
    """
    cls = t["cls"]
    cols = _wide_columns(t, WIDE_UPDATE_MIN)
    lines.append("    @Override")
    lines.append("    public int updateWideColumns(%s record) {" % cls)
    lines.append("        if (record == null || record.getId() == null) {")
    lines.append("            return 0;")
    lines.append("        }")
    lines.append("        LambdaUpdateWrapper<%s> wrapper = new LambdaUpdateWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper")
    for c in cols:
        lines.append('                .set(%s::get%s, record.get%s())'
                     % (cls, c.cap, c.cap))
    lines[-1] = lines[-1] + ";"
    lines.append("        wrapper.eq(%s::getId, record.getId());" % cls)
    lines.append("        return mapper.update(null, wrapper);")
    lines.append("    }")
    lines.append("")


def gen_service_impl(t, seed):
    cls = t["cls"]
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
    lines.append("import java.util.Date;")
    lines.append("import java.util.List;")
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 服务实现（宽表）。" % t["table"].upper())
    lines.append(" *")
    lines.append(" * <p>除常规 Wrapper 续链外，另有 selectWideColumns / updateWideColumns 两处")
    lines.append(" * 长列清单调用点：一条 select 列清单、一条 set 列清单，")
    lines.append(" * 专门用来压插件把 Lambda 方法引用反查成物理列名的链路。</p>")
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
    _append_wide_select(lines, t)
    _append_wide_update(lines, t)
    lines.append("}")
    return "\n".join(lines) + "\n"


# ---------------------------------------------------------------------------
# VO
# ---------------------------------------------------------------------------

def gen_vo(t, seed):
    cls = t["cls"] + "VO"
    cols = [c for c in t["columns"] if c.field != ID_FIELD][:VO_COLUMN_LIMIT]
    return gen_simple_pojo("%s.vo" % t["pkg"], cls, cols,
                           "%s 页面展示对象（宽表前 %d 个非主键列）。"
                           % (t["table"].upper(), len(cols)), seed)


# ---------------------------------------------------------------------------
# 入口
# ---------------------------------------------------------------------------

def emit(root, tables, seed, stats):
    for t in tables:
        base = t["cls"]
        specs = build_specs(t)

        write_if_changed(java_dir(root, MODULE, "entity") / ("%s.java" % base),
                         gen_entity(t, seed))
        write_if_changed(java_dir(root, MODULE, "mapper") / ("%sMapper.java" % base),
                         gen_mapper(t, specs, seed))
        write_if_changed(java_dir(root, MODULE, "service") / ("%sService.java" % base),
                         gen_service(t, seed))
        write_if_changed(java_dir(root, MODULE, "service.impl")
                         / ("%sServiceImpl.java" % base),
                         gen_service_impl(t, seed))
        write_if_changed(java_dir(root, MODULE, "vo") / ("%sVO.java" % base),
                         gen_vo(t, seed))
        write_if_changed(res_dir(root, MODULE, "mapper") / ("%sMapper.xml" % base),
                         render_mapper_xml(t, specs, seed, header, xml_header))

        stats["tables"] += 1
        stats["java"] += 5
        stats["xml"] += 1
