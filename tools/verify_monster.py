#!/usr/bin/env python3
import hashlib
import os
import re
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
UNLAZY = ROOT / ".unlazy" / "nox-monster"
RESEARCH = ROOT / "research"
SUMMARIES = Path.home() / ".local/share/devin/cli/summaries"
PRISM = Path.home() / ".var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances"


def fail(msg):
    print("FAIL:", msg)
    return 1


def read(path):
    try:
        return Path(path).read_text(errors="replace")
    except FileNotFoundError:
        return ""


def require(cond, msg):
    if not cond:
        raise AssertionError(msg)


def orientation():
    doc = read(RESEARCH / "orientation.md")
    require(doc, "research/orientation.md missing")
    files = [
        "history_7a8f00e16d724b26.md",
        "history_234ce660ece443ac.md",
        "history_f618e6f50f2d4a3f.md",
    ]
    for name in files:
        require(name in doc, f"summary filename {name} not cited")
        p = SUMMARIES / name
        require(p.exists(), f"summary source missing: {p}")
        data = p.read_bytes()
        chars = len(data.decode(errors="replace"))
        lines = len(data.decode(errors="replace").splitlines())
        sha = hashlib.sha256(data).hexdigest()
        for token in (str(chars), str(lines), sha[:16]):
            require(token in doc, f"measured summary fact {token} for {name} missing")
    for token in (
        "git log --oneline -30", "git remote -v", "git status", "GitHub",
        "AGENTS.md", "tools/devloop.sh", "tools/relaunch.sh", "tools/noxctl.py",
        "tools/nox_doctor.py", "tools/gen_guide.py", "NEVER inject extra move packets",
        "SDL", "GuiGraphicsExtractor", "atomic deploy", "origin",
    ):
        require(token in doc, f"orientation fact {token!r} missing")
    print("orientation verification passed")


def competitors():
    doc = read(RESEARCH / "competitors.md")
    require(doc, "research/competitors.md missing")
    required = [
        "corz/minecraft/mods/CorzClientCRACKED.jar",
        "kryptotest/minecraft/mods/67ClientCRACKED.jar",
        "kryptotest/minecraft/mods/CorzClientCRACKED.jar",
        "dsmp zwo/minecraft/mods/67ClientCRACKED.jar",
        "dsmp zwo/minecraft/mods/dsmpultimate-FINAL.jar",
        "jbrked-euphoriaclient.jar",
        "venomclient-2.0.0.jar.disabled",
        "opsec-26.1-26.1.2+v1.1.7.1.jar",
        "opsec-26.1-26.1.2+v1.1.7.4.jar",
        "opsec-26.1-26.1.2+v1.6.0-enhanced.jar",
        "litematica-fabric-26.2-0.28.8.jar",
        "malilib-fabric-26.2-0.29.6.jar",
    ]
    for token in required:
        require(token in doc, f"required artifact {token} missing from matrix")
    for token in (
        "fabric.mod.json", "mixins", "lang", "default config", "Modules", "Settings",
        "HUD", "Render", "DonutSMP", "Automation", "Best-in-class", "WHY",
        "opsec version evolution", "v1.1.7.1", "v1.1.7.4", "v1.6.0-enhanced",
        "litematica", "malilib", "schematic",
    ):
        require(token.lower() in doc.lower(), f"matrix evidence category {token!r} missing")
    rows = [ln for ln in doc.splitlines() if ln.strip().startswith("|") and "---" not in ln]
    require(len(rows) >= 35, f"feature matrix too thin ({len(rows)} table rows)")
    print("competitor verification passed")


def module_inventory_names():
    src = ROOT / "src/main/java/dev/noxclient/module"
    names = set()
    for f in src.rglob("*.java"):
        if f.name in {"Module.java", "Category.java", "ModuleManager.java", "SuiteModule.java"}:
            continue
        text = f.read_text(errors="replace")
        m = re.search(r'super\(\s*"((?:[^"\\]|\\.)*)"', text)
        if m:
            names.add(m.group(1))
    return sorted(names)


def decisions():
    plan = read(UNLAZY / "PLAN.md")
    require(plan, ".unlazy/nox-monster/PLAN.md missing")
    require("Decision table" in plan, "decision table section missing")
    decisions = re.findall(r'^\|[^\n]*\|\s*(KEEP|MERGE|UPGRADE|ADD|KILL)\s*\|', plan, re.M)
    require(len(decisions) >= 120, f"too few decision rows ({len(decisions)})")
    inventory = module_inventory_names()
    require(len(inventory) >= 130, f"module inventory extraction suspicious ({len(inventory)})")
    missing = []
    for name in inventory:
        if not re.search(r'\|\s*' + re.escape(name) + r'\s*\|', plan):
            missing.append(name)
    require(not missing, "inventory modules missing decisions: " + ", ".join(missing[:12]))
    require("competitor feature decisions" in plan.lower(), "competitor feature decision section missing")
    require("before implementation" in plan.lower() or "pre-implementation" in plan.lower(), "pre-implementation declaration missing")
    print("decision verification passed")


def suites():
    mm = read(ROOT / "src/main/java/dev/noxclient/module/ModuleManager.java")
    require(mm, "ModuleManager missing")
    suite_count = len(re.findall(r'new\s+(?:dev\.noxclient\.module\.)?SuiteModule\(', mm))
    require(10 <= suite_count <= 25, f"suite anchor count outside curated range: {suite_count}")
    grouped = set()
    for m in re.finditer(r'SuiteModule\([^;]*?\)\)', mm, re.S):
        grouped.update(re.findall(r'"([A-Za-z0-9_+ -]+)"', m.group(0))[3:])
    registered = re.findall(r'reg\(new\s+(?:dev\.noxclient\.module\.)?([A-Za-z0-9_]+)\(', mm)
    require(len(registered) >= 100, f"registration extraction suspicious ({len(registered)})")
    suite_names = re.findall(r'SuiteModule\("([^"]+)"', mm)
    require(len(set(suite_names)) == len(suite_names), "duplicate suite names")
    require("BaseRadar" in mm, "BaseRadar anchor missing")
    require(20 <= suite_count + 1 <= 25, f"top-level suite card estimate outside 20-25: {suite_count + 1}")
    for dead in ("VoteReminder", "DropPartyAlert", "LowTotemAlert", "RaidAlarm", "AutoDaily"):
        require(not re.search(r'reg\(new\s+(?:[\w.]+)?' + dead + r'\(', mm), f"dead merged module still registered: {dead}")
    plan = read(UNLAZY / "PLAN.md")
    require("exclusion" in plan.lower() or "implemented" in plan.lower(), "ADD implementation/exclusion evidence missing")
    print("suite verification passed")


def visual():
    doc = read(RESEARCH / "visual-audit.md")
    require(doc, "research/visual-audit.md missing")
    for token in ("Competitor", "NOX", "loser", "redesign", "before", "after"):
        require(token.lower() in doc.lower(), f"visual audit lacks {token}")
    paths = re.findall(r'((?:/|\./|\.unlazy/)[\w./()+-]+\.png)', doc)
    require(len(paths) >= 2, "not enough screenshot paths in visual audit")
    existing = [p for p in paths if (ROOT / p).exists() or Path(p).exists()]
    require(len(existing) >= 2, "fewer than two referenced screenshots exist")
    require("not redesigned" in doc.lower() or "kept" in doc.lower(), "selective keep/redesign rationale missing")
    print("visual verification passed")


def discord():
    doc = read(RESEARCH / "discord-differentiator.md")
    require(doc, "research/discord-differentiator.md missing")
    for token in ("Webhook.java", "bot-hosting", "smoke", "flow", "secret"):
        require(token in doc, f"discord evidence missing {token}")
    wh = read(ROOT / "src/main/java/dev/noxclient/util/Webhook.java")
    require(wh, "Webhook.java missing")
    require("discord.com/api/webhooks" in wh or "webhook" in wh.lower(), "Webhook implementation absent")
    combined = doc + wh
    require(not re.search(r'https://discord(?:app)?\.com/api/webhooks/\d{16,}/[\w-]{20,}', combined), "real webhook secret leaked in evidence/code")
    print("discord verification passed")


def movesafety():
    bad = []
    for f in (ROOT / "src/main/java").rglob("*.java"):
        rel = f.relative_to(ROOT).as_posix()
        text = re.sub(r"/\*.*?\*/", "", f.read_text(errors="replace"), flags=re.S)
        text = re.sub(r"//[^\n]*", "", text)
        if "new ServerboundMovePlayerPacket" in text or "ServerboundMovePlayerPacket." in text and ".send(" in text:
            if not (rel.endswith("util/MoveGuard.java") or rel.endswith("mixin/MovePacketMixin.java")):
                bad.append(rel)
    require(not bad, "direct move-packet construction/send outside MoveGuard: " + ", ".join(bad[:10]))
    mg = read(ROOT / "src/main/java/dev/noxclient/util/MoveGuard.java")
    require("requestHop" in mg and "requestRot" in mg, "MoveGuard requestHop/requestRot missing")
    print("move safety verification passed")


def newest_build_jar():
    jars = sorted((ROOT / "build/libs").glob("nox-*.jar"), key=lambda p: p.stat().st_mtime, reverse=True)
    jars = [p for p in jars if "sources" not in p.name]
    return jars[0] if jars else None


def deploy():
    evidence = read(UNLAZY / "deploy-evidence.txt")
    require(evidence, "deploy evidence missing")
    require("bash tools/devloop.sh" in evidence, "devloop invocation not evidenced")
    require("sha match: True" in evidence, "devloop sha match missing")
    jar = newest_build_jar()
    require(jar, "no built nox jar")
    inst = PRISM / "NOX(1)/minecraft/mods" / jar.name
    require(inst.exists(), f"deployed jar missing: {inst}")
    sh = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()
    require(sh(jar) == sh(inst), "built/deployed sha mismatch")
    with zipfile.ZipFile(inst) as z:
        require(z.testzip() is None, "deployed zip corrupt")
    require("new NOX crash: none" in evidence or "no new NOX crash" in evidence.lower(), "crash-tail assessment missing")
    print("deploy verification passed")


def live():
    d = UNLAZY / "live"
    require(d.is_dir(), "live evidence dir missing")
    for name in ("state.txt", "mods.txt", "gui.txt"):
        txt = read(d / name)
        require(len(txt) > 20, f"live evidence {name} missing/thin")
    shots = sorted(d.glob("*.png"))
    require(len(shots) >= 2, "need at least two live screenshots")
    valid = 0
    for p in shots:
        data = p.read_bytes()
        if data.startswith(b"\x89PNG\r\n\x1a\n") and data.endswith(b"\0\0\0\0IEND\xaeB`\x82") and len(data) > 20000:
            valid += 1
    require(valid >= 2, "valid PNG screenshot count < 2")
    mods = read(d / "mods.txt")
    require("BaseRadar" in mods or "Automation" in mods, "representative suite/module evidence absent")
    print("live verification passed")


def main():
    if len(sys.argv) != 2:
        print("usage: verify_monster.py <gate>")
        return 2
    fn = {
        "orientation": orientation,
        "competitors": competitors,
        "decisions": decisions,
        "suites": suites,
        "visual": visual,
        "discord": discord,
        "movesafety": movesafety,
        "deploy": deploy,
        "live": live,
    }.get(sys.argv[1])
    if not fn:
        print("unknown gate", sys.argv[1])
        return 2
    try:
        fn()
        return 0
    except AssertionError as e:
        return fail(str(e))
    except Exception as e:
        return fail(type(e).__name__ + ": " + str(e))


if __name__ == "__main__":
    sys.exit(main())
