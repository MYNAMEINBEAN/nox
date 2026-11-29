# Technique matrix — adoption decisions

Status after implementing ports. Sources: research/anubis.md, research/client-sweep.md, research/session-findings.md.

| # | Signal | Channel | Best source | Decision |
|---|--------|---------|-------------|----------|
| T1 | ZEROED skylight below Y62 (roofed/dug = base) | light packets | anubis PlayerBypass | ADOPT → util/LightIntel + module/donutsmp/LightHunter — DONE |
| T2 | Blocklight diffs (server-pushed light changes) | light packets | anubis PrimeChunkFinder | ADOPT → util/LightIntel changedNibbles/centroid — DONE |
| T3 | Light-5 cell at air = hidden bud / spawner | light packets | 67client ServerLightCache | ADOPT → util/LightIntel.light5Cells + module/donutsmp/LightHunter marks — DONE |
| T4 | Entity packets beyond sim distance = remote player | entity packets | anubis playerbypass2 | ADOPT → util/SimSignals + module/donutsmp/GhostRadar — DONE |
| T5 | Palette mentions debris/bud, cells never use it | chunk payload | anubis NetheriteChunkTracker | ADOPT → util/PaletteLeak (maybeHas+count on wire palette) — DONE |
| T6 | START/ABORT_DESTROY_BLOCK probe = true state leak | C2S packets | anubis AdvancedFinder | ADOPT → module/donutsmp/RevealProbe — DONE + hardened (rolling budget, 24/chunk cap < anubis' 48, shuffled seeds, StaffGuard + strict-AC gate) |
| T7 | Grown amethyst vs ungrown ratio + mined geode | block data | anubis SusChunkFinder | ADOPT → module/donutsmp/SusChunkFinder.minedGeode (buds≥6 & clusters≤25% → harvested) — DONE |
| T8 | Geode edge: light-0 air touching light≥4 air | block data | Anubis GeodeGlowScan / ZYRON CExact | COVERED by T3 (server-light version catches hidden geodes better) |
| T9 | Tended-plant columns (kelp/bamboo/berry/vine/dripstone) | block data | 67Client SusChunkScanner | ADOPT → module/donutsmp/SusChunkFinder.growth() — DONE |
| T10 | Below-Y0 player sounds (equip/bucket/crossbow/elytra/…/.place/.break) | sound packets | ZYRON PrimeChunkFinder | ADOPT → module/donutsmp/SoundFind playerSignal+sigChunks (≥5 hits/2min, centroid mark) — DONE |
| T11 | Powered repeater/comparator count = running farm | block data | W6 TuffChunkV2 | COVERED — SusChunk comparator+dispenser BE scoring |
| T12 | Trial-spawner BE timer + vault cooldown | BE data | W6 TuffChunkV2 | SKIP — natural chambers already vetoed |
| T13 | Patched-shaft shape (uniform stone in same-blob vein, air above/below) | block data | anubis ChunkScannerModule | ADOPT → module/donutsmp/SusChunkFinder.fillSeams (floating lid + ≥2 stone horiz neighbors) — DONE |
| T14 | Seed-based ore/shaft sim diff | world seed | Anubis AdvancedScanner / DQRKIS | COVERED — module/donutsmp/OreSim (548 lines) |
| T15 | Chunk-settle age + brand-adaptive scan | meta | Anubis SusChunk | COVERED — SusChunk settleTicks; BrandMixin data available |
| T16 | Top-N amethyst count → organic patch zones | block data | W6 SuspiciousChunkFinder | COVERED — merge radius + centroid equivalents |
| T17 | Mob spawn packets below Y0 (mob farm rooms) | spawn packets | zyron PrimeChunkFinder | ADOPT → module/donutsmp/ActivityFind.onSpawnBelowY0 (≥5 hostile/60s → farm mark) — DONE |
| T18 | BE-data packets w/o BE = leaked storage | BE packets | anubis BlockEntityLeakTracker | ADOPT → module/donutsmp/ActivityFind beMismatch (≥2/chunk → beleak mark) — DONE |
| T19 | Region map data (DonutRegionMap/Goliath files) | map dumps | Anubis Donut*MapData | SKIP — offline data, low priority vs live intel |
| T20 | AutoRelog at deepslate depth (chunk refresh trick) | session | anubis/zyron RelogBypass | ADOPT → module/donutsmp/RelogRefresh (deep+stale+move, StaffGuard+strict-AC gated) — DONE |
| T21 | Pending-update queue readout (server-verified ≠ rendered = anti-xray reveal) | prediction queue | corz AccessorPendingUpdate* / MixinClientPlayerInteractionManagerProbe | ADOPT → util/PredictionLeak + ActivityFind onTick pleak marks (0 packets — reads own queue) — DONE |
| T22 | Chunk-packet BE manifest (every BE NBT leaks with chunk data — signs/names/spawners) | chunk packet | nox-0.9.0-beta ChunkBELeak | ADOPT → module/donutsmp/ChunkBELeak (sign text, CustomName, spawner mob, cmd-block) — DONE |
| T23 | Anti-xray zone mapping (ore→stone flips + enclosed-lone-ore decoy fields) | block updates + palette | nox-0.9.0-beta XrayRadar | ADOPT → module/donutsmp/XrayRadar (≥3 flips/chunk → zone; fakeore field ≥3) — DONE |
| T24 | Global-event bearing triangulation (wither/dragon/endportal = base-bearing wedges) | level events | nox-0.9.0-beta EventTriangulator | ADOPT → module/donutsmp/EventTriangulator (ray-pair intersection ±err) — DONE |
| T25 | Entity spawn-packet radar (item streams, displays, spawner carts, totem pops, riders, frame/stand gear) | entity packets | nox-0.9.0-beta EntityLeakFinder | ADOPT → EntityFind packet taps (onAddEntity/onEntityEvent/onPassengers/onEntityData+pendingGear) — DONE |
| T26 | Other-breaker destruction + churn clusters (live mining + construction bursts) | block updates | nox-0.9.0-beta BlockLeakFinder | ADOPT → ActivityFind.onBlockDestruction + churnCells — DONE |
| T27 | Full level-event broadcast table (crafter/portal/villager-cure/archaeology/copper…) | level events | nox-0.9.0-beta SoundBaseFinder | ADOPT → SoundFind.levelEventLabel (+30 event types) — DONE |
| T28 | Riptide server-authoritative dash (velocity computed server-side → Grim can't flag) | movement | anubis GrimRiptide/RiptideModule | ADOPT → module/movement/RiptideDash (9t charge/release loop, water/rain gated) — DONE |
| T29 | Persistent spawn-density map (hostile hotspots + domestic-species clusters) | spawn packets | zyron ModulePrimeChunkFinder | ADOPT → ActivityFind density map + densityFlagged cross-signal (+4) — DONE |
| T30 | Tick-parity glide boost inside Grim tolerance (0.087/0.09 alternating + vel nudge) | movement | polar GrimGlide CakeWorld | ADOPT → ElytraGlide.grimBoost — DONE |
| T31 | Geode shell detection (calcite+smooth basalt generate nowhere else — shell visible even when anti-xray hides all amethyst) | chunk palette | zyron CExactAmethystScanner | ADOPT → AmethystBaseFinder shellAcc/shellCenters + SusChunk +4 when shell w/o visible amethyst (gutted/concealed); ±8³ light-edge refinement covered by LightIntel light5 index — DONE |
| T32 | Rot-before-interact ordering (place/break packet must follow the rot that aims it — else server-side ray miss = Grim RotPlace flag on every fire) | packet order | nox-0.9.0 util/Interact + grim RotPlace model | ADOPT → util/Interact ported + MoveGuard.rotAppliedRecently/rotAppliedNear; 8 synthetic-hit modules (Scaffold, AutoMLG, Nuker, AutoLoot, SellWand, SpawnerProtect, AutoHarvest, DigDown) + KillAura Silent all two-phase now — DONE |
| T33 | Slowfall-gravity mimicry + real-elytra fly (donut mode: dy envelope -0.3..0, elytra-cancel pulses; elytra mode: START_FALL_FLYING + silent pitch-glide) | movement | nox-0.9.0 FlyBypass (donutsmp-intel branch) | ADOPT → premium FlyBypass restored full 3-mode (was regressed to Legacy-jitter-only = instant flag); DonutGuard.strict clamps → AntiCheats.strict in Speed/Flight/HighJump/FastLadder/NoSlow/AntiVoid/FastBreak — DONE |

## Adoption decisions → concrete targets (audit index)
- T1 → `util/LightIntel` + `module/donutsmp/LightHunter` (skylight classifier, dirty listeners)
- T2 → `util/LightIntel` (baseline diff, weighted centroid into ChunkInfo)
- T3 → `util/LightIntel.light5Cells` + `module/donutsmp/LightHunter` amethyst-neighbour marks
- T4 → `util/SimSignals` + `module/donutsmp/GhostRadar` (pins, serverRadius, walked-set)
- T5 → `util/PaletteLeak` (debris + amethyst predicates, wire palette)
- T9 → `module/donutsmp/SusChunkFinder.growth()` (palette-gated column tips)
- T6 → `module/donutsmp/RevealProbe` (rolling budget, 24/chunk cap, shuffled seeds, StaffGuard + strict-AC gate)
- T12(centroid) → `module/donutsmp/SusChunkFinder` centroids map — flag pins land on the evidence block, not chunk middle
- T13 → `module/donutsmp/SusChunkFinder.fillSeams()` (floating stone lid + ≥2 horiz neighbors)
- T7 → `module/donutsmp/SusChunkFinder.minedGeode()` (buds≥6, clusters≤25% → harvested geode)
- T10 → `module/donutsmp/SoundFind` playerSignal/sigChunks (≥5 hits/2min → PLAYER SIGS centroid mark)
- T17 → `module/donutsmp/ActivityFind.onSpawnBelowY0()` (≥5 hostile/60s → farm mark)
- T18 → `module/donutsmp/ActivityFind` beMismatch (≥2 hidden-BE/chunk → beleak mark)
- T20 → `module/donutsmp/RelogRefresh` (deep+stale+move; StaffGuard + strict-AC gated)
- T21 → `util/PredictionLeak` + `mixin/{ClientLevelPredictionAccessor,PredictionHandlerAccessor,VerifiedStateAccessor}` + `module/donutsmp/ActivityFind` pleak scan (~2s) — server-verified state ≠ rendered = hidden block revealed, 0 packets
- T22 → `module/donutsmp/ChunkBELeak` (full BE-tag manifest, sign text/CustomName/spawner mob/cmd) + `util/BaseSigs` taxonomy — +6 chunk cross-signal
- T23 → `module/donutsmp/XrayRadar` (reveal diffs on block/section/transient updates @HEAD + enclosed-lone fake-ore scan) — +12 chunk cross-signal
- T24 → `module/donutsmp/EventTriangulator` (wither/dragon/endportal bearing wedges → ray-pair intersection, ±err mark+stash)
- Recovery → `module/donutsmp/AnchorAlert` + `ArmorAlert` readded from nox-0.9.0-beta (DonutGuard covered by AntiCheats.strict)
- Portal-link → `module/donutsmp/PortalLink` (lit portals → scaled partner coords; +10 chunk cross-signal) — NEW vector, no donor had it
- T1/T3 in-chunk → `module/donutsmp/SusChunkFinder.score()` light5Cells≥3 + skyScore×0.4 amplifiers
- Cross-feed → `util/BaseIntel` (skyScore×0.6, SimSignals pin +8, PaletteLeak +6/leak, ≥2-family corroboration gate)
- AC hardening → `util/StaffGuard` (staff-event quiet window, jittered), `util/AntiCheats.blocksActiveAutomation` (S12 matrix), KillAura SpookyTime aim (multipoint/eased/pitch-damp/sine/flick), AutoTotem reaction jitter, Triggerbot dwell+miss, SprintReset randomized pulse

## AC-bypass relevance (packet/rotation surfaces)
- All adopted signals are PASSIVE listeners — zero extra packets, keeps GrimAC Timer/move-packet invariants intact (MoveGuard zero-packet model).
- T6 probe (RevealProbe) = the only adopted technique that emits C2S bursts — now capped at a rolling perSec window + ≤24 probes/chunk (under anubis' 48 anti-xray flag threshold), seeds shuffled, StaffGuard- and strict-AC-gated.
- Rotation-naturalness intel (polar SpookyTimeRotation: jerk ticks, multipoint switching, attack flicks ±22-34°, sine jitter, pitch damping) feeds the bypass hardening side — see research/ac-audit.md.
- Disabler/fallback intel: Anubis auto-detects anti-xray presence after 48 blob-chunks (adaptive module behavior — same pattern we need for AC-mode fallbacks).
- Anti-vanish/staff surface: Anubis AntiVanishModule + ZYRON ModuleStaffTracker + W6 StaffDetector — the staff-reactive correlation class (nice-plot) must stay automated-action-free.
| T34 | Player-spawn radar + projectile/boss spawn classes (PLAYER spawn packet = someone entered render distance; fishing bobber/trident/raid/wither/warden = player-caused activity) | entity packets | nox EntityFind extension | ADOPT → onAddEntity PLAYER/FISHING_BOBBER/TRIDENT/WIND_CHARGE/WITHER/WARDEN/ELDER_GUARDIAN/EVOKER/VINDICATOR/RAVAGER/WITCH + pendingPlayers name resolution + entity-event 3 (death); map-data tap = map-wall/frame nearby — DONE |
| T35 | Public-chat coord scraping (players post base coords constantly) | chat packets | none — new vector | ADOPT → util/CoordLeak (triple regex w/ Y-window + keyword-gated pairs, 10min dedup) tapped on systemChat/playerChat/disguisedChat → EspMark+StashIndex+toast — DONE |
