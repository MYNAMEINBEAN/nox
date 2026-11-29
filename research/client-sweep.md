# Client sweep — basefinding technique inventory across all jars

Scanned: all jars in `~/Downloads/clients/` + `~/VMs/tools/jars/` (unzip -l class-name sweep into `.unlazy/dsmp-max/decomp/sweep/list_*.txt`, targeted CFR decompiles into `decomp/<name>/`).

## Anubis Beta 0.9.9.1
Killer techniques: ZEROED skylight classifier, blocklight diff stream, SimSignals radar, palette-leak + probe, mined-geode archaeology, grown/ungrown amethyst heat. Full detail: `research/anubis.md`.

## Anubis Twitch 1.0.0
95KB streamer addon (ObsClient/StreamerCensor/ClipModule). No finder content.

## CorzClient (112MB)
Builder/troll client: 46k-line schematic engine, probe accessor family (`AccessorPendingUpdate*`/`MixinClientPlayerInteractionManagerProbe`). Detail: `research/corz.md`. CorzClientCrackedBYM4 variant in Downloads = same jar family.

## ZYRON (binary + full source)
- `CAmethystESP`/`CExactAmethystScanner`: geode centroid (calcite+basalt avg) → ±8³ light-edge scan (light-0 air touching light>4 air).
- `ModuleSusChunkFinder`: amethyst-hit chunks; any two within 10 chunks → fill rectangle+2 between them.
- `ModulePrimeChunkFinder`: below-Y0 player radar — `playerSignalSounds` (entity.player, item.armor.equip, item.bucket, item.crossbow, item.elytra, item.firecharge, item.flintandsteel, entity.arrow.shoot, entity.fishing_bobber, .place, .break), ~5 hits/2min → flag; mob spawn tracking; `surfaceYAt` 9-column height.
- Also: ModuleRelogBypass, ModuleSpawnerFlagger, ModuleStaffTracker (703L), ModuleKeyRtp, ModuleStorageEsp.

## ZyronPlus
Cracked variant — same module names (CAmethystESP/CExactAmethystScanner). No new techniques.

## 67Client
- `ServerLightCache`+`LightPacketMixin`: own copy of server-pushed blocklight nibbles (Y-12..80), light-5 index, dirty listeners, test-inject hook.
- `SusChunkScanner` SignalTypes: AMETHYST(6.0/16) light-5-at-air = hidden buds; KELP(2.0/6) top maxAge25+height≥8 or ≥14; BAMBOO(2.0/6) ≥12; BERRIES(2.0/5) age3; VINES(2.0/6) hang≥7; DRIPSTONE(2.0/5) stalactite≥5. Weighted centroid per chunk; union-find geode clusters (Chebyshev≤5); light-dirty rescans.
- ChunkFinderModule, RegionMapModule, StorageEspModule, HoleEsp, ServerLightCache.

## LarpClient
Identical class list to 67Client (same codebase rebrand) — same techniques, nothing extra.

## WaterClientV6
- `SuspiciousChunkFinder`: amethyst count below Y32 → top-N → hash-seeded pseudo-random patch shapes; secondary ≥10 deepslate/tuff in top-15-below-Y0, rendered only when player Y≤-2.
- `TuffChunkV2`: powered-repeater≥3 flag, trial-spawner/vault BE timer, tuff≥50 in Y0-20, "Base chance: N%".
- `StaffDetector`, `AntiTrap`, `ActivityDebug`, `RegionMap`, `LightDebug`, `TunnelBaseFinder` (dig-bot, wall-follow scoring).

## WaterClientV5
Stub mixin jar only.

## Krypton
`ChunkLightProviderAccessor`/`LightStorageAccessor`/`ChunkToNibbleArrayMapAccessor`/`ChunkOcclusionDataBuilderMixin` — direct client light-engine storage access (alternate path to ServerLightCache's packet copy). 458 decomp files.

## DQRKIS
2131-class toolkit: `OreVeinGenerator`, `LootTableResolver`/`LootPoolSampler`/`LootContextBuilder`, `StructurePoolManager`, `RegionFileCache`, `AnvilChunkLoader`, `HeightmapComputer`, `TicketManagerHelper` — seed/structure-sim tooling.

## polardlc
`GrimGlide`, `GrimLiteRotation`, `SpookyTimeRotation` (humanized rotation: jerk ticks, multipoint switching, attack flicks ±22-34°, sine jitter, pitch damp), `SlothRotation`, `PredictRots`, `StaffList`, `LootTracker`, `NeuroAura`. Rotation-naturalness reference for AC hardening.

## tru3club v7
129MB packed jar — only loader classes visible (`BaseLoaderHolder`/`InitInternal`/`RuntimeFactoryCtx`). Protected; no static intel.

## PrestigeClient
JNA/W32 native-mapped loader (`NativeMapped*`/`W32API*`). Protected; no static intel.

## noirclient
531 classes — HUD/widget editor framework (keyframes, placeholders, `EventChunkLoad/Occlusion/Unload`). No finder value.

## r3mu
234-class combat client: `Ember*` chain, `Glow*` suite, `CoreProtect`, `AttackCompat`/`AttackRangeComponentMixin`, `EntityVelocityUpdateS2CPacketAccessor`. Combat angles only.

## nitro-orchard
276 decomp classes, obfuscated `aaaa*` names; named mixins = sprint/movement/streamer (`KeepSprintPlayerMixin`, `SilentSelectedStackMixin`, `VisualSwitch*`). Low value.

## Gooba
281 decomp classes, no finder names — obfuscated; skipped.

## Epitaph
`IClientPlayerInteractionManager` probe accessor + `ScriptManager`. Thin.

## FAKE-CLIENT-V3
Scam client (PaySimulator). Skipped.

## ZerioClient
No finder-class names in listing. Skipped.

## NOX Client.jar / nox-0.9.0-beta
Own builds — older beta had since-removed modules (SoundBaseFinder, EventTriangulator, BlockLeakFinder, ChunkBELeak, EntityLeakFinder, XrayRadar, AntiESPBypass, AntiVanish, AnchorAlert, ArmorAlert, BaseSigs, FlyBypass, PaletteAge→util). Self-reference only.

## Techniques extracted (named, adoptable)

### T1 — Server-light nibble cache (67/Larp, Krypton, Anubis)
Own byte[2048]/section from light packets — server truth independent of client engine. Enables T2/T3.

### T2 — ZEROED skylight below surface (Anubis PlayerBypass)
Server-sent all-zero sky section below Y62 = recomputed = roofed/dug = base.

### T3 — Blocklight diff stream (Anubis PrimeChunkFinder)
Each light update diffed vs baseline = activity through walls; lamp/reach/goneLamp FP filters.

### T4 — Light-5 at air = hidden buds/spawner (67Client)
Server light leaks hidden amethyst; also hidden-bud detection for geodes.

### T5 — Out-of-sim entity radar (Anubis playerbypass2)
Entity packets for chunks beyond own sim distance = remote player; hidden pickup/attacker via unseen entity ids; empirically measured sim distance.

### T6 — Palette leak (Anubis NetheriteChunkTracker/AmethystBypass)
Palette mentions hidden state, cells never use it = anti-xray remnant.

### T7 — Geode-edge light signature (Anubis GeodeGlowScan, ZYRON CExact)
light-0 air adjacent to light≥4 air inside open space = geode shell.

### T8 — Tended-plant columns (67Client)
Kelp age25+h≥8/h≥14, bamboo≥12, berry age3, vine≥7, dripstone≥5.

### T9 — Below-Y0 player signals (ZYRON)
playerSignalSounds + spawn tracking, hit-count threshold + cooldown.

### T10 — Powered-redstone component count (W6 TuffChunkV2)
≥3 powered repeaters in chunk = running farm.

### T11 — Patched-shaft shape (Anubis ChunkScannerModule)
Uniform stone patch walled by same-type blob block, air above/below = filled dig.

### T12 — Weighted centroid flags (67Client)
hitX/hitZ weighted by signal weight — flag points at the signal block, not chunk center.

### T13 — Seed-based sim diff (Anubis AdvancedScanner, DQRKIS OreVeinGenerator)
World-seed ore/shaft simulation vs observed = "patched shafts" invisible to anti-xray.

### T14 — Pending-update probe readout (Corz accessors)
Read client prediction queue (AccessorPendingUpdate*) instead of blind probing — cheaper verification channel.
