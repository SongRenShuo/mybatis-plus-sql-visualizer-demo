#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mp-big-demo 生成器公共层。

本文件只提供「模型 + 命名 + 写盘 + 清理」这套与具体模块无关的地基，
各模块的 emit 函数放在 modules/ 下，互不依赖。

约定（所有模块的 emit 必须遵守）
--------------------------------
    def emit(root, tables, seed, stats) -> None

    root    : mp-big-demo 根目录（Path）
    tables  : build_tables(...) 的返回值，list[dict]
    seed    : 随机种子字符串
    stats   : dict，累计 {"tables": int, "java": int, "xml": int}

写盘一律走 write_if_changed()，这样重放时不会产生无意义 diff；
每个生成文件正文都含 MARKER，--clean 按 MARKER 精确删除，
因此反复重生成不会残留旧表，也不会误删手写代码。

确定性：所有随机性来自 random.Random("<seed>|<module>")，
同一 seed 两次生成逐字节一致。本层不联网、只用标准库。
"""

import random
import re
from pathlib import Path

MARKER = "tools/mpbgen/main.py"

# 模块键 -> Maven 模块目录
MODULE_DIR = {
    "canonical": "mpb-canonical",
    "wide": "mpb-wide",
    "legacy": "mpb-legacy",
    "heavyml": "mpb-heavy-xml",
}

# 模块键 -> Java 基础包
MODULE_PKG = {
    "canonical": "com.demo.mpb.canonical",
    "wide": "com.demo.mpb.wide",
    "legacy": "com.demo.mpb.legacy",
    "heavyml": "com.demo.mpb.heavyml",
}

# 模块键 -> 物理表名前缀 / 类名前缀
TABLE_PREFIX = {
    "canonical": "canonical",
    "wide": "wide",
    "legacy": "legacy",
    "heavyml": "heavyml",
}

CLASS_PREFIX = {
    "canonical": "Canonical",
    "wide": "Wide",
    "legacy": "Legacy",
    "heavyml": "Heavyml",
}

# 默认规模：表数 / heavy 模块的「大文件组数」
DEFAULT_COUNTS = {
    "canonical": 1000,
    "wide": 300,
    "legacy": 200,
    "heavyml": 24,
}

DOMAIN_WORDS = [
    "customer", "account", "contract", "invoice", "payment", "shipment",
    "product", "inventory", "supplier", "partner", "campaign", "ticket",
    "asset", "ledger", "settlement", "channel", "region", "warehouse",
    "employee", "department", "project", "task", "audit", "risk",
    "policy", "claim", "premium", "deposit", "loan", "card",
    "voucher", "promotion", "logistics", "carrier", "route", "station",
    "meter", "device", "sensor", "alarm",
]

# (field, column, javaType, jdbcType, label)
BASE_COLUMNS = [
    ("id", "ID", "Long", "BIGINT", "主键ID"),
    ("tenantId", "TENANT_ID", "Long", "BIGINT", "租户ID"),
    ("bizCode", "BIZ_CODE", "String", "VARCHAR", "业务编号"),
    ("bizName", "BIZ_NAME", "String", "VARCHAR", "业务名称"),
    ("status", "STATUS", "String", "VARCHAR", "状态"),
    ("delFlag", "DEL_FLAG", "String", "CHAR", "删除标记"),
    ("createTime", "CREATE_TIME", "Date", "TIMESTAMP", "创建时间"),
    ("updateTime", "UPDATE_TIME", "Date", "TIMESTAMP", "更新时间"),
    ("remark", "REMARK", "String", "VARCHAR", "备注"),
]

# 扩展列池：wide 模块会把整个池子全用上，其他模块按 seed 抽样
EXTRA_COLUMNS = [
    ("refNo", "REF_NO", ["String"], "外部单号"),
    ("channelCode", "CHANNEL_CODE", ["String"], "渠道编码"),
    ("regionCode", "REGION_CODE", ["String"], "区域编码"),
    ("sourceType", "SOURCE_TYPE", ["String"], "来源类型"),
    ("amount", "AMOUNT", ["BigDecimal", "Long"], "金额"),
    ("quantity", "QUANTITY", ["Integer"], "数量"),
    ("rateValue", "RATE_VALUE", ["BigDecimal", "Double"], "费率"),
    ("priority", "PRIORITY", ["Integer"], "优先级"),
    ("startDate", "START_DATE", ["Date"], "开始日期"),
    ("endDate", "END_DATE", ["Date"], "结束日期"),
    ("versionNo", "VERSION_NO", ["Integer", "Long"], "版本号"),
    ("score", "SCORE", ["Integer", "Long"], "评分"),
    ("ownerId", "OWNER_ID", ["Long"], "归属人ID"),
    ("orgId", "ORG_ID", ["Long"], "组织ID"),
    ("parentId", "PARENT_ID", ["Long"], "父级ID"),
    ("currencyCode", "CURRENCY_CODE", ["String"], "币种"),
    ("settleMode", "SETTLE_MODE", ["String"], "结算方式"),
    ("taxRate", "TAX_RATE", ["BigDecimal"], "税率"),
    ("taxAmount", "TAX_AMOUNT", ["BigDecimal"], "税额"),
    ("netAmount", "NET_AMOUNT", ["BigDecimal"], "不含税金额"),
    ("discountRate", "DISCOUNT_RATE", ["BigDecimal", "Double"], "折扣率"),
    ("exchangeRate", "EXCHANGE_RATE", ["BigDecimal"], "汇率"),
    ("weightValue", "WEIGHT_VALUE", ["BigDecimal", "Double"], "重量"),
    ("volumeValue", "VOLUME_VALUE", ["BigDecimal", "Double"], "体积"),
    ("pieceCount", "PIECE_COUNT", ["Integer"], "件数"),
    ("batchNo", "BATCH_NO", ["String"], "批次号"),
    ("serialNo", "SERIAL_NO", ["String"], "序列号"),
    ("barcode", "BARCODE", ["String"], "条码"),
    ("specModel", "SPEC_MODEL", ["String"], "规格型号"),
    ("unitName", "UNIT_NAME", ["String"], "计量单位"),
    ("brandName", "BRAND_NAME", ["String"], "品牌"),
    ("originPlace", "ORIGIN_PLACE", ["String"], "产地"),
    ("warehouseCode", "WAREHOUSE_CODE", ["String"], "仓库编码"),
    ("locationCode", "LOCATION_CODE", ["String"], "库位编码"),
    ("carrierCode", "CARRIER_CODE", ["String"], "承运商编码"),
    ("trackingNo", "TRACKING_NO", ["String"], "运单号"),
    ("shipTime", "SHIP_TIME", ["Date"], "发货时间"),
    ("arriveTime", "ARRIVE_TIME", ["Date"], "到达时间"),
    ("signTime", "SIGN_TIME", ["Date"], "签收时间"),
    ("expireTime", "EXPIRE_TIME", ["Date"], "失效时间"),
    ("effectiveTime", "EFFECTIVE_TIME", ["Date"], "生效时间"),
    ("lockFlag", "LOCK_FLAG", ["String", "Integer"], "锁定标记"),
    ("enableFlag", "ENABLE_FLAG", ["String", "Integer"], "启用标记"),
    ("auditFlag", "AUDIT_FLAG", ["String", "Integer"], "审核标记"),
    ("auditUser", "AUDIT_USER", ["String"], "审核人"),
    ("auditTime", "AUDIT_TIME", ["Date"], "审核时间"),
    ("createUser", "CREATE_USER", ["String"], "创建人"),
    ("updateUser", "UPDATE_USER", ["String"], "更新人"),
    ("deleteUser", "DELETE_USER", ["String"], "删除人"),
    ("deleteTime", "DELETE_TIME", ["Date"], "删除时间"),
    ("extFieldA", "EXT_FIELD_A", ["String"], "扩展字段A"),
    ("extFieldB", "EXT_FIELD_B", ["String"], "扩展字段B"),
    ("extFieldC", "EXT_FIELD_C", ["String"], "扩展字段C"),
    ("extJson", "EXT_JSON", ["String"], "扩展JSON"),
    ("sortNo", "SORT_NO", ["Integer"], "排序号"),
    ("levelNo", "LEVEL_NO", ["Integer"], "层级"),
    ("pathCode", "PATH_CODE", ["String"], "路径编码"),
    ("treeLeaf", "TREE_LEAF", ["Integer", "String"], "是否叶子"),
    ("longitude", "LONGITUDE", ["BigDecimal", "Double"], "经度"),
    ("latitude", "LATITUDE", ["BigDecimal", "Double"], "纬度"),
    ("contactName", "CONTACT_NAME", ["String"], "联系人"),
    ("contactPhone", "CONTACT_PHONE", ["String"], "联系电话"),
    ("emailAddr", "EMAIL_ADDR", ["String"], "邮箱"),
    ("addressLine", "ADDRESS_LINE", ["String"], "地址"),
    ("postCode", "POST_CODE", ["String"], "邮编"),
    ("countryCode", "COUNTRY_CODE", ["String"], "国家编码"),
    ("provinceCode", "PROVINCE_CODE", ["String"], "省份编码"),
    ("cityCode", "CITY_CODE", ["String"], "城市编码"),
    ("districtCode", "DISTRICT_CODE", ["String"], "区县编码"),
]

TYPE_JDBC = {
    "Long": "BIGINT",
    "Integer": "INTEGER",
    "String": "VARCHAR",
    "Date": "TIMESTAMP",
    "BigDecimal": "DECIMAL",
    "Double": "DOUBLE",
    "Boolean": "BOOLEAN",
}


# ---------------------------------------------------------------------------
# 命名工具
# ---------------------------------------------------------------------------

def pascal(text):
    return "".join(p[:1].upper() + p[1:] for p in re.split(r"[_\-\s]+", text) if p)


def camel(text):
    p = pascal(text)
    return p[:1].lower() + p[1:]


def snake(text):
    return re.sub(r"(?<!^)(?=[A-Z])", "_", text).lower()


def java_imports(jtypes, extra=()):
    imports = set(extra)
    if "Date" in jtypes:
        imports.add("java.util.Date")
    if "BigDecimal" in jtypes:
        imports.add("java.math.BigDecimal")
    return sorted(imports)


def header(seed, extra_lines=None):
    lines = [
        "/*",
        " * Generated by %s (seed=%s). Do not edit by hand." % (MARKER, seed),
        " * 重新生成：python %s --root . --seed %s" % (MARKER.split("/")[-1], seed),
    ]
    for line in extra_lines or ():
        lines.append(" * " + line)
    lines.append(" */")
    return "\n".join(lines) + "\n"


def xml_header(seed):
    return (
        '<?xml version="1.0" encoding="UTF-8"?>\n'
        "<!-- Generated by %s (seed=%s). Do not edit by hand. -->\n" % (MARKER, seed)
    )


# ---------------------------------------------------------------------------
# 列 / 表模型
# ---------------------------------------------------------------------------

class Col(object):
    """一个列的全套坐标：Java 字段名、物理列名、类型、JDBC 类型、中文注释。"""

    __slots__ = ("field", "column", "jtype", "jdbc", "label")

    def __init__(self, field, column, jtype, jdbc, label):
        self.field = field
        self.column = column
        self.jtype = jtype
        self.jdbc = jdbc
        self.label = label

    @property
    def lower_column(self):
        return self.column.lower()

    @property
    def cap(self):
        return self.field[:1].upper() + self.field[1:]

    def __repr__(self):
        return "Col(%s/%s/%s)" % (self.field, self.column, self.jtype)


def build_columns(module, rng):
    """按模块口径返回列列表。

    canonical / legacy : 基础 9 列（可能随机去掉 remark / updateTime）+ 0~4 个扩展列
    wide               : 基础 9 列 + 55~65 个扩展列（逼近 70+ 列宽表，压 resultMap 与列清单）
    heavyml            : 基础 9 列 + 6~10 个扩展列
    """
    base = list(BASE_COLUMNS)
    if module in ("canonical", "legacy"):
        drop = set()
        if rng.random() < 0.34:
            drop.add("remark")
        if rng.random() < 0.28:
            drop.add("updateTime")
        base = [c for c in base if c[0] not in drop]

    if module == "wide":
        picked = rng.sample(EXTRA_COLUMNS, rng.randint(55, min(65, len(EXTRA_COLUMNS))))
    elif module == "heavyml":
        picked = rng.sample(EXTRA_COLUMNS, rng.randint(6, 10))
    else:
        picked = rng.sample(EXTRA_COLUMNS, rng.randint(0, 4))

    extras = []
    for field, column, types, label in picked:
        jtype = rng.choice(types)
        extras.append((field, column, jtype, TYPE_JDBC[jtype], label))
    return [Col(*c) for c in (base + extras)]


def build_tables(module, count, seed):
    """构造 count 张表的模型，索引从 1 开始，域名按 DOMAIN_WORDS 轮转避免撞名。"""
    rng = random.Random("mp-big-demo|%s|%s" % (seed, module))
    tables = []
    pkg = MODULE_PKG[module]
    for i in range(count):
        base_domain = DOMAIN_WORDS[i % len(DOMAIN_WORDS)]
        cycle = i // len(DOMAIN_WORDS)
        domain_raw = base_domain if cycle == 0 else "%s%d" % (base_domain, cycle + 1)
        domain = snake(domain_raw)
        idx = i + 1
        table = "%s_%s_%04d" % (TABLE_PREFIX[module], domain, idx)
        cls = "%s%s%04d" % (CLASS_PREFIX[module], pascal(domain_raw), idx)
        tables.append({
            "module": module,
            "index": idx,
            "domain": domain,
            "table": table,
            "cls": cls,
            "columns": build_columns(module, rng),
            "pkg": pkg,
            "entity_fqn": "%s.entity.%s" % (pkg, cls),
            "mapper_fqn": "%s.mapper.%sMapper" % (pkg, cls),
            "service_fqn": "%s.service.%sService" % (pkg, cls),
            "impl_fqn": "%s.service.impl.%sServiceImpl" % (pkg, cls),
            "vo_fqn": "%s.vo.%sVO" % (pkg, cls),
        })
    return tables


# ---------------------------------------------------------------------------
# 写盘
# ---------------------------------------------------------------------------

def write_if_changed(path, text):
    """内容相同就不落盘，保证重放零 diff。返回是否真的写了。"""
    path = Path(path)
    data = text.encode("utf-8")
    if path.exists():
        try:
            if path.read_bytes() == data:
                return False
        except OSError:
            pass
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(str(path), "wb") as fh:
        fh.write(data)
    return True


def java_dir(root, module, sub_pkg):
    """root/<模块目录>/src/main/java/<基础包路径>/<sub_pkg>"""
    base = MODULE_PKG[module].replace(".", "/")
    rel = base if not sub_pkg else "%s/%s" % (base, sub_pkg.replace(".", "/"))
    return Path(root) / MODULE_DIR[module] / "src" / "main" / "java" / rel


def res_dir(root, module, sub=""):
    path = Path(root) / MODULE_DIR[module] / "src" / "main" / "resources"
    return path / sub if sub else path


# ---------------------------------------------------------------------------
# 通用 Java 片段
# ---------------------------------------------------------------------------

def gen_pojo_body(cols, indent="    "):
    """字段 + getter/setter。不引入 lombok，避免语料依赖注解处理器。"""
    lines = []
    for c in cols:
        lines.append("")
        lines.append("%s/** %s */" % (indent, c.label))
        lines.append("%sprivate %s %s;" % (indent, c.jtype, c.field))
    for c in cols:
        lines.append("")
        lines.append("%spublic %s get%s() {" % (indent, c.jtype, c.cap))
        lines.append("%s    return %s;" % (indent, c.field))
        lines.append("%s}" % indent)
        lines.append("")
        lines.append("%spublic void set%s(%s %s) {" % (indent, c.cap, c.jtype, c.field))
        lines.append("%s    this.%s = %s;" % (indent, c.field, c.field))
        lines.append("%s}" % indent)
    return "\n".join(lines)


def gen_simple_pojo(pkg, cls, cols, doc, seed, serializable=False):
    jtypes = {c.jtype for c in cols}
    lines = [header(seed), "package %s;" % pkg, ""]
    extra = ["java.io.Serializable"] if serializable else []
    for imp in java_imports(jtypes, extra):
        lines.append("import %s;" % imp)
    if extra:
        lines.append("")
    lines.append("/**")
    lines.append(" * %s" % doc)
    lines.append(" */")
    bases = " implements Serializable" if serializable else ""
    lines.append("public class %s%s {" % (cls, bases))
    if serializable:
        lines.append("")
        lines.append("    private static final long serialVersionUID = 1L;")
    lines.append(gen_pojo_body(cols))
    lines.append("")
    lines.append("}")
    return "\n".join(lines) + "\n"


def quote(value):
    """Java 字符串字面量转义（只处理本生成器会出现的字符）。"""
    return value.replace("\\", "\\\\").replace('"', '\\"')


def camel_params(cols, limit=None):
    """把列映射成 (参数名, 类型, jdbcType) 三元组，供 XML / 接口方法复用。"""
    out = []
    for c in cols[:limit] if limit else cols:
        out.append((c.field, c.jtype, c.jdbc))
    return out


# ---------------------------------------------------------------------------
# 清理
# ---------------------------------------------------------------------------

def clean(root, modules=None):
    """删除 src/ 下带 MARKER 的 .java / .xml，并只回收因此变空的目录。

    四条不变量，任何一条放松都会误删（都是实踩过的坑）：
      1. **只在 <模块>/src 下扫**。模块根的 pom.xml、README、tools、target 一律
         不在扫描面内。只靠「后缀白名单」是不够的：pom.xml 的 suffix 也是 .xml。
      2. 只处理 .java / .xml。
      3. 必须读到正文且含 MARKER 才删。注意 MARKER 是 `tools/mpbgen/main.py`
         这个子串，所以在 pom 的 description 里写「生成方式见 ../tools/mpbgen/main.py」
         会让 pom.xml 命中标记 —— 这正是第 1 条必须存在的原因。
      4. 只回收「本身就变空」的目录。无条件 rmdir 会把装着非生成文件的目录连带端掉；
         这里改成 NonEmpty 就 OSError，天然兜底。
    """
    root = Path(root)
    targets = [MODULE_DIR[m] for m in modules] if modules else list(MODULE_DIR.values())
    removed = 0

    for module_dir in targets:
        src = root / module_dir / "src"
        if not src.exists():
            continue
        for path in src.rglob("*"):
            if not path.is_file() or path.suffix not in (".java", ".xml"):
                continue
            try:
                text = path.read_text(encoding="utf-8", errors="ignore")
            except OSError:
                continue
            if MARKER not in text:
                continue
            path.unlink()
            removed += 1

        # 自底向上回收空目录；非空目录 rmdir 会抛 OSError，直接跳过
        for path in sorted((p for p in src.rglob("*") if p.is_dir()),
                           key=lambda p: len(p.parts), reverse=True):
            try:
                path.rmdir()
            except OSError:
                pass
        # src 自己若已空也回收，但模块根目录绝不碰
        try:
            src.rmdir()
        except OSError:
            pass

    return removed
