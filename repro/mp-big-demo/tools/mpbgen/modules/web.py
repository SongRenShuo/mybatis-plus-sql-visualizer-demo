#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""mpb-web 宿主模块的 emitter。

mpb-web 是**手写**的 Spring Boot 宿主（启动类、MyBatis-Plus 配置、控制器、
application.yml 都在 src/ 下，由人维护），没有任何模板化生成物。

之所以还留一个 emit()，是为了让 `--modules web` 与默认的
`--modules canonical,wide,legacy,heavyml,web` 都能跑通，不至于因为缺模块直接
ModuleNotFoundError。它只做一件事：报告宿主是否在位。
"""

from pathlib import Path

WEB_MODULE = "mpb-web"


def emit(root, counts, seed, stats):
    """不生成任何文件，只在宿主缺失时给出明确提示。"""
    root = Path(root)
    marker = root / WEB_MODULE / "src" / "main" / "java" / "com" / "demo" / "mpb" / "web" \
        / "MpBigDemoApplication.java"
    if not marker.exists():
        print("  [warn] %s 的启动类不存在（%s），请检查宿主模块是否完整"
              % (WEB_MODULE, marker))
    return
