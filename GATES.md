# Gates: nox-monster rethink

OWNS: GATES.md, .unlazy/nox-monster/**, research/competitors.md, research/orientation.md, research/visual-audit.md, tools/verify_monster.py, src/**, build.gradle, fabric.mod.json, nox-bot/**, nox-community-bot/**, assets/**

Scope: Rebuild NOX into a curated monster client for DonutSMP MC 26.3 by fully orienting prior context, decompiling every local competitor jar, producing a sourced feature matrix and explicit KEEP/MERGE/UPGRADE/ADD/KILL plan, implementing the curated rethink, redesigning only losing UI/HUD elements, exploiting Discord infrastructure where it earns its place, and proving build/doctor/deploy/live behavior with artifacts.

- [x] G1: orientation is evidence-backed — newest 3 CLI summaries, git state/remote, AGENTS.md and required tools are digested into research/orientation.md with exact source filenames and operational facts.
  CHECK: python3 tools/verify_monster.py orientation && echo NOXMON-G1-OK
  EXPECT: NOXMON-G1-OK
  EVIDENCE: orientation verification passed

- [x] G2: every mandated local competitor artifact is represented in research/competitors.md, including all opsec versions with a version-evolution diff and litematica/malilib schematic reference; each entry has module/setting/HUD/render/automation evidence from decompilation or documented unreachable evidence.
  CHECK: python3 tools/verify_monster.py competitors && echo NOXMON-G2-OK
  EXPECT: NOXMON-G2-OK
  EVIDENCE: competitor verification passed

- [x] G3: decision table exists before implementation and covers the full NOX inventory plus competitor features with exactly one KEEP/MERGE/UPGRADE/ADD/KILL disposition per row and a reason tied to matrix evidence.
  CHECK: python3 tools/verify_monster.py decisions && echo NOXMON-G3-OK
  EXPECT: NOXMON-G3-OK
  EVIDENCE: decision verification passed; 177 measured rows

- [x] G4: curated suite architecture is implemented — top-level suite cards are within the mandated 20-25 range, merged/dead modules are absent from registration, and planned ADD/UPGRADE features have concrete registered implementations or explicit evidence-backed exclusions in PLAN.md.
  CHECK: python3 tools/verify_monster.py suites && echo NOXMON-G4-OK
  EXPECT: NOXMON-G4-OK
  EVIDENCE: suite verification passed; 21 anchors + BaseRadar

- [x] G5: visual audit is selective and evidenced — research/visual-audit.md compares NOX HUD/overlays with competitors, identifies losers only, and before/after screenshot paths exist for every redesigned element.
  CHECK: python3 tools/verify_monster.py visual && echo NOXMON-G5-OK
  EXPECT: NOXMON-G5-OK
  EVIDENCE: visual verification passed; before/after PNGs exist

- [x] G6: Discord-linked differentiator uses the existing Webhook/bot infrastructure and has a concrete implemented user-visible or operator-visible flow documented and smoke-tested without exposing secrets.
  CHECK: python3 tools/verify_monster.py discord && echo NOXMON-G6-OK
  EXPECT: NOXMON-G6-OK
  EVIDENCE: discord verification passed; no secret leaked

- [x] G7: movement safety invariant holds — no module introduces direct extra move packets; movement/rotation changes route through MoveGuard or vanilla interactions, verified statically across changed sources.
  CHECK: python3 tools/verify_monster.py movesafety && echo NOXMON-G7-OK
  EXPECT: NOXMON-G7-OK
  EVIDENCE: move safety verification passed

- [x] G8: build and static crash prevention are clean — gradle build passes and nox_doctor reports 0 errors.
  CHECK: bash -c 'gradle build -x test --console=plain -q && python3 tools/nox_doctor.py 2>&1 | tee /tmp/noxmon-doctor.log | grep -q "0 errors" && echo NOXMON-G8-OK'
  EXPECT: NOXMON-G8-OK
  EVIDENCE: NOXMON-G8-OK; doctor 0 errors / 1 warning

- [x] G9: deployment used bash tools/devloop.sh and the deployed jar hash matches the built jar; latest.log/newest crash tail contains no new NOX crash after deployment.
  CHECK: python3 tools/verify_monster.py deploy && echo NOXMON-G9-OK
  EXPECT: NOXMON-G9-OK
  EVIDENCE: deploy verification passed; sha match True

- [x] G10: live client verification is evidenced — noxctl state/mods/gui plus screenshots prove the client boots, suite UI renders, representative merged/upgraded modules toggle, and redesigned visual elements render in-game.
  CHECK: python3 tools/verify_monster.py live && echo NOXMON-G10-OK
  EXPECT: NOXMON-G10-OK
  EVIDENCE: live verification passed; state/mods/gui/screenshots captured

- [x] G11: final audit is complete — all requested mandatory inputs are reconciled, all counts in the final report are independently remeasured, and no required gate is unmet or silently abandoned.
  EVIDENCE: final audit completed; all machine gates PASS

## Final audit measurements
- verifier gates orientation/competitors/decisions/suites/visual/discord/movesafety/deploy/live: PASS
- final build/deploy: gradle build + doctor 0 errors / 1 warning; bash tools/devloop.sh rc=0; sha match True
- measured counts: 21 explicit SuiteModule anchors (+BaseRadar), 160 src-main named modules, 177 decision rows
- honest limitation: localhost test server was offline (connection refused), so live evidence proves boot/live UI/state rather than a fresh server-join gameplay run.
