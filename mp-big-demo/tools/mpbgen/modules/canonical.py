#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mpb-canonical 模块生成器。

每张表产出 5 个 Java 类 + 1 个 mapper XML：

    entity/<Cls>.java             @TableName + @TableId + @TableField + @TableLogic
    mapper/<Cls>Mapper.java       extends BaseMapper<Cls> + 8 个自定义语句方法
    service/<Cls>Service.java     服务接口
    service/impl/<Cls>ServiceImpl.java
                                  LambdaQueryWrapper / QueryWrapper / LambdaUpdateWrapper
                                  / Page 调用点密集区
    vo/<Cls>VO.java               页面展示对象（前 5 个非主键列）

    resources/mapper/<Cls>Mapper.xml
                                  与 Mapper 接口 8 个方法一一对应：
                                  selectByTenant / selectPageByTenant / selectByCondition /
                                  selectDetailById / insertBatch / updateByTenant /
                                  deleteByTenant / countByTenant

接口方法与 XML statement id 由 sqlgen.StatementSpec 同一份 spec 产出，
因此两边不会漂移——这是插件「方法 → XML 语句」跳转能被真实压到的前提。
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


def gen_entity(t, seed):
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
    lines.append(" * %s 实体（MyBatis-Plus 标准形态）。" % t["table"].upper())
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


def gen_mapper(t, specs, seed):
    lines = [header(seed), "package %s.mapper;" % t["pkg"], ""]
    for imp in mapper_imports(t, specs):
        lines.append("import %s;" % imp)
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 表 Mapper。" % t["table"].upper())
    lines.append(" *")
    lines.append(" * <p>继承 BaseMapper 拿到通用 CRUD，另加 8 个自定义语句，")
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
    lines.append(" * %s 服务接口（Wrapper / Page 调用点）。" % t["table"].upper())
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
    lines.append("}")
    return "\n".join(lines) + "\n"


def gen_service_impl(t, seed):
    cls = t["cls"]
    lines = [header(seed), "package %s.service.impl;" % t["pkg"], ""]
    lines.append("import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;")
    lines.append("import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;")
    lines.append("import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;")
    lines.append("import com.baomidou.mybatisplus.core.metadata.IPage;")
    lines.append("import com.baomidou.mybatisplus.extension.plugins.pagination.Page;")
    lines.append("import com.demo.mpb.common.api.ApiResult;")
    lines.append("import com.demo.mpb.common.api.PageResult;")
    lines.append("import com.demo.mpb.common.constant.CommonConstants;")
    lines.append("import com.demo.mpb.common.util.PageParamUtil;")
    lines.append("import %s.entity.%s;" % (t["pkg"], cls))
    lines.append("import %s.mapper.%sMapper;" % (t["pkg"], cls))
    lines.append("import %s.service.%sService;" % (t["pkg"], cls))
    lines.append("import java.math.BigDecimal;")
    lines.append("import java.util.Date;")
    lines.append("import java.util.List;")
    lines.append("")
    lines.append("/**")
    lines.append(" * %s 服务实现。" % t["table"].upper())
    lines.append(" *")
    lines.append(" * <p>刻意把 Wrapper 拆到不同方法里续链、混用 Lambda 与字符串列名两种写法，")
    lines.append(" * 并保留两处「一条方法里两次查询」的调用点，用来压插件的链式追踪。</p>")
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
    lines.append("                .eq(%s::getDelFlag, CommonConstants.NOT_DELETED)" % cls)
    lines.append("                .orderByDesc(%s::getCreateTime);" % cls)
    lines.append("        return mapper.selectList(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public %s getByCode(String bizCode) {" % cls)
    lines.append("        LambdaQueryWrapper<%s> wrapper = new LambdaQueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(%s::getBizCode, bizCode)" % cls)
    lines.append("                .eq(%s::getDelFlag, CommonConstants.NOT_DELETED);" % cls)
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
    if any(c.field == "updateTime" for c in t["columns"]):
        lines.append("        entity.setUpdateTime(new Date());")
    lines.append("        LambdaUpdateWrapper<%s> wrapper = new LambdaUpdateWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(%s::getId, id);" % cls)
    lines.append("        return mapper.update(entity, wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public long countByTenant(Long tenantId) {")
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(CommonConstants.COL_TENANT_ID, tenantId)")
    lines.append("                .eq(CommonConstants.COL_DEL_FLAG, CommonConstants.NOT_DELETED);")
    lines.append("        Long count = mapper.selectCount(wrapper);")
    lines.append("        return count == null ? 0L : count.longValue();")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public List<%s> pageList(Long tenantId, String keyword) {" % cls)
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(CommonConstants.COL_TENANT_ID, tenantId)")
    lines.append("                .like(CommonConstants.COL_BIZ_NAME, keyword)")
    lines.append('                .orderByDesc("create_time");')
    lines.append("        return mapper.selectList(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public int deleteByCode(String bizCode) {")
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(CommonConstants.COL_BIZ_CODE, bizCode);")
    lines.append("        return mapper.delete(wrapper);")
    lines.append("    }")
    lines.append("")
    lines.append("    @Override")
    lines.append("    public IPage<%s> pageByTenant(Page<%s> page, Long tenantId) {" % (cls, cls))
    lines.append("        QueryWrapper<%s> wrapper = new QueryWrapper<%s>();" % (cls, cls))
    lines.append("        wrapper.eq(CommonConstants.COL_TENANT_ID, tenantId)")
    lines.append("                .eq(CommonConstants.COL_DEL_FLAG, CommonConstants.NOT_DELETED);")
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
    lines.append("    /**")
    lines.append("     * 分页查询并转成对外响应体。")
    lines.append("     *")
    lines.append("     * <p>跨模块引用点：用到 mpb-common 的 PageParamUtil / PageResult / ApiResult，")
    lines.append("     * 是本模块与共享库之间真实存在的方法调用，不是只写在 pom 里的空依赖。</p>")
    lines.append("     */")
    lines.append("    public ApiResult<PageResult<%s>> pageForApi(Long tenantId, Long pageNo, Long pageSize) {"
                 % cls)
    lines.append("        Page<%s> page = PageParamUtil.buildPage(pageNo, pageSize);" % cls)
    lines.append("        IPage<%s> result = pageByTenant(page, tenantId);" % cls)
    lines.append("        if (PageParamUtil.isEmpty(result)) {")
    lines.append("            return ApiResult.fail(404, \"empty\");")
    lines.append("        }")
    lines.append("        return ApiResult.ok(PageResult.of(result));")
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
        base = t["cls"]
        specs = build_specs(t)

        write_if_changed(java_dir(root, "canonical", "entity") / ("%s.java" % base),
                         gen_entity(t, seed))
        write_if_changed(java_dir(root, "canonical", "mapper") / ("%sMapper.java" % base),
                         gen_mapper(t, specs, seed))
        write_if_changed(java_dir(root, "canonical", "service") / ("%sService.java" % base),
                         gen_service(t, seed))
        write_if_changed(java_dir(root, "canonical", "service.impl")
                         / ("%sServiceImpl.java" % base),
                         gen_service_impl(t, seed))
        write_if_changed(java_dir(root, "canonical", "vo") / ("%sVO.java" % base),
                         gen_vo(t, seed))
        write_if_changed(res_dir(root, "canonical", "mapper") / ("%sMapper.xml" % base),
                         render_mapper_xml(t, specs, seed, header, xml_header))

        stats["tables"] += 1
        stats["java"] += 5
        stats["xml"] += 1
