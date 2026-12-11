#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mp-big-demo 大工程性能语料生成器（入口）。

用途
----
给 mybatis-plus-sql-visualizer 插件造一个「纯 MyBatis-Plus」的规模压测语料：
表数量多、单表 Statement 多、单文件 XML 大、Wrapper 调用点密、跨模块同名类多。
和仓内 cust-big-demo 的分工是——那边覆盖多 ORM 形态（原生 MyBatis / iBatis2 / JPA），
这边只深耕 MyBatis-Plus 一种形态，把插件在 MP 链路上的热点拉到能卡死的量级。

模块
----
    mpb-canonical   标准形态：@TableName 实体 + BaseMapper + QueryWrapper/LambdaQueryWrapper
                    + mapper XML（resultMap / sql / include / where / if / foreach /
                    choose / trim / set / bind）。语料主体。
    mpb-wide        宽表形态：单表 60+ 列，压 resultMap 列映射与 Base_Column_List。
    mpb-legacy      遗留形态：@TableField(exist=false) 瞬态字段、@TableId 非自增、
                    逻辑删除 + 多租户 + 乐观锁三类拦截器注解混用。
    mpb-heavy-xml   大文件形态：单表 200+ 条 Statement、单个 XML 4000+ 行。
    mpb-web         Spring Boot 宿主：把上面各模块的 mapper 接进真实容器，供插件在
                    运行态下压 SQL 捕获链路。

用法
----
    # 全量（默认 canonical=600, wide=200, legacy=150, heavyml=20）
    python tools/mpbgen/main.py --root .

    # 快速验证（几百个文件，秒级）
    python tools/mpbgen/main.py --root . --tables-per-module "canonical=8,wide=3,legacy=3,heavyml=2"

    # 只重生成某几个模块
    python tools/mpbgen/main.py --root . --modules canonical,heavyml

    # 只打印分配计划
    python tools/mpbgen/main.py --root . --print-plan

    # 删除全部生成物（只删带生成标记的文件，不碰手写代码）
    python tools/mpbgen/main.py --root . --clean

确定性
------
所有随机性来自 random.Random("<seed>|<module>")，同一 seed 两次生成逐字节一致；
tools/generated-summary.json 记录各模块表数与文件数，可用于比对重放结果。
换 seed 会整体重排域名/列集，因此生成物是「同 seed 稳定、跨 seed 不同」。

本脚本只用 Python 标准库，不联网。
"""

import argparse
import json
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from common import (  # noqa: E402
    DEFAULT_COUNTS,
    MARKER,
    MODULE_DIR,
    build_tables,
    clean,
    write_if_changed,
)

MODULES = ["canonical", "wide", "legacy", "heavyml", "web"]


def load_emitter(module):
    """按模块名导入 modules/<module>.py 的 emit。"""
    name = "heavyml" if module == "heavyml" else module
    mod = __import__("modules.%s" % name, fromlist=["emit"])
    return mod.emit


def parse_counts(text):
    counts = dict(DEFAULT_COUNTS)
    if not text:
        return counts
    for part in text.split(","):
        part = part.strip()
        if not part:
            continue
        if "=" not in part:
            raise SystemExit('--tables-per-module 需要形如 canonical=600,wide=200: %r' % part)
        key, value = part.split("=", 1)
        key = key.strip()
        if key not in DEFAULT_COUNTS:
            raise SystemExit("未知模块 %r（可选：%s）"
                             % (key, ",".join(sorted(DEFAULT_COUNTS))))
        counts[key] = int(value.strip())
    return counts


def main(argv=None):
    parser = argparse.ArgumentParser(description="mp-big-demo 大工程性能语料生成器")
    parser.add_argument("--root", default=str(Path(__file__).resolve().parent.parent.parent),
                        help="mp-big-demo 根目录（默认脚本上两级）")
    parser.add_argument("--seed", default="20261130", help="随机种子（默认 20261130）")
    parser.add_argument("--tables-per-module", default=None,
                        help='各模块规模，形如 "canonical=600,wide=200,legacy=150,heavyml=20"')
    parser.add_argument("--modules", default=",".join(MODULES),
                        help="只生成指定模块，逗号分隔（web 依赖其余模块的产物）")
    parser.add_argument("--clean", action="store_true", help="删除带生成标记的文件后退出")
    parser.add_argument("--print-plan", action="store_true", help="只打印规模分配，不写文件")
    args = parser.parse_args(argv)

    root = Path(args.root).resolve()
    if not (root / "pom.xml").exists():
        raise SystemExit("--root 指向的不是 mp-big-demo（缺 pom.xml）：%s" % root)

    if args.clean:
        target = None
        if args.modules and args.modules != ",".join(MODULES):
            target = [m.strip() for m in args.modules.split(",") if m.strip()]
        removed = clean(root, target)
        print("已删除生成文件 %d 个" % removed)
        return 0

    counts = parse_counts(args.tables_per_module)
    modules = [m.strip() for m in args.modules.split(",") if m.strip()]
    for m in modules:
        if m not in MODULES:
            raise SystemExit("未知模块 %r（可选：%s）" % (m, ",".join(MODULES)))

    if args.print_plan:
        for m in modules:
            if m == "web":
                print("web: 宿主应用（依赖 canonical/wide/legacy 的产物）")
            else:
                print("%s: %d 张表" % (m, counts[m]))
        return 0

    per_module = {}
    totals = {"tables": 0, "java": 0, "xml": 0}

    for module in modules:
        if module == "web":
            stats = {"tables": 0, "java": 0, "xml": 0}
            load_emitter("web")(root, counts, args.seed, stats)
        else:
            tables = build_tables(module, counts[module], args.seed)
            stats = {"tables": 0, "java": 0, "xml": 0}
            load_emitter(module)(root, tables, args.seed, stats)
        per_module[module] = dict(stats)
        for key in totals:
            totals[key] += stats.get(key, 0)

    summary = {
        "generator": MARKER,
        "seed": args.seed,
        "scale": counts,
        "modules": per_module,
        "totals": totals,
    }
    write_if_changed(root / "tools" / "generated-summary.json",
                     json.dumps(summary, ensure_ascii=False, indent=2, sort_keys=True) + "\n")

    print("生成完成（seed=%s）" % args.seed)
    for module in modules:
        info = per_module.get(module, {})
        print("  %-10s 表 %4d   java %5d   xml %4d"
              % (module, info.get("tables", 0), info.get("java", 0), info.get("xml", 0)))
    print("  合计        表 %4d   java %5d   xml %4d"
          % (totals["tables"], totals["java"], totals["xml"]))
    print("  模块目录 %s" % ", ".join(sorted(MODULE_DIR.values())))
    return 0


if __name__ == "__main__":
    sys.exit(main())
