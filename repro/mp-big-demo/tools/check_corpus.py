#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mp-big-demo 语料自检。

检查三件「插件能不能正常工作」的前提条件：

1. **接口方法 ↔ XML statement 一一对应**
   这是插件的核心链路：在 Mapper 接口方法上点预览，要在 XML 里找到同名 statement。
   任何一条 XML 语句在接口里找不到方法，插件就会退化到 BaseMapper 推断，
   压不到 XML 解析路径。

2. **没有重复的 statement id**
   同一个 XML 里两条同名 statement 会让 MyBatis 启动期直接抛异常。

3. **XML 良构**
   `<bind ... />` 少个斜杠这种小错，DOM 解析器会拒，MyBatis 也会拒。

用法
----
    python tools/check_corpus.py --root .

退出码 0 = 全部通过；1 = 有 problem。
"""

import argparse
import glob
import os
import re
import sys
import xml.dom.minidom

# 模块目录 -> 该模块 Java 基础包（相对 src/main/java 的路径）
MODULE_PKG = {
    "mpb-canonical": "com/demo/mpb/canonical",
    "mpb-wide": "com/demo/mpb/wide",
    "mpb-legacy": "com/demo/mpb/legacy",
    "mpb-heavy-xml": "com/demo/mpb/heavyml",
}

STMT_RE = re.compile(r'<(?:select|insert|update|delete)\s+id="([^"]+)"')
METHOD_RE = re.compile(r'^\s{4}(?:[\w.<>, ]+?)\s+(\w+)\(', re.M)

# 模板没替换干净的痕迹：生成器里某个 lines.append 漏了 % 格式化，
# 会在 Java/XML 正文里留下字面的 %s / %d / %r。这类文件 javac 一定编不过，
# 但定位起来很费劲（报错指向的列号没有意义），所以在这里提前拦掉。
LEFTOVER_RE = re.compile(r'%[sdr]\b')


def _leftover_placeholders(path):
    """返回文件里带残留占位符的行号（跳过注释行）。"""
    hits = []
    try:
        lines = open(path, encoding="utf-8", errors="ignore").read().splitlines()
    except OSError:
        return hits
    for idx, line in enumerate(lines, 1):
        stripped = line.lstrip()
        if stripped.startswith("*") or stripped.startswith("/*") or stripped.startswith("//"):
            continue
        if LEFTOVER_RE.search(line):
            hits.append(idx)
    return hits


def check(root):
    root = os.path.abspath(root)
    problems = []
    stats = {"xml": 0, "stmts": 0, "lines": 0, "leftover": 0}

    for module, pkg in sorted(MODULE_PKG.items()):
        xml_glob = os.path.join(root, module, "src", "main", "resources", "mapper", "*.xml")
        for xml_path in sorted(glob.glob(xml_glob)):
            base = os.path.basename(xml_path)[:-4]       # 去掉 .xml
            stats["xml"] += 1

            try:
                xml.dom.minidom.parse(xml_path)
            except Exception as exc:
                problems.append("%s: XML 不良构 -> %s" % (base, str(exc)[:120]))
                continue

            text = open(xml_path, encoding="utf-8").read()
            stats["lines"] += len(text.splitlines())

            ids = STMT_RE.findall(text)
            stats["stmts"] += len(ids)
            if len(ids) != len(set(ids)):
                dup = sorted({i for i in ids if ids.count(i) > 1})
                problems.append("%s: 重复 statement id -> %s" % (base, dup[:5]))

            java_path = os.path.join(root, module, "src", "main", "java",
                                     pkg.replace("/", os.sep), "mapper", base + ".java")
            if not os.path.exists(java_path):
                problems.append("%s: 找不到同名 Mapper 接口（%s）" % (base, java_path))
                continue

            methods = set(METHOD_RE.findall(open(java_path, encoding="utf-8").read()))
            missing = set(ids) - methods
            if missing:
                problems.append("%s: XML 语句在接口里无同名方法 -> %s"
                                % (base, sorted(missing)[:5]))

    # 残留模板占位符：扫全部生成的 Java 与 XML
    for module in sorted(MODULE_PKG):
        for ext, pattern in ((".java", "src/main/java/**/*.java"),
                             (".xml", "src/main/resources/mapper/*.xml")):
            for path in glob.glob(os.path.join(root, module, pattern), recursive=True):
                hits = _leftover_placeholders(path)
                if hits:
                    stats["leftover"] += 1
                    problems.append("%s: 模板占位符未替换（行 %s）"
                                    % (os.path.relpath(path, root), hits[:5]))

    return stats, problems


def main(argv=None):
    ap = argparse.ArgumentParser(description="mp-big-demo 语料自检")
    ap.add_argument("--root", default=os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                    help="mp-big-demo 根目录（默认脚本上级目录）")
    args = ap.parse_args(argv)

    stats, problems = check(args.root)
    print("检查 %d 个 mapper XML / %d 条 statement / %d 行 XML"
          % (stats["xml"], stats["stmts"], stats["lines"]))
    if problems:
        print("\n发现 %d 个问题：" % len(problems))
        for p in problems[:30]:
            print("  - " + p)
        if len(problems) > 30:
            print("  ... 还有 %d 条" % (len(problems) - 30))
        return 1
    print("全部通过：接口方法与 XML statement 一一对应，无重复 id，XML 良构，"
          "无残留模板占位符。")
    return 0


if __name__ == "__main__":
    sys.exit(main())
