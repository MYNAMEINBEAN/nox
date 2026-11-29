# Anubis + 67Client deep scan

Reverse-engineering of the local Anubis and 67Client jars with full Vineflower decompilation. Evidence lives in `.unlazy/anubis-67-deep/` (decomp/, extract/, logs/). No license keys or credential material is reproduced here.

## Artifacts

| artifact | version | bytes | classes | sha256 (truncated) |
|---|---|---|---|---|
| Anubis Client 1.0 (`Downloads/pics/dos`) | 1.0+mc1.21.11 | 21,032,265 | 1284 | e60968d360d57e8c… |
| Anubis Beta 0.9.9.1 (`Downloads/clients`) | 0.9.9.1+mc1.21.11 | 21,206,373 | 1110 | 20a03c38a39d013b… |
| 67Client `Downloads/clients` | 1.6.2 | 4,945,867 | 259 | 8fc50dddf5044dc2… |
| 67Client `instances/dsmp zwo` | 1.6.2 | 4,997,001 | 259+2 | 53d075937f181e43… |
| 67Client `instances/kryptotest` | 1.6.2 | 5,000,477 | 259+2 | ed8862eafef18a9f… |

All three 67 jars carry the same version 1.6.2 and near-identical entry sets (311/314 shared entries byte-identical between downloads and the instance copies; dsmpzwo vs kryptotest 315/322 identical — crack/repack metadata differences only, no feature evolution). Anubis 1.0 vs 0.9.9.1 is a REAL version evolution (14 modules added, 7 removed).

Decompile coverage: Anubis 1.0 → 741 java files, Anubis beta → 663, 67Client → 204/208 java files, all exit 0. Anubis is fully deobfuscated (semantic package `net.anubis.client.*`); only Minecraft calls go through yarn-intermediary `class_XXXX` names. 67Client is fully semantic `dev.sixseven.*`.

## Executive conclusions

1. **Anubis is the deepest DonutSMP client of the three reference clients** — deeper than Corz in Donut economy automation and far deeper in PvP. It has dedicated module *categories* `DONUT`, `DONUT_MACROS` and `BASE_RAID` next to the usual COMBAT/MOVEMENT/RENDER/MISC. 137 registered modules in 1.0.
2. **Anubis 1.0 is a major capability jump over 0.9.9.1**: it adds two full PvP bots (sword + crystal, the crystal bot is a 103KB single file), automated base-raid mining (tunnel/area miners that restock from the AH), elytra autopilot, goliath RTP picker, staff-live monitoring, better inverse sus-chunk logic. The removed modules (quantum, speed-mine, home-meta, prime-chunk-finder, player-bypass-2, auto-replenish, render-distance-toggle) were folded into or superseded by the new systems.
3. **67Client is a smaller, polished client** (~49 real modules + 2 placeholders) whose crown jewels are: SpawnerProtect (34KB auto-salvage-and-logout defense), a very strong growth-inference SusChunkScanner (25KB, stronger signal set than Anubis'), the GambleRigger scam tool, a clip-faking suite (FakePay/FakeStats/FakeRoles), and a professional freecam. It also ships a real fabric-gametest suite — engineering discipline no other competitor shows.
4. Neither Anubis nor 67 has anything like Corz's schematic builder; and neither matches Corz's sheer economy breadth. But Anubis' AH/donut macro suite is deeper than Corz's flipper in specific ways (see below).

## Anubis

### Module inventory shape (1.0)

137 registered modules. Category counts: COMBAT 25, MOVEMENT 20, VISUALS 20, RENDER 18, MISC 17, DONUT 11, BASE_RAID 11, DONUT_MACROS 8, CLIENT 7. The `assets/anubis/defaults/modules.json` default config only lists 60 keys — most combat/macro modules ship disabled and hidden from defaults. Presets ("Horus" etc.) enable a DonutSMP raiding loadout: autototem, crystal-optimizer, anti-vanish, staff-list, player-bypass, netherite-finder, donut-nofall, amethyst-bypass, spawner-notifier, sus-chunk-finder…

### Version diff 0.9.9.1 → 1.0

Added in 1.0 (all significant):
- `auto-trap` — boxes nearest enemy in obsidian (feet+head sides, then top), blocks-per-tick pacing, optional rotation
- `sword-bot` / `crystal-bot` — full autonomous PvP bots (see below)
- `fake-lag`, `knockback-delay` — packet-timing combat cheats
- `tunnel-miner`, `area-miner`, `elytra-autopilot`, `goliath-rtp`, `media-base-finder` — the base-raid automation stack
- `better-sus-chunk` — inverted sus-chunk logic
- `staff-live`, `waypoints`, `anti-ghost-block`

Removed in 1.0: `auto-replenish`, `home-meta`, `player-bypass-2`, `prime-chunk-finder`, `quantum`, `render-distance-toggle`, `speed-mine` (folded into the new miner/autopilot stack or dropped).

### DONUT_MACROS — the economy suite (8 modules)

- **AH Sniper** (`AhSniperModule` + 48KB `SniperBot`): opens `/ah <search>`, enforces the sort filter (Lowest Price / Recently Listed), paginates up to 5 pages, parses listings with time-left regex, price slack 2% on the confirm dialog, optional require-confirm, budget cap (`Max Total Spend`), stop-after-N-buys, inventory-full detection stops the bot, and **auto-relist**: after buying, it sells the item at a configured higher price — a full flip loop. Worker thread via `MacroWorker` with client-thread marshalling.
- **AH Sell** (`AhSellModule` + `AhSellBot`): lists up to 9 inventory items, per-item price/enchant config slots, undercut mode (reads cheapest competing listing and prices below), relist gap, sales-check, per-listing cap, listing delay.
- **Order AH Trader** (`OrderAhSellerModule` + `OrderRestock` 18KB): sells on the AH and *restocks inventory through DonutSMP /order buy orders* — a closed economy loop.
- **Auto Sell** (`AutoSellModule` + `SellRoutine` + `DonutSell`): keeps the `/sell` GUI open and sells everything not on the never-sell item list (default excludes diamond_sword, golden_apple, totem).
- **Order Dropper**: opens own /order, collects, drops N pages of items.
- **Tp Macro**: timed /tpa or /tpahere to one player.
- **Tpahere Kill Bot** (`AutoTpaHereModule`, 61KB — the single largest macro): enumerates online players alphabetically (A→Z / Z→A / random with letter-sweep and probe chat parsing using rate-limit/not-online regex patterns), sends tpahere one by one, *pauses when a victim arrives and sword-fights them* (auto-equips sword, eats gapples below configurable HP), auto-respawn command after death, never-request blacklist, send/rest minutes duty cycle, pause-radius when players are near. This is a full unattended kill-farming bot.
- **Panic Pay**: asset evacuation — `/sell` entire inventory + armor + offhand, then `/pay` all money to a target player. Wired into PlayerDetection as an automatic reaction to danger.

### BASE_RAID — the raiding stack (11 modules)

- **Player Bypass**: hidden-player radar using light-update data and chunks that keep ticking outside simulation distance; opacity/tracers rendering, sound alert, auto-/rtp hopping mode (configurable scan time, delay, max rtps, stop-on-suspect), disconnect-on-spotted.
- **Media Base Finder** (new in 1.0): after /rtp landing, reports which DonutSMP media players are on the same goliath and where their base most likely is — targeted raid intelligence.
- **Tunnel Base Finder** (new in 1.0): digs a 3×3 tunnel (Shard Pickaxe) "the way a player would" — navigates around lava/water/gravel, can steer from one sus-chunk flag to the next, stops at bases/spawners, **buys totems/XP bottles/golden apples from the AH mid-dig**, eats, mends, sells junk, pops disconnect.
- **Area Miner** (new in 1.0): excavates everything between two corner selections, top layer first, shard 3×3 cuts inside bounds only, preserves blocks holding back fluids, pause-in-menus, eat/mend integration.
- **Elytra Autopilot** (new in 1.0): flies to target coordinates with rockets, lands, mends, **buys rockets+XP from the AH mid-trip**, trip limit, disconnect option.
- **Goliath RTP** (new in 1.0): map UI of all goliaths, multi-select, auto `/rtp` until landing on a chosen one.
- **Sus Chunk Finder**: growth-inference (amethyst, kelp, vines, bamboo, cocoa, bee nests) + mined-cluster detection, packet sensitivity, tracers.
- **Better Sus Chunk** (new in 1.0): the INVERSE — marks chunks no player has been near (overdue natural growth rules chunks *out*), hole filter/distance, custom evidence weights. The pair gives both positive and negative evidence.
- Plus Netherite Finder, Chunk Scanner (stacked block-entity columns), Block Entity Debug, Light ESP, Spawner Notifier, Waypoints (new).

### COMBAT (25 modules)

- **Crystal PvP Bot** (`CrystalBotModule`, 103KB, new in 1.0): orchestrates CrystalAura+AnchorAura as subsystems; knock-up hits, break-holes, surround-self, guard-anchors; escape/chase pearls with trajectory prediction (`PearlFlight`); gapple eating below configurable HP; armor mending with XP bottles mid-fight; hotbar refill; **rival learning** (`RivalBook` tracks each enemy's re-totem timing window); retreat logic when losing / 3 totems popped / server pullback detected. `BotPause` coordinates with other automation.
- **Sword PvP Bot** (`SwordBotModule`, new in 1.0): spacing control at max reach while charging, timed crits, strafe patterns, gapple eating.
- **CrystalAura** (50KB): full damage model both ways with self-damage limits and placement search; **AnchorAura** (21KB) + `AnchorGuard`; SingleAnchorMacro; CrystalMacro; CrystalOptimizer.
- **Mace**: exact smash-damage model — fall-distance tiers (4·fall ≤3; 12+2·(fall−3) ≤8; 22+(fall−8) beyond), density/breach enchant weighting, armor+toughness mitigation with breach reduction, only swaps when expected gain >15%, wind-burst preference mode, direct/delayed smash timing.
- **Spear Swap**: lunge-spear swap + "reach poke" at 4.4m past sword reach using server-rotation-aware raycast.
- Supporting: AutoTotem/AutoInvTotem (`DoubleHand`, `OffhandRefill` helpers), HoverTotem, WTapRecode (S-tap mode), JumpReset, KeyThrow, FastXp, ShieldBreaker, FriendGuard, KillAura, Triggerbot, AimAssist, plus the new FakeLag/KnockbackDelay packet-timing cheats.

### DONUT (11) / MISC highlights

- **Anti Vanish**, **Staff List**, **Staff Live** (new: monitors staff YouTube/TikTok livestreams, chat line + chime + panel with stream title), **Player Detection** (chained reactions: toggle modules, disconnect, Discord webhook with user ping, trigger PanicPay).
- **No Inv Leak**: fake-loadout overlay hides real inventory during screenshares; stream-only mode; hides tooltips/item names/selected slot.
- **Name Protect**: aliases for self/others; **Skin Change**; **Fake Stats**.
- **Auto Relog** (y-level trigger + delay), **Auto Reconnect**, **Donut NoFall**, **Air Stuck**, **Spam**, **Chat Macro**, **Coord Snapper**, **Legit Auto Tool**, **Fast Use**, **Auto Eat**, **Anti Ghost Block** (new — keeps broken blocks visible until server confirms, fixing ghost-block mining).
- MOVEMENT (20): Fly/Speed/Spider/Jesus/BoatFly/BoatNoclip/ClickTP/ElytraFly with mode classes (Vanilla/Packet/Pitch40/Bounce), EntityControl+VehicleAntiKick, etc. — mostly non-Donut-legit, exactly the kind of thing NOX correctly refuses.
- RENDER/VISUALS: full shader post-processing stack (atmosphere sky/aurora/stars, color grading, motion blur, hand aura), ShaderESP, jump circles, pharaoh headdress cosmetics, character viewer, floating relics, custom glint/crosshair/fov, tracers, hole ESP, pearl trajectories, xray, time changer — extensive but mostly visual polish.

## 67Client

51 registered entries (49 real modules + ConfigShare/MediaIcons placeholders). Categories: MISC 22, COMBAT 13, RENDER 10, CLIENT 4, VISUALS 3.

### Crown jewels

- **SpawnerProtect** (34KB — biggest module in the client): passive stranger detection (players in world, block-destruction packets from out-of-render players, ender-pearl entities, double-check window, spawn-exclusion, whitelist, verified-player tracking) → auto-salvage state machine (WORKING → GOING_TO_CHEST → OPENING_CHEST → DEPOSITING_ITEMS → FINAL_EXIT, with BUYING_ECHEST/PLACING_ECHEST fallback states if no chest exists) — mines all spawners with smooth human-like rotations, paths to chest, deposits, **then logs out**. Discord webhook alert at every stage. This is the most complete base-defense automation in any competitor.
- **SusChunkScanner** (25KB): per-chunk scoring from growth inference — kelp height/maxAge, bamboo height, berry max age, vine hang, dripstone length — PLUS amethyst light-5-cell detection with geode clustering via `ServerLightCache` (captures light-update packets), zone merging, per-tick scan budget with deadline, distance-sorted scan queue, light-triggered rescans. More signals than Anubis' sus-chunk finder.
- **GambleRigger**: dispenser/dropper gamble scam tooling — fake keypad overlay on container UI, keep-slot selection, extracts all other stacks with container clicks at configurable delay, restores exact layout after. (Not a feature to copy — but documents DonutSMP gambling culture.)
- **Freecam** (19KB): most sophisticated implementation seen — movement-latch merging (body keeps walking from AutoWalk/velocity state), camera-local chunk loading with restoration, real-aim mining through the body, smooth interpolation.
- **StaffList/StaffDetector**: rank-keyword + star-symbol + font-icon classification with priorities and vanished-staff detection — DonutSMP coloured-star tab-list detection.
- **Clip/privacy suite**: SkinProtect (skin replacement), NameProtect (aliases), ArmorTrimHider, plus the unique **FakePay/FakeStats/FakeRoles** clip-faking trio (hijacks /pay, fake balances/leaderboard, fake staff rank tags — self-pay guard, balance cross-check).
- **Combat**: AutoCrystal (hold-RMB place+break, auto obsidian base, tick delays), AnchorMacro/DoubleAnchor, AutoTotem/AutoInventoryTotem/HoverTotem, MaceSwap (wind-burst/breach awareness), MaceBomber (direct/spiral/delayed dive), ShieldBreaker, Triggerbot, AimAssist (smooth legit style), ElytraSwap, HitBox (explicitly neutered — "undetectable = does not widen server hitboxes", honest).
- **Engineering**: NanoVG renderer with GL state snapshot/restore (same family as NOX), config import/export codes + multi-slot config store, and a 48KB fabric-gametest suite — the only competitor with automated tests.

### Gaps/dead weight

- `ConfigShare` and `Media/StaffNames/Icons` are placeholder entries (the `run()` helper creates `Modules$Placeholder`) — listed but not real features.
- No Donut economy automation at all: no AH sniper/seller, no auto-sell, no orders, no /pay macros. No base-raid mining/autopilot. 67 is a combat+defense+polish client, not an economy bot.

## Feature matrix (deep-scan additions/changes vs prior research)

| capability | Anubis 1.0 | 67Client 1.6.2 | Corz 2.0.3 | NOX today |
|---|---|---|---|---|
| AH sniper/flip | ★★★ full loop w/ auto-relist, budget, paging | — | ★★ flipper+buyer | partial (MarketHunter observe/snipe) |
| AH sell/undercut/restock | ★★★ incl. order-restock loop | — | ★★ | partial (SellAssistant = /sell only) |
| /sell automation | ★★★ never-sell list | — | ★★ | ★★ ChestSeller |
| tpa/tpahere bots | ★★★ incl. 61KB kill bot | ★★ humanized spam | ★★ | ★ TpaPulse (basic) |
| panic/asset evacuation | ★★★ PanicPay chained to detection | — | — | — NONE |
| spawner defense | — | ★★★ auto-salvage+logout+webhook | — | — NONE |
| sus-chunk growth scan | ★★ incl. inverse (better-sus) | ★★★ more signals + light-geode clustering | ★ | ★ GrowthChunkScan (basic) |
| hidden-player detection | ★★★ light+ticking chunks, auto-rtp scan | ★★ (part of SpawnerProtect triggers) | ★★ | ★★ RemotePresenceRadar |
| rtp/goliath automation | ★★★ goliath map picker + auto-rtp | — | ★★ | ★ SilentHome (basic) |
| tunnel/area mining | ★★★ AH-restocking miners | — | ★★ | ★ AutoMiner (basic) |
| elytra autopilot | ★★★ restocking autopilot | — | — | — NONE |
| crystal/anchor pvp | ★★★ full auras + 103KB bot | ★★ macro-grade | — | — (deliberately out of scope) |
| mace meta | ★★★ damage model | ★★ swap+bomber | ★★ | ★★ CombatKit |
| spear/lunge | ★★ reach-poke | — | — | — NONE |
| staff intel | ★★ incl. live-stream monitor | ★★★ rank-classify + vanished detection | ★★ | ★★ StaffWatch |
| privacy/anti-doxx | ★★★ no-inv-leak stream overlay | ★★★ skin/name/trim + fake stats | ★★ | ★ ClipPrivacy (basic) |
| freecam | ★ | ★★★ body-latch + chunk loading | ★ | ★ CameraDetach |
| GUI/engine | imgui + custom | NanoVG + gametests | obfuscated | NOX NVG (comparable) |

## Merge implications for NOX

Highest-value, DonutSMP-appropriate targets in priority order:

1. **SpawnerProtect port (67)** — biggest single win: passive stranger detection → salvage → logout → webhook. NOX has nothing like it. Must be input-driven (67 does use direct container clicks — acceptable) and MoveGuard-compliant for movement (67 uses smooth rotations, not packet spam — compatible).
2. **PlayerDetection→PanicPay chain (Anubis)** — asset evacuation pairs naturally with (1); together they are the "base defense" suite.
3. **SusChunkScanner signal upgrade (67)** — fold kelp/bamboo/berry/vine/dripstone growth signals + amethyst light-cell geode clustering into GrowthChunkScan; add inverse "better-sus" logic (Anubis) as a negative-evidence mode.
4. **MarketHunter upgrade toward AhSniper (Anubis)** — paging, sort enforcement, time-left parsing, budget cap, max-buys, auto-relist flip loop, inventory-full stop. NOX MarketHunter already has the pricebook spine; these are incremental.
5. **AhSell/undercut (Anubis)** — listing automation is the missing half of NOX economy (we only sell to /sell NPC).
6. **GoliathRtp + MediaBaseFinder (Anubis)** — extend SilentHome/DonutRegionMap into a goliath-aware RTP scanner.
7. **TunnelMiner direction (Anubis)** — upgrade AutoMiner: obstacle-aware (lava/water/gravel), sus-chunk steering, stop-at-base, AH restock — keep input-only movement.
8. **Staff detection upgrade (67)** — rank keywords/star glyphs/vanished detection into StaffWatch.
9. **NoInvLeak stream overlay (Anubis)** + SkinProtect/ArmorTrimHider (67) — extend ClipPrivacy.
10. **Freecam body-latch + camera chunk loading (67)** — upgrade CameraDetach.
11. **Mace damage model (Anubis)** — upgrade CombatKit mace preference with the exact smash-damage tiers and breach/density weighting.
12. **Spear reach-poke (Anubis)** — small, novel, Donut-legit input-driven.

Deliberately rejected: crystal/anchor/sword PvP bots (not DonutSMP meta, massive surface), Fly/Speed/Jesus/ClickTP movement cheats (MoveGuard violations, GrimAC bait), GambleRigger (scam tooling), FakePay/FakeStats/FakeRoles (deception tooling, no honest use), xray (detection bait), kill-aura.

## Evidence index

- `.unlazy/anubis-67-deep/extract/inventory.json` — artifact hashes/versions
- `.unlazy/anubis-67-deep/extract/anubis-modules.json` — 137+130 modules with ids, categories, descriptions, setting keys
- `.unlazy/anubis-67-deep/extract/c67-modules.json` — 51 modules with settings/types/descriptions
- `.unlazy/anubis-67-deep/extract/variant-diff.json` — version/variant diffs
- `.unlazy/anubis-67-deep/extract/anubis-implementation-evidence.json`, `c67-implementation-evidence.json` — per-module method/signal scans
- `.unlazy/anubis-67-deep/decomp/` — full Vineflower output (741 + 663 + 204 + 208 java files)
