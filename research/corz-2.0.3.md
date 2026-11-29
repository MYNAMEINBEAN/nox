# CorzClient 2.0.3 reverse engineering

Artifacts: `~/Downloads/CorzClientCrackedBYM4 (1).jar` sha256 `b76ebaa6fe0529373f37102dcd76de8a9dbc8cc2a5cd3b31fa9593ff8a0ab6c5`, version `2.0.3`, plus older Prism `CorzClientCRACKED.jar` version `2.0.1`. Evidence extracted to `.unlazy/corz-2.0.3/`.

Corz is the go-to DonutSMP client because its center of gravity is not just combat: it is economy automation, base/homesafety, schematic building, passive world intelligence, privacy and polished client presentation. `config-policy.json` exposes 149 modules and the risk model; `corz-module-ids.properties` maps obfuscated classes to real subsystem names.

## Role model

- `PORTABLE`: mostly visual/passive/legit modules; safe to share in configs.
- `ACTOR`: server-visible automation that can move, trade, buy, sell, RTP, log out or otherwise act autonomously.
- `RISKY`: blatant anticheat/ban-risk combat/movement modules.
- `GUARD`: privacy/protection modules configs may enable but never disable.
- `PINNED`: personal/infrastructure settings never imported.

## Full module inventory

| Module | Role | Why / local automation surface |
|---|---|---|
| `ac_alert` | PORTABLE |   |
| `aim_assist` | PORTABLE |  local: Require Mouse Down |
| `anchor_hunter` | ACTOR | Sends /rtp, mines blocks and can log you out by itself.  |
| `anchor_macro` | PORTABLE |   |
| `atmospheric_particles` | PORTABLE |   |
| `auto_aggro_pearl` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's. local: Avoid Walls |
| `auto_area_miner` | ACTOR | Mines an area by itself. local: Corner 1, Corner 2, Drill Name |
| `auto_auction_flipper` | ACTOR | Buys and lists on /ah with the user's money; raw command settings. local: Search Command, Sell Command, Price Keyword, AH Title Word, Confirm Yes Word, Confirm No Word, Confirm Title Word, Next Page Word … |
| `auto_builder` | ACTOR | Buys from /ah, walks, places and breaks blocks, logs off. local: Auto-Buy Key, Mark Restock Bind, Buy Mode, Spending Limit Per Item, Spending Limit Per Buy, Max Price Per Item, Max Price Jump x, Prefer Stacks … |
| `auto_cart` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `auto_clicker` | PORTABLE |   |
| `auto_elytra_finder` | ACTOR | Flies the End and buys rockets and shulkers from /ah. local: Firework Minimum Count, Auto Store Elytra |
| `auto_elytra_pilot` | ACTOR | Flies to your coordinates, buys rockets and XP bottles from /ah and logs off by itself. local: Destination |
| `auto_hit_crystal` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `auto_hotbar` | PORTABLE |   |
| `auto_inventory_totem` | PORTABLE |   |
| `auto_jump_reset` | PORTABLE |   |
| `auto_mine` | ACTOR | Walks forward and breaks blocks by itself.  |
| `auto_pot` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `auto_promo` | ACTOR | Sends /msg after kills. local: Message |
| `auto_sell` | ACTOR | Runs /sell and moves items into the sell menu. local: Mode, Items |
| `auto_sell_chest` | ACTOR | Opens the chest you look at, takes its items and runs /sell by itself.  |
| `auto_shield_breaker` | PORTABLE |  local: Require Attack Key, Require Weapon |
| `auto_spear` | PORTABLE |   |
| `auto_tool` | PORTABLE |   |
| `auto_totem` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `auto_tpa_here` | ACTOR | Sends /tpahere to players and /home by itself. local: Home Name, Skip Players, Ignore Friends |
| `auto_trap` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `auto_walk` | PORTABLE |   |
| `auto_xp` | PORTABLE |   |
| `back_track` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `blink` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `block_esp` | PORTABLE |   |
| `block_highlight` | PORTABLE |   |
| `block_overlay` | PORTABLE |   |
| `bloodhound` | ACTOR | Hunt mode sends /rtp and flies by itself. local: Fly To Best, RTP Region |
| `boat_fly` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `bone_dropper` | ACTOR | Drops bone pages and fills /order by itself. local: Mode |
| `capes` | PORTABLE |   |
| `chunk_finder` | PORTABLE |   |
| `chunk_finder_v2` | PORTABLE |   |
| `client_sounds` | PORTABLE |   |
| `configs` | PINNED | Autosave would upload the imported config to the user's account. local: Autosave, Configs |
| `corz_radio` | PORTABLE | Tuned station text is personal. local: Stations |
| `crazy_visuals` | PORTABLE |   |
| `creamy_keys` | PORTABLE |   |
| `criticals` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `crystal_aura` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's. local: Anti Suicide, Stop On Loot |
| `crystal_optimizer` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `crystal_pvp_bot` | ACTOR | Fights and moves by itself.  |
| `custom_crosshair` | PORTABLE |   |
| `custom_flame` | PORTABLE |   |
| `custom_skin` | PORTABLE |   |
| `custom_sky` | PORTABLE |   |
| `custom_world` | PORTABLE |   |
| `deep_player_finder` | PORTABLE |   |
| `fake_coordinates` | GUARD | Privacy guard like name_protect: a config may turn it on, never off.  |
| `fake_lag` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `fake_pay` | PINNED | OFF turns a habitual fake /pay into a real payment; ON fakes real payments. local: Message |
| `fake_player` | PORTABLE |   |
| `fake_stats` | PINNED | Deception display with personal values. local: Money, Shards, Kills, Deaths, Playtime |
| `fast_place` | PORTABLE |  local: Anticheat Safe |
| `fastbreak` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `fire_fly` | PORTABLE |   |
| `flight` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `fov_slider` | PORTABLE |   |
| `freecam` | PORTABLE |   |
| `freelook` | PORTABLE |   |
| `friends` | PINNED | OFF makes combat modules target friends. local: Friends |
| `fullbright` | PORTABLE |   |
| `gambling_rigger` | ACTOR | Moves items out of gamble containers.  |
| `gui_settings` | PINNED | A foreign ClickGUI key can lock the user out.  |
| `hand_customer` | PORTABLE |   |
| `hand_shader` | PORTABLE |   |
| `heat_color` | PORTABLE |   |
| `hit_boxes` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `hit_select` | PORTABLE |   |
| `hit_swap` | PORTABLE |   |
| `hole_esp` | PORTABLE |   |
| `inventory_cleaner` | ACTOR | Throws items on the ground by itself (SlotActionType.THROW); a shared config may only switch it off and never changes what it throws. local: Blacklisted |
| `jump_circles` | PORTABLE |   |
| `keep_sprint` | PORTABLE |   |
| `key_pearl` | PORTABLE |   |
| `knockback_delay` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `license` | PINNED | Infrastructure.  |
| `loot_esp` | PORTABLE |   |
| `mace_bomber` | PORTABLE |   |
| `mace_pvp_bot` | ACTOR | Fights and flies by itself. local: Focus Player |
| `middle_click_friend` | PORTABLE |   |
| `mob_esp` | PORTABLE |   |
| `motion_blur` | PORTABLE |   |
| `name_protect` | GUARD | A config may turn it on, never off. local: Alias, Hide Others, Hide Friends |
| `name_tags` | PORTABLE |   |
| `netherite_finder` | PORTABLE |   |
| `no_explosions` | PORTABLE |   |
| `no_farm_lag` | PORTABLE |   |
| `no_flame` | PORTABLE |   |
| `notifications` | PORTABLE |   |
| `obsidian_optimizer` | PORTABLE |   |
| `panic` | PINNED | The kill switch stays the user's.  |
| `particles` | PORTABLE |   |
| `pearl_catch` | PORTABLE |   |
| `pearl_catch_assist` | PORTABLE |   |
| `pearl_prediction` | PORTABLE |   |
| `perfect_wind_charge` | PORTABLE |   |
| `player_esp` | PORTABLE |   |
| `potion_refill` | PORTABLE |   |
| `reach` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `realistic_water` | PORTABLE |   |
| `region_map` | PORTABLE |   |
| `relog` | ACTOR | Disconnects you and joins the server again by itself.  |
| `rtp_base_alert` | ACTOR | Sends /rtp and /tpahere and disconnects by itself. local: TPAHere Names, TPAHere, Anti Death, Health, Stop On Player |
| `safe_anchor` | PORTABLE |  local: Loot Safety |
| `scaffold` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's. local: Require Sneak |
| `seed_analyzer` | PORTABLE |   |
| `self_destruct` | PINNED | A keybind wipes the client and deletes the jar. local: Scrub Log Traces, Delete Jar On Exit |
| `show_hud` | PORTABLE |   |
| `silent_aim` | PORTABLE |   |
| `silent_home` | ACTOR | Sends /sethome, /delhome, /rtp and /home by itself. local: Home Name |
| `skin_protect` | GUARD | A config may turn it on, never off.  |
| `smp_pvp_bot` | ACTOR | Will fight and move by itself.  |
| `spawner_finder` | PORTABLE |   |
| `spawner_protect` | PINNED | OFF removes AFK protection; ON panic-mines spawners and logs off. local: Detect Range, Ignore Friends, Max Mine Time, Logoff Message |
| `special_item_buyer` | ACTOR | Buys shard tools on /ah with the user's money; raw command settings. local: Drill, Sell Wand, Shard Axe, Shard Shovel, Mode, Max Price, Min Time Left, Max AH Pages … |
| `speed_hack` | RISKY | Ban-risk module (ModuleMeta.BLATANT): turning it on is the user's own decision, never a shared config's.  |
| `spotify_hud` | PORTABLE |   |
| `sprint` | PORTABLE |   |
| `staff_list` | PORTABLE |   |
| `storage_esp` | PORTABLE |   |
| `sus_chunk_finder` | PORTABLE | The server seed is private. local: Seed |
| `sus_chunk_finder_v2` | PORTABLE |   |
| `sword_inspect` | PORTABLE |   |
| `sword_pvp_bot` | ACTOR | Fights and moves by itself.  |
| `target_esp` | PORTABLE |   |
| `theme_customizer` | PINNED | Infrastructure; its settings travel in content.theme. local: Theme Season, Season Toast Year, Christmas Gifts |
| `time_changer` | PORTABLE |   |
| `totem_counter` | PORTABLE |   |
| `trails` | PORTABLE |   |
| `tree_farmer` | ACTOR | Plants, bonemeals, chops and sells with the user's own items and sell wand; Restock buys on /ah with the user's money. local: Speed, Bonemeal, Chop, Shard Axe Only, Sell, Stop When Out, Restock, Restock Below … |
| `trident_assist` | PORTABLE |   |
| `trigger_bot` | RISKY | Attacks whatever is under the crosshair by itself; a shared config may only switch it off. local: Require Mouse Down |
| `uhc_pvp_bot` | ACTOR | Will fight and move by itself. local: Allies, Arena Center |
| `villager_trade_bot` | ACTOR | Walks, trades, deposits and drops outputs by itself. local: Automation Mode, Profession, Action, Output, Enchantment, Enchant Level, Item, Max Emerald Cost … |
| `w_tap` | PORTABLE |   |
| `wandering_trader_finder` | PORTABLE |   |
| `waypoints` | PORTABLE | Waypoint names are personal text. local: Name |
| `weather_changer` | PORTABLE |   |
| `weather_notifier` | PORTABLE |   |
| `zoom` | PORTABLE |   |

## High-value DonutSMP module settings

### `auto_builder` — ACTOR
Why sensitive: Buys from /ah, walks, places and breaks blocks, logs off.

Local/action settings:
- Auto-Buy Key
- Mark Restock Bind
- Buy Mode
- Spending Limit Per Item
- Spending Limit Per Buy
- Max Price Per Item
- Max Price Jump x
- Prefer Stacks
- Stack Price Tolerance %
- Max Overbuy
- Max Total Spend
- Price Is Per
- Buy Temp Dirt
- AH Search By
- AH Title Word
- Price Keyword
- Confirm Yes Word
- Confirm No Word
- Confirm Title Word
- Next Page Word
- Already-Bought Word
- Team Code
- Teammates
- Logoff Message
- Stop On Staff Nearby
- Staff Detect Range
- Logoff Delay
- Mine Out Schematic
- Rotation
- Mirror
- Restock When Empty
- Restock Walk Distance
- Restock Temp Dirt
- Stockpile In Chests
- Movement Test
- AutoBuilder Test

Portable/display settings:
- Show Preview
- Textured Preview
- Preview Mode
- Preview Range
- Ghost Fill
- Render Correct
- Render Missing
- Render Incorrect
- Show Build Box
- Show Origin Marker
- Preview Preset
- Litematica Translucent Blocks
- Outline Strength
- Interior Clarity
- Interior Fade Radius
- Missing Through Walls
- Missing Opacity
- Wrong Block Opacity
- Wrong State Opacity
- Occluded Opacity
- Outlines
- Outline Width
- Layer Mode
- Rebuild Budget
- Show Restock Containers
- Show Restock Labels
- Restock Render Distance
- Restock Outline Alpha
- Restock Label Scale
- Show Team Overlay
- Join Alerts
- Alert Volume
- Buy Notifications

### `auto_sell` — ACTOR
Why sensitive: Runs /sell and moves items into the sell menu.

Local/action settings:
- Mode
- Items

Portable/display settings:
- Notifications

### `auto_sell_chest` — ACTOR
Why sensitive: Opens the chest you look at, takes its items and runs /sell by itself.

### `auto_auction_flipper` — ACTOR
Why sensitive: Buys and lists on /ah with the user's money; raw command settings.

Local/action settings:
- Search Command
- Sell Command
- Price Keyword
- AH Title Word
- Confirm Yes Word
- Confirm No Word
- Confirm Title Word
- Next Page Word
- Already-Bought Word
- Listed Word
- List-Fail Word
- Items to Flip
- Auto-Pick Items
- Mode
- Min Profit / Item
- Min Return %
- Sales Tax %
- Resell %
- Max Unit Price
- Max Total Spend
- Reference %
- Min Listings
- Price Is Per
- Max Flips / Sweep
- Sell Confirm Slot
- Search By

Portable/display settings:
- Notifications

### `special_item_buyer` — ACTOR
Why sensitive: Buys shard tools on /ah with the user's money; raw command settings.

Local/action settings:
- Drill
- Sell Wand
- Shard Axe
- Shard Shovel
- Mode
- Max Price
- Min Time Left
- Max AH Pages
- Click Spacing
- Max Total Spend
- Drill Search
- Sell Wand Search
- Shard Axe Search
- Shard Shovel Search
- AH Title Word
- Price Keyword
- Self Destruct Word
- Next Page Word
- Confirm Yes Word
- Confirm Title Word
- Dialog Title Word
- Already-Bought Word
- No Money Word

Portable/display settings:
- Notifications

### `villager_trade_bot` — ACTOR
Why sensitive: Walks, trades, deposits and drops outputs by itself.

Local/action settings:
- Automation Mode
- Profession
- Action
- Output
- Enchantment
- Enchant Level
- Item
- Max Emerald Cost
- Target Amount
- Priority
- Auto Drop Output
- Auto Acquire Emeralds
- Emerald Source
- Sell Item
- Emerald Reserve
- Auto Withdraw Materials
- Auto Deposit Outputs
- Storage Role
- Add Looked-At Trade
- Mark Storage
- Clear Added Targets/Storage

Portable/display settings:
- Debug Logging
- Status Overlay
- Villager ESP

### `tree_farmer` — ACTOR
Why sensitive: Plants, bonemeals, chops and sells with the user's own items and sell wand; Restock buys on /ah with the user's money.

Local/action settings:
- Speed
- Bonemeal
- Chop
- Shard Axe Only
- Sell
- Stop When Out
- Restock
- Restock Below
- Stacks To Buy
- Max Sapling Price
- Max Bone Meal Price
- Max Restock Spend

Portable/display settings:
- Chat Feedback

### `auto_elytra_pilot` — ACTOR
Why sensitive: Flies to your coordinates, buys rockets and XP bottles from /ah and logs off by itself.

Local/action settings:
- Destination

Portable/display settings:
- Status Card
- Notifications

### `auto_elytra_finder` — ACTOR
Why sensitive: Flies the End and buys rockets and shulkers from /ah.

Local/action settings:
- Firework Minimum Count
- Auto Store Elytra

Portable/display settings:
- Notifications
- Status Card
- Debug Rendering

### `silent_home` — ACTOR
Why sensitive: Sends /sethome, /delhome, /rtp and /home by itself.

Local/action settings:
- Home Name

### `rtp_base_alert` — ACTOR
Why sensitive: Sends /rtp and /tpahere and disconnects by itself.

Local/action settings:
- TPAHere Names
- TPAHere
- Anti Death
- Health
- Stop On Player

### `bloodhound` — ACTOR
Why sensitive: Hunt mode sends /rtp and flies by itself.

Local/action settings:
- Fly To Best
- RTP Region

Portable/display settings:
- Alerts
- Show Pins
- Show Tracers
- Status Card

### `chunk_finder` — PORTABLE

### `chunk_finder_v2` — PORTABLE

### `sus_chunk_finder` — PORTABLE
Why sensitive: The server seed is private.

Local/action settings:
- Seed

### `sus_chunk_finder_v2` — PORTABLE

### `seed_analyzer` — PORTABLE

### `netherite_finder` — PORTABLE

### `spawner_finder` — PORTABLE

Portable/display settings:
- Scan Budget

### `wandering_trader_finder` — PORTABLE

Portable/display settings:
- Auto Waypoint

### `deep_player_finder` — PORTABLE

### `auto_xp` — PORTABLE

Portable/display settings:
- Bind Mode
- Throw Delay

### `auto_mine` — ACTOR
Why sensitive: Walks forward and breaks blocks by itself.

### `potion_refill` — PORTABLE

### `inventory_cleaner` — ACTOR
Why sensitive: Throws items on the ground by itself (SlotActionType.THROW); a shared config may only switch it off and never changes what it throws.

Local/action settings:
- Blacklisted

### `auto_inventory_totem` — PORTABLE

### `trigger_bot` — RISKY
Why sensitive: Attacks whatever is under the crosshair by itself; a shared config may only switch it off.

Local/action settings:
- Require Mouse Down

### `mace_bomber` — PORTABLE

### `hit_swap` — PORTABLE

### `w_tap` — PORTABLE

### `pearl_prediction` — PORTABLE

Portable/display settings:
- Throw Preview

### `trident_assist` — PORTABLE

### `fake_coordinates` — GUARD
Why sensitive: Privacy guard like name_protect: a config may turn it on, never off.

### `fake_stats` — PINNED
Why sensitive: Deception display with personal values.

Local/action settings:
- Money
- Shards
- Kills
- Deaths
- Playtime

### `name_protect` — GUARD
Why sensitive: A config may turn it on, never off.

Local/action settings:
- Alias
- Hide Others
- Hide Friends

### `skin_protect` — GUARD
Why sensitive: A config may turn it on, never off.

### `staff_list` — PORTABLE

### `waypoints` — PORTABLE
Why sensitive: Waypoint names are personal text.

Local/action settings:
- Name

### `region_map` — PORTABLE

### `storage_esp` — PORTABLE

### `theme_customizer` — PINNED
Why sensitive: Infrastructure; its settings travel in content.theme.

Local/action settings:
- Theme Season
- Season Toast Year
- Christmas Gifts

### `show_hud` — PORTABLE

Portable/display settings:
- Server Info
- Keybinds Card

## Reverse-engineering conclusions for NOX

1. Corz is best-in-class for DonutSMP because it treats the server as an economy/automation game, not only as a PvP client.
2. The strongest differentiators are workflows, not isolated toggles: build missions with restock/AH integration; sell chests and auction flips; silent home/rtp escape routing; chunk/seed evidence; staff/privacy guards.
3. Corz uses explicit risk roles. NOX should copy that design distinction: passive portable features can be defaults, actor automation needs careful pacing, risky blatant combat stays opt-in.
4. The 2.0.3 M4 artifact confirms far more DonutSMP breadth than the older Corz digest suggested. The old conclusion "mostly builder/troll" is obsolete.
5. NOX should merge workflows, not clone 149 modules. A curated implementation should focus on economy, building, intelligence, travel safety, and selected combat tech.
