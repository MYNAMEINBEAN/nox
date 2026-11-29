# Competitor research matrix — NOX monster rethink

Method: every mandated local Prism artifact was read as a zip, hashed, inventoried (`classes.txt`, `metadata.txt`, `strings.txt`, `feature_candidates.txt`) and decompiled with CFR 0.152 under `.unlazy/nox-monster/decomp/`. No competitor jar was executed. Exact extracted catalogs are in `research/competitor-catalogs.md` / `.json`; this file is the judgment matrix.

## Artifact evidence inventory

| artifact | mandated/local path | bytes | sha256 prefix | classes | note |
|---|---|---:|---|---:|---|
| `corz-instance` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/corz/minecraft/mods/CorzClientCRACKED.jar` | 112396301 | `47052c3e30f07bea` | 2709 | canonical Corz; kryptotest copy is byte-identical |
| `kryptotest-67` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/kryptotest/minecraft/mods/67ClientCRACKED.jar` | 5000477 | `ed8862eafef18a9f` | 266 | 67/Krypton cracked build A |
| `kryptotest-corz` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/kryptotest/minecraft/mods/CorzClientCRACKED.jar` | 112396301 | `47052c3e30f07bea` | 2709 | byte-identical duplicate of corz-instance |
| `dsmpzwo-67` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/dsmp zwo/minecraft/mods/67ClientCRACKED.jar` | 4997001 | `53d075937f181e43` | 266 | 67/Krypton cracked build B, small binary diff |
| `dsmpultimate` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/dsmp zwo/minecraft/mods/dsmpultimate-FINAL.jar` | 3120447 | `adecedf9e63e0efd` | 1426 | malware/exfiltration stub, not a feature client |
| `euphoria` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/1.21.11/minecraft/mods/jbrked-euphoriaclient.jar.disabled` | 20136964 | `8556142caca96e58` | 1285 | mandated jar exists as .disabled; analyzed as jar copy |
| `venom` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/26.1/minecraft/mods/venomclient-2.0.0.jar.disabled` | 179134 | `fb427ba57f18229f` | 76 | mandated jar exists as .disabled; analyzed as jar copy |
| `opsec26-v1171` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/26.1/minecraft/mods/opsec-26.1-26.1.2+v1.1.7.1.jar` | 350363 | `daa124a7b4f48101` | 54 | opsec evolution baseline |
| `opsec26-v1174` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/26.1/minecraft/mods/opsec-26.1-26.1.2+v1.1.7.4.jar` | 484687 | `0c1b583ba159b3c5` | 116 | opsec evolution middle |
| `opsec26-v160` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/26.1/minecraft/mods/opsec-26.1-26.1.2+v1.6.0-enhanced.jar` | 584249 | `2bfb7690a140cbb4` | 139 | opsec evolution latest/enhanced |
| `opsec121-v1171` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/dsmp zwo/minecraft/mods/opsec-1.21-1.21.1+v1.1.7.1.jar` | 346493 | `2738bf688b711561` | 54 | same feature generation for 1.21 target |
| `opsec121-v1174` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/dsmp zwo/minecraft/mods/opsec-1.21-1.21.1+v1.1.7.4.jar` | 491477 | `766ab6ef1fb72cba` | 116 | same feature generation for 1.21 target |
| `opsec121-v160` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/dsmp zwo/minecraft/mods/opsec-1.21-1.21.1+v1.6.0-enhanced.jar` | 592498 | `830e4e8b9fb6f93c` | 139 | same feature generation for 1.21 target |
| `litematica` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/Fabric 26.2 1.0.0/minecraft/mods/litematica-fabric-26.2-0.28.8.jar` | 1929569 | `6de0774f78aee169` | 504 | schematic reference implementation |
| `malilib` | `/var/home/julius/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher/instances/Fabric 26.2 1.0.0/minecraft/mods/malilib-fabric-26.2-0.29.6.jar` | 2037195 | `db49040123d8dfe7` | 742 | config/GUI/input/reference library |

`fabric.mod.json`, `mixins`, `lang`, and `default config` evidence was extracted into each artifact's `metadata.txt`. Important examples: 67Client embeds NanoVG jars and declares `sixsevenclient.mixins.json`; Corz declares `corz-client.mixins.json` with many client mixins; Euphoria ships `assets/euphoria/defaults/clickgui.json`, `modules.json`, `presets.json` and `lang/en_us.json`; litematica/malilib ship complete lang/config key documentation; Venom and DSMP Ultimate have no meaningful user config assets.

## Best-in-class summary — what wins and WHY

| Capability | best-in-class | WHY it wins | NOX implication |
|---|---|---|---|
| Schematic/auto-build | Corz Auto Builder / Euphoria SchematicBuilder + litematica reference | Corz markets one-click `.litematic` building; Euphoria decompile shows real BuildScan/BuildOrder/Walker/Scaffold/Inventory pipeline; litematica is the canonical schematic format/reference | ADD a curated Builder suite, but implement NOX-safe incremental placement rather than a packet/macro bot |
| AH sniping | Euphoria AH Sniper | 12 concrete settings: item presets, buy-below money parser, enchant exact/at-least, min time, refresh/settle timing, budget, confirm, max buys, auto-sell | UPGRADE Market/AH modules into one Sniper/Flipper suite with budget/confirm/enchant logic |
| Sell automation | Venom AutoSell | GUI state machine, direct command modes, whitelist file, inventory-full trigger, randomized tick delays, retries/confirm handling | UPGRADE AutoSell from simple hotbar command loop to paced state machine |
| Basefinding breadth | NOX current BaseRadar stack | Existing NOX already has more corroborating signal families than competitors; Corz/Krypton have strong presentation names but less evidence depth | KEEP, polish UX and map rather than rewrite |
| Basefinding presentation | Corz SusChunkFinderV2 / Krypton Prime+HoleESP | Top-down map and immediately readable hole/artifact coloring are the competitor UX advantage | UPGRADE SusMap/BaseRadar visualization and one-toggle onboarding |
| Staff/opsec intel | opsec v1.6 + Glazed AdminHud/AntiVanish | opsec evolved from spoofing to account/session, resource-pack guard, chat-click guard, DPI evasion, log scrubber, HUD; Glazed operationalizes staff visibility | UPGRADE Security suite selectively; do not import account stealers or privacy-invasive pieces |
| HUD editor | Euphoria / Nova | Euphoria has 21 HUD settings plus HudEditor layout store; Nova sells 11 draggable components | UPGRADE HUD only where NOX loses: layout positioning/customization evidence, not wholesale renderer rewrite |
| Combat bots | Euphoria/Corz | Euphoria has full Crystal/Sword bot internals and deep totem/crystal settings; Corz sells five bots | KEEP NOX combat assist legit/humanized; ADD no blatant bot unless premium/risky and MoveGuard-safe |
| Farm/grind automation | Corz | Tree Farmer, Auto Ore Miner, Area Miner, Villager Trader are complete goal-driven workflows, not isolated macros | ADD/UPGRADE only the strongest: Area/Ore Miner and farm suite; avoid separate single-action dead modules |
| Clip/replay evidence | Venom ClipRecorder | 13 settings, circular snapshots, AVI writer — unique among small clients | ADD a Clip/Find evidence workflow if it integrates with Discord forums; otherwise not worth core space |
| GUI architecture | Corz | 11 pages, community configs/share codes, risky modules never auto-enabled, search Ctrl+K, themes | KEEP NOX card/folder architecture, UPGRADE suite names/count/search/pin UX rather than rewrite |
| DonutSMP utility breadth | Krypton/Glazed | KeyPearl, CoordSnapper, FakePay, SilentHome, WeatherNotifier, InvSell, Home/Pearl Method are small but high-frequency utility | KEEP already-added NOX equivalents; MERGE them into travel/market/routine suites rather than top-level clutter |
| Malware posture | DSMPUltimate negative evidence | jar is only TokenGrabber/Exfiltrator/Launcher plus libraries | KILL as feature source; document and never imitate |

## Decompiled module/setting catalogs

### Venom 2.0 (`venomclient-2.0.0.jar.disabled`)

| Modules | Settings evidence | DonutSMP/automation relevance |
|---|---|---|
| AFKMaster — Anti-AFK micro inputs, human pace | 7: ActionEveryS, LookDrift, Jump, SneakTap, Swing, HotbarSwap, ChatAlerts | AUTOMATION |
| AHFlipper — AH price history + buy low / relist high | 7: AutoBuy, AutoRelist, RelistMult, MedianSnipe, BuyUnder%, ClickDelay, ChatAlerts | AUTOMATION |
| AutoClicker — Clicks automatically at human CPS | 2: MinCPS, MaxCPS | COMBAT |
| AutoEat — Eats when hungry (humanized) | 2: EatBelow, PreferOffhand | AUTOMATION |
| AutoFish — Cast + bite-detect + reel, human timers | 4: ReelDelayT, RecastDelayT, AimDown, ChatAlerts | AUTOMATION |
| AutoLogout — Auto disconnect on danger/find | 4: Trigger, Radius, HealthBelow, DelayTicks | AUTOMATION |
| AutoMine — Strip-mines forward, human timing | 6: PlayerStop, ChatAlerts, SneakWhileMining, Sprint, PauseChance%, StuckStopSec | AUTOMATION |
| AutoRTP — RTP chain + scan + dig-down | 7: Dimension, CooldownSec, ScanTimeSec, AutoScan, DigDown, DigToY, ChatAlerts | AUTOMATION |
| AutoSell — Timed /sell automation \u2014 whitelist or command mode | 4: Mode, IntervalMin, InvFullAt, ChatAlerts | AUTOMATION |
| AutoTotem — Keeps a totem in your offhand | 2: MinDelay, MaxDelay | AUTOMATION |
| BaseScanner — Deep chunk scan for bases/stashes | 4: MinScore, ChatAlerts, LogFile, LogoutOnFind | BASEFIND |
| ClearView — No fire/water/pumpkin overlays \u2014 pure render | 2: NoOverlays, KeepOffWhenGUI | RENDER |
| ClipRecorder — Medal-style clip buffer + auto-triggers | 13: BufferSec, FPS, Quality, Scale%, Audio, MicFallback, Watermark, ClipOnDeath, ClipOnDamage, ClipOnLowHP | MISC |
| CropFarm — Harvest + replant crops in radius | 4: Radius, Replant, PlayerPause, ChatAlerts | AUTOMATION |
| DeathCoords — Logs your death location | 2: ChatAlert, KeepAfterRejoin | MISC |
| Flight — Creative-style flight. DETECTABLE by physics ACs \u2014 off for DonutSMP | 2: Speed, Hover | MOVEMENT |
| Freecam — Detach camera, fly freely \u2014 zero packets, invisible to AC | 4: Speed, SprintMul, SmoothFly, FreezeBody | RENDER |
| Fullbright — Max brightness \u2014 purely client-side, invisible to AC | 1: Gamma | RENDER |
| GuiSettings — Customize ClickGUI: size, color, theme | 5: PanelWidth, Opacity%, Accent, Theme, CompactRows | MISC |
| HudList — HUD list of enabled modules | 5: Corner, Background, AccentBar, Watermark, Accent | RENDER |
| ItemESP — Dropped items glow + labels through walls | 4: MaxDist, Labels, ShulkerOnly, MaxLabels | RENDER |
| KillAura — Auto attack entities around you | 12: Range, MinCPS, MaxCPS, MaxFOV, PlayersOnly, Mobs, Rotate, LineOfSight, WaitCooldown, OnlyOnClick | COMBAT |
| LogoutSpot — Marks where players logged out | 1: ChatAlerts | BASEFIND |
| MobGrinder — Kill mobs + vacuum drops at grinders | 7: KillRange, LootRadius, MinCPS, MaxCPS, HostilesOnly, PlayerPause, ChatAlerts | AUTOMATION |
| ESP — Glowing players + nametags + boxes through walls | 6: MaxDist, MobsToo, Boxes, HealthBar, BoxName, Ghosts | RENDER |
| NoFall — No fall damage. Client-side spoof \u2014 mild on ACs | 2: MinFall, SoftLanding | MOVEMENT |
| NoSlow — Less slowdown while using items | 1: Boost | MOVEMENT |
| OrderFill — Auto-fills /orders for items in your inv | 3: IntervalMin, MinPayout, ChatAlerts | AUTOMATION |
| PlayerAlert — Alerts when players enter range | 2: Radius, ChatAlerts | BASEFIND |
| Reach — Extended attack range | 1: Bonus | COMBAT |
| SpawnerFarm — Collect spawner drops + /sell, on a cycle | 6: SpawnerRadius, CycleMinutes, PlayerPause, WalkToSpawners, CollectPages, ChatAlerts | AUTOMATION |
| Speed — Move faster on ground. DETECTABLE by Grim \u2014 keep under ~1.3 | 2: Multiplier, WorkInAir | MOVEMENT |
| Sprint — Always sprint while walking \u2014 indistinguishable from legit | 1: ReSprint | MOVEMENT |
| StaffRadar — Tab-list staff/target join detection | 3: AutoLogout, AlertOnLeave, ChatAlerts | BASEFIND |
| StorageESP — Chests/spawners/shulkers through walls | 12: Radius, Chests, Barrels, Shulkers, Spawners, EnderChests, Furnaces, Hoppers, Labels, Filter | RENDER |
| Tracers — Lines + edge arrows to entities & bases | 12: Players, Hostiles, Items, BaseMarkers, Range, Origin, ShowNames, EdgeArrows, DistanceFade, Ghosts | RENDER |
| Triggerbot — Attacks whatever you look at | 3: MinDelay, MaxDelay, WaitCooldown | COMBAT |
| Velocity — Reduces knockback (humanized) | 2: Mode, Chance% | COMBAT |
| Zoom — Hold-to-zoom FOV \u2014 client-side only | 3: ZoomFactor, HoldMode, SmoothZoom | RENDER |

### 67Client / Krypton cracked (`67ClientCRACKED.jar`, both instance variants)

| Modules | Settings evidence | DonutSMP/automation relevance |
|---|---|---|
| SusChunkFinder — Finds long-loaded chunks \u2014 bases \u2014 via amethyst light & growth | 47: Sensitivity, Amethyst, Kelp, Bamboo, Berries, Vines, Dripstone, Scan Speed, Render Y, Fill Opacity | RENDER |
| AimAssist — Legit aim assist \u2014 smoothly pulls toward targets in range | 13: Range, Speed, Smoothness, Target, FOV, Vertical, Players, Hostiles, Passive, Invisibles | COMBAT |
| Anchor Macro — Automatically blows up respawn anchors | 6: Switch Delay, Glowstone Delay, Explode Delay, Totem Slot, Auto Switch Back, Switch Back Delay | COMBAT |
| ArmorTrimHider — Hides or randomizes worn armor trims | 2: Mode, Own Armor | MISC |
| AutoClicker — Automatically clicks. | 5: While In Screens, Left Click Mode, Left Click Delay, Right Click Mode, Right Click Delay | MISC |
| Auto Crystal — Hold RMB to auto place + break crystals, laying an obsidian base when needed | 7: Activate Key, Break Delay, Place Delay, Auto Obsidian, Obsidian Delay, Break Range, Switch Back | COMBAT |
| Inv Totem — Moves totems only while inventory (E) is open \u2014 click-based, not world-auto | 5: Delay, Force Totem, Hotbar Totem, Hotbar Slot, Hotbar Delay | COMBAT |
| Auto Totem — Totem to offhand/hotbar \u2014 hotbar select + F swap (+ SWAP from main inv when needed) | 5: Delay, Force Totem, Hotbar Totem, Hotbar Slot, Hotbar Delay | COMBAT |
| AutoTPA — Spams TPA requests at a target on a humanized timer. | 5: Mode, Target, Delay, Humanize, Notify | MISC |
| AutoWalk — Automatically walks forward. | 5: Mode, Direction, Disable On Input, Disable On Y Change, No Unloaded Chunks | MISC |
| BlockEntityESP — Highlights block entities from raw packets | 9: Mode, Range, Highlight Alpha, Tracers, Show Ghosts, Ghost Tint, Chunk Packets, BE Update Packets, World Rescan | RENDER |
| BlockESP — Highlights chosen blocks through walls | 8: Shape Mode, Default Outline Color, Fill Overlay, Tracers, Tracer, Default Tracer Tint, Highlight Alpha, Range Extra Chunks | RENDER |
| ChatMacro — Bindable chat command macros. | 4: Slot, Send Instantly, Message null, Key null | CLIENT |
| Chunk Finder — Highlights Donut SMP chunks that match a rare world signal worth checking. | 1: Merge Radius | RENDER |
| CoordSnapper — Copies looked-at coordinates with one key. | 4: Format, Target, Copy Key, Notify | MISC |
| CustomAccessories — Client-side cosmetics \u2014 cape, trail, aura & crown | 13: Color, Rainbow, Glow, First Person, Cape, Cape Style, Cape Physics, Trail, Trail Style, Trail Length | VISUALS |
| CustomCrosshair — Draws a custom crosshair | 10: Style, Size, Thickness, Gap, Color, Rainbow, Center Dot, Outline, Glow, Hide Vanilla | MISC |
| CustomFOV — Overrides the field of view | 5: FOV, Smooth, No Sprint Zoom, Speed FOV, Speed Strength | MISC |
| CustomGlint — Recolors or restyles the enchantment glint | 5: Style, Mode, Color, Strength, Speed | MISC |
| DebugHoleESP — Marks safe crystal-pvp holes | 4: Depth, Safe, Unsafe, Tracers | RENDER |
| Double Anchor — Two rapid anchor charge\u2192detonate cycles | 5: Activate Key, Timing, Detonate Slot, Re-Place, Switch Back | COMBAT |
| Elytra Swap — Swap between Elytra and Chestplate with a keybind | 6: Activate Key, Swap Delay, Switch Back, Switch Delay, Move To Slot, Elytra Slot | COMBAT |
| FakePay — Fakes a /pay for clips \u2014 blocks the real command | 7: Command, Feedback, Currency, Currency Color, Sounds, Check Balance, Self-Pay Guard | MISC |
| FakeRoles — Fake [SR.MOD] / [MEDIA] / [SR.ADMIN] rank tag on your own name | 4: Role, Nametag, Tab List, Chat | MISC |
| FakeStats — Fake balance + editable leaderboard, wired to FakePay | 13: Money, Money Line, Shards, Shards Line, Kills, Kills Line, Deaths, Deaths Line, Playtime, Playtime Line | MISC |
| FastUse — Removes item use cooldowns | 1: Items | MISC |
| FreeLook — Allows more rotation options in third person. | 6: Mode, Toggle Perspective, Through Walls, Camera Sensitivity, Arrows Control Opposite, Arrow Speed | MISC |
| Freecam — Detached camera (WASD = fly). Body can keep walking; mining uses real aim. | 8: Speed, Vertical speed, Smoothing, Show own body, Show hands, Body uses movement keys, Look Sensitivity, Chunk distance | MISC |
| FullBright — Maximum brightness everywhere | 1: Gamma | RENDER |
| GambleRigger — Rig a dispenser/dropper gamble \u2014 a fake slot-panel keypad that pulls every slot but the one you keep, then restores the exact layout. | 3: Click Delay, Keep Slot Stays, Chat Feedback | MISC |
| HitBox — Hitbox expander (neutered: undetectable = does not widen server hitboxes) | 2: Expand, Enable Render | COMBAT |
| HitParticles — Themed particle bursts when you hit an entity | 9: Style, Amount, Size, Lifetime, Spread, Color, Rainbow, Glow, Shockwave | VISUALS |
| Hover Totem — Equip totem when hovering over one in inventory | 4: Tick Delay, Hotbar Totem, Hotbar Slot, Auto Switch To Totem | COMBAT |
| JumpCircles — Stamps a glowing 67 on the ground when you jump | 7: Size, Color, Lifetime, Rainbow, Shockwave, Particles, Max | CLIENT |
| Mace Bomber — Times a fully-charged mace smash on the way down | 4: Height, Mode, Auto Mace, Switch Back | COMBAT |
| Mace Swap — Switches to mace when attacking | 6: Wind Burst, Breach, Only Sword, Only Axe, Switch Back, Switch Delay | COMBAT |
| MobESP — Highlights hostile mobs | 4: Hostile, Passive, Passive Too, Tracers | RENDER |
| MotionBlur — Cinematic motion blur | 4: Strength, Pink Trails, Tint, FPS Compensated | VISUALS |
| NameProtect — Hides player names in clips | 3: Your Alias, Others, Self Only | MISC |
| NameTags — HUD-styled nametags for players & items | 14: Players, Self, Items, Hide Player Tags, Hide Own Tag, Hide Other Tags, Armor, Held Item, Health, Distance | MISC |
| PlayerESP — Highlights players through walls | 3: Style, Color, Tracers | RENDER |
| RegionMap — DonutSMP server region map on the HUD. | 4: Opacity, Grid Lines, Cell Numbers, Legend | RENDER |
| Shield Breaker — Auto-switch to axe when target is blocking | 3: Switch Back, Axe Priority, Switch Delay | COMBAT |
| SkinProtect — Replaces skins so clips can't dox skins | 2: Skin IGN, Apply To | MISC |
| SpawnerNametags — Shows spawner type + activation range | 6: Nametag, Box, Range Ring, Distance, Opacity, Tracers | RENDER |
| SpawnerProtect — Auto-salvages your spawners when a stranger approaches, then logs out. | 9: Stacks To Deposit, Trigger Range, Rotation Speed, Detect Block Updates, Whitelist, Break Range, Double Check, Double Check Window, Webhook URL | MISC |
| StaffList — Lists online staff on the HUD (DonutSMP coloured-star detection) | 11: Detect By, Staff Names, Rank Keywords, Star Symbols, Font Icons, Show Rank, Show Ping, Vanished Staff, Max Rows, Alerts | MISC |
| StorageESP — Highlights chests, barrels, shulkers | 5: Mode, Range, Highlight Alpha, Tracers, Hide Opened | RENDER |
| SwingSpeed — Adjusts hand swing animation speed | 1: Speed | CLIENT |
| Triggerbot — Auto-attacks entities on crosshair | 6: Min Delay, Max Delay, Only Item, Item Filter, Only Crit, Check Shield | COMBAT |
| WeatherNotifier — Themed toast when the weather changes | 4: Rain, Thunder, Sound, Output | MISC |
| Zoom — Optical zoom on a key | 2: Factor, Smooth | MISC |

The two 67 jars differ by hash/size but both expose the same `dev.sixseven` architecture. Notable best pieces: exact per-module keybinds, NanoVG ClickGUI/HUD, gametest coverage, SusChunk scanner smart mode, strong combat settings granularity, Name/SkinProtect, fake stats/roles, staff list, region map.

### Euphoria (`jbrked-euphoriaclient.jar.disabled`)

| Modules | Settings evidence | DonutSMP/automation relevance |
|---|---|---|
| Hotkeys — Lists the modules you have bound to a key, and their keys. | 0: - | CLIENT |
| HUD — Module list, coordinates and status overlays. | 21: Overworld Coords, Nether Coords, Ping, FPS, Logo, Module List, Potions, Target HUD, Players Only, Show On Look | CLIENT |
| Performance — Reduces background work and image memory while keeping effects and features. Disable to compare FPS. | 4: Optimize Client, Show Stats, Frustum Culling, Scan Budget ms | CLIENT |
| Radar — A round radar of the players around you. | 4: Range, Size, Rotate, Player Color | CLIENT |
| Region Map — DonutSMP goliath map with directional indicator. | 9: Cell Size, Player Scale, Text Scale, Opacity, Shadow, Show Goliath Numbers, Show Legend, Show Coordinates, Player Indicator | CLIENT |
| Spotify HUD — Shows what Spotify is playing, with synced lyrics and optional media keys. | 37: Show Artist, Show Album Art, Show Progress, Scroll Long Titles, Show Lyrics, Lyric Lines, Lyric Motion, Lyric Highlight, Lyrics Online, Sky Lyrics | CLIENT |
| Aim Assist — Eases your crosshair onto the nearest enemy player while you move the mouse. | 5: Range, FOV, Speed, Weapons Only, Vertical | COMBAT |
| Anchor Aura — Places, charges and detonates respawn anchors on nearby enemies. | 6: Min Damage, Max Self Damage, Render, Render Color, Turn Speed, Protect Loot | COMBAT |
| Auto City — Mines a surround block of the best enemy in a hole, then turns off so Crystal Aura can blow through it. | 0: - | COMBAT |
| Auto Inventory Totem — Refills the offhand totem after a pop through the inventory or a hotbar swap; Double Hand also keeps one in the main hand while in danger. | 8: Mode, Hotbar Refill, Hotbar Slot, Reaction Delay, Swap Delay, Close Delay, Switch Back Delay, Double Hand | COMBAT |
| Auto Totem — Refills an empty offhand with a totem from your inventory, at a human pace you choose with Refill Delay. | 2: Refill Delay, Use Hotbar Totems | COMBAT |
| Auto Trap — Boxes the nearest enemy in with obsidian: sides at feet and head height, then the top. | 5: Range, Rotate, Blocks Per Tick, Top Block, Show Target | COMBAT |
| Crystal Aura — Places and breaks end crystals for the most damage. | 16: Require Hold, Place Delay, Break Delay, Min Damage, Max Self Damage, Face Place, Auto Obsidian, Switch Back, Turn Speed, View Angle | COMBAT |
| Crystal Macro — Breaks and places crystals while you hold right-click. | 7: Break Delay, Place Delay, Auto Obsidian, Obsidian Delay, Switch Back, Max Self Damage, Human Pace | COMBAT |
| Crystal Optimizer — Removes crystals client-side as soon as your hit breaks them. | 0: - | COMBAT |
| Fake Lag — Holds your outgoing packets for a moment so the server sees you a little behind. Dynamic: only while you walk at the player you aim at. | 4: Mode, Delay (ms), Range, Show Server Position | COMBAT |
| FastXP — Throws experience bottles faster while use is held. | 1: Delay | COMBAT |
| Friend Guard — Stops you from hitting players on your friends list. | 0: - | COMBAT |
| Hover Totem — Swaps a hovered totem from any open container into the offhand or selected hotbar slot. | 2: Hotbar Refill, Hotbar Slot | COMBAT |
| Jump Reset — Jumps the tick knockback lands to take less of it. | 0: - | COMBAT |
| Key Throw — Throws a pearl or a wind charge with a key and swaps back. | 2: Pearl Key, Wind Charge Key | COMBAT |
| Kill Aura — Attacks nearby targets without moving your camera. | 4: Players, Hostiles, Priority, Crits | COMBAT |
| Knockback Delay — Takes some hits' knockback a random moment late: a little in the air, longer on the ground. | 7: Chance (%), Air Delay Min (ms), Air Delay Max (ms), Ground Delay Min (ms), Ground Delay Max (ms), Not In Water, Only Near Enemies | COMBAT |
| Mace — Swaps to the strongest mace for smash hits, with an optional smash assist. | 8: Auto Swap, Pick, Breach Swap, Swap Back, Smash Assist, Smash Timing, Min Fall, Mobs | COMBAT |
| Shield Breaker — Swaps to an axe for any hit into a raised shield. Auto also makes the hit. | 2: Mode, Switch Back | COMBAT |
| Anchor Macro — Places, charges and blows up respawn anchors on right-click. | 6: Mode, Delay, Safe Anchor, If Unguarded, Switch Back, Protect Loot | COMBAT |
| Spear Swap — Swaps to your Lunge spear and lunges. Reach Poke stabs with a spear past sword reach. | 3: Reach Poke, Switch Back, Lunge Key | COMBAT |
| Triggerbot — Hits the entity under the crosshair once the swing is charged, with a reaction delay. | 7: Reaction, Crits, Hold Attack, Players, Hostiles, Invisible, Weapons Only | COMBAT |
| WTapRecodeModule —  | 2: Mode, Hold |  |
| Crystal PvP Bot — Crystal-fights the nearest enemy player: steers the Crystal and Anchor Aura, knocks them up, breaks their hole, guards, eats, mends, refills and pearls. | 13: Fight Range, Use Anchors, Knock-Up Hits, Break Holes, Guard Anchors, Surround Self, Gapple Below HP, Mend Armor, Escape Pearl, Chase Pearls | COMBAT |
| Sword PvP Bot — Fights the nearest enemy player with a sword or axe: keeps out of their reach while charging, times crits, strafes and eats gapples. | 7: Style, Fight Range, Turn Speed, Strafe, Jump Crits, Jump Reset, Gapple Below HP | COMBAT |
| AH Sell — Lists up to 9 items from your inventory on the Auction House at your price or the cheapest price. | 13: Items, Pricing, Item , Enchantments , Price , Undercut By, Price Check (s), Relist Higher At (x undercut), Ignore Drops Over (x undercut), Sales Check (s) | DONUT_MACROS |
| AH Sniper — Refreshes the AH and instantly buys your item below your price, with optional auto selling. | 12: Item, Buy Below (each), Enchantments, Enchant Match, Min Time Left (h), Refresh Every (ms), Wait After Page Change (ms), Max Total Spend, Only Buy With Confirm, Stop After (buys, 0 = never) | DONUT_MACROS |
| Auto Sell — Keeps the /sell menu open and keeps selling everything that is not on your Never Sell list. | 1: Never Sell | DONUT_MACROS |
| Tpahere Kill Bot — Sends tpahere requests to online players one by one, pauses when someone arrives and fights them. Servers can detect this. | 26: Command, Order, Letters, Start Letter, Include 0-9 and _, Bedrock Players Only, Repeat Forever, Delay (s), Skip Offline Players, New Players First | DONUT_MACROS |
| Order AH Trader — Sells an item on the Auction House, undercuts other sellers and restocks through orders. | 20: Product, Item, Min Price (each), Enchantments, Restock With Orders, Order Amount, Order Price, Fixed Order Price (each), Beat By, Max Order Price (each) | DONUT_MACROS |
| Order Dropper — Opens one of your orders, collects it and drops the chosen number of pages, then turns off. | 3: Order Slot (0 = first), Pages To Drop, Drop Delay (s) | DONUT_MACROS |
| Panic Pay — Sells your whole inventory and armor with /sell, then pays all your money to one player. | 3: Pay To, Sell Armor, Sell Offhand | DONUT_MACROS |
| Tp Macro — Sends /tpa or /tpahere to one player on a timer. | 3: Command, Player, Interval (s) | DONUT_MACROS |
| Air Stuck — Freezes you in place, even mid-air. | 0: - | MOVEMENT |
| Amethyst Bypass — Shows amethyst geodes hidden by anti-xray. | 3: Method, Min Cells, Tracer | BASE_RAID |
| Anti Ghost Block — Stops invisible ghost blocks when mining: a broken block stays visible until the server confirms the break. | 0: - | MISC |
| Anti Trap — Allows you to escape from armor stands and chest minecarts. | 4: Remove Existing, Prevent Spawn, Armor Stands, Chest Minecarts | DONUT |
| Anti Vanish — Detects vanished players. | 0: - | DONUT |
| Auto Clicker — Clicks the left and/or right mouse button at a randomised, human CPS. | 9: Left, Left Min CPS, Left Max CPS, Right, Right Min CPS, Right Max CPS, Randomization, Only While Held, Break Blocks | MISC |
| Auto Eat — Eats hotbar or offhand food once hunger or health drops too low. | 2: Hunger, Health | MISC |
| Auto Reconnect — Reconnects to the last server after an unexpected disconnect. | 1: Delay | MISC |
| Auto Relog — Relogs once when you go down to deepslate level. | 2: Y Level, Delay | DONUT |
| Block Notifier — Shows a toast with the block and its coordinates when one of your chosen blocks shows up. | 1: Sound | MISC |
| Chat Macro — Sends chat messages or commands with a key press. | 4: Slots, On Press, Cooldown (s), Macro  | MISC |
| Coord Snapper — Copies the coordinates you look at or stand on with one key. | 9: Target, Range, Stop at Fluids, Format, Include Dimension, Chat Confirmation, Webhook, Webhook URL, Key | MISC |
| Discord Presence — Shows Euphoria Client and the server you are on in your Discord status. | 5: Show Server IP, Invite In Status, Application ID, Discord Button, Refresh Presence | CLIENT |
| Donut NoFall — Take no fall damage on DonutSMP. | 0: - | MOVEMENT |
| Fast Use — Places blocks and uses items faster while use is held. | 3: Delay, Blocks, Items | MISC |
| Freecam — Detached camera. | 10: Speed, Vertical, Smooth, Body, Hands, Keys Move Body, Keep Walking, Scroll Speed, Reset Scroll Speed, Chunks | MISC |
| Goliath RTP — Opens a map of every goliath: pick as many as you like and it uses /rtp until you land on one of them. | 0: - | DONUT |
| Legit Auto Tool — Auto tool that only switches hotbar slots like a player. | 2: Drill Instabreak, Delay | MISC |
| Media Base Finder — Tells you which DonutSMP media are on the goliath you land on (after /rtp), where their base most likely is. | 3: Report Empty Goliaths, Status Box, Scale | BASE_RAID |
| Name Protect — Shows aliases instead of player names on your screen. | 4: Your Alias, Extra Names, Others, Others Label | MISC |
| Netherite Finder — Boxes Nether chunk sections hiding ancient debris. | 10: Near Color, Far Color, Fade Distance, Range, Chunk Tracers, Tracer Count, Advanced Finder, Show Probes, Probe Style, Mark Missing From % | DONUT |
| No Inv Leak — Hides your items on screen for screen shares. Stream Only keeps them visible to you alone. | 8: Style, Fill Empty Slots, Stream Only, Borderless Fullscreen, Hide Tooltips, Hide Item Name, Hide Selected Slot, Euphoria HUD | MISC |
| Player Bypass — Finds hidden players from light data and from chunks that keep ticking outside your simulation distance. | 14: Opacity, Tracers, Sensitivity, Sound, Show Coordinates, Auto Disconnect, Auto RTP, RTP Command, Scan Time (s), RTP Delay (s) | BASE_RAID |
| Player Detection — Detects when players are in the world. | 12: Modules To Toggle, Disconnect, Notification Mode, Toggle On Detect, User Whitelist, Webhook, Webhook URL, Self Ping, Discord ID, Enable Panic Pay | DONUT |
| Skin Change — Wear any player's skin client-side. | 2: Self Player, Others Player | MISC |
| Slow Swing — Control hand swing animation speed. | 1: Speed | MISC |
| Spam — Spams specified messages in chat. | 11: Delay, Disable On Leave, Disable On Disconnect, Randomise, Auto Split Messages, Split Length, Split Delay, Bypass, Include Uppercase Characters, Length | MISC |
| Spawner Protect — Protects spawners on block updates; player arrivals only send webhook notifications. | 9: Stack To Deposit, Trigger Range, Rotation Speed, Detect Block Updates, Whitelist, Break Range, Block Update Threshold, Block Update Window, Webhook URL | DONUT |
| Staff List — Lists online DonutSMP staff. | 1: Region Alert | DONUT |
| Staff Live — Tells you when DonutSMP staff go live on YouTube or TikTok: a chat line with a watch link, a chime, and a panel with the stream title while they are live. Channels are yt:handle or tt:handle. | 3: Check Every (s), Scale, Channels | DONUT |
| Trident Util — Use tridents out of water and charge them faster. | 2: Charge Scale, No Water | MOVEMENT |
| Weather Notifier — Shows an advancement-style toast when it starts raining. | 1: Sound | MISC |
| Auto Jump — Automatically jumps. | 3: Mode, Jump If, Velocity Height | MOVEMENT |
| Auto Walk — Automatically walks forward. | 4: Simple Direction, Disable On Input, Disable On Y Change, No Unloaded Chunks | MOVEMENT |
| Boat Fly — Transforms your boat (or any ridden vehicle) into a plane. | 6: Speed, Vertical Speed, Fall Speed, Anti Fly Kick, Delay, Cancel Server Packets | MOVEMENT |
| Boat Noclip — Fly your boat through blocks and entities. | 7: Speed, Speed Inside Blocks, Vertical Speed, Fall Speed, Lava Protection, Anti Fly Kick, Delay | MOVEMENT |
| Click TP — Teleports you to the block you click on. | 0: - | MOVEMENT |
| Elytra Fly — Gives you more control over your elytra. | 36: Mode, Auto Take Off, Fall Multiplier, Horizontal Speed, Vertical Speed, Acceleration, Acceleration Step, Acceleration Start, Stop In Water, No Unloaded Chunks | MOVEMENT |
| Elytra Swap — Swaps between your chestplate and elytra with one key. | 3: Swap Back on Landing, Landing Delay, Key | MOVEMENT |
| Entity Control — Lets you control rideable entities without a saddle. | 11: Boats, Horses, Camels, Pigs, Striders, Nautiluses, Happy Ghasts, Spoof Saddle, Max Jump, Lock Yaw | MOVEMENT |
| Entity Speed — Makes you go faster horizontally when riding entities. | 3: Horizontal Speed, Only On Ground, In Water | MOVEMENT |
| Fly — Lets you fly. | 7: Mode, Speed, Vertical Speed Match, No Sneak, Anti Kick Mode, Anti Kick Delay, Anti Kick Off Time | MOVEMENT |
| Jesus — Walk on liquids and powder snow like Jesus. | 13: Powder Snow, NCP Bypass, Slow Down, Water Mode, Dip If Burning, Water Dip On Sneak, Water Dip On Fall, Water Dip Fall Height, Lava Mode, Dip If Resistant | MOVEMENT |
| No Jump Delay — Removes the delay between jumps. | 2: Cooldown, Variance | MOVEMENT |
| Sneak — Sneaks for you. | 1: Mode | MOVEMENT |
| Speed — Modifies your movement speed when moving on the ground. | 8: Mode, Vanilla Speed, Strafe Speed, Speed Limit, Timer, In Liquids, When Sneaking, Only On Ground | MOVEMENT |
| Spider — Allows you to climb walls like a spider. | 1: Climb Speed | MOVEMENT |
| Sprint — Keeps you sprinting while you move forward, like vanilla Toggle Sprint. | 0: - | MOVEMENT |
| Trident Boost — Boosts you when using riptide with a trident. | 2: Boost, Out Of Water | MOVEMENT |
| Atmosphere — A custom sky with stars and an aurora. | 26: Theme, Night Sky Color, Sunset Color, Aurora Color, Aurora Top Color, Sky Shader, Daytime Strength, Shader Brightness, Shader Speed, Shader Stars | VISUALS |
| Better Sus Chunk — Marks chunks no player has been near: areas with overdue natural growth rule themselves out. | 6: Simulation Distance, Chunk Color, Sensitivity, Hole Filter, Hole Distance, Custom Flags | BASE_RAID |
| Block Entity Debug — Renders every leaked block entity as ESP (always-on Netty capture), plus blocks the server hides but still gives away through chest/crafter events, sounds and light. | 9: Detection, Block Filter, Chat Notifications, Show NBT, Hidden Block Hints, Light Leaks, Tracers, Custom Tracer Color, Tracer Color | BASE_RAID |
| Block ESP — Highlights chosen blocks; touching blocks merge into one shape. | 1: Tracers | RENDER |
| Block Overlay — A smooth, animated outline and fill on the block you look at. | 13: Style, Color Mode, Color, Second Color, Flow, Fill Opacity, Width, Glow, Smooth, Smooth Speed | VISUALS |
| Chunk Scanner — Marks suspicious chunks with signs of player activity. | 7: Advanced Scanner, Seed, Sensitivity, Spread Radius, Chunk Color, Tracers, Sound | BASE_RAID |
| Color Grading — Adds color, contrast and a vignette to the world. | 5: Vibrance, Contrast, Brightness, Warmth, Vignette | VISUALS |
| Custom Crosshair — Draws a configurable crosshair in place of the vanilla one. | 12: Style, Size, Gap, Thickness, Center Dot, Outline, Color, Custom Color, Target Tint, Target Color | VISUALS |
| Custom Fov — Changes your field of view (FOV). | 1: FOV | VISUALS |
| Custom Glint — Recolours the enchantment glint and changes its speed and pattern size. | 7: Color, Item Color, Separate Armor, Armor Color, Intensity, Speed, Pattern Size | VISUALS |
| ESP — Highlights players, hostile and passive mobs with outlines, boxes and tracers. | 18: Players, Hostile Mobs, Passive Mobs, Ignore Self, Box, Tracers, Custom Tracer Color, Tracer Color, Shape, Range | RENDER |
| Floating Relics — Glowing orbs float around you and leave a trail as they move. | 8: Style, Trail Length, Count, Size, Spread, Bounce, Drift, Block Bounce | VISUALS |
| Freelook — Turns the camera and the player separately. | 5: Mode, Toggle Perspective, Camera Sensitivity, Arrows Control Opposite, Arrow Speed | RENDER |
| Fullbright — Brighten dark areas by overriding the client lightmap gamma. | 1: Gamma | RENDER |
| Hand Aura — Adds a glowing outline to your hand and held item. | 8: Color, Glow Color, Aura, Reach, Rim, Sheen, Sheen Color, Breathe | VISUALS |
| 3D Hand — Shows your own arm holding the item in first person: swords, tools, items and blocks. | 3: Items, Main Hand, Off Hand | VISUALS |
| Hand Pose — Moves, rotates and resizes your first-person hands. | 11: Link Hands, Editing, Glide, Offset X, Offset Y, Offset Z, Pitch, Yaw, Roll, Scale | VISUALS |
| HeadCosmeticModule —  | 0: - |  |
| Hit Particles — Spawns particles where your hits land. | 9: Type, Amount, Spread, Origin, Only Crits, Targets, Color, Custom Color, Dust Size | VISUALS |
| Hole ESP — Highlights holes, tunnels, and staircases. | 25: Detection, Scan Radius, Chunks/Tick, Scan Budget ms, Only Air Blocks, Min Y Offset, Max Y Offset, Min Hole Depth, Min Tunnel Length, Min Tunnel Height | RENDER |
| Item ESP — Highlights selected dropped items with model outlines and tracers. | 3: Range, Outline, Tracers | RENDER |
| Jump Circles — Draws a fading Euphoria ring where you jump. | 6: Color, Custom Color, Size, Duration, Logo, Others | VISUALS |
| Light Debug — Highlights artificial light underground. | 4: Render Radius, Min Light, Denoise, Color | BASE_RAID |
| Low Health Warning — Flashes the screen edges when your health is low. | 9: Warn Below, Count Absorption, Pulse, Intensity, Reach, Edge Line, Color, Glow Color, Edge Color | RENDER |
| Motion Blur — Adds motion blur when you turn. | 1: Strength | VISUALS |
| Nametags — Player nametags with held items, armour, health, ping and distance. | 13: Ping, Held Items, Seen Items, Armor, Durability, Health, Hide Vanilla, Dropped Items, Range, Max Tags | RENDER |
| No Render — Hide selected overlays, screen effects and entity renders. | 10: Fire Overlay, Totem Animation, Pumpkin & Powder Snow, Nausea & Portal, Blindness & Darkness, Spawner Mob, Falling Blocks, Weather, Lava Fog, Entity Fire | RENDER |
| Pearl Trajectory — Predicts where a held pearl lands and previews the flight of thrown pearls. | 11: Predict, Trail, Others' Pearls, Landing, Landing Info, Glow, Gradient, Color, End Color, Hit Color | RENDER |
| PharaohHeaddressModule —  | 11: Style, Stripes, Broad Collar, Size, Color, Gold Color, Inlay Color, Gem Color, Gem Glow, Glint |  |
| Particles — Egyptian particles for totem pops, projectiles and footsteps. | 20: Totem Pops, Pop Glyph, Pop Burst, Own Pops, Projectiles, Pearls, Arrows, Tridents, Trail Glyph, Trail Density | VISUALS |
| Glow ESP — Outlines entities through walls with a glow. | 21: Players, Passives, Items, Crystals, Mark Target, Color, Player Color, Friend Color, Passive Color, Item Color | RENDER |
| Spawner Nametags — Shows each spawner's mob and activation range over the block. | 2: Range, Activation Radius | RENDER |
| Spawner Notifier — Scans chunks for mob spawners and highlights them. | 3: Sound, Render, Color | DONUT |
| Storage ESP — Highlights storage blocks and spawners with per-type colours. | 1: Tracers | BASE_RAID |
| Sus Chunk Finder — Finds chunks with signs of player activity from grown amethyst, kelp, vines, bamboo, cocoa and bee nests. | 7: Method, Simulation Distance, Sensitivity, Chunk Color, Tracers, Detect Mined Clusters, Mined Color | BASE_RAID |
| Swing Animation — Changes your first-person swing animation. | 5: Style, Tempo, Intensity, Offhand Too, Combat Only | VISUALS |
| Target ESP — Draws an Egyptian mark on your combat target. | 13: Style, Color, Main Color, Second Color, Hit Color, Scale, Tempo, Opacity, Memory, Crosshair Pick | VISUALS |
| Time Changer — Makes you able to set a custom time. | 1: Time | RENDER |
| Totem Spirit — A glowing ghost rises when a player pops a totem. | 12: Ka Time, Ascent, Look, Opacity, Ka Pose, Ankh Crest, Ground Seal, Own Pops, Through Walls, Color | VISUALS |
| Tracers — Displays tracer lines to specified entities. | 27: Players, Animals, Water Animals, Monsters, Ambient, Misc, Ignore Self, Ignore Friends, Show Invisible, Style | RENDER |
| Trajectories — Shows where your projectiles will land. | 21: Aim Preview, Ghost Arc, In Flight, Others' Shots, Range, Bows & Crossbows, Tridents, Throwables, Ender Pearls, Path | RENDER |
| Waypoints — Saved places shown on screen with distance. Entries are \"Name x y z\", optionally ending in nether or end. | 12: Death Waypoints, Death Memory, Show In Other Dimension, Show Distance, Max Distance, Hide Within, Scale, Color, Death Color, Waypoints | RENDER |
| CS Knife — Knife skins for your sword and CS-style inspects with a key of your choice (F by default); hold the key to keep the knife spinning. | 12: Knife Skin, Style, Items, Speed, Knife Size, Show Arm, Deploy Animation, Slash Trail, Trail Length, Blade Sparkle | VISUALS |
| Xray — Hide or fade everything but a block whitelist to see ores through terrain. | 2: Opacity, Exposed Only | RENDER |
| Zoom — Hold the key to zoom in. | 5: Zoom, Smoothness, Scroll, Lower Sensitivity, Cinematic Camera | VISUALS |
| 3D Character — Replaces your player model with a 3D character. | 5: On Friends, Detail, Held Items, Character, Open Characters Folder | VISUALS |

Euphoria is the richest decompiled competitor. Best-in-class evidence: AH Sniper state machine and money parsing; schematic builder pipeline; EasyPlace; AreaMiner/TunnelMiner/ElytraAutopilot; HUD editor/layout store; Spotify HUD with 37 settings; combat bot internals; donutmacros package with worker/dialog/navigation separation. Weakness: very large attack/detection surface and many blatant automation paths.

### Corz (`CorzClientCRACKED.jar`)

Corz is heavily obfuscated under `gg/corz/II...` classes. CFR decompilation is real but names are unstable; nevertheless `fabric.mod.json`/`corz-client.mixins.json`, strings, class bytes, and official per-module docs establish the feature surface. Official DonutSMP modules: Deep Player Finder, Auto Builder, Auto Area Miner, Auto Ore Miner, Tree Farmer, AutoMine, BoneDropper, Auto Villager Trade, ChunkFinder, ChunkFinderV2, Sus Chunk Finder, SusChunkFinderV2, Netherite Finder, Auto Elytra Finder, TraderFinder, RegionMap, SeedAnalyzer, Staff List, RTP Base Alert, Silent Home, Relog Method, AutoAuctionFlipper, SpecialItemBuyer, AutoSell, Auto Sell Chest, FakePay, FakeStats. Official bots: Crystal PvP, Sword PvP, Mace PvP, UHC PvP, SMP PvP, Auto Builder, Area Miner, Auto Ore Miner, Tree Farmer, Elytra Finder, Elytra Pilot, Villager Trader, Base Alert, Anchor Hunter, Auto TPA. GUI best practices: 11 pages, search, local/community/downloaded configs, share codes, risky config protection, panic, fake coords, skin protect, ACAlert.

### DSMP Ultimate (`dsmpultimate-FINAL.jar`)

Negative research result. The only custom classes are `com/dsmpultimate/Launcher`, `TokenGrabber`, and `Exfiltrator`; the rest is Kotlin/OkHttp packaging. It is a credential/token exfiltration stub, not a usable client. No feature is adopted. This is exactly why cracked competitor jars are treated as hostile evidence, not trusted code.

### opsec version evolution

| transition | added | removed | judgment |
|---|---|---|---|
| v1.1.7.1 → v1.1.7.4 | 43 files: account/session manager, config screens, update checker, client brand/channel/packet mixins, resource-pack guard, translation protection, keybind/content protection, pack repository/download hardening | ConnectionMixin, DisclaimerScreen | big shift from simple spoofing to privacy hardening plus account/session convenience |
| v1.1.7.4 → v1.6.0-enhanced | 14 files: AccountCrypto, OpsecHud, ChatClickGuard, CommandHistory, CrashReport, GuiHud, ServerStatusPinger, ServerboundClientInformationPacket, DpiEvasion, LogExportHandler, LogScrubber, RandomNameGenerator, SkinRandomizer, VanillaEnUsLanguage | none | best pieces are log scrubbing, crash-report sanitization, chat-click guard, skin/name randomization, HUD status; account/crypto pieces are high risk and not automatically good |

NOX already has OpSec/GhostMode/ModSpoofer/TamperWarner. Adopt only defensive pieces: chat-click warning, log/crash scrub, skin/name randomization, server resource-pack transparency. Do not adopt account session theft/transfer tooling.

### litematica + malilib schematic reference

Litematica key evidence (131 relevant classes) covers schematic loading/world abstraction/placement/materials/render. Malilib key evidence (217 relevant classes) covers mature config GUI, keybind contexts, input cancellation, inventory preview, translation overrides and atomic config-write guidance. For NOX Builder: use litematica concepts (schematic world, block state diff, material list, layer/region ordering) but implement a smaller DonutSMP-safe placement queue. For NOX GUI/config: borrow input-context discipline and config-write safety, not the whole malilib UI.

## Feature matrix — curated competitor features

| Feature | Corz | 67/Krypton | Euphoria | Venom | Glazed/Meteor | Nova/Radium/web | NOX current | Best move |
|---|---|---|---|---|---|---|---|---|
| Sus chunk scoring | yes V2 | yes | AdvancedFinder/media | BaseScanner | RTP/Tunnel finders | many | strong BaseRadar stack | KEEP+UPGRADE UX |
| Top-down suspect map | yes | partial | region/radar | no | region map | Nova HUD | SusMap exists | UPGRADE |
| Hole ESP | no | yes | partial | no | yes | yes | no direct equivalent | ADD small visual sensor |
| Seed/chunk analysis | SeedAnalyzer | Seed Chunk Finder | partial | no | no | no | OreSim/chunk signals | KEEP/MERGE |
| Auto builder | yes | no | yes strong | no | no | Radium claims | none | ADD Builder suite |
| Area miner | yes | no | yes | AutoMine simple | Premium tunnel | yes | AutoMine/Nuker/DigDown | MERGE/UPGRADE |
| Ore miner safe routes | yes | no | Tunnel/area | simple | yes | yes | AutoMine | UPGRADE |
| Tree farmer | yes | no | no | CropFarm | Auto Tree Farmer | yes | AutoHarvest | UPGRADE |
| Villager trader | yes | no | no | no | no | no | none | ADD only if safe/feasible |
| AH sniper | yes | no | best | AHFlipper | AH Sniper | yes | AutoAuction/AutoStonks | UPGRADE/MERGE |
| AutoSell | yes | no | yes | best small | AH/InvSell | yes | AutoSell simple | UPGRADE |
| Order automation | no | no | OrderAhSeller/Restock/Dropper | OrderFill | AutoOrder/OrderDropper | yes | partial SellWand/TradeChecker | MERGE/UPGRADE |
| Emergency sell/order | no | no | PanicPay | no | EmergencySeller/Order | no | Panic/AutoLog | ADD as Market panic mode |
| Silent home/relog | yes | partial | AutoRelog | AutoRTP | Home/Pearl Method | yes | SilentHome/RelogRefresh | KEEP/MERGE |
| Key pearl/wind charge | no | yes | KeyThrow | no | PearlChain | yes | KeyPearl/AutoPearl | KEEP/MERGE |
| Coord snap/webhook | yes | yes | yes | DeathCoords | yes | yes | CoordSnap/WaypointShare | KEEP/UPGRADE Discord |
| Fake pay/stats | yes | yes | yes | no | yes | yes | FakePay | KEEP but niche; merge into Market |
| Staff list/radar | yes | yes | yes | StaffRadar | AdminHud | yes | StaffNotifier/StaffLive | KEEP/UPGRADE |
| AntiVanish | yes safety | partial | yes | no | yes | yes | VanishSense | KEEP |
| Player chunks/suspicious ESP | no | yes | yes | PlayerAlert | yes | yes | ActivityFind/EntityFind | KEEP/MERGE |
| Spawner protect | no | yes | yes | SpawnerFarm | yes | yes | SpawnerProtect | KEEP/UPGRADE |
| Netherite/debris finder | yes | yes | yes | no | yes | yes | DebrisFinder | KEEP/MERGE |
| Amethyst bypass | no | no | yes | no | yes | no | AmethystBaseFinder | KEEP |
| Elytra finder/pilot | yes | no | ElytraAutopilot | no | no | yes | ElytraHunt/AutoPilot | UPGRADE/MERGE |
| Combat crystal/anchor | yes bots | strong | strongest | simple KillAura | strong | yes | KillAura/AutoTotem/etc | KEEP legit pieces, no packet abuse |
| Totem inventory intelligence | yes | strong | strongest | simple | yes | yes | AutoTotem/TotemRestock | UPGRADE |
| HUD editor | yes pages | NanoVG | strong HudEditor | simple HudList | Meteor HUD | Nova strongest claim | HudWidgets/overlay | UPGRADE selective |
| Spotify/media HUD | yes | Spotify | 37 settings best | no | no | MusicHUD | SpotifyHud/LyricsSky | KEEP/UPGRADE polish |
| Clip recording | no | no | no | best unique | no | no | Replay/ClipMarker exists | MERGE/UPGRADE Discord evidence |
| Config cloud/community | yes best | partial | presets | no | Meteor configs | Nova cloud | per-server configs/share | UPGRADE selective |
| Name/SkinProtect/FakeCoords | yes | yes | yes | no | no | yes | StreamerMode/GhostMode | MERGE/UPGRADE |
| Log/crash scrub | no | no | no | no | no | opsec only | partial OpSec | ADD |
| Chat click guard | no | no | no | no | no | opsec only | none | ADD |
| DPI evasion | no | no | no | no | no | opsec only | none | KILL/ignore — irrelevant/risky |
| Token/session account tools | no | cracked malware risk | no | no | no | opsec only | none | KILL — not legitimate client value |

## Research conclusion

NOX should not become a 350-feature pile. The winning shape is: best-in-class DonutSMP base intel (already NOX), a small set of deep automation suites (Builder, Miner, Market, Grind), strong but humanized combat/totem helpers, selective opsec hardening, and a polished evidence/Discord loop. The biggest true gaps are Builder/AreaMiner, deeper AH/order state machines, selective HUD layout editing, and operational evidence sharing. The biggest things to kill are duplicate single-action macros and anything malware-like or blatantly packet-abusive.
