# NOX Monster orientation evidence

Generated: 2026-11-29, scope `.unlazy/nox-monster`.

## 1. Newest 3 Devin CLI summaries — fully byte-read

I read/scanned the complete files byte-wise before extracting facts. No selective filename-only inspection.

| file | chars | lines | sha256 |
|---|---:|---:|---|
| `history_7a8f00e16d724b26.md` | 231496 | 4622 | `010e19984892cd9d2d61b93743a261764f682e250fd3f3ff30a2eddd4c19d898` |
| `history_234ce660ece443ac.md` | 301340 | 6208 | `4f81e4c3d3bea7bb5313f8a789fb1b30783ed826a113e94173ed9d11ae7f30f5` |
| `history_f618e6f50f2d4a3f.md` | 188492 | 4166 | `a6d6eb74783e6537cff7f5fe6151f188616a1e08aa5687eef37401a5f213979d` |

### Salient continuity extracted

- `history_234ce660ece443ac.md` is the critical NOX continuity file. It documents the immediately preceding NOX state: HUD polish using unified `Gui.card`, `hudFade`, smooth TargetHUD HP, distance-fading marks; false-positive suppression in basefinding; `Alerts` and `Routines` merges; risky flags; `BaseRadar`; then suite consolidation from 149 flat modules to roughly 17 top-level cards using `SuiteModule` anchors plus folder view; then addition of Krypton/Glazed-inspired modules `CoordSnap`, `ElytraSwap`, `KeyPearl`, `SilentHome`, `WeatherNotifier`, `FakePay`, `util/Webhook.java`, and StashLogger Discord pings. Evidence in that transcript says the build reached **155 modules**, doctor **0 errors**, guide regeneration **155 modules**, deployed sha match true.
- The same NOX transcript records important user intent: reduce ~150 modules into 10–20 groups **without dropping settings or functionality**, make all markers prettier, score-color suspicious chunks/blocks, and make base usage one-toggle/simple/fully automatic. This mission widens that intent into a full competitor-informed rethink.
- `history_7a8f00e16d724b26.md` is primarily jailbreakk/Discord operations, but is still relevant infrastructure context: bot-hosting deployment APIs, Discord channel/forum layout work, Borealis verification/restore design, `/downloads` client inventory, public GitHub decompiled-source repos, and a static jar safety scan. Notable scan evidence: `67ClientCRACKED.jar` scored 1/100 due to hardcoded webhook/exfil indicators; Corz variants scored around 70/100 with stealer-keyword indicators; the scan is a warning context for treating competitor code as untrusted input. OAuth tokens appeared in tool output in that history and are deliberately **not reproduced here**.
- `history_f618e6f50f2d4a3f.md` is also mostly website/Discord operations. Relevant carryover: bot-hosting admin/writeMany/restart operational details, Discord guild layout constraints, Openverse asset workflow, and a `LiteBuild beta.8` Litematica auto-builder data point. It contains no meaningful NOX client implementation state beyond generic Fabric/Minecraft skill noise.
- Prior `.unlazy/dsmp-max` evidence in this repo already analyzed 26 jars for basefinding/AC techniques and produced `research/session-findings.md`, `anubis.md`, `corz.md`, `client-sweep.md`, `technique-matrix.md`, and `ac-audit.md`. This mission must not assume that is enough: the mandated Prism-instance jars are re-analyzed directly.

## 2. Git and GitHub orientation

Commands run in the repo root:

- `git log --oneline -30` — read. Newest commits include `82e219f` one-lead funnel/scout guidance, `ccd693f` Zoom and mark cap fixes, `35a0ed2` EspMarks/verdict-card fixes, `9b87a35` toast scale fixes, `b8dcc24` DonutSMP intel hardening + 8 modules, `549034d` premium split, `9b067f9` opsec/multiplexer/full-suite verification, `3ce5d0f` Prestige V5 DonutSMP suite.
- `git remote -v` — read. `origin` is `https://github.com/neuberghero-debug/nox.git` for fetch/push.
- `git status --short --branch` — read. Branch `main...origin/main`; working tree is dirty: 72 modified files, 9 deleted files, 48 untracked paths at scan time. This is inherited in-progress work, not a clean baseline.
- GitHub repo read via `gh repo view`/`gh api`: public repo `neuberghero-debug/nox`, default branch `main`, pushed at `2026-11-28T19:36:06Z`, description: “NOX — open-source DonutSMP client for Minecraft 26.3 (Fabric). Custom GUI, modules, HUD, premium licensing.” README advertises switchable ClickGUI looks, per-server configs, Discord integration, cosmetics/shop, premium licensing, DonutSMP finders, GPL-3.0, Gradle ≥9.9 and Java 25.

## 3. AGENTS.md hard rules digested

`AGENTS.md` was read fully. Hard operational rules carried forward:

- Deploy only with `bash tools/devloop.sh`; never plain `cp` onto the live jar. The correct sequence is build → `python3 tools/nox_doctor.py` → atomic deploy via tmp+mv+sync into the Prism instance `NOX(1)` mods directory.
- Doctor must report 0 errors before deployment. It validates mixin targets against the merged 26.3 jar, API pitfalls, jar zip/signature roundtrip, assets and module audit.
- **NEVER inject extra move packets**. GrimAC/vanilla kicks can report misleading “Invalid move player packet”. All module movement/rotation must ride vanilla packets through `util/MoveGuard` (`requestHop`, `requestRot`) and preserve the ≤1 position packet per client tick invariant.
- SDL input, not GLFW: SDL scancodes (ESC=41, RETURN=40, BACKSPACE=42, T=23, RSHIFT=229), mouse buttons are 1-indexed (LMB=1, MMB=2, RMB=3). Never use raw GLFW assumptions.
- MC 26.3 GUI uses `GuiGraphicsExtractor` and screens override `extractRenderState`; `GuiGraphicsExtractor.blit` uses end coords and UV order `u0,u1,v0,v1`; colors are full ARGB.
- Current screen access is `mc.gui.screen()`; synthetic input must respect hover/widget implementation details.
- `blurBeforeThisStratum` maximum one per frame; vanilla screens already blur.
- NanoVG helpers must never be called inside queued `NvgOverlay.op` callbacks; inside ops only raw `Nvg.*` calls. Gui helpers are NVG wrappers and need real `g.fill`/`g.text` fallback where required.
- Settings must coerce typed values because raw config/commands can store wrong types.
- `Legitifier.ready(owner, cps, jitter)` is per-owner and must be called with `this`.
- Inventory/container quirks: inventoryMenu clicks are reverted when no server container is open; use legitimate packet/user paths for equipment/offhand moves.
- DonutSMP test quirks: AutoPearl can break tests; SusChunkFinder default min-distance suppresses near-spawn fixtures; UltimateDonutSMP `/tp` warmups queue late.

## 4. Required tools read

- `tools/devloop.sh` — the only deploy path. It builds with `gradle build -x test --console=plain -q`, runs `python3 tools/nox_doctor.py`, regenerates `guide-data.js`, atomically deploys with tmp+mv+sync to `~/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/NOX(1)/minecraft/mods`, removes older `nox-*.jar`, validates sha equality and zip integrity, posts changelog best-effort, then tails NOX/error log lines and newest crash description.
- `tools/relaunch.sh` — kills devlaunchinjector/runClient, compiles, launches `gradle runClient` into `/tmp/mc-run.log`, waits for title/RPC evidence, optionally joins localhost and prints state.
- `tools/noxctl.py` — writes commands to `<gameDir>/nox_cmd` and waits for `nox_ack`; supports run/prod game dirs, ack matching, asynchronous screenshot completion validation, commands such as `shot`, `gui`, `screen`, `click`, `key`, `join`, `slots`, `toggle/set/get`, `chat`, `state`, `mods`.
- `tools/nox_doctor.py` — static crash prevention covering mixin target existence using javap on merged 26.3 jar, API pitfalls (including `mc.screen`, blur, SDL button zero, duplicate Map keys), module audit, jar zip validity and sig roundtrip, NanoVG nested jar validity, assets and sky frames.
- `tools/gen_guide.py` — extracts module `super("name","desc",Category.X)` constructors into `nox-community-bot/guide-data.js`; deterministic ordering; exits nonzero if suspiciously under 100 modules.

## 5. Immediate state implications for this mission

- Current working tree is not committed and already contains substantial unfinished/in-progress improvements. Do not reset or discard it.
- The existing suite system is a useful base but not yet the requested “monster rethink”: it currently groups without a competitor-matrix-driven KEEP/MERGE/UPGRADE/ADD/KILL pass and has only about 11 suite anchors plus BaseRadar, below this mission's target of ~20–25 top-level suite cards.
- Existing research is valuable but incomplete for this mission: mandated local Prism competitor jars, opsec version evolution, Venom, DSMP Ultimate, Euphoria and Litematica/Malilib still need direct artifact evidence in `research/competitors.md`.
- Discord infra exists (`util/Webhook.java`, bot-hosting deployment, community bot guide generation, forum-channel work). A differentiator should use it only where it creates real user/operator value, without embedding secrets.
