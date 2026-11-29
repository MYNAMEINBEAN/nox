# Client sweep round 2 — Gooba, Krypton, Water, Nitro + rest-of-folder triage

Deep scans of the remaining local competitor jars (2026-11-29). Evidence in `.unlazy/gooba-deep/` and `.unlazy/client-sweep/`. Methods: Vineflower full decompile (serial, heap-capped), javap constant-pool mining, mixin fingerprinting, asset archaeology, variant diffs.

## Obfuscation landscape (why some clients yield more than others)

| client | obfuscation | yield |
|---|---|---|
| Gooba | heavy: flattened control flow + invokedynamic bootstrap hiding + int-constant virtualization (bk.class runtime, 488 virtualized ints) + string encryption | structure + assets + mixin fingerprint only |
| Krypton | obfuscated root, but semantic mixin names + partial plaintext strings + accessor interfaces readable | good |
| WaterClient V6 | NONE — fully semantic `com.water.*` | complete (60/60 modules with settings strings) |
| WaterClient V5 | obfuscated (`w/pkg/*`) | skipped (V6 superset) |
| nitro-orchard | VM-style obfuscation (`dev.virel.obf` 529 stub-class files), semantic mixins survive | mixins + triage only |
| DQRKIS | obfuscated (`com.example.compat`, `b`) but plaintext descriptions leak | triage-grade |
| ZyronPlus / Larp / noir / polar / r3mu / Epitaph / FAKE-V3 | mixed, plaintext descriptions leak | triage-grade |

## Gooba (Goobaa, white/1.0, mc1.21.11, Kotlin)

Feature catalog is encrypted; what is proven by assets/mixins/AW:

- **Full mctiers + subtiers tier-tagging**: icons for axe/mace/nethop/pot/smp/sword/uhc/vanilla + subtiers bed/bow/creeper/debuff/dia_crystal/dia_smp/elytra/manhunt/minecart/og_vanilla/speed/trident — fetches tier-test rankings and renders them next to players. Strongest social-intel feature seen anywhere; nobody else has it.
- **UX polish top of class**: MSDF font rendering (onest/sf/inter custom fonts), per-action UI sounds (enable/disable/slider/bind success+custom cfgload/gui open+close), 1.2MB GUI background music track, blur shaders, liquid-dash-cube visuals.
- **Shared DNA with r3muclient**: identical `dashcubic` assets/command — same visual base/ecosystem.
- **Shared DNA with Krypton**: skidded variant embeds `dev.krypton.diddy.PresenceBridge` (Discord RPC bridge) — same author ecosystem.
- **Custom tablist** (PlayerListHud inner-class access), **full HUD replacement** (InGameHud fields: title, overlay, held-item tooltip), **combat damage model access** (LivingEntity damage-calc methods), **character model customization** (mutable model-part floats — the dash cubes are player-model decorations).
- Mixin fingerprint: 62 mixins, 301 MC target refs, heavy camera (8× class_4184 = freecam-grade), text/chat (10× class_2561), ClientWorld 8×. 45× @Inject, 7× @Redirect — behavior-modifying, not just visual.
- DonutSMP focus proven: `donut_icon` font asset. Depth unknown — locked behind encryption.
- Verdict: a PvP-tier client's visual masterpiece. For NOX the transferable ideas are tier-tagging and the sound/polish layer, not code.

## Krypton (krloader/1.0, mc1.21.11)

- Visible module set is BASIC: AutoTotem, ChestStealer, KillAura, Scaffold, Velocity, Speed, NoFall, Fullbright, EntityESP, HUD, ClickGUI ("StarryDev" base tag).
- BUT the mixin layer hides unusual primitives nobody else exposes:
  - `ChunkLightProviderAccessor`/`LightStorageAccessor`/`ChunkToNibbleArrayMapAccessor` — raw light-engine access (the base-finding primitive Anubis/67 exploit)
  - `MobSpawnerLogicAccessor` — reads spawn entry (field_9155) directly from spawner logic
  - `Count/HeightRange/RarityFilterPlacementModifierAccessors` + `HeightContext` — **worldgen ore-placement internals** — seed/ore-simulation capability
  - `TeamMixin`/`TextVisitFactoryMixin` — scoreboard team + text pipeline interception
- Embedded javazoom jlayer MP3 player — in-client music playback.
- Native-code licensing (`dev.krypton.native.Loader`) — neutered to a stub in the cracked build; `licenseKey` file XXX'd.
- Discord presence via shared `diddy` module.
- Verdict: basic cheat, interesting infrastructure. The ore-placement accessors are a genuinely unique primitive — worth copying the CONCEPT (ore-sim/seed-based ore ESP) if DonutSMP-legit.

## WaterClient V6 (water/1.0.0, mc1.21.11) — the deep-scan winner of this round

Fully deobfuscated, 60 modules, every settings string extracted. A 67-family descendant but significantly evolved. Categories: client 6, combat 13, donut 10, misc 20, render 11.

### Donut modules (the crown jewels)
- **TuffChunkV2** — novel base-finding signal nobody else has: statistical tuff/repeater distribution analysis per chunk ("Base chance: X% near chunk Z", "Repeater chunk found!"). Player-built redstone/tuff variance as a base indicator — a cheap passive heuristic complementing growth-inference.
- **AutoChunkLoader** — abuses DonutSMP `/home` mechanics: cycles `/home`, `/home 3`, `/sethome`, `/delhome` on a cooldown thread ("RtpReset-Thread") to keep base chunks entity-ticking while away. Clever, Donut-specific, zero packets beyond chat commands.
- **AntiTrap** — raid-defense: detects armor stands, minecarts, chest/hopper minecarts (trap/collection contraptions) in the area.
- **SpawnerProtect** (refined 67 descent): silk-touch requirement check, critical-distance trigger, Discord webhook embeds with mc-heads.net body renders of the intruder, "All your spawners have been collected" completion.
- **SuspiciousChunkFinder** — scan radius + sim-chunk aware, collision sensor scan threads.
- **BoneDropper** — bone/arrow spawner-farm automation with `/order` integration.
- **StaffDetector** — name + rank-tag detection (SR/SR.HELPER…), chat/HUD alerts, "STAFF ONLINE" panel.
- **FakeStats/FakeRoles** — DonutSMP sidebar + rank faking (descended from 67).

### Misc/render highlights
- **TunnelBaseFinder** — full rival to Anubis tunnel miner: Min/Max Y, tunnel sizes 1x1 / 3x3-center, auto pickaxe, hazard scan, cave bypass, route line render, disconnect-on-totem-pop with coords, storage threshold stop.
- **SkinChanger** — LIVE skin swapping via Mojang API chain (api.mojang.com profile → sessionserver textures) for arbitrary player names — streamer-grade identity masking.
- **NameTags** with "Water Badge" — **client-user detection**: renders a badge on other Water users (watermark protocol via `wc_water` strings) — scene-standard feature NOX lacks.
- **CoordinateSnapper** + webhook with body renders; **TabDetector** — join/leave alerts for target players; **HomeSetter** automation; **PearlESP**; **Freecam** with keep-movement/keep-sneak/stick-to-eye; **LightDebug** scanner; **RegionMap** with grid/labels/legend.
- **Render stack is top-tier**: Kawase blur pipeline, liquid-glass pipeline, ESP glow pipeline, arc/outline/rect/texture MSDF-style 2D pipelines, AWT font renderer + custom font renderer, UI sound manager. Visual quality target for NOX.
- **SpotifyHud + SpotifyBrowserScreen + SpotifyQueueHud** with full API+auth — deepest music integration seen.
- DiscordRPC, ConfigShare, HudEditor, ChatMacro, Friends system.

## nitro-orchard (ilovcats 1.7.5, mc1.21.11, core `dev.virel` VM-obfuscated)

What the semantic mixins prove:
- **AimOptimizer** — scales mouse deltas by a factor when active (precision-aim sensitivity drop — simple, legit-looking, effective).
- **KeepSprintPlayerMixin** — no sprint-reset on hit (combat movement advantage).
- **SilentSelectedStackMixin** — silent hotbar switching: server-side slot change decoupled from client view.
- **MoveFixFireworkMixin** — firework/elytra movement correction.
- **StreamerFramebuffer/GameRenderer/GuiRenderer mixins** — streamer mode implemented at the framebuffer compositing level (strongest possible screenshare protection architecture).
- **VisualSwitchArmedEntity/HeldItem/Hud mixins** — fake held-item display (visual item spoofing for clips).
- Triage signals: InventoryPresetManager (loadout presets!), FreezePacketHooks (freeze/queue outgoing packets), TriggerChance (randomized triggerbot).
- Verdict: combat legit-cheat with the best streamer-protection architecture seen. Inventory presets + framebuffer-level streamer mode are the two NOX-worthy ideas.

## Rest-of-folder targeted triage

- **DQRKIS** (2131 classes, biggest jar): crystal/mace PvP automation — "Advanced/Standard placement macro", "Waiting for crit opportunity", "Jump Reset", "Target Bone" (multi-point crystal placement!), "No axe found - using mace only", elytra flight helper, chest stealing pool. Deepest PvP macro client in the folder.
- **ZyronPlus** (version string literally `waterproof-amethyst-esp`): sky-art cosmetic engine ("SKY ARTS", selectable sky geometry, dramatic day/night, custom sunset), character cosmetics (Cat Ears, White Tee), sus chunk finder, spawner protect family, staff tracker.
- **r3muclient**: AutoMace-focused combat bot (AimMode, PearlSim/PearlCatch pearl-landing prediction, ShieldFeature, TimerUtils) + NanoVG/MSDF glow render pipelines. Shares dashcubic with Gooba.
- **polardlc**: cosmetic weapon-model client (Mythic Blade, Frost Scythe, Holy Moonlight Sword — full custom weapon skins), Target HUD, Elytra Motion, donate-rank integration.
- **LarpClient**: DonutSMP grinder QoL suite — Auto Mine, Break Reminder, Durability HUD, Death Coordinates, Inventory Full Alert, Health Drop Alert, Anti-AFK, Hotbar Lock, **PANIC keybind (F8)**, Star+Rank display. Plus 67-family SpawnerProtect/ChunkScanner/StaffDetector.
- **noirclient** (masquerades as fancymenu mod id!): crystal speed optimizer, **"Input Simulation"** (legit input-driven automation — same philosophy as NOX MoveGuard), Instant Pearl Catch, Grim Entity (grim-aware combat), ore ESP incl. coal config, `/sell` integration, Minecon capes.
- **Epitaph**: **scripting engine** — load/unload/reload user scripts as features. Unique extensibility model.
- **FAKE-CLIENT-V3**: pure clip-faking studio — fake spawners (with mob-type picker), fake pay, fake scoreboard, fake media, fake item counts, fake online players. The ultimate evolution of the 67 FakePay idea.

## Cross-scene insights

1. **The DonutSMP base-defense family (SpawnerProtect/StaffDetector/ChunkFinder/FakeRoles/NameProtect) is scene-standard table stakes** — 67, Water, Larp, Zyron all share it. NOX must treat it as a baseline, not a differentiator.
2. **Base-finding signal diversity is the real arms race**: growth-inference (67/Anubis), inverse-growth (Anubis better-sus), light-tick chunks (Anubis PlayerBypass), stacked block-entities, amethyst geode light-cells (67/Zyron), and now **tuff/repeater statistics (Water)**. NOX should fuse ALL of these into one scoring engine.
3. **Every serious client converges on input-only automation** (noir literally brands it "Input Simulation") — validates NOX's MoveGuard hard rule.
4. **The scene cross-pollinates**: dashcubic (Gooba↔r3mu), krypton-diddy presence (Gooba↔Krypton), SpawnerProtect (67→Water→Larp→Zyron). Features spread fast; being first matters less than being best.
5. **Render quality bar**: Water's liquid-glass/Kawase stack and Gooba's MSDF+sound design are the two visual quality targets. NOX's NVG stack is competitive but the sound/polish layer is missing entirely.

## NOX merge candidates from this round (priority order)

1. **TuffChunkV2-style statistical chunk scoring** — fuse with GrowthChunkScan into a multi-signal basefinder (tuff/repeater/redstone density + growth + light + block-entity columns). Highest value, unique.
2. **AutoChunkLoader** (`/home` cycling) — trivial to implement, pure chat commands, huge utility for base upkeep.
3. **AntiTrap** — armorstand/minecart/container-minecart detection while raiding; cheap, pairs with basefinding.
4. **Framebuffer-level streamer mode** (nitro architecture) — stronger than overlay-level privacy; upgrade ClipPrivacy.
5. **SilentSelectedStack** (nitro) — silent hotbar switching primitive; combat modules benefit everywhere.
6. **mctiers tier-tagging** (Gooba) — fetch/display tier-test rankings next to players; social intel unique in the Donut scene.
7. **Client-user detection badge** (Water badge) — NOX users seeing each other; community glue + cheap.
8. **Panic keybind** (Larp F8) — one press: trigger sell-all+pay+logout chain (ties into PanicPay concept from Anubis).
9. **Inventory presets** (nitro InventoryPresetManager) — one-click loadout equip.
10. **KeepSprint** (nitro) — sprint-reset removal, check Grim compatibility carefully.
11. **Instant pearl catch / pearl-landing prediction** (noir/r3mu PearlSim).
12. **Grinder QoL pack** (Larp): durability alerts, break reminder, death coords, inventory-full alert — small, high daily-use value.
13. **Spotify integration depth** (Water) — SpotifyHud exists in NOX; Water's browser+queue is the bar.
14. **UI sound design layer** (Gooba/Water) — enable/disable/slider/bind sounds; cheap polish, big perceived quality.
15. Long-term: **script engine** (Epitaph) — user-scriptable modules.

Rejected/ignored: crystal-anchor macro PvP suites (DQRKIS — off-meta for Donut), weapon cosmetics (polar — pure visual fluff with asset weight), fake-everything studio (FAKE-V3 — deception tooling), heavy obfuscation patterns themselves.
