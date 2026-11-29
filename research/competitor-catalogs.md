# Competitor decompiled catalogs

## venom: 39 modules/evidence classes
| Module | Category | Description | Settings | Class |
|---|---|---|---:|---|
| AFKMaster | AUTOMATION | Anti-AFK micro inputs, human pace | 7 | `com/venom/client/cheat/modules/AFKMaster.java` |
  - settings: ActionEveryS, LookDrift, Jump, SneakTap, Swing, HotbarSwap, ChatAlerts
| AHFlipper | AUTOMATION | AH price history + buy low / relist high | 7 | `com/venom/client/cheat/modules/AHFlipper.java` |
  - settings: AutoBuy, AutoRelist, RelistMult, MedianSnipe, BuyUnder%, ClickDelay, ChatAlerts
| AutoClicker | COMBAT | Clicks automatically at human CPS | 2 | `com/venom/client/cheat/modules/AutoClicker.java` |
  - settings: MinCPS, MaxCPS
| AutoEat | AUTOMATION | Eats when hungry (humanized) | 2 | `com/venom/client/cheat/modules/AutoEat.java` |
  - settings: EatBelow, PreferOffhand
| AutoFish | AUTOMATION | Cast + bite-detect + reel, human timers | 4 | `com/venom/client/cheat/modules/AutoFish.java` |
  - settings: ReelDelayT, RecastDelayT, AimDown, ChatAlerts
| AutoLogout | AUTOMATION | Auto disconnect on danger/find | 4 | `com/venom/client/cheat/modules/AutoLogout.java` |
  - settings: Trigger, Radius, HealthBelow, DelayTicks
| AutoMine | AUTOMATION | Strip-mines forward, human timing | 6 | `com/venom/client/cheat/modules/AutoMine.java` |
  - settings: PlayerStop, ChatAlerts, SneakWhileMining, Sprint, PauseChance%, StuckStopSec
| AutoRTP | AUTOMATION | RTP chain + scan + dig-down | 7 | `com/venom/client/cheat/modules/AutoRTP.java` |
  - settings: Dimension, CooldownSec, ScanTimeSec, AutoScan, DigDown, DigToY, ChatAlerts
| AutoSell | AUTOMATION | Timed /sell automation \u2014 whitelist or command mode | 4 | `com/venom/client/cheat/modules/AutoSell.java` |
  - settings: Mode, IntervalMin, InvFullAt, ChatAlerts
| AutoTotem | AUTOMATION | Keeps a totem in your offhand | 2 | `com/venom/client/cheat/modules/AutoTotem.java` |
  - settings: MinDelay, MaxDelay
| BaseScanner | BASEFIND | Deep chunk scan for bases/stashes | 4 | `com/venom/client/cheat/modules/BaseScanner.java` |
  - settings: MinScore, ChatAlerts, LogFile, LogoutOnFind
| ClearView | RENDER | No fire/water/pumpkin overlays \u2014 pure render | 2 | `com/venom/client/cheat/modules/ClearView.java` |
  - settings: NoOverlays, KeepOffWhenGUI
| ClipRecorder | MISC | Medal-style clip buffer + auto-triggers | 13 | `com/venom/client/cheat/modules/ClipRecorder.java` |
  - settings: BufferSec, FPS, Quality, Scale%, Audio, MicFallback, Watermark, ClipOnDeath, ClipOnDamage, ClipOnLowHP, DmgTriggerHP, SaveOnDisable, AutoCD_Sec
| CropFarm | AUTOMATION | Harvest + replant crops in radius | 4 | `com/venom/client/cheat/modules/CropFarm.java` |
  - settings: Radius, Replant, PlayerPause, ChatAlerts
| DeathCoords | MISC | Logs your death location | 2 | `com/venom/client/cheat/modules/DeathCoords.java` |
  - settings: ChatAlert, KeepAfterRejoin
| Flight | MOVEMENT | Creative-style flight. DETECTABLE by physics ACs \u2014 off for DonutSMP | 2 | `com/venom/client/cheat/modules/Flight.java` |
  - settings: Speed, Hover
| Freecam | RENDER | Detach camera, fly freely \u2014 zero packets, invisible to AC | 4 | `com/venom/client/cheat/modules/Freecam.java` |
  - settings: Speed, SprintMul, SmoothFly, FreezeBody
| Fullbright | RENDER | Max brightness \u2014 purely client-side, invisible to AC | 1 | `com/venom/client/cheat/modules/Fullbright.java` |
  - settings: Gamma
| GuiSettings | MISC | Customize ClickGUI: size, color, theme | 5 | `com/venom/client/cheat/modules/GuiSettings.java` |
  - settings: PanelWidth, Opacity%, Accent, Theme, CompactRows
| HudList | RENDER | HUD list of enabled modules | 5 | `com/venom/client/cheat/modules/HudList.java` |
  - settings: Corner, Background, AccentBar, Watermark, Accent
| ItemESP | RENDER | Dropped items glow + labels through walls | 4 | `com/venom/client/cheat/modules/ItemESP.java` |
  - settings: MaxDist, Labels, ShulkerOnly, MaxLabels
| KillAura | COMBAT | Auto attack entities around you | 12 | `com/venom/client/cheat/modules/KillAura.java` |
  - settings: Range, MinCPS, MaxCPS, MaxFOV, PlayersOnly, Mobs, Rotate, LineOfSight, WaitCooldown, OnlyOnClick, PauseOnUse, PauseOnLag
| LogoutSpot | BASEFIND | Marks where players logged out | 1 | `com/venom/client/cheat/modules/LogoutSpot.java` |
  - settings: ChatAlerts
| MobGrinder | AUTOMATION | Kill mobs + vacuum drops at grinders | 7 | `com/venom/client/cheat/modules/MobGrinder.java` |
  - settings: KillRange, LootRadius, MinCPS, MaxCPS, HostilesOnly, PlayerPause, ChatAlerts
| ESP | RENDER | Glowing players + nametags + boxes through walls | 6 | `com/venom/client/cheat/modules/NameTags.java` |
  - settings: MaxDist, MobsToo, Boxes, HealthBar, BoxName, Ghosts
| NoFall | MOVEMENT | No fall damage. Client-side spoof \u2014 mild on ACs | 2 | `com/venom/client/cheat/modules/NoFall.java` |
  - settings: MinFall, SoftLanding
| NoSlow | MOVEMENT | Less slowdown while using items | 1 | `com/venom/client/cheat/modules/NoSlow.java` |
  - settings: Boost
| OrderFill | AUTOMATION | Auto-fills /orders for items in your inv | 3 | `com/venom/client/cheat/modules/OrderFill.java` |
  - settings: IntervalMin, MinPayout, ChatAlerts
| PlayerAlert | BASEFIND | Alerts when players enter range | 2 | `com/venom/client/cheat/modules/PlayerAlert.java` |
  - settings: Radius, ChatAlerts
| Reach | COMBAT | Extended attack range | 1 | `com/venom/client/cheat/modules/Reach.java` |
  - settings: Bonus
| SpawnerFarm | AUTOMATION | Collect spawner drops + /sell, on a cycle | 6 | `com/venom/client/cheat/modules/SpawnerFarm.java` |
  - settings: SpawnerRadius, CycleMinutes, PlayerPause, WalkToSpawners, CollectPages, ChatAlerts
| Speed | MOVEMENT | Move faster on ground. DETECTABLE by Grim \u2014 keep under ~1.3 | 2 | `com/venom/client/cheat/modules/Speed.java` |
  - settings: Multiplier, WorkInAir
| Sprint | MOVEMENT | Always sprint while walking \u2014 indistinguishable from legit | 1 | `com/venom/client/cheat/modules/Sprint.java` |
  - settings: ReSprint
| StaffRadar | BASEFIND | Tab-list staff/target join detection | 3 | `com/venom/client/cheat/modules/StaffRadar.java` |
  - settings: AutoLogout, AlertOnLeave, ChatAlerts
| StorageESP | RENDER | Chests/spawners/shulkers through walls | 12 | `com/venom/client/cheat/modules/StorageESP.java` |
  - settings: Radius, Chests, Barrels, Shulkers, Spawners, EnderChests, Furnaces, Hoppers, Labels, Filter, DistanceFade, MaxMarkers
| Tracers | RENDER | Lines + edge arrows to entities & bases | 12 | `com/venom/client/cheat/modules/Tracers.java` |
  - settings: Players, Hostiles, Items, BaseMarkers, Range, Origin, ShowNames, EdgeArrows, DistanceFade, Ghosts, GhostSec, ThickLines
| Triggerbot | COMBAT | Attacks whatever you look at | 3 | `com/venom/client/cheat/modules/Triggerbot.java` |
  - settings: MinDelay, MaxDelay, WaitCooldown
| Velocity | COMBAT | Reduces knockback (humanized) | 2 | `com/venom/client/cheat/modules/Velocity.java` |
  - settings: Mode, Chance%
| Zoom | RENDER | Hold-to-zoom FOV \u2014 client-side only | 3 | `com/venom/client/cheat/modules/Zoom.java` |
  - settings: ZoomFactor, HoldMode, SmoothZoom

## 67client: 52 modules/evidence classes
| Module | Category | Description | Settings | Class |
|---|---|---|---:|---|
| SusChunkFinder | RENDER | Finds long-loaded chunks \u2014 bases \u2014 via amethyst light & growth | 47 | `dev/sixseven/module/Modules.java` |
  - settings: Sensitivity, Amethyst, Kelp, Bamboo, Berries, Vines, Dripstone, Scan Speed, Render Y, Fill Opacity, Outline, Outline Opacity, Smart Mode, Merge Radius, Centroid Marker, Show on Radar, Notifications, Source, Controls, Volume, Hide When Idle, Watermark, ArrayList, FPS, Ping, Coordinates, Direction, TPS, CPS, Armor, Potions, Keystrokes, Radar, List Theme Sync, List Color, Radar Range, Radar Heads, Notify Duration, Blur, Blur Strength
| AimAssist | COMBAT | Legit aim assist \u2014 smoothly pulls toward targets in range | 13 | `dev/sixseven/module/impl/AimAssistModule.java` |
  - settings: Range, Speed, Smoothness, Target, FOV, Vertical, Players, Hostiles, Passive, Invisibles, Wall Check, Always Active, Sticky Target
| Anchor Macro | COMBAT | Automatically blows up respawn anchors | 6 | `dev/sixseven/module/impl/AnchorMacroModule.java` |
  - settings: Switch Delay, Glowstone Delay, Explode Delay, Totem Slot, Auto Switch Back, Switch Back Delay
| ArmorTrimHider | MISC | Hides or randomizes worn armor trims | 2 | `dev/sixseven/module/impl/ArmorTrimHiderModule.java` |
  - settings: Mode, Own Armor
| AutoClicker | MISC | Automatically clicks. | 5 | `dev/sixseven/module/impl/AutoClickerModule.java` |
  - settings: While In Screens, Left Click Mode, Left Click Delay, Right Click Mode, Right Click Delay
| Auto Crystal | COMBAT | Hold RMB to auto place + break crystals, laying an obsidian base when needed | 7 | `dev/sixseven/module/impl/AutoCrystalModule.java` |
  - settings: Activate Key, Break Delay, Place Delay, Auto Obsidian, Obsidian Delay, Break Range, Switch Back
| Inv Totem | COMBAT | Moves totems only while inventory (E) is open \u2014 click-based, not world-auto | 5 | `dev/sixseven/module/impl/AutoInventoryTotemModule.java` |
  - settings: Delay, Force Totem, Hotbar Totem, Hotbar Slot, Hotbar Delay
| Auto Totem | COMBAT | Totem to offhand/hotbar \u2014 hotbar select + F swap (+ SWAP from main inv when needed) | 5 | `dev/sixseven/module/impl/AutoTotemModule.java` |
  - settings: Delay, Force Totem, Hotbar Totem, Hotbar Slot, Hotbar Delay
| AutoTPA | MISC | Spams TPA requests at a target on a humanized timer. | 5 | `dev/sixseven/module/impl/AutoTpaModule.java` |
  - settings: Mode, Target, Delay, Humanize, Notify
| AutoWalk | MISC | Automatically walks forward. | 5 | `dev/sixseven/module/impl/AutoWalkModule.java` |
  - settings: Mode, Direction, Disable On Input, Disable On Y Change, No Unloaded Chunks
| BlockEntityESP | RENDER | Highlights block entities from raw packets | 9 | `dev/sixseven/module/impl/BlockEntityEspModule.java` |
  - settings: Mode, Range, Highlight Alpha, Tracers, Show Ghosts, Ghost Tint, Chunk Packets, BE Update Packets, World Rescan
| BlockESP | RENDER | Highlights chosen blocks through walls | 8 | `dev/sixseven/module/impl/BlockEspModule.java` |
  - settings: Shape Mode, Default Outline Color, Fill Overlay, Tracers, Tracer, Default Tracer Tint, Highlight Alpha, Range Extra Chunks
| ChatMacro | CLIENT | Bindable chat command macros. | 4 | `dev/sixseven/module/impl/ChatMacroModule.java` |
  - settings: Slot, Send Instantly, Message null, Key null
| Chunk Finder | RENDER | Highlights Donut SMP chunks that match a rare world signal worth checking. | 1 | `dev/sixseven/module/impl/ChunkFinderModule.java` |
  - settings: Merge Radius
| CoordSnapper | MISC | Copies looked-at coordinates with one key. | 4 | `dev/sixseven/module/impl/CoordSnapperModule.java` |
  - settings: Format, Target, Copy Key, Notify
| CustomAccessories | VISUALS | Client-side cosmetics \u2014 cape, trail, aura & crown | 13 | `dev/sixseven/module/impl/CustomAccessoriesModule.java` |
  - settings: Color, Rainbow, Glow, First Person, Cape, Cape Style, Cape Physics, Trail, Trail Style, Trail Length, Aura, Aura Style, Crown
| CustomCrosshair | MISC | Draws a custom crosshair | 10 | `dev/sixseven/module/impl/CustomCrosshairModule.java` |
  - settings: Style, Size, Thickness, Gap, Color, Rainbow, Center Dot, Outline, Glow, Hide Vanilla
| CustomFOV | MISC | Overrides the field of view | 5 | `dev/sixseven/module/impl/CustomFovModule.java` |
  - settings: FOV, Smooth, No Sprint Zoom, Speed FOV, Speed Strength
| CustomGlint | MISC | Recolors or restyles the enchantment glint | 5 | `dev/sixseven/module/impl/CustomGlintModule.java` |
  - settings: Style, Mode, Color, Strength, Speed
| DebugHoleESP | RENDER | Marks safe crystal-pvp holes | 4 | `dev/sixseven/module/impl/DebugHoleEspModule.java` |
  - settings: Depth, Safe, Unsafe, Tracers
| Double Anchor | COMBAT | Two rapid anchor charge\u2192detonate cycles | 5 | `dev/sixseven/module/impl/DoubleAnchorModule.java` |
  - settings: Activate Key, Timing, Detonate Slot, Re-Place, Switch Back
| Elytra Swap | COMBAT | Swap between Elytra and Chestplate with a keybind | 6 | `dev/sixseven/module/impl/ElytraSwapModule.java` |
  - settings: Activate Key, Swap Delay, Switch Back, Switch Delay, Move To Slot, Elytra Slot
| FakePay | MISC | Fakes a /pay for clips \u2014 blocks the real command | 7 | `dev/sixseven/module/impl/FakePayModule.java` |
  - settings: Command, Feedback, Currency, Currency Color, Sounds, Check Balance, Self-Pay Guard
| FakeRoles | MISC | Fake [SR.MOD] / [MEDIA] / [SR.ADMIN] rank tag on your own name | 4 | `dev/sixseven/module/impl/FakeRolesModule.java` |
  - settings: Role, Nametag, Tab List, Chat
| FakeStats | MISC | Fake balance + editable leaderboard, wired to FakePay | 13 | `dev/sixseven/module/impl/FakeStatsModule.java` |
  - settings: Money, Money Line, Shards, Shards Line, Kills, Kills Line, Deaths, Deaths Line, Playtime, Playtime Line, Sidebar, Balance Command, Deduct On Pay
| FastUse | MISC | Removes item use cooldowns | 1 | `dev/sixseven/module/impl/FastUseModule.java` |
  - settings: Items
| FreeLook | MISC | Allows more rotation options in third person. | 6 | `dev/sixseven/module/impl/FreeLookModule.java` |
  - settings: Mode, Toggle Perspective, Through Walls, Camera Sensitivity, Arrows Control Opposite, Arrow Speed
| Freecam | MISC | Detached camera (WASD = fly). Body can keep walking; mining uses real aim. | 8 | `dev/sixseven/module/impl/FreecamModule.java` |
  - settings: Speed, Vertical speed, Smoothing, Show own body, Show hands, Body uses movement keys, Look Sensitivity, Chunk distance
| FullBright | RENDER | Maximum brightness everywhere | 1 | `dev/sixseven/module/impl/FullbrightModule.java` |
  - settings: Gamma
| GambleRigger | MISC | Rig a dispenser/dropper gamble \u2014 a fake slot-panel keypad that pulls every slot but the one you keep, then restores the exact layout. | 3 | `dev/sixseven/module/impl/GambleRiggerModule.java` |
  - settings: Click Delay, Keep Slot Stays, Chat Feedback
| HitBox | COMBAT | Hitbox expander (neutered: undetectable = does not widen server hitboxes) | 2 | `dev/sixseven/module/impl/HitBoxModule.java` |
  - settings: Expand, Enable Render
| HitParticles | VISUALS | Themed particle bursts when you hit an entity | 9 | `dev/sixseven/module/impl/HitParticlesModule.java` |
  - settings: Style, Amount, Size, Lifetime, Spread, Color, Rainbow, Glow, Shockwave
| Hover Totem | COMBAT | Equip totem when hovering over one in inventory | 4 | `dev/sixseven/module/impl/HoverTotemModule.java` |
  - settings: Tick Delay, Hotbar Totem, Hotbar Slot, Auto Switch To Totem
| JumpCircles | CLIENT | Stamps a glowing 67 on the ground when you jump | 7 | `dev/sixseven/module/impl/JumpCirclesModule.java` |
  - settings: Size, Color, Lifetime, Rainbow, Shockwave, Particles, Max
| Mace Bomber | COMBAT | Times a fully-charged mace smash on the way down | 4 | `dev/sixseven/module/impl/MaceBomberModule.java` |
  - settings: Height, Mode, Auto Mace, Switch Back
| Mace Swap | COMBAT | Switches to mace when attacking | 6 | `dev/sixseven/module/impl/MaceSwapModule.java` |
  - settings: Wind Burst, Breach, Only Sword, Only Axe, Switch Back, Switch Delay
| MobESP | RENDER | Highlights hostile mobs | 4 | `dev/sixseven/module/impl/MobEspModule.java` |
  - settings: Hostile, Passive, Passive Too, Tracers
| MotionBlur | VISUALS | Cinematic motion blur | 4 | `dev/sixseven/module/impl/MotionBlurModule.java` |
  - settings: Strength, Pink Trails, Tint, FPS Compensated
| NameProtect | MISC | Hides player names in clips | 3 | `dev/sixseven/module/impl/NameProtectModule.java` |
  - settings: Your Alias, Others, Self Only
| NameTags | MISC | HUD-styled nametags for players & items | 14 | `dev/sixseven/module/impl/NameTagsModule.java` |
  - settings: Players, Self, Items, Hide Player Tags, Hide Own Tag, Hide Other Tags, Armor, Held Item, Health, Distance, Item Amount, Scale, Opacity, Range
| PlayerESP | RENDER | Highlights players through walls | 3 | `dev/sixseven/module/impl/PlayerEspModule.java` |
  - settings: Style, Color, Tracers
| RegionMap | RENDER | DonutSMP server region map on the HUD. | 4 | `dev/sixseven/module/impl/RegionMapModule.java` |
  - settings: Opacity, Grid Lines, Cell Numbers, Legend
| Shield Breaker | COMBAT | Auto-switch to axe when target is blocking | 3 | `dev/sixseven/module/impl/ShieldBreakerModule.java` |
  - settings: Switch Back, Axe Priority, Switch Delay
| SkinProtect | MISC | Replaces skins so clips can't dox skins | 2 | `dev/sixseven/module/impl/SkinProtectModule.java` |
  - settings: Skin IGN, Apply To
| SpawnerNametags | RENDER | Shows spawner type + activation range | 6 | `dev/sixseven/module/impl/SpawnerNametagsModule.java` |
  - settings: Nametag, Box, Range Ring, Distance, Opacity, Tracers
| SpawnerProtect | MISC | Auto-salvages your spawners when a stranger approaches, then logs out. | 9 | `dev/sixseven/module/impl/SpawnerProtectModule.java` |
  - settings: Stacks To Deposit, Trigger Range, Rotation Speed, Detect Block Updates, Whitelist, Break Range, Double Check, Double Check Window, Webhook URL
| StaffList | MISC | Lists online staff on the HUD (DonutSMP coloured-star detection) | 11 | `dev/sixseven/module/impl/StaffListModule.java` |
  - settings: Detect By, Staff Names, Rank Keywords, Star Symbols, Font Icons, Show Rank, Show Ping, Vanished Staff, Max Rows, Alerts, Alert Sound
| StorageESP | RENDER | Highlights chests, barrels, shulkers | 5 | `dev/sixseven/module/impl/StorageEspModule.java` |
  - settings: Mode, Range, Highlight Alpha, Tracers, Hide Opened
| SwingSpeed | CLIENT | Adjusts hand swing animation speed | 1 | `dev/sixseven/module/impl/SwingSpeedModule.java` |
  - settings: Speed
| Triggerbot | COMBAT | Auto-attacks entities on crosshair | 6 | `dev/sixseven/module/impl/TriggerbotModule.java` |
  - settings: Min Delay, Max Delay, Only Item, Item Filter, Only Crit, Check Shield
| WeatherNotifier | MISC | Themed toast when the weather changes | 4 | `dev/sixseven/module/impl/WeatherNotifierModule.java` |
  - settings: Rain, Thunder, Sound, Output
| Zoom | MISC | Optical zoom on a key | 2 | `dev/sixseven/module/impl/ZoomModule.java` |
  - settings: Factor, Smooth

## euphoria: 134 modules/evidence classes
| Module | Category | Description | Settings | Class |
|---|---|---|---:|---|
| Hotkeys | CLIENT | Lists the modules you have bound to a key, and their keys. | 0 | `net/euphoria/client/module/impl/client/HotkeysModule.java` |
| HUD | CLIENT | Module list, coordinates and status overlays. | 21 | `net/euphoria/client/module/impl/client/HudModule.java` |
  - settings: Overworld Coords, Nether Coords, Ping, FPS, Logo, Module List, Potions, Target HUD, Players Only, Show On Look, Show Gear, Armor HUD, Armor Layout, Wear As, Include Hands, Cooldown, Cooldown Dial, Toast Style, Shadow, Custom Accent, Accent Color
| Performance | CLIENT | Reduces background work and image memory while keeping effects and features. Disable to compare FPS. | 4 | `net/euphoria/client/module/impl/client/PerformanceModule.java` |
  - settings: Optimize Client, Show Stats, Frustum Culling, Scan Budget ms
| Radar | CLIENT | A round radar of the players around you. | 4 | `net/euphoria/client/module/impl/client/RadarModule.java` |
  - settings: Range, Size, Rotate, Player Color
| Region Map | CLIENT | DonutSMP goliath map with directional indicator. | 9 | `net/euphoria/client/module/impl/client/RegionMapModule.java` |
  - settings: Cell Size, Player Scale, Text Scale, Opacity, Shadow, Show Goliath Numbers, Show Legend, Show Coordinates, Player Indicator
| Spotify HUD | CLIENT | Shows what Spotify is playing, with synced lyrics and optional media keys. | 37 | `net/euphoria/client/module/impl/client/SpotifyHudModule.java` |
  - settings: Show Artist, Show Album Art, Show Progress, Scroll Long Titles, Show Lyrics, Lyric Lines, Lyric Motion, Lyric Highlight, Lyrics Online, Sky Lyrics, Sky Song Title, Sky Emojis, Sky Emoji Style, Sky Follows View, Sky Height, Sky Text Size, Sky Title Size, Sky Emoji Size, Sky Opacity, Sky Text Color, Sky Title Color, Sky Glow From Atmosphere, Sky Glow Color, Sky Glow, Easter Eggs, Pink Water, Card Width, Title Color, Artist Color, Lyrics Color, Upcoming Lyrics Color, Highlight Color, Show When Idle, Media Keys, Play / Pause, Next Track, Previous Track
| Aim Assist | COMBAT | Eases your crosshair onto the nearest enemy player while you move the mouse. | 5 | `net/euphoria/client/module/impl/combat/AimAssistModule.java` |
  - settings: Range, FOV, Speed, Weapons Only, Vertical
| Anchor Aura | COMBAT | Places, charges and detonates respawn anchors on nearby enemies. | 6 | `net/euphoria/client/module/impl/combat/AnchorAuraModule.java` |
  - settings: Min Damage, Max Self Damage, Render, Render Color, Turn Speed, Protect Loot
| Auto City | COMBAT | Mines a surround block of the best enemy in a hole, then turns off so Crystal Aura can blow through it. | 0 | `net/euphoria/client/module/impl/combat/AutoCityModule.java` |
| Auto Inventory Totem | COMBAT | Refills the offhand totem after a pop through the inventory or a hotbar swap; Double Hand also keeps one in the main hand while in danger. | 8 | `net/euphoria/client/module/impl/combat/AutoInvTotemModule.java` |
  - settings: Mode, Hotbar Refill, Hotbar Slot, Reaction Delay, Swap Delay, Close Delay, Switch Back Delay, Double Hand
| Auto Totem | COMBAT | Refills an empty offhand with a totem from your inventory, at a human pace you choose with Refill Delay. | 2 | `net/euphoria/client/module/impl/combat/AutoTotemModule.java` |
  - settings: Refill Delay, Use Hotbar Totems
| Auto Trap | COMBAT | Boxes the nearest enemy in with obsidian: sides at feet and head height, then the top. | 5 | `net/euphoria/client/module/impl/combat/AutoTrapModule.java` |
  - settings: Range, Rotate, Blocks Per Tick, Top Block, Show Target
| Crystal Aura | COMBAT | Places and breaks end crystals for the most damage. | 16 | `net/euphoria/client/module/impl/combat/CrystalAuraModule.java` |
  - settings: Require Hold, Place Delay, Break Delay, Min Damage, Max Self Damage, Face Place, Auto Obsidian, Switch Back, Turn Speed, View Angle, Human Pace, Protect Loot, Render, Render Color, Hold Key, Force Face Place
| Crystal Macro | COMBAT | Breaks and places crystals while you hold right-click. | 7 | `net/euphoria/client/module/impl/combat/CrystalMacroModule.java` |
  - settings: Break Delay, Place Delay, Auto Obsidian, Obsidian Delay, Switch Back, Max Self Damage, Human Pace
| Crystal Optimizer | COMBAT | Removes crystals client-side as soon as your hit breaks them. | 0 | `net/euphoria/client/module/impl/combat/CrystalOptimizerModule.java` |
| Fake Lag | COMBAT | Holds your outgoing packets for a moment so the server sees you a little behind. Dynamic: only while you walk at the player you aim at. | 4 | `net/euphoria/client/module/impl/combat/FakeLagModule.java` |
  - settings: Mode, Delay (ms), Range, Show Server Position
| FastXP | COMBAT | Throws experience bottles faster while use is held. | 1 | `net/euphoria/client/module/impl/combat/FastXpModule.java` |
  - settings: Delay
| Friend Guard | COMBAT | Stops you from hitting players on your friends list. | 0 | `net/euphoria/client/module/impl/combat/FriendGuardModule.java` |
| Hover Totem | COMBAT | Swaps a hovered totem from any open container into the offhand or selected hotbar slot. | 2 | `net/euphoria/client/module/impl/combat/HoverTotemModule.java` |
  - settings: Hotbar Refill, Hotbar Slot
| Jump Reset | COMBAT | Jumps the tick knockback lands to take less of it. | 0 | `net/euphoria/client/module/impl/combat/JumpResetModule.java` |
| Key Throw | COMBAT | Throws a pearl or a wind charge with a key and swaps back. | 2 | `net/euphoria/client/module/impl/combat/KeyThrowModule.java` |
  - settings: Pearl Key, Wind Charge Key
| Kill Aura | COMBAT | Attacks nearby targets without moving your camera. | 4 | `net/euphoria/client/module/impl/combat/KillAuraModule.java` |
  - settings: Players, Hostiles, Priority, Crits
| Knockback Delay | COMBAT | Takes some hits' knockback a random moment late: a little in the air, longer on the ground. | 7 | `net/euphoria/client/module/impl/combat/KnockbackDelayModule.java` |
  - settings: Chance (%), Air Delay Min (ms), Air Delay Max (ms), Ground Delay Min (ms), Ground Delay Max (ms), Not In Water, Only Near Enemies
| Mace | COMBAT | Swaps to the strongest mace for smash hits, with an optional smash assist. | 8 | `net/euphoria/client/module/impl/combat/MaceModule.java` |
  - settings: Auto Swap, Pick, Breach Swap, Swap Back, Smash Assist, Smash Timing, Min Fall, Mobs
| Shield Breaker | COMBAT | Swaps to an axe for any hit into a raised shield. Auto also makes the hit. | 2 | `net/euphoria/client/module/impl/combat/ShieldBreakerModule.java` |
  - settings: Mode, Switch Back
| Anchor Macro | COMBAT | Places, charges and blows up respawn anchors on right-click. | 6 | `net/euphoria/client/module/impl/combat/SingleAnchorMacroModule.java` |
  - settings: Mode, Delay, Safe Anchor, If Unguarded, Switch Back, Protect Loot
| Spear Swap | COMBAT | Swaps to your Lunge spear and lunges. Reach Poke stabs with a spear past sword reach. | 3 | `net/euphoria/client/module/impl/combat/SpearLungeModule.java` |
  - settings: Reach Poke, Switch Back, Lunge Key
| Triggerbot | COMBAT | Hits the entity under the crosshair once the swing is charged, with a reaction delay. | 7 | `net/euphoria/client/module/impl/combat/TriggerbotModule.java` |
  - settings: Reaction, Crits, Hold Attack, Players, Hostiles, Invisible, Weapons Only
| WTapRecodeModule |  |  | 2 | `net/euphoria/client/module/impl/combat/WTapRecodeModule.java` |
  - settings: Mode, Hold
| Crystal PvP Bot | COMBAT | Crystal-fights the nearest enemy player: steers the Crystal and Anchor Aura, knocks them up, breaks their hole, guards, eats, mends, refills and pearls. | 13 | `net/euphoria/client/module/impl/combat/bot/CrystalBotModule.java` |
  - settings: Fight Range, Use Anchors, Knock-Up Hits, Break Holes, Guard Anchors, Surround Self, Gapple Below HP, Mend Armor, Escape Pearl, Chase Pearls, Refill Hotbar, Learn Rivals, Strafe
| Sword PvP Bot | COMBAT | Fights the nearest enemy player with a sword or axe: keeps out of their reach while charging, times crits, strafes and eats gapples. | 7 | `net/euphoria/client/module/impl/combat/bot/SwordBotModule.java` |
  - settings: Style, Fight Range, Turn Speed, Strafe, Jump Crits, Jump Reset, Gapple Below HP
| AH Sell | DONUT_MACROS | Lists up to 9 items from your inventory on the Auction House at your price or the cheapest price. | 13 | `net/euphoria/client/module/impl/donutmacros/AhSellModule.java` |
  - settings: Items, Pricing, Item , Enchantments , Price , Undercut By, Price Check (s), Relist Higher At (x undercut), Ignore Drops Over (x undercut), Sales Check (s), Items Per Listing, Max Listings, Listing Delay (s)
| AH Sniper | DONUT_MACROS | Refreshes the AH and instantly buys your item below your price, with optional auto selling. | 12 | `net/euphoria/client/module/impl/donutmacros/AhSniperModule.java` |
  - settings: Item, Buy Below (each), Enchantments, Enchant Match, Min Time Left (h), Refresh Every (ms), Wait After Page Change (ms), Max Total Spend, Only Buy With Confirm, Stop After (buys, 0 = never), Auto Sell, Sell Price (each)
| Auto Sell | DONUT_MACROS | Keeps the /sell menu open and keeps selling everything that is not on your Never Sell list. | 1 | `net/euphoria/client/module/impl/donutmacros/AutoSellModule.java` |
  - settings: Never Sell
| Tpahere Kill Bot | DONUT_MACROS | Sends tpahere requests to online players one by one, pauses when someone arrives and fights them. Servers can detect this. | 26 | `net/euphoria/client/module/impl/donutmacros/AutoTpaHereModule.java` |
  - settings: Command, Order, Letters, Start Letter, Include 0-9 and _, Bedrock Players Only, Repeat Forever, Delay (s), Skip Offline Players, New Players First, Send For (min, 0 = always), Then Rest (min), Pause Radius, Resume After (s), Attack, Attack Radius, Sword Slot (0 = auto), Eat Below (hearts, 0 = never), Apple Slot (0 = auto), Eat Cooldown (s), Enchanted Apples First, Auto Respawn, Respawn Command, Auto Sell, Never Request, Never Sell
| Order AH Trader | DONUT_MACROS | Sells an item on the Auction House, undercuts other sellers and restocks through orders. | 20 | `net/euphoria/client/module/impl/donutmacros/OrderAhSellerModule.java` |
  - settings: Product, Item, Min Price (each), Enchantments, Restock With Orders, Order Amount, Order Price, Fixed Order Price (each), Beat By, Max Order Price (each), Undercut By, Price Check (s), Sales Check (s), Items Per Listing, Max Listings, Listing Delay (s), Relist Higher At (x undercut), Ignore Drops Over (x undercut), Collect Up To (slots), Order Check (s)
| Order Dropper | DONUT_MACROS | Opens one of your orders, collects it and drops the chosen number of pages, then turns off. | 3 | `net/euphoria/client/module/impl/donutmacros/OrderDropperModule.java` |
  - settings: Order Slot (0 = first), Pages To Drop, Drop Delay (s)
| Panic Pay | DONUT_MACROS | Sells your whole inventory and armor with /sell, then pays all your money to one player. | 3 | `net/euphoria/client/module/impl/donutmacros/PanicPayModule.java` |
  - settings: Pay To, Sell Armor, Sell Offhand
| Tp Macro | DONUT_MACROS | Sends /tpa or /tpahere to one player on a timer. | 3 | `net/euphoria/client/module/impl/donutmacros/TpMacroModule.java` |
  - settings: Command, Player, Interval (s)
| Air Stuck | MOVEMENT | Freezes you in place, even mid-air. | 0 | `net/euphoria/client/module/impl/misc/AirStuckModule.java` |
| Amethyst Bypass | BASE_RAID | Shows amethyst geodes hidden by anti-xray. | 3 | `net/euphoria/client/module/impl/misc/AmethystBypassModule.java` |
  - settings: Method, Min Cells, Tracer
| Anti Ghost Block | MISC | Stops invisible ghost blocks when mining: a broken block stays visible until the server confirms the break. | 0 | `net/euphoria/client/module/impl/misc/AntiGhostBlockModule.java` |
| Anti Trap | DONUT | Allows you to escape from armor stands and chest minecarts. | 4 | `net/euphoria/client/module/impl/misc/AntiTrapModule.java` |
  - settings: Remove Existing, Prevent Spawn, Armor Stands, Chest Minecarts
| Anti Vanish | DONUT | Detects vanished players. | 0 | `net/euphoria/client/module/impl/misc/AntiVanishModule.java` |
| Auto Clicker | MISC | Clicks the left and/or right mouse button at a randomised, human CPS. | 9 | `net/euphoria/client/module/impl/misc/AutoClickerModule.java` |
  - settings: Left, Left Min CPS, Left Max CPS, Right, Right Min CPS, Right Max CPS, Randomization, Only While Held, Break Blocks
| Auto Eat | MISC | Eats hotbar or offhand food once hunger or health drops too low. | 2 | `net/euphoria/client/module/impl/misc/AutoEatModule.java` |
  - settings: Hunger, Health
| Auto Reconnect | MISC | Reconnects to the last server after an unexpected disconnect. | 1 | `net/euphoria/client/module/impl/misc/AutoReconnectModule.java` |
  - settings: Delay
| Auto Relog | DONUT | Relogs once when you go down to deepslate level. | 2 | `net/euphoria/client/module/impl/misc/AutoRelogModule.java` |
  - settings: Y Level, Delay
| Block Notifier | MISC | Shows a toast with the block and its coordinates when one of your chosen blocks shows up. | 1 | `net/euphoria/client/module/impl/misc/BlockNotifierModule.java` |
  - settings: Sound
| Chat Macro | MISC | Sends chat messages or commands with a key press. | 4 | `net/euphoria/client/module/impl/misc/ChatMacroModule.java` |
  - settings: Slots, On Press, Cooldown (s), Macro 
| Coord Snapper | MISC | Copies the coordinates you look at or stand on with one key. | 9 | `net/euphoria/client/module/impl/misc/CoordSnapperModule.java` |
  - settings: Target, Range, Stop at Fluids, Format, Include Dimension, Chat Confirmation, Webhook, Webhook URL, Key
| Discord Presence | CLIENT | Shows Euphoria Client and the server you are on in your Discord status. | 5 | `net/euphoria/client/module/impl/misc/DiscordPresenceModule.java` |
  - settings: Show Server IP, Invite In Status, Application ID, Discord Button, Refresh Presence
| Donut NoFall | MOVEMENT | Take no fall damage on DonutSMP. | 0 | `net/euphoria/client/module/impl/misc/DonutNoFallModule.java` |
| Fast Use | MISC | Places blocks and uses items faster while use is held. | 3 | `net/euphoria/client/module/impl/misc/FastUseModule.java` |
  - settings: Delay, Blocks, Items
| Freecam | MISC | Detached camera. | 10 | `net/euphoria/client/module/impl/misc/FreecamModule.java` |
  - settings: Speed, Vertical, Smooth, Body, Hands, Keys Move Body, Keep Walking, Scroll Speed, Reset Scroll Speed, Chunks
| Goliath RTP | DONUT | Opens a map of every goliath: pick as many as you like and it uses /rtp until you land on one of them. | 0 | `net/euphoria/client/module/impl/misc/GoliathRtpModule.java` |
| Legit Auto Tool | MISC | Auto tool that only switches hotbar slots like a player. | 2 | `net/euphoria/client/module/impl/misc/LegitAutoToolModule.java` |
  - settings: Drill Instabreak, Delay
| Media Base Finder | BASE_RAID | Tells you which DonutSMP media are on the goliath you land on (after /rtp), where their base most likely is. | 3 | `net/euphoria/client/module/impl/misc/MediaBaseFinderModule.java` |
  - settings: Report Empty Goliaths, Status Box, Scale
| Name Protect | MISC | Shows aliases instead of player names on your screen. | 4 | `net/euphoria/client/module/impl/misc/NameProtectModule.java` |
  - settings: Your Alias, Extra Names, Others, Others Label
| Netherite Finder | DONUT | Boxes Nether chunk sections hiding ancient debris. | 10 | `net/euphoria/client/module/impl/misc/NetheriteFinderModule.java` |
  - settings: Near Color, Far Color, Fade Distance, Range, Chunk Tracers, Tracer Count, Advanced Finder, Show Probes, Probe Style, Mark Missing From %
| No Inv Leak | MISC | Hides your items on screen for screen shares. Stream Only keeps them visible to you alone. | 8 | `net/euphoria/client/module/impl/misc/NoInvLeakModule.java` |
  - settings: Style, Fill Empty Slots, Stream Only, Borderless Fullscreen, Hide Tooltips, Hide Item Name, Hide Selected Slot, Euphoria HUD
| Player Bypass | BASE_RAID | Finds hidden players from light data and from chunks that keep ticking outside your simulation distance. | 14 | `net/euphoria/client/module/impl/misc/PlayerBypassModule.java` |
  - settings: Opacity, Tracers, Sensitivity, Sound, Show Coordinates, Auto Disconnect, Auto RTP, RTP Command, Scan Time (s), RTP Delay (s), RTP Timeout (s), Max RTPs (0 = unlimited), Stop On Suspect, Menu Item
| Player Detection | DONUT | Detects when players are in the world. | 12 | `net/euphoria/client/module/impl/misc/PlayerDetectionModule.java` |
  - settings: Modules To Toggle, Disconnect, Notification Mode, Toggle On Detect, User Whitelist, Webhook, Webhook URL, Self Ping, Discord ID, Enable Panic Pay, Target Player, Amount
| Skin Change | MISC | Wear any player's skin client-side. | 2 | `net/euphoria/client/module/impl/misc/SkinChangeModule.java` |
  - settings: Self Player, Others Player
| Slow Swing | MISC | Control hand swing animation speed. | 1 | `net/euphoria/client/module/impl/misc/SlowSwingModule.java` |
  - settings: Speed
| Spam | MISC | Spams specified messages in chat. | 11 | `net/euphoria/client/module/impl/misc/SpamModule.java` |
  - settings: Delay, Disable On Leave, Disable On Disconnect, Randomise, Auto Split Messages, Split Length, Split Delay, Bypass, Include Uppercase Characters, Length, Messages
| Spawner Protect | DONUT | Protects spawners on block updates; player arrivals only send webhook notifications. | 9 | `net/euphoria/client/module/impl/misc/SpawnerProtectModule.java` |
  - settings: Stack To Deposit, Trigger Range, Rotation Speed, Detect Block Updates, Whitelist, Break Range, Block Update Threshold, Block Update Window, Webhook URL
| Staff List | DONUT | Lists online DonutSMP staff. | 1 | `net/euphoria/client/module/impl/misc/StaffListModule.java` |
  - settings: Region Alert
| Staff Live | DONUT | Tells you when DonutSMP staff go live on YouTube or TikTok: a chat line with a watch link, a chime, and a panel with the stream title while they are live. Channels are yt:handle or tt:handle. | 3 | `net/euphoria/client/module/impl/misc/StaffLiveModule.java` |
  - settings: Check Every (s), Scale, Channels
| Trident Util | MOVEMENT | Use tridents out of water and charge them faster. | 2 | `net/euphoria/client/module/impl/misc/TridentUtilModule.java` |
  - settings: Charge Scale, No Water
| Weather Notifier | MISC | Shows an advancement-style toast when it starts raining. | 1 | `net/euphoria/client/module/impl/misc/WeatherNotifierModule.java` |
  - settings: Sound
| Auto Jump | MOVEMENT | Automatically jumps. | 3 | `net/euphoria/client/module/impl/movement/AutoJumpModule.java` |
  - settings: Mode, Jump If, Velocity Height
| Auto Walk | MOVEMENT | Automatically walks forward. | 4 | `net/euphoria/client/module/impl/movement/AutoWalkModule.java` |
  - settings: Simple Direction, Disable On Input, Disable On Y Change, No Unloaded Chunks
| Boat Fly | MOVEMENT | Transforms your boat (or any ridden vehicle) into a plane. | 6 | `net/euphoria/client/module/impl/movement/BoatFlyModule.java` |
  - settings: Speed, Vertical Speed, Fall Speed, Anti Fly Kick, Delay, Cancel Server Packets
| Boat Noclip | MOVEMENT | Fly your boat through blocks and entities. | 7 | `net/euphoria/client/module/impl/movement/BoatNoclipModule.java` |
  - settings: Speed, Speed Inside Blocks, Vertical Speed, Fall Speed, Lava Protection, Anti Fly Kick, Delay
| Click TP | MOVEMENT | Teleports you to the block you click on. | 0 | `net/euphoria/client/module/impl/movement/ClickTpModule.java` |
| Elytra Fly | MOVEMENT | Gives you more control over your elytra. | 36 | `net/euphoria/client/module/impl/movement/ElytraFlyModule.java` |
  - settings: Mode, Auto Take Off, Fall Multiplier, Horizontal Speed, Vertical Speed, Acceleration, Acceleration Step, Acceleration Start, Stop In Water, No Unloaded Chunks, Auto Hover, No Crash, Crash Look Ahead, Insta Drop, Pitch40 Lower Bounds, Pitch40 Upper Bounds, Pitch40 Rotate Speed Up, Pitch40 Rotate Speed Down, Auto Jump, Yaw Lock, Yaw, Pitch Lock, Pitch, Restart, Restart Delay, Sprint Constantly, Manual Takeoff, Elytra Replace, Replace Durability, Chest Swap, Replenish Fireworks, Replenish Slot, Auto Pilot, Use Fireworks, Firework Delay, Minimum Height
| Elytra Swap | MOVEMENT | Swaps between your chestplate and elytra with one key. | 3 | `net/euphoria/client/module/impl/movement/ElytraSwapModule.java` |
  - settings: Swap Back on Landing, Landing Delay, Key
| Entity Control | MOVEMENT | Lets you control rideable entities without a saddle. | 11 | `net/euphoria/client/module/impl/movement/EntityControlModule.java` |
  - settings: Boats, Horses, Camels, Pigs, Striders, Nautiluses, Happy Ghasts, Spoof Saddle, Max Jump, Lock Yaw, Cancel Server Packets
| Entity Speed | MOVEMENT | Makes you go faster horizontally when riding entities. | 3 | `net/euphoria/client/module/impl/movement/EntitySpeedModule.java` |
  - settings: Horizontal Speed, Only On Ground, In Water
| Fly | MOVEMENT | Lets you fly. | 7 | `net/euphoria/client/module/impl/movement/FlyModule.java` |
  - settings: Mode, Speed, Vertical Speed Match, No Sneak, Anti Kick Mode, Anti Kick Delay, Anti Kick Off Time
| Jesus | MOVEMENT | Walk on liquids and powder snow like Jesus. | 13 | `net/euphoria/client/module/impl/movement/JesusModule.java` |
  - settings: Powder Snow, NCP Bypass, Slow Down, Water Mode, Dip If Burning, Water Dip On Sneak, Water Dip On Fall, Water Dip Fall Height, Lava Mode, Dip If Resistant, Lava Dip On Sneak, Lava Dip On Fall, Lava Dip Fall Height
| No Jump Delay | MOVEMENT | Removes the delay between jumps. | 2 | `net/euphoria/client/module/impl/movement/NoJumpDelayModule.java` |
  - settings: Cooldown, Variance
| Sneak | MOVEMENT | Sneaks for you. | 1 | `net/euphoria/client/module/impl/movement/SneakModule.java` |
  - settings: Mode
| Speed | MOVEMENT | Modifies your movement speed when moving on the ground. | 8 | `net/euphoria/client/module/impl/movement/SpeedModule.java` |
  - settings: Mode, Vanilla Speed, Strafe Speed, Speed Limit, Timer, In Liquids, When Sneaking, Only On Ground
| Spider | MOVEMENT | Allows you to climb walls like a spider. | 1 | `net/euphoria/client/module/impl/movement/SpiderModule.java` |
  - settings: Climb Speed
| Sprint | MOVEMENT | Keeps you sprinting while you move forward, like vanilla Toggle Sprint. | 0 | `net/euphoria/client/module/impl/movement/SprintModule.java` |
| Trident Boost | MOVEMENT | Boosts you when using riptide with a trident. | 2 | `net/euphoria/client/module/impl/movement/TridentBoostModule.java` |
  - settings: Boost, Out Of Water
| Atmosphere | VISUALS | A custom sky with stars and an aurora. | 26 | `net/euphoria/client/module/impl/render/AtmosphereModule.java` |
  - settings: Theme, Night Sky Color, Sunset Color, Aurora Color, Aurora Top Color, Sky Shader, Daytime Strength, Shader Brightness, Shader Speed, Shader Stars, Nebula / Aurora Strength, Galaxy Band, Gradient Sky, Keep In Rain, Sun & Moon Glow, Stars, Star Brightness, Milky Way, Milky Way Brightness, Shooting Stars, Aurora, Aurora Brightness, Aurora Speed, Cloud Colors, End Sky, Nether Colors
| Better Sus Chunk | BASE_RAID | Marks chunks no player has been near: areas with overdue natural growth rule themselves out. | 6 | `net/euphoria/client/module/impl/render/BetterSusChunkModule.java` |
  - settings: Simulation Distance, Chunk Color, Sensitivity, Hole Filter, Hole Distance, Custom Flags
| Block Entity Debug | BASE_RAID | Renders every leaked block entity as ESP (always-on Netty capture), plus blocks the server hides but still gives away through chest/crafter events, sounds and light. | 9 | `net/euphoria/client/module/impl/render/BlockEntityDebugModule.java` |
  - settings: Detection, Block Filter, Chat Notifications, Show NBT, Hidden Block Hints, Light Leaks, Tracers, Custom Tracer Color, Tracer Color
| Block ESP | RENDER | Highlights chosen blocks; touching blocks merge into one shape. | 1 | `net/euphoria/client/module/impl/render/BlockEspModule.java` |
  - settings: Tracers
| Block Overlay | VISUALS | A smooth, animated outline and fill on the block you look at. | 13 | `net/euphoria/client/module/impl/render/BlockOverlayModule.java` |
  - settings: Style, Color Mode, Color, Second Color, Flow, Fill Opacity, Width, Glow, Smooth, Smooth Speed, Mining Progress, Face Only, See Through
| Chunk Scanner | BASE_RAID | Marks suspicious chunks with signs of player activity. | 7 | `net/euphoria/client/module/impl/render/ChunkScannerModule.java` |
  - settings: Advanced Scanner, Seed, Sensitivity, Spread Radius, Chunk Color, Tracers, Sound
| Color Grading | VISUALS | Adds color, contrast and a vignette to the world. | 5 | `net/euphoria/client/module/impl/render/ColorGradingModule.java` |
  - settings: Vibrance, Contrast, Brightness, Warmth, Vignette
| Custom Crosshair | VISUALS | Draws a configurable crosshair in place of the vanilla one. | 12 | `net/euphoria/client/module/impl/render/CustomCrosshairModule.java` |
  - settings: Style, Size, Gap, Thickness, Center Dot, Outline, Color, Custom Color, Target Tint, Target Color, Dynamic Gap, Spread
| Custom Fov | VISUALS | Changes your field of view (FOV). | 1 | `net/euphoria/client/module/impl/render/CustomFovModule.java` |
  - settings: FOV
| Custom Glint | VISUALS | Recolours the enchantment glint and changes its speed and pattern size. | 7 | `net/euphoria/client/module/impl/render/CustomGlintModule.java` |
  - settings: Color, Item Color, Separate Armor, Armor Color, Intensity, Speed, Pattern Size
| ESP | RENDER | Highlights players, hostile and passive mobs with outlines, boxes and tracers. | 18 | `net/euphoria/client/module/impl/render/EspModule.java` |
  - settings: Players, Hostile Mobs, Passive Mobs, Ignore Self, Box, Tracers, Custom Tracer Color, Tracer Color, Shape, Range, Max Entities, Player Color, Highlight Friends, Friend Color, Hostile Color, Passive Color, Fill Alpha, Line Width
| Floating Relics | VISUALS | Glowing orbs float around you and leave a trail as they move. | 8 | `net/euphoria/client/module/impl/render/FloatingRelicsModule.java` |
  - settings: Style, Trail Length, Count, Size, Spread, Bounce, Drift, Block Bounce
| Freelook | RENDER | Turns the camera and the player separately. | 5 | `net/euphoria/client/module/impl/render/FreelookModule.java` |
  - settings: Mode, Toggle Perspective, Camera Sensitivity, Arrows Control Opposite, Arrow Speed
| Fullbright | RENDER | Brighten dark areas by overriding the client lightmap gamma. | 1 | `net/euphoria/client/module/impl/render/FullbrightModule.java` |
  - settings: Gamma
| Hand Aura | VISUALS | Adds a glowing outline to your hand and held item. | 8 | `net/euphoria/client/module/impl/render/HandAuraModule.java` |
  - settings: Color, Glow Color, Aura, Reach, Rim, Sheen, Sheen Color, Breathe
| 3D Hand | VISUALS | Shows your own arm holding the item in first person: swords, tools, items and blocks. | 3 | `net/euphoria/client/module/impl/render/HandModelModule.java` |
  - settings: Items, Main Hand, Off Hand
| Hand Pose | VISUALS | Moves, rotates and resizes your first-person hands. | 11 | `net/euphoria/client/module/impl/render/HandsModule.java` |
  - settings: Link Hands, Editing, Glide, Offset X, Offset Y, Offset Z, Pitch, Yaw, Roll, Scale, Reset Hand
| HeadCosmeticModule |  |  | 0 | `net/euphoria/client/module/impl/render/HeadCosmeticModule.java` |
| Hit Particles | VISUALS | Spawns particles where your hits land. | 9 | `net/euphoria/client/module/impl/render/HitParticlesModule.java` |
  - settings: Type, Amount, Spread, Origin, Only Crits, Targets, Color, Custom Color, Dust Size
| Hole ESP | RENDER | Highlights holes, tunnels, and staircases. | 25 | `net/euphoria/client/module/impl/render/HoleEspModule.java` |
  - settings: Detection, Scan Radius, Chunks/Tick, Scan Budget ms, Only Air Blocks, Min Y Offset, Max Y Offset, Min Hole Depth, Min Tunnel Length, Min Tunnel Height, Max Tunnel Height, Min Stair Length, Min Stair Height, Max Stair Height, Fill, Outline, Line Width, 1x1 Line, 1x1 Fill, 3x1 Line, 3x1 Fill, Tunnel Line, Tunnel Fill, Stair Line, Stair Fill
| Item ESP | RENDER | Highlights selected dropped items with model outlines and tracers. | 3 | `net/euphoria/client/module/impl/render/ItemEspModule.java` |
  - settings: Range, Outline, Tracers
| Jump Circles | VISUALS | Draws a fading Euphoria ring where you jump. | 6 | `net/euphoria/client/module/impl/render/JumpCirclesModule.java` |
  - settings: Color, Custom Color, Size, Duration, Logo, Others
| Light Debug | BASE_RAID | Highlights artificial light underground. | 4 | `net/euphoria/client/module/impl/render/LightEspModule.java` |
  - settings: Render Radius, Min Light, Denoise, Color
| Low Health Warning | RENDER | Flashes the screen edges when your health is low. | 9 | `net/euphoria/client/module/impl/render/LowHealthWarningModule.java` |
  - settings: Warn Below, Count Absorption, Pulse, Intensity, Reach, Edge Line, Color, Glow Color, Edge Color
| Motion Blur | VISUALS | Adds motion blur when you turn. | 1 | `net/euphoria/client/module/impl/render/MotionBlurModule.java` |
  - settings: Strength
| Nametags | RENDER | Player nametags with held items, armour, health, ping and distance. | 13 | `net/euphoria/client/module/impl/render/NametagsModule.java` |
  - settings: Ping, Held Items, Seen Items, Armor, Durability, Health, Hide Vanilla, Dropped Items, Range, Max Tags, Scale, Min Scale, Background Alpha
| No Render | RENDER | Hide selected overlays, screen effects and entity renders. | 10 | `net/euphoria/client/module/impl/render/NoRenderModule.java` |
  - settings: Fire Overlay, Totem Animation, Pumpkin & Powder Snow, Nausea & Portal, Blindness & Darkness, Spawner Mob, Falling Blocks, Weather, Lava Fog, Entity Fire
| Pearl Trajectory | RENDER | Predicts where a held pearl lands and previews the flight of thrown pearls. | 11 | `net/euphoria/client/module/impl/render/PearlTrajectoryModule.java` |
  - settings: Predict, Trail, Others' Pearls, Landing, Landing Info, Glow, Gradient, Color, End Color, Hit Color, Line Width
| PharaohHeaddressModule |  |  | 11 | `net/euphoria/client/module/impl/render/PharaohHeaddressModule.java` |
  - settings: Style, Stripes, Broad Collar, Size, Color, Gold Color, Inlay Color, Gem Color, Gem Glow, Glint, On Friends
| Particles | VISUALS | Egyptian particles for totem pops, projectiles and footsteps. | 20 | `net/euphoria/client/module/impl/render/RelicParticlesModule.java` |
  - settings: Totem Pops, Pop Glyph, Pop Burst, Own Pops, Projectiles, Pearls, Arrows, Tridents, Trail Glyph, Trail Density, Footsteps, Step Glyph, Step Density, Size, Lifetime, Limit, Halo, Color, Main Color, Second Color
| Glow ESP | RENDER | Outlines entities through walls with a glow. | 21 | `net/euphoria/client/module/impl/render/ShaderEspModule.java` |
  - settings: Players, Passives, Items, Crystals, Mark Target, Color, Player Color, Friend Color, Passive Color, Item Color, Crystal Color, Target Color, Stroke, Aura, Aura Reach, Fill, Sheen, Sheen Color, Breathe, Distance, Limit
| Spawner Nametags | RENDER | Shows each spawner's mob and activation range over the block. | 2 | `net/euphoria/client/module/impl/render/SpawnerNametagsModule.java` |
  - settings: Range, Activation Radius
| Spawner Notifier | DONUT | Scans chunks for mob spawners and highlights them. | 3 | `net/euphoria/client/module/impl/render/SpawnerNotifierModule.java` |
  - settings: Sound, Render, Color
| Storage ESP | BASE_RAID | Highlights storage blocks and spawners with per-type colours. | 1 | `net/euphoria/client/module/impl/render/StorageEspModule.java` |
  - settings: Tracers
| Sus Chunk Finder | BASE_RAID | Finds chunks with signs of player activity from grown amethyst, kelp, vines, bamboo, cocoa and bee nests. | 7 | `net/euphoria/client/module/impl/render/SusChunkFinderModule.java` |
  - settings: Method, Simulation Distance, Sensitivity, Chunk Color, Tracers, Detect Mined Clusters, Mined Color
| Swing Animation | VISUALS | Changes your first-person swing animation. | 5 | `net/euphoria/client/module/impl/render/SwingAnimationModule.java` |
  - settings: Style, Tempo, Intensity, Offhand Too, Combat Only
| Target ESP | VISUALS | Draws an Egyptian mark on your combat target. | 13 | `net/euphoria/client/module/impl/render/TargetEspModule.java` |
  - settings: Style, Color, Main Color, Second Color, Hit Color, Scale, Tempo, Opacity, Memory, Crosshair Pick, Players Only, Hit Flash, Through Walls
| Time Changer | RENDER | Makes you able to set a custom time. | 1 | `net/euphoria/client/module/impl/render/TimeChangerModule.java` |
  - settings: Time
| Totem Spirit | VISUALS | A glowing ghost rises when a player pops a totem. | 12 | `net/euphoria/client/module/impl/render/TotemSpiritModule.java` |
  - settings: Ka Time, Ascent, Look, Opacity, Ka Pose, Ankh Crest, Ground Seal, Own Pops, Through Walls, Color, Body Color, Aura Color
| Tracers | RENDER | Displays tracer lines to specified entities. | 27 | `net/euphoria/client/module/impl/render/TracersModule.java` |
  - settings: Players, Animals, Water Animals, Monsters, Ambient, Misc, Ignore Self, Ignore Friends, Show Invisible, Style, Target, Stem, Max Distance, Distance Offscreen, Size Offscreen, Blink Offscreen, Blink Offscreen Speed, Distance Colors, Show Friend Colors, Team Colors, Friend Color, Players Color, Animals Color, Water Animals Color, Monsters Color, Ambient Color, Misc Color
| Trajectories | RENDER | Shows where your projectiles will land. | 21 | `net/euphoria/client/module/impl/render/TrajectoriesModule.java` |
  - settings: Aim Preview, Ghost Arc, In Flight, Others' Shots, Range, Bows & Crossbows, Tridents, Throwables, Ender Pearls, Path, Flow, Color, Path Color, Thickness, Halo, Through Walls, Marker, Marker Scale, Target Box, Hit Color, Flight Time
| Waypoints | RENDER | Saved places shown on screen with distance. Entries are \"Name x y z\", optionally ending in nether or end. | 12 | `net/euphoria/client/module/impl/render/WaypointsModule.java` |
  - settings: Death Waypoints, Death Memory, Show In Other Dimension, Show Distance, Max Distance, Hide Within, Scale, Color, Death Color, Waypoints, Add Here Key, Add Here
| CS Knife | VISUALS | Knife skins for your sword and CS-style inspects with a key of your choice (F by default); hold the key to keep the knife spinning. | 12 | `net/euphoria/client/module/impl/render/WeaponInspectModule.java` |
  - settings: Knife Skin, Style, Items, Speed, Knife Size, Show Arm, Deploy Animation, Slash Trail, Trail Length, Blade Sparkle, Sneak Skips Inspect, Inspect Key
| Xray | RENDER | Hide or fade everything but a block whitelist to see ores through terrain. | 2 | `net/euphoria/client/module/impl/render/XrayModule.java` |
  - settings: Opacity, Exposed Only
| Zoom | VISUALS | Hold the key to zoom in. | 5 | `net/euphoria/client/module/impl/render/ZoomModule.java` |
  - settings: Zoom, Smoothness, Scroll, Lower Sensitivity, Cinematic Camera
| 3D Character | VISUALS | Replaces your player model with a 3D character. | 5 | `net/euphoria/client/module/impl/render/character/CharacterModule.java` |
  - settings: On Friends, Detail, Held Items, Character, Open Characters Folder

## corz-evidence-hits: 4 modules/evidence classes
| Module | Category | Description | Settings | Class |
|---|---|---|---:|---|
| IIlilIllIlilIl |  | evidence-hit | 0 | `gg/corz/IIlilIllIlilIl.java` |
| iIlIilIlIllIilIl |  | evidence-hit | 0 | `gg/corz/iIlIilIlIllIilIl.java` |
| IIlilIllIlilIl |  | evidence-hit | 0 | `gg/corz/IIlilIllIlilIl.java` |
| iIlIilIlIllIilIl |  | evidence-hit | 0 | `gg/corz/iIlIilIlIllIilIl.java` |

## opsec26-v1171: 32 classes/files
- Opsec.java
- OpsecClient.java
- PrivacyLogger.java
- command/OpsecCommand.java
- config/JarIntegrityChecker.java
- config/OpsecConfig.java
- config/OpsecConstants.java
- config/SpoofSettings.java
- detection/PacketContext.java
- detection/TrackPackDetector.java
- lang/OpsecLang.java
- lang/OpsecStrings.java
- mixin/MeteorMixinCanceller.java
- mixin/client/ClientPacketListenerMixin.java
- mixin/client/ConnectScreenMixin.java
- mixin/client/ConnectionMixin.java
- mixin/client/MinecraftAccessor.java
- mixin/client/MinecraftMixin.java
- mixin/client/ServerboundChatPacketMixin.java
- mixin/client/TitleScreenMixin.java
- protection/ClientSpoofer.java
- protection/DisclaimerScreen.java
- protection/LangOnlyPackResources.java
- protection/OpsecComponentCodec.java
- protection/OpsecFromPacketAccess.java
- protection/PackStripHandler.java
- protection/PackStripOverlay.java
- protection/ShaderStripTracker.java
- tracking/ModIdResolver.java
- tracking/ModRegistry.java
- util/KeybindDefaults.java
- util/LocalAddressUtil.java

## opsec26-v1174: 73 classes/files
- Opsec.java
- OpsecClient.java
- PrivacyLogger.java
- accounts/Account.java
- accounts/AccountManager.java
- accounts/CrackedAccount.java
- accounts/SessionAccount.java
- command/OpsecCommand.java
- config/AddAccountScreen.java
- config/AddCrackedAccountScreen.java
- config/JarIntegrityChecker.java
- config/OpsecConfig.java
- config/OpsecConfigScreen.java
- config/OpsecConstants.java
- config/OpsecModMenuIntegration.java
- config/SpoofSettings.java
- config/TamperWarningScreen.java
- config/UpdateChecker.java
- config/UpdateScreen.java
- detection/PacketContext.java
- detection/TrackPackDetector.java
- lang/OpsecLang.java
- lang/OpsecStrings.java
- mixin/MeteorMixinCanceller.java
- mixin/client/AbstractChanneledNetworkAddonMixin.java
- mixin/client/ChannelRegistrationMixin.java
- mixin/client/ChatOptionsScreenMixin.java
- mixin/client/ClientBrandRetrieverMixin.java
- mixin/client/ClientCommonPacketListenerImplMixin.java
- mixin/client/ClientConnectionMixin.java
- mixin/client/ClientLanguageAccessor.java
- mixin/client/ClientLanguageMixin.java
- mixin/client/ClientPacketListenerMixin.java
- mixin/client/ComponentSerializationMixin.java
- mixin/client/ConnectScreenMixin.java
- mixin/client/DeprecatedTranslationsInfoMixin.java
- mixin/client/DownloadQueueMixin.java
- mixin/client/DownloadedPackSourceAccessor.java
- mixin/client/DownloadedPackSourceMixin.java
- mixin/client/HttpUtilMixin.java
- mixin/client/JoinMultiplayerScreenMixin.java
- mixin/client/KeyBindingRegistryImplMixin.java
- mixin/client/KeybindContentsMixin.java
- mixin/client/KnownPacksManagerMixin.java
- mixin/client/LegacyDownloadedPackSourceMixin.java
- mixin/client/MinecraftAccessor.java
- mixin/client/MinecraftMixin.java
- mixin/client/PackRepositoryMixin.java
- mixin/client/PackSelectionModelEntryBaseMixin.java
- mixin/client/PackSelectionModelMixin.java
- mixin/client/PacketDecoderMixin.java
- mixin/client/PacketProcessorMixin.java
- mixin/client/PacketUtilsMixin.java
- mixin/client/PayloadTypeRegistryImplMixin.java
- mixin/client/ResourceLoaderBuiltinPackMixin.java
- mixin/client/ServerboundChatPacketMixin.java
- mixin/client/TabNavigationBarMixin.java
- mixin/client/TitleScreenMixin.java
- mixin/client/TranslatableContentsMixin.java
- mixin/client/YggdrasilUserApiServiceMixin.java
- protection/ClientSpoofer.java
- protection/LangOnlyPackResources.java
- protection/OpsecComponentCodec.java
- protection/OpsecFromPacketAccess.java
- protection/PackStripHandler.java
- protection/PackStripOverlay.java
- protection/ResourcePackGuard.java
- protection/ShaderStripTracker.java
- protection/TranslationProtectionHandler.java
- tracking/ModIdResolver.java
- tracking/ModRegistry.java
- util/KeybindDefaults.java
- util/LocalAddressUtil.java

## opsec26-v160: 87 classes/files
- Opsec.java
- OpsecClient.java
- PrivacyLogger.java
- accounts/Account.java
- accounts/AccountCrypto.java
- accounts/AccountManager.java
- accounts/CrackedAccount.java
- accounts/SessionAccount.java
- command/OpsecCommand.java
- config/AddAccountScreen.java
- config/AddCrackedAccountScreen.java
- config/JarIntegrityChecker.java
- config/OpsecConfig.java
- config/OpsecConfigScreen.java
- config/OpsecConstants.java
- config/OpsecModMenuIntegration.java
- config/SpoofSettings.java
- config/TamperWarningScreen.java
- config/UpdateChecker.java
- config/UpdateScreen.java
- detection/PacketContext.java
- detection/TrackPackDetector.java
- hud/OpsecHud.java
- lang/OpsecLang.java
- lang/OpsecStrings.java
- mixin/MeteorMixinCanceller.java
- mixin/client/AbstractChanneledNetworkAddonMixin.java
- mixin/client/ChannelRegistrationMixin.java
- mixin/client/ChatClickGuardMixin.java
- mixin/client/ChatOptionsScreenMixin.java
- mixin/client/ClientBrandRetrieverMixin.java
- mixin/client/ClientCommonPacketListenerImplMixin.java
- mixin/client/ClientConnectionMixin.java
- mixin/client/ClientLanguageAccessor.java
- mixin/client/ClientLanguageMixin.java
- mixin/client/ClientPacketListenerMixin.java
- mixin/client/CommandHistoryMixin.java
- mixin/client/ComponentSerializationMixin.java
- mixin/client/ConnectScreenMixin.java
- mixin/client/CrashReportMixin.java
- mixin/client/DeprecatedTranslationsInfoMixin.java
- mixin/client/DownloadQueueMixin.java
- mixin/client/DownloadedPackSourceAccessor.java
- mixin/client/DownloadedPackSourceMixin.java
- mixin/client/GuiHudMixin.java
- mixin/client/HttpUtilMixin.java
- mixin/client/JoinMultiplayerScreenMixin.java
- mixin/client/KeyBindingRegistryImplMixin.java
- mixin/client/KeybindContentsMixin.java
- mixin/client/KnownPacksManagerMixin.java
- mixin/client/LegacyDownloadedPackSourceMixin.java
- mixin/client/MinecraftAccessor.java
- mixin/client/MinecraftMixin.java
- mixin/client/PackRepositoryMixin.java
- mixin/client/PackSelectionModelEntryBaseMixin.java
- mixin/client/PackSelectionModelMixin.java
- mixin/client/PacketDecoderMixin.java
- mixin/client/PacketProcessorMixin.java
- mixin/client/PacketUtilsMixin.java
- mixin/client/PayloadTypeRegistryImplMixin.java
- mixin/client/ResourceLoaderBuiltinPackMixin.java
- mixin/client/ServerStatusPingerMixin.java
- mixin/client/ServerboundChatPacketMixin.java
- mixin/client/ServerboundClientInformationPacketMixin.java
- mixin/client/TabNavigationBarMixin.java
- mixin/client/TitleScreenMixin.java
- mixin/client/TranslatableContentsMixin.java
- mixin/client/YggdrasilUserApiServiceMixin.java
- net/DpiEvasion.java
- protection/ClientSpoofer.java
- protection/LangOnlyPackResources.java
- protection/OpsecComponentCodec.java
- protection/OpsecFromPacketAccess.java
- protection/PackStripHandler.java
- protection/PackStripOverlay.java
- protection/ResourcePackGuard.java
- protection/ShaderStripTracker.java
- protection/TranslationProtectionHandler.java
- tracking/ModIdResolver.java
- tracking/ModRegistry.java
- util/KeybindDefaults.java
- util/LocalAddressUtil.java
- util/LogExportHandler.java
- util/LogScrubber.java
- util/RandomNameGenerator.java
- util/SkinRandomizer.java
- util/VanillaEnUsLanguage.java

## litematica-key: 131 classes/files
- data/SchematicHolder.java
- event/WorldLoadListener.java
- gui/GuiMaterialList.java
- gui/GuiMaterialListBrowserBase.java
- gui/GuiMaterialListSave.java
- gui/GuiMaterialListSaveBase.java
- gui/GuiPlacementConfiguration.java
- gui/GuiSchematicBrowserBase.java
- gui/GuiSchematicLoad.java
- gui/GuiSchematicLoadedList.java
- gui/GuiSchematicManager.java
- gui/GuiSchematicPlacementsList.java
- gui/GuiSchematicProjectManager.java
- gui/GuiSchematicProjectsBrowser.java
- gui/GuiSchematicSave.java
- gui/GuiSchematicSaveBase.java
- gui/GuiSchematicSaveExported.java
- gui/GuiSchematicSaveImported.java
- gui/GuiSchematicVerifier.java
- gui/widgets/WidgetListLoadedSchematics.java
- gui/widgets/WidgetListMaterialList.java
- gui/widgets/WidgetListPlacementSubRegions.java
- gui/widgets/WidgetListSchematicPlacements.java
- gui/widgets/WidgetListSchematicVerificationResults.java
- gui/widgets/WidgetListSchematicVersions.java
- gui/widgets/WidgetMaterialListBrowser.java
- gui/widgets/WidgetMaterialListEntry.java
- gui/widgets/WidgetPlacementSubRegion.java
- gui/widgets/WidgetSchematicBrowser.java
- gui/widgets/WidgetSchematicEntry.java
- gui/widgets/WidgetSchematicPlacement.java
- gui/widgets/WidgetSchematicProjectBrowser.java
- gui/widgets/WidgetSchematicVerificationResult.java
- gui/widgets/WidgetSchematicVersion.java
- interfaces/ISchematicPickBlockEventListener.java
- interfaces/ISchematicPickBlockEventManager.java
- interfaces/ISchematicPickBlockSlotHandler.java
- interfaces/ISchematicPlacementEventListener.java
- interfaces/ISchematicPlacementEventManager.java
- materials/IMaterialList.java
- materials/MaterialCache.java
- materials/MaterialListAreaAnalyzer.java
- materials/MaterialListBase.java
- materials/MaterialListCustom.java
- materials/MaterialListEntry.java
- materials/MaterialListHudRenderer.java
- materials/MaterialListItemCache.java
- materials/MaterialListJsonExporter.java
- materials/MaterialListPlacement.java
- materials/MaterialListPreview.java
- materials/MaterialListSchematic.java
- materials/MaterialListSorter.java
- materials/MaterialListUtils.java
- materials/json/MaterialListJson.java
- materials/json/MaterialListJsonBase.java
- materials/json/MaterialListJsonCache.java
- materials/json/MaterialListJsonEntry.java
- materials/json/MaterialListJsonOverrides.java
- mixin/easyplace/MixinBlockItem_easyPlace.java
- mixin/easyplace/MixinClientPlayerInteractionManager_easyPlace.java
- mixin/easyplace/MixinMinecraft_easyPlace.java
- mixin/easyplace/MixinServerGamePacketListenerImpl_easyPlace.java
- render/IWorldSchematicRenderer.java
- render/schematic/BlockModelCacheSchematic.java
- render/schematic/BlockModelRendererSchematic.java
- render/schematic/BufferBuilderCache.java
- render/schematic/ByteBufferBuilderCache.java
- render/schematic/ChunkCacheSchematic.java
- render/schematic/ChunkMeshDataSchematic.java
- render/schematic/ChunkRenderDataSchematic.java
- render/schematic/ChunkRenderDispatcherSchematic.java
- render/schematic/ChunkRenderTaskSchematic.java
- render/schematic/ChunkRendererSchematicVbo.java
- render/schematic/FluidModelRendererSchematic.java
- render/schematic/IBlockOutputSchematic.java
- render/schematic/SchematicRenderState.java
- render/schematic/WorldRendererSchematic.java
- scheduler/tasks/TaskCountBlocksPlacement.java
- scheduler/tasks/TaskDeleteBlocksByPlacement.java
- scheduler/tasks/TaskPasteSchematicPerChunkBase.java
- scheduler/tasks/TaskPasteSchematicPerChunkCommand.java
- scheduler/tasks/TaskPasteSchematicPerChunkDirect.java
- scheduler/tasks/TaskPasteSchematicSetblockToMcfunction.java
- scheduler/tasks/TaskSaveSchematic.java
- schematic/LitematicaSchematic.java
- schematic/SchematicMetadata.java
- schematic/SchematicSchema.java
- schematic/SchematicaSchematic.java
- schematic/conversion/SchematicConversionFixers.java
- schematic/conversion/SchematicConversionMaps.java
- schematic/conversion/SchematicConverter.java
- schematic/conversion/SchematicDowngradeConverter.java
- schematic/pickblock/SchematicPickBlockEventHandler.java
- schematic/pickblock/SchematicPickBlockEventResult.java
- schematic/placement/PlacementManagerDaemonExecutor.java
- schematic/placement/PlacementManagerDaemonHandler.java
- schematic/placement/PlacementManagerTask.java
- schematic/placement/PlacementManagerTaskFixer.java
- schematic/placement/PlacementManagerTaskOther.java
- schematic/placement/PlacementManagerTaskRebuild.java
- schematic/placement/PlacementManagerTaskUnload.java
- schematic/placement/SchematicPlacement.java
- schematic/placement/SchematicPlacementEventFlag.java
- schematic/placement/SchematicPlacementEventHandler.java
- schematic/placement/SchematicPlacementManager.java
- schematic/placement/SubRegionPlacement.java
- schematic/placement/TemporaryWorldHolder.java
- schematic/placement/TemporaryWorldManager.java
- schematic/projects/SchematicProject.java
- schematic/projects/SchematicProjectsManager.java
- schematic/projects/SchematicVersion.java
- schematic/transmit/SchematicBuffer.java
- schematic/transmit/SchematicBufferManager.java
- schematic/verifier/SchematicVerifier.java
- util/EasyPlaceProtocol.java
- util/EasyPlaceUtils.java
- util/PlacementDeletionMode.java
- util/PlacementHandler.java
- util/SchematicPlacingUtils.java
- util/SchematicUtils.java
- util/SchematicWorldRefresher.java
- util/WorldPlacingUtils.java
- util/WorldUtils.java
- util/invoker/IWorldUpdateSuppressor.java
- world/ChunkManagerSchematic.java
- world/ChunkSchematic.java
- world/ChunkSchematicState.java
- world/ProtoChunkSchematic.java
- world/SchematicEntityLookup.java
- world/SchematicWorldHandler.java
- world/WorldSchematic.java

## malilib-key: 217 classes/files
- MaLiLibConfigGui.java
- MaLiLibConfigs.java
- MaLiLibInputHandler.java
- compat/mixin/MaLiLibMixinConfigPlugin.java
- config/ConfigManager.java
- config/ConfigType.java
- config/ConfigUtils.java
- config/IConfigBase.java
- config/IConfigBlockState.java
- config/IConfigBlockStateList.java
- config/IConfigBoolean.java
- config/IConfigColor.java
- config/IConfigColorList.java
- config/IConfigDouble.java
- config/IConfigFloat.java
- config/IConfigHandler.java
- config/IConfigHotkey.java
- config/IConfigInteger.java
- config/IConfigLockedList.java
- config/IConfigLockedListEntry.java
- config/IConfigLockedListType.java
- config/IConfigManager.java
- config/IConfigNotifiable.java
- config/IConfigOptionList.java
- config/IConfigOptionListEntry.java
- config/IConfigOptionValues.java
- config/IConfigResettable.java
- config/IConfigSlider.java
- config/IConfigString.java
- config/IConfigStringList.java
- config/IConfigTable.java
- config/IConfigValue.java
- config/gui/ConfigOptionChangeListenerButton.java
- config/gui/ConfigOptionChangeListenerKeybind.java
- config/gui/ConfigOptionChangeListenerTextField.java
- config/gui/ConfigOptionListenerResetConfig.java
- config/gui/ConfigPanelAllHotkeys.java
- config/gui/GuiModConfigs.java
- config/options/BooleanHotkeyGuiWrapper.java
- config/options/ConfigBase.java
- config/options/ConfigBlockState.java
- config/options/ConfigBlockStateList.java
- config/options/ConfigBoolean.java
- config/options/ConfigBooleanHotkeyed.java
- config/options/ConfigColor.java
- config/options/ConfigColorList.java
- config/options/ConfigDouble.java
- config/options/ConfigFloat.java
- config/options/ConfigHotkey.java
- config/options/ConfigInteger.java
- config/options/ConfigLockedList.java
- config/options/ConfigOptionList.java
- config/options/ConfigOptionValues.java
- config/options/ConfigString.java
- config/options/ConfigStringList.java
- config/options/ConfigTypeWrapper.java
- config/options/table/ConfigTable.java
- config/value/BaseOptionListConfigValue.java
- config/value/OptionListConfigValue.java
- event/InputEventHandler.java
- event/RenderEventHandler.java
- gui/ConfigInfoProviderSimple.java
- gui/GuiBase.java
- gui/GuiBlockStateEditor.java
- gui/GuiBlockStateListEdit.java
- gui/GuiColorEditorHSV.java
- gui/GuiColorListEdit.java
- gui/GuiConfigsBase.java
- gui/GuiConfirmAction.java
- gui/GuiDialogBase.java
- gui/GuiDialogSplitBase.java
- gui/GuiKeybindSettings.java
- gui/GuiListBase.java
- gui/GuiLockedListEdit.java
- gui/GuiRenderLayerEditBase.java
- gui/GuiScrollBar.java
- gui/GuiStringListEdit.java
- gui/GuiStringListSelection.java
- gui/GuiTableEdit.java
- gui/GuiTextDualInput.java
- gui/GuiTextDualInputBase.java
- gui/GuiTextDualInputFeedback.java
- gui/GuiTextFieldDouble.java
- gui/GuiTextFieldGeneric.java
- gui/GuiTextFieldInteger.java
- gui/GuiTextFieldMultiLine.java
- gui/GuiTextInput.java
- gui/GuiTextInputBase.java
- gui/GuiTextInputFeedback.java
- gui/GuiTextInputMultiLine.java
- gui/GuiTextInputMultiLineBase.java
- gui/GuiTextInputMultiLineFeedback.java
- gui/GuiTextInputStackedMultiLine.java
- gui/GuiTextInputStackedMultiLineBase.java
- gui/GuiTextInputStackedMultiLineFeedback.java
- gui/button/ConfigButtonBlockStateList.java
- gui/button/ConfigButtonBoolean.java
- gui/button/ConfigButtonColorList.java
- gui/button/ConfigButtonKeybind.java
- gui/button/ConfigButtonLockedList.java
- gui/button/ConfigButtonOptionList.java
- gui/button/ConfigButtonOptionValues.java
- gui/button/ConfigButtonStringList.java
- gui/button/ConfigButtonTable.java
- gui/config/registry/ConfigScreenRegistry.java
- gui/interfaces/IConfigGui.java
- gui/interfaces/IConfigGuiAllTab.java
- gui/interfaces/IConfigInfoProvider.java
- gui/interfaces/IGuiIcon.java
- gui/interfaces/IKeybindConfigGui.java
- gui/widgets/WidgetConfigOption.java
- gui/widgets/WidgetConfigOptionBase.java
- gui/widgets/WidgetKeybindSettings.java
- gui/widgets/WidgetListConfigOptions.java
- gui/widgets/WidgetListConfigOptionsBase.java
- gui/widgets/WidgetSearchBarConfigs.java
- hotkeys/IInputManager.java
- hotkeys/IKeybind.java
- hotkeys/IKeybindManager.java
- hotkeys/IKeybindProvider.java
- hotkeys/IKeyboardInputHandler.java
- hotkeys/IMouseInputHandler.java
- hotkeys/KeyCallbackToggleBooleanConfigWithMessage.java
- hotkeys/KeybindCategory.java
- hotkeys/KeybindMulti.java
- hotkeys/KeybindSettings.java
- interfaces/IGuiRendererInvoker.java
- interfaces/IInventoryOverlayHandler.java
- interfaces/IOnDemandRenderManager.java
- interfaces/IOnDemandRenderState.java
- interfaces/IOnDemandRenderer.java
- interfaces/IRenderDispatcher.java
- interfaces/IRenderer.java
- mixin/gui/IMixinGuiRenderer.java
- mixin/gui/MixinGui.java
- mixin/gui/MixinGuiGraphicsExtractor.java
- mixin/gui/MixinGuiRenderer.java
- mixin/input/IMixinKeyBinding.java
- mixin/network/MixinClientConfigurationPacketListenerImpl.java
- mixin/render/IMixinEntityRenderDispatcher.java
- mixin/render/IMixinGameRenderer.java
- mixin/render/IMixinLevelRenderer.java
- mixin/render/MixinGameRenderer.java
- mixin/render/MixinLevelRenderer.java
- mixin/render/MixinRenderPipelines.java
- mixin/screen/MixinAbstractContainerScreen_renderTooltip.java
- mixin/screen/MixinInventoryScreen.java
- render/GuiContext.java
- render/InventoryOverlay.java
- render/InventoryOverlayContext.java
- render/InventoryOverlayRefresher.java
- render/InventoryOverlayScreen.java
- render/InventoryOverlayType.java
- render/MessageRenderer.java
- render/OnDemandRenderer.java
- render/RenderContext.java
- render/RenderUtils.java
- render/element/MaLiLibBasicRectGuiElement.java
- render/element/MaLiLibGradientRectGuiElement.java
- render/element/MaLiLibHSV1ColorIndicatorGuiElement.java
