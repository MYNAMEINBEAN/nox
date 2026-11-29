# Competitor rebuild reverse-engineering matrix

Purpose: replace the old first-party NOX module inventory with a fresh curated implementation derived from the strongest local competitor evidence. This is a feature-selection document, not a wish list: rows marked `REJECT` stay out.

## Local artifacts and evidence roots

| Client | Local artifact / evidence root | Hash / count | Reverse-engineering quality |
|---|---|---|---|
| Corz | `instances/corz/minecraft/mods/CorzClientCRACKED.jar`; decomp `.unlazy/dsmp-max/decomp/corz-src` | sha256 `47052c3e30f07beaee5612f69d6552dbad3b5ab91d355575fe7f8815a3b8a090`, 112,396,301 bytes, 1,316 decompiled Java files | heavily obfuscated, but `META-INF/corz-module-ids.properties` maps classes to feature names; implementation structure still visible |
| 67Client | `instances/kryptotest/minecraft/mods/67ClientCRACKED.jar`; decomp `.unlazy/nox-monster/decomp/kryptotest-67` | sha256 `ed8862eafef18a9fd0947daa949c9f5e040abb5af351be13218ffda514387646`, 5,000,477 bytes, 57 explicit registrations | mostly readable decompilation; exact settings and logic available |
| 67Client second copy | `instances/dsmp zwo/minecraft/mods/67ClientCRACKED.jar` | sha256 `53d075937f181e438bbd84c45651c660564ae2d0ec0e78c39a945f4e4a65cb1e`, 4,997,001 bytes | non-identical copy; kryptotest copy used as primary implementation reference |
| Anubis | `.unlazy/dsmp-max/decomp/anubis-beta/src/net/anubis` | 13 module Java files plus scanner/util trees | strongest local basefinding evidence; rich digest already in `research/anubis.md` |

## Best-in-class findings

- **Anubis is best-in-class for passive DonutSMP base intel.** It does not merely scan loaded blocks: it interprets server light-update streams, skylight section payloads, out-of-simulation entity traffic and anti-xray palette leakage. Those techniques beat ordinary chunk scanners because they reveal activity through occlusion and outside the local player's bubble.
- **67Client is best-in-class for readable combat/utility implementation detail.** AimAssist, Triggerbot, AutoTotem, Freecam, StorageESP, BlockEntityESP, StaffList and NameProtect have concrete settings and understandable state machines.
- **Corz is best-in-class for DonutSMP feature breadth and product polish.** The module-id map proves a very large surface: AutoBuilder, AutoMine, AutoSell, SellChestFlow, SilentHome, HomeHop, RelogPlan, BaseCore, StaffBadge/StaffRoster, PacketSensor, FakeCoordinates, FakeStats, SpecialItemBuyer, AutoElytraPilot, FleePlanner and more. Because the implementation is obfuscated, Corz contributes behavior selection and workflow shape more than copyable algorithms.

## feature selection matrix

| Feature / technique | Best source | Evidence | Decision | Replacement direction |
|---|---|---|---|---|
| Blocklight-diff base activity | Anubis | `PrimeChunkFinderModule`, `research/anubis.md` A1 | SELECT | `BaseLightRadar` — server light-change accumulation with lamp/redstone/amethyst filtering |
| ZEROED_PRESENT skylight structure signal | Anubis | `PlayerBypassModule`, `playerbypass/*`, `research/anubis.md` A2 | SELECT | `SkylightBaseScan` — buried-structure evidence from light payloads where API/mixins allow |
| Out-of-simulation remote presence radar | Anubis | `PlayerBypass2Module`, `SimulationSignals`, `research/anubis.md` A3 | SELECT | `RemotePresenceRadar` — score distant entity/block/lightning traffic |
| Anti-xray palette leak / hidden debris | Anubis | `HiddenDebrisScanner`, `AdvancedFinder`, `AmethystBypassModule` | SELECT conservative | `HiddenDebrisScan` — passive palette/chunk evidence only, no probe spam |
| Amethyst/kelp/bamboo/berry/vine/dripstone weighted chunk evidence | 67 + Anubis | 67 `Modules.SusChunkFinderModule`; Anubis `SusChunkFinderModule` | SELECT | `GrowthChunkScan` — merged weighted natural-growth detector |
| Region map | Anubis + 67 | Anubis rich tunables; 67 Donut grid implementation | SELECT | `DonutRegionMap` — Anubis tunables, 67 simple usability |
| Storage ESP | 67 + Anubis | 67 hideOpened/range/alpha/tracers; Anubis per-type style | SELECT | `ContainerESP` — per-type colors, hide-opened, tracer option |
| Raw block-entity packet ESP with ghosts | 67 | `BlockEntityEspModule` exact packet/ghost settings | SELECT | `BlockEntityRadar` — packet-informed block entity overlay |
| Staff list / vanished staff awareness | 67 + Corz | 67 StaffDetector tunables; Corz StaffBadge/StaffRoster/AntiVanish evidence | SELECT | `StaffWatch` — star/rank/name detection plus alerts |
| Aim assist | 67 | exact range/speed/smoothing/FOV/sticky/wall-check settings | SELECT | `LegitAim` — smooth humanized aim, no snapping |
| Triggerbot | 67 + Corz | 67 delay/crit/shield settings; Corz TriggerBot existence | SELECT | `CrosshairTrigger` — jittered crosshair attacks |
| AutoTotem | 67 + Corz | both implement inventory/offhand workflows | SELECT | `TotemGuard` — offhand restock with hotbar preference |
| Elytra/chestplate swap | 67 | keybind, delays, switch-back, target slot | SELECT | `ElytraKeySwap` |
| Freecam | 67 | camera/body/chunk-distance design | SELECT | `CameraDetach` — no direct move packets |
| AutoWalk | 67 | simple persistent travel utility | SELECT | `RoadWalker` |
| Fullbright | 67 | simple gamma model | SELECT | `BrightWorld` |
| Player ESP | 67 + Corz | both provide player highlighting | SELECT | `PlayerWallhack` — conservative boxes/tracers |
| Zoom | 67 | smooth factor zoom | SELECT | `OpticZoom` |
| NameProtect | 67 + Corz | 67 alias logic; Corz privacy mixins | SELECT | `ClipNameMask` |
| SkinProtect | 67 | skin replacement for clips | SELECT | `ClipSkinMask` if existing mixins allow; otherwise merged into ClipNameMask privacy surface |
| CoordSnapper | Anubis/67/Corz | all have coordinate copy workflows | SELECT | `CoordCapture` — click/key copy plus optional webhook secret boundary |
| AutoSell / sell GUI | Corz + prior Venom evidence | Corz AutoSell/SellMenu/SellChestFlow; Venom state machine known from previous matrix | SELECT | `SellAssistant` — GUI-state selling, no chat spam |
| AutoTPA | 67 | target/mode/delay/humanize settings | SELECT | `TpaPulse` |
| AutoRelog | Anubis + Corz | Anubis relog-at-depth, Corz RelogPlan | SELECT | `RelogGuard` |
| SilentHome / HomeHop | Corz | `SilentHome`, `HomeHop`, `HomeReplies` in module map | SELECT scoped | `HomeRouter` — chat-response driven home travel, not packet abuse |
| AutoBuilder | Corz | many AutoBuilder states/failure/planning classes | REJECT for rebuild v1 | too large to clone honestly in one pass; litematica-style builder was first-party and is removed |
| AutoMine | Corz | AutoMine exists | REJECT | high overlap with unsafe automation; not enough readable evidence |
| Crystal/anchor/mace bots | 67 + Corz | AutoCrystal, AnchorMacro, MaceBomber etc. | REJECT | blatant Grim/detection surface, low legitimacy |
| FakePay/FakeStats/FakeRoles | Corz/67 | both include social spoofing | REJECT | deceptive UX, not monster-client value |
| GambleRigger | 67 | exact module exists | REJECT | harmful/low-quality feature |
| MotionBlur/custom cosmetics/knives | Corz/67 | extensive cosmetics | REJECT | not core DonutSMP advantage |
| Full account/crypto/session systems | opsec/Corz ecosystem | prior matrix evidence | REJECT | credential risk and out of scope |

## Replacement module plan

Fresh implementation class names are deliberately new so no first-party baseline class survives through rename. Display names may match generic concepts, but logic is reimplemented from the evidence above.

| Suite area | Replacement modules |
|---|---|
| Combat | `LegitAim`, `CrosshairTrigger`, `TotemGuard`, `ElytraKeySwap` |
| Movement | `CameraDetach`, `RoadWalker`, `OpticZoom` |
| Render | `BrightWorld`, `PlayerWallhack`, `ContainerESP`, `BlockEntityRadar`, `DonutRegionMap`, `StaffWatch`, `ClipPrivacy` |
| DonutSMP intel | `GrowthChunkScan`, `BaseLightRadar`, `SkylightBaseScan`, `RemotePresenceRadar`, `HiddenDebrisScan` |
| Automation | `SellAssistant`, `TpaPulse`, `CoordCapture`, `RelogGuard`, `HomeRouter` |

This is 24 replacement modules: large enough to cover the best competitors, small enough to remain a curated client rather than the removed 160-module pile.
