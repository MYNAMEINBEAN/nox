# How the NOX agent setup works — and how to replicate it

This document explains how to build a similar AI-assisted Minecraft/Fabric client workflow.

## The short version

The results did **not** come from one clever prompt. They came from combining:

1. An autonomous coding agent with real shell/file access (Devin CLI in this setup).
2. A repo-local rulebook (`AGENTS.md`) containing hard technical constraints.
3. Executable build/deploy/test tooling inside the repo.
4. Runtime introspection tooling that lets the agent control and screenshot the live client.
5. Evidence gates that force the agent to prove claims with artifacts instead of saying “done”.
6. Local competitor artifacts that can be reverse-engineered and compared.
7. A curated implementation philosophy: merge workflows, do not clone feature-count.

The prompt matters, but the harness matters more. A text-only chatbot cannot reproduce this workflow.

---

## Exact architecture of this setup

### 1. Project

NOX is a private Fabric client mod for DonutSMP:

- Minecraft `26.3`
- Mojang mappings
- Java/Fabric/Loom/Gradle
- Source root: `src/main/java/dev/noxclient`
- Main module registry: `src/main/java/dev/noxclient/module/ModuleManager.java`
- Current curated module package: `src/main/java/dev/noxclient/module/competitor`

The important pattern is not the exact package names. It is that the project is a real, buildable, runnable client — not a pile of snippets.

### 2. Repo-local hard rules

The repo contains an `AGENTS.md`. The agent is instructed to read it before writing code.

It documents things like:

- exact Minecraft 26.3 API renames and pitfalls
- screen/render APIs
- key input differences (`SDL scancodes`, not GLFW)
- inventory and armor access
- movement-packet safety rules
- atomic deploy requirements
- known crash causes and fixes
- runtime debug-console behavior

This file is critical. It is the project's long-term memory. Every time a new crash/API gotcha is discovered, it should be appended there.

Without this, the agent repeatedly rediscovers the same version-specific mistakes.

### 3. Build/deploy loop

The sanctioned deployment command is:

```bash
bash tools/devloop.sh
```

The script performs this chain:

1. `gradle build -x test --console=plain -q`
2. `python3 tools/nox_doctor.py`
3. regenerate guide data (non-fatal if it fails)
4. atomically copy the built jar into the Prism instance mods directory
5. delete duplicate NOX jars
6. verify built jar SHA-256 equals deployed jar SHA-256
7. validate the deployed zip/jar
8. tail relevant logs/crashes

The important rule is:

> Never manually copy the jar into the instance. Always use the verified atomic deploy script.

The deploy script prints `sha match: True`; the verification gates require that exact evidence.

### 4. Static crash prevention

`python3 tools/nox_doctor.py` is a fast static checker. It checks things like:

- mixin target validity against the actual merged Minecraft jar
- jar zip integrity
- asset references
- module audit consistency
- known render/API pitfalls

The expected result is:

```text
0 errors, 0 warnings
```

The agent is not allowed to deploy if this fails.

### 5. Live runtime introspection

The client has a file-driven debug console. External tooling writes commands into a file inside the game directory and reads acknowledgement files back.

The main driver is:

```bash
python3 tools/noxctl.py run "state"
python3 tools/noxctl.py run "mods"
python3 tools/noxctl.py run "gui"
python3 tools/noxctl.py run "framegrab"
python3 tools/noxctl.py run "click 60 202"
python3 tools/noxctl.py run "toggle ClientHud"
```

Useful capabilities:

- read client/window/screen state
- list enabled modules
- open the ClickGUI
- press/click UI elements
- toggle modules
- capture screenshots/framegrabs
- join a server
- inspect slots/inventory state

This turns visual work into evidence-based work. The agent can actually see the resulting UI instead of guessing.

### 6. Dev client relaunch loop

`bash tools/relaunch.sh` does this:

1. kill old dev client processes
2. compile the mod
3. launch `gradle runClient`
4. wait until the title screen is reached

This allows the agent to test the real mod in a real Minecraft process.

### 7. Evidence gates / unlazy discipline

Long tasks use `.unlazy/<scope>/` directories with artifacts like:

- `GATES.md`
- `PLAN.md`
- `STATE.md`
- `build-evidence.txt`
- `deploy-evidence.txt`
- `live/state.txt`
- `live/mods.txt`
- `live/final.png`
- `final-gates.txt`

There are machine-checkable verifiers such as:

```bash
python3 tools/verify_corz_merge.py inventory
python3 tools/verify_corz_merge.py plan
python3 tools/verify_corz_merge.py modules
python3 tools/verify_corz_merge.py movesafety
python3 tools/verify_corz_merge.py final
```

These are not decorative. They check concrete facts:

- required research artifacts exist
- expected modules are registered
- registration count stays curated
- no forbidden direct move packets exist in competitor modules
- build evidence contains `gradle build` and `0 errors`
- deploy evidence contains `bash tools/devloop.sh` and `sha match: True`
- built/deployed jar hashes match
- live state/mod evidence is non-empty
- screenshot is a valid substantial PNG

This is the main anti-hallucination mechanism. The agent cannot finish just because it feels confident.

### 8. Research artifacts

Competitor clients are local jars/zips. The agent inspects:

- `fabric.mod.json`
- mixin configs
- class/package structure
- assets/lang/config files
- embedded metadata
- decompiled or bytecode-visible classes
- strings/constants/properties

For Corz specifically, the important discovery was:

- `assets/corzclient/config-policy.json`
- `META-INF/corz-module-ids.properties`

Those files exposed the module names, roles, settings, and much of the obfuscated class mapping. That is why the second Corz analysis was much better than the first one.

### 9. Curated merge philosophy

The goal is not to clone every competitor module.

For Corz, the agent identified 149 modules, then merged the best workflows into a small set:

- `SchematicBuilder`
- `MarketHunter`
- `ChestSeller`
- `SilentHome`
- `XpGrinder`
- `AutoMiner`
- `HuntScanner`
- `CombatKit`

This is the important design rule:

> Merge workflows, not module counts.

A monster client is curated, not bloated.

### 10. Movement safety rule

NOX has a hard rule:

> Never inject extra movement packets.

Direct `ServerboundMovePlayerPacket` construction/sending is forbidden outside the dedicated `MoveGuard`/packet enforcement layer. Movement/rotation must ride on vanilla packets through `MoveGuard`.

This is checked mechanically by the verifier.

---

## Why this works so well

The agent is inside a tight feedback loop:

```text
inspect real artifacts
→ design plan
→ write code
→ compile
→ fix exact compiler errors
→ run static doctor
→ build jar
→ atomically deploy
→ launch client
→ inspect live state
→ take screenshots
→ machine-verify gates
→ report with evidence
```

The important part is that almost every claim has a command or artifact behind it.

Bad setup:

```text
AI writes code → human copies it → human compiles → human reports errors back
```

Good setup:

```text
AI writes code → AI compiles it → AI reads errors → AI fixes them → AI verifies runtime evidence
```

That difference is everything.

---

## Minimum setup needed

Before using a similar master prompt, create these pieces:

### Required

1. A buildable mod repository.
2. A repo-local `AGENTS.md` with version-specific hard rules.
3. A one-command build script.
4. A static validation script, even if simple at first.
5. A one-command deploy script with hash verification.
6. A way to launch the client automatically.
7. A way to capture screenshots or read runtime state.
8. A directory for evidence and verification artifacts.

### Strongly recommended

1. A command-based debug console inside the mod.
2. Scripted gate verifiers.
3. A test server or controlled local server.
4. Competitor jars/source artifacts stored locally.
5. A rule that all deploys go through one sanctioned script.

### Optional but powerful

1. Discord/webhook integration.
2. Visual regression screenshots.
3. Runtime module diagnostics (`status()` per module).
4. Persistent market/price/intel databases.
5. Automated fixture creation in a test server.

---

## Bootstrapping order

Do not start with the huge rebuild prompt immediately.

### Phase 1 — build the harness

Ask the agent to create or repair:

- `tools/devloop.sh`
- `tools/nox_doctor.py`
- `tools/relaunch.sh`
- `tools/noxctl.py`
- basic verifier scripts
- debug console commands

Only after this works should you run large autonomous missions.

### Phase 2 — calibrate small tasks

Give the agent small tasks first:

- add one simple module
- fix one crash
- change one UI element
- capture before/after screenshots

This teaches you whether the harness is reliable.

### Phase 3 — run big missions

Now use the large research/rebuild prompt. The agent can iterate autonomously because the feedback loop is executable.

---

# Copy-paste master prompt

Below is a generalized version of the prompt style used here. Replace bracketed placeholders.

```text
You are rebuilding [CLIENT NAME] — a private [Fabric/Forge/NeoForge] client mod for [SERVER/GAME CONTEXT] at [ABSOLUTE REPO PATH].

Mission: rethink the client completely and turn it into a curated monster client — the best ideas from every competitor, merged intelligently, with dead weight removed. This is NOT a feature pile. Merge similar modules, improve weak ones, and kill duplicated or useless features.

=====================================================================
MANDATORY OPERATING RULES
=====================================================================

1. First read `AGENTS.md` completely. Every version-specific rule in it is a hard requirement.
2. Inspect the repository before writing code. Do not assume APIs or library availability.
3. Use the existing code style, framework, settings system, GUI architecture, and module abstractions.
4. Never bypass the project's movement/packet safety layer. Specifically:
   - never inject extra movement packets
   - never construct/send direct move packets outside the approved safety layer
   - module-driven rotations/movement must use the existing safe mechanism
5. Deploy only through the sanctioned deploy command:
   `bash tools/devloop.sh`
   Never manually copy jars into a Minecraft instance.
6. Static validation must pass before deployment. Required output:
   `0 errors`
7. Do not report completion based on confidence. Report completion only from executable evidence.

=====================================================================
ORIENTATION — DO ALL OF IT
=====================================================================

1. Run and read:
   - `git log --oneline -30`
   - `git status`
   - `git remote -v`
2. Read `AGENTS.md` fully.
3. Inspect the tools directory:
   - build script
   - deploy script
   - static validation script
   - runtime/debug-control script
   - screenshot/framegrab tooling
4. Identify the exact sanctioned commands for:
   - compiling
   - running tests/checks
   - launching the client
   - deploying the mod
   - inspecting live client state
   - taking screenshots

If any of these tools are missing or broken, STOP the feature work and first repair the harness. A reliable harness is part of the deliverable.

=====================================================================
EVIDENCE GATES
=====================================================================

Before implementing, create an evidence scope:

`.unlazy/[mission-name]/`

Write a plan and acceptance gates before touching production code.

At minimum create machine-checkable evidence for:

1. Research inventory exists and is substantial.
2. A curated merge/reject plan exists.
3. Expected new modules are registered and have source files.
4. Forbidden unsafe packet usage is absent.
5. Build passes.
6. Static validation passes with `0 errors`.
7. Deployment happened through the exact sanctioned deploy command.
8. Built jar hash equals deployed jar hash.
9. Live client boots.
10. Runtime state evidence exists.
11. A valid substantial screenshot exists.

Create or update a verifier script under `tools/` that checks these facts mechanically. Run it and include its output in the final evidence.

Do not silently drop a gate. If one is impossible, explain exactly why and propose the closest measurable alternative.

=====================================================================
COMPETITOR RESEARCH
=====================================================================

Analyze every local competitor artifact under:

[COMPETITOR ARTIFACT PATHS OR GLOB]

For each artifact:

1. Inspect metadata (`fabric.mod.json`, mixin configs, assets, lang files, resources).
2. Inspect class/package structure.
3. Decompile or bytecode-inspect meaningful classes where possible.
4. Extract module names, settings, automation workflows, HUD/render systems, and server-specific features.
5. Look especially for non-obvious metadata such as:
   - embedded JSON manifests
   - properties files
   - config schemas
   - class/module ID mappings
   - default configs
6. Produce `research/[competitor].md` with:
   - artifact hashes/version evidence
   - full feature inventory
   - best-in-class features
   - why they are strong
   - what should not be copied

Do not judge a competitor only by its most obvious module. Look for workflows and infrastructure.

=====================================================================
CURATED REBUILD DECISIONS
=====================================================================

Before writing implementation code, write `.unlazy/[mission-name]/PLAN.md` with a decision table:

- KEEP — already best-in-class
- MERGE — overlap collapses into one stronger module
- UPGRADE — exists but weaker than competitor implementation
- ADD — competitor has it and it earns a place
- KILL — dead weight, duplicated, or harmful
- REJECT/DEFER — interesting but unsafe, unverifiable, or out of scope

Do not clone feature-count. Merge workflows. The final client should stay curated.

=====================================================================
IMPLEMENTATION RULES
=====================================================================

1. Implement fresh competitor-inspired modules in the existing module framework.
2. Do not resurrect deleted first-party implementations under new names.
3. Prefer passive intelligence and human-paced automation over blatant automation.
4. Use existing inventory/container/render/input helpers.
5. Respect server anticheat constraints.
6. Randomize timing where appropriate.
7. Every actionable module needs a meaningful `status()` string for diagnostics.
8. Every risky module must be opt-in and clearly marked.
9. UI/HUD changes must be verified with real screenshots.
10. Compile iteratively. Read exact compiler errors and fix root causes.

=====================================================================
LIVE VERIFICATION
=====================================================================

After implementation:

1. Run the full build.
2. Run static validation.
3. Deploy using exactly:
   `bash tools/devloop.sh`
4. Confirm hash equality between built and deployed jars.
5. Relaunch the development client.
6. Open the client GUI.
7. Capture a screenshot/framegrab.
8. Read live module/state evidence.
9. Run every verifier gate.
10. Save evidence under `.unlazy/[mission-name]/`.

=====================================================================
FINAL REPORT REQUIREMENTS
=====================================================================

The final report must include:

- what competitor evidence was found
- what was merged and why
- what was rejected/deferred and why
- exact modules added/removed/upgraded
- build result
- static validation result
- deployment hash result
- live evidence paths
- remaining limitations honestly

Do not claim features are implemented if they are only planned.
Do not claim runtime verification without live evidence.
Do not stop while any acceptance gate is failing.
```

---

## If no harness exists yet

Use this smaller bootstrap prompt first:

```text
You are working in my Minecraft mod repository at [ABSOLUTE REPO PATH].

Before doing any feature work, build a reliable autonomous development harness.

Read `AGENTS.md` and the existing repository first. Then create or repair:

1. `tools/devloop.sh` — one command that builds, validates, atomically deploys the jar, verifies built/deployed SHA-256 equality, and tails logs.
2. `tools/nox_doctor.py` or equivalent — fast static validation for mixins, assets, jar integrity, and project-specific crash rules.
3. `tools/relaunch.sh` — kill/rebuild/relaunch the development client and wait for title screen.
4. `tools/noxctl.py` or equivalent — runtime control of the client through a debug console or another reliable mechanism.
5. Runtime commands for state, module list, GUI open, module toggle, click/input, server join, and screenshot/framegrab.
6. `.unlazy/` evidence conventions and a simple verifier script.

Requirements:

- deployment must be atomic
- there must never be two versions of the mod jar in the mods folder
- built and deployed hashes must match
- validation failure must block deployment
- screenshots must be validated as real PNG files
- document every command in `AGENTS.md`

Do not implement gameplay features in this task. Finish only when the harness itself is demonstrated end-to-end with evidence.
```

---

## The most important lesson

If someone copies only the big prompt, they will not get the same result.

They need this order:

```text
harness first
→ evidence second
→ big autonomous missions third
```

The prompt is the steering wheel. The tooling is the engine.
