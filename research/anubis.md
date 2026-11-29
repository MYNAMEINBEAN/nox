# Anubis — basefinding reverse-engineering digest

Sources: `VMs/tools/jars/Anubis Beta 0.9.9.1.jar` (21MB, 1119 classes, package `net.anubis.client`), `Anubis Twitch 1.0.0.jar` (95KB streamer addon — ObsClient/StreamerCensor/ClipModule only, no finder content).
Decomp under `.unlazy/dsmp-max/decomp/anubis-beta/src/`. Obfuscated MC names (`class_2672` = ClientboundChunkBatchFinished/LevelChunkWithLight? — see note below; `class_2676` = light update; `class_2626` = single block update; `class_2637` = section blocks update; `class_2622` = block-entity data; `class_2846` = ServerboundPlayerAction; `class_1944` = light type; `field_9282` = BLOCK light).

## Module inventory (BASE_RAID category)

- `ChunkScannerModule` ("chunk-scanner") — patched-shaft detector + optional seed-based AdvancedScanner
- `SusChunkFinderModule` ("sus-chunk-finder") — amethyst-grown heat peaks + mined-geode detector
- `PrimeChunkFinderModule` ("prime-chunk-finder") — blocklight-diff + redstone-below-Y0
- `PlayerBypassModule` ("player-bypass") — ZEROED skylight detector (base zones)
- `PlayerBypass2Module` ("player-bypass-2") — out-of-sim-distance ticking radar (live players)
- `NetheriteFinderModule` + `AdvancedFinder` + `NetheriteChunkTracker` + `HiddenDebrisScanner` — anti-xray palette-leak + active block probing (ancient debris)
- `AmethystBypassModule` ("amethyst-bypass") — anti-xray defeat: palette leaks + bud light signature
- `StorageEspModule`, `LightEspModule` ("light-debug"), `RegionMapModule` (+DonutRegionMapData/DonutGoliathMapData), `SlashTrail`, `CoordSnapperModule`, `AntiVanishModule`, `AutoRelogModule` (relog at deepslate), `GrimRiptide`, `donutmacros/` (AH bots: AhSellBot/SniperBot/OrderRestock/SellRoutine/TpMacro/PanicPay)
- util: `esp/ChunkScanner` (batched chunk walking), `BlockEntityLeakTracker`, `quantum/ChunkSnapshotStore`, `playerbypass/*`, `playerbypass2/SimulationSignals`, `GeodeGlowScan`

## THE five killer techniques

### A1 — Blocklight-diff over the light-update stream (PrimeChunkFinderModule)
Baseline `byte[2048]` nibble arrays per chunk section from chunk light (`ClientboundLevelChunkPacket`/class_2672) + live `LightUpdatePacket` (class_2676). Every incoming update diffs against baseline nibble-by-nibble; every changed nibble = the SERVER pushed a light change = someone placed/broke/moved blocks there.
- FP filters that make it usable: `fromLamp` — change ≤14 explained by a real lamp block within (14−value) Manhattan reach (or a `goneLamps` lamp broken <5s ago); `fromRedstoneOre` — ≤9 near exposed lit redstone ore; `fromAmethyst` — ≤5 within 5 of amethyst.
- `passedChunks`/`isOwnChunk` — chunks the player personally walked below Y0 are excluded (own torches).
- `detectRedstone` on `BlockUpdateEvent` — ANY redstone-component block change below Y0 → instant flag (running farm = base).
- LRU caps: 256 flagged, 5000 baseline chunks. Toast carries max-delta nibble position.
- NOX gap: we have ZERO network-light monitoring. Pure passive signal, reveals activity through solid walls.

### A2 — ZEROED_PRESENT skylight = artificial structure (PlayerBypassLightTracker + LightDataClassifier + ChunkLightSnapshot + DarkSectionCheck + ProtectedChunkStore)
Classify each sky-light section payload: NORMAL / EMPTY_MASK (server sent nothing = untouched) / **ZEROED_PRESENT (server explicitly sent an all-zero array)** / UNIFORM_MAX.
- `hasBaseSignal`: a ZEROED_PRESENT sky section whose top is below Y 62 (`(bottomSectionY+i-1)*16+15 < 62`) = the server's light engine re-computed that section = a structure occludes sky or air was carved = BASE/dug area.
- `suspicion()` corroboration: `SENT_NOT_DARK` (same section previously sent real data = it TURNED dark) + `DarkSectionCheck.airlessAround` (section+all 6 neighbors airless = buried room).
- `hold()` while player Y<0 — own tunnels don't self-flag.
- `ProtectedChunkStore` — per-server+dimension persistent flag memory (autosave), `ChunkEntryGuard` entry tracking; 250k section memory.
- NOX gap: we never look at sky-light payloads at all. Finds built-over bases with zero visible storage.

### A3 — SimulationSignals: out-of-sim-distance presence radar (PlayerBypass2Module)
Server ticks chunks inside SOME player's sim distance. Entity packets arriving for chunks BEYOND your own sim+2+margin ring = another player is there.
- Signals: `Kind` MOVE/HEAD/STATE/EVENT/EQUIP/HURT/SPAWN/REMOVE/BLOCK/LIGHTNING — entity move, head rot, data, event, equipment, damage, spawn, remove, block update, trident-lightning (pending-then-removed bolt).
- Leak detectors: `onTakeItem` — item collected by unknown entity id = "Hidden Pickup"; `onDamage` — damage cause id ≥0 but unloaded = "Hidden Attacker".
- `passed` set (chunks you walked) + `holding()` below Y0 + `settled()` (chunk loaded ≥3s) + teleport/jump `quietUntil` = self-exclusion.
- `TRACKED_RANGE` per entity type + `MOVES_BY_DISTANCE` histogram → `measuredSimulation()` empirically derives the server's real sim distance (no config needed). `FROZEN` = chunks whose entities went quiet >40s = player left.
- Exp-decay scoring (`decay(elapsed)`), pins queue (32 cap), witness filter for mobs.
- NOX gap: ActivityFind is local-only; this is REMOTE presence proof = where to hunt.

### A4 — Anti-xray defeat: palette leak + probe (HiddenDebrisScanner + AdvancedFinder + AmethystBypassModule)
- `HiddenDebrisScanner` parses the RAW chunk-packet buffer itself: reads section palettes off the wire (`paletteHasTarget` = target state id present in palette entries; `targetUnused` = palette lists it but no cell indexes it) → candidate sections where anti-xray hid ancient_debris (obfuscator leaves palette traces / swapped visible blocks).
- `AdvancedFinder`: sends `ServerboundPlayerActionPacket` (field_12968 per probe / field_12971 terminator) at every "worthProbing" position (non-air, opaque, destroyTime>0) within 5 blocks — the server leaks the REAL blockstate back. Coarse pass every 3rd block then fine; budget 18/tick burst 600; `blockStatePredictionHandler` sequence numbers; auto empty-slot selection. Section "clean" message when probed out.
- `AmethystBypassModule.collectPaletteLeak` — `maybeHas(isBud)` in palette but no bud placed = hidden geode marker. `collectHiddenBuds` — state luminance==0 but blocklight ∈ {1,2,4,5}, touches calcite/budding, `isLocalMaximum` = hidden bud position (light engine leaks hidden blocks).
- `ChunkScannerModule.probe()` auto-detects anti-xray after 48 sawBlob chunks without finds.
- NOX gap: we assume visible==true. DonutSMP runs anti-xray — palette + light + probe recover hidden data.

### A5 — Mined-geode archaeology + grown-amethyst heat (SusChunkFinderModule)
- `scoreChunk`: count amethyst growth; `grown` → heat spread over spreadRadius; `ungrown` (buds still on budding block) → vetoes. `computeVisible` keeps local PEAKS only (`isPeak`), needs ≥3 scanned neighbors, sensitivity threshold scaled by `chunkHasPacket` (has blocks Y-16..30).
- `collectGeode`/`clusterGeodes`/`computeMined`: lining = exposed calcite+budding_amethyst (open to air) → 2x2x2-cell flood clusters → mined iff large (≥10 budding or ≥160 lining), `settled` (all chunks scanned ≥40 ticks) and `unlit` (no amethyst growth in lining neighbors AND blocklight 0 or source ≤14 via `sourceLight` uphill gradient walk). A harvested geode = a player WAS here.
- `isDonutFolia()` — server-BRAND detection (connection brand contains "DonutFolia") → palette-only degraded mode. Brand-adaptive scanning!
- `GeodeGlowScan` — blocklight==0 cell adjacent to a light==4 cell inside open space = geode edge signature (amethyst glows at exactly 4-5).

### A6 — Supporting mechanics worth stealing
- `LightEspModule` — flood-fill from artificial light sources; isolates source light levels (min-light band 5±1..15) → maps lit tunnels/rooms.
- `BlockEntityLeakTracker` — BE-data packets (class_2622) for positions with no BE = server leaks entities outside visible state.
- `ChunkScannerModule` patched-shaft classifier: `isArea` = 1-2×N patch of ONE stone type walled by SAME blob block (andesite/diorite/granite/tuff/gravel), air above/below, enclosed check — filled dig shaft signature; `hottestPerPatch` connected-component max.
- `ChunkAreas`/`ChunkOverlay` — chunk-area heat zones w/ rim shading (visual layer).
- `AutoRelog` — relogs once at deepslate depth (chunk-data refresh trick).
- `AntiVanishModule` (1386 lines) — vanish detection set.
- GrimRiptide — tiny helper: riptide-usable check (in water/rain/flying) — NOT a Grim bypass itself.

## Adoption notes for NOX
- A1/A2/A3 are pure-passive network listeners — add to BaseIntel as signal feeds (a `util/LightIntel` packet hook).
- A4 needs rate-limited probing w/ Legitifier (18/t+600 burst is a Grim packet-flood surface — must humanize or keep off on DonutSMP unless pacing).
- A5's local-peak + veto + settle pattern maps directly onto our heat merging.
- Anti-xray palette scan = cheap passive win.
