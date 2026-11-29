# Prestige 0.1.0 reverse engineering
Artifacts: `~/Downloads/clients/prestige-0.1.0.jar` sha256 `065ff3e4eea5ef8f79523e33b91f8305fd5a79ede10d47dbeb065eeb5a59efe5`, `OpenPrestige-main.zip` sha256 `05385c697a9294fa4ed022112327ad00a3a2e555a1398c582bf83d89d7f1a0de`, `prestige-0.1.0-linux-x86_64.zip` sha256 `b04392438036b883ef158344389bd84eb5231d437b05bd2fe69b7c8452990e74`.
Important structural finding: Prestige 0.1.0 is a Fabric 1.21.11 client using a native injector/ImGui layer. Java module registration is hidden behind `Native.registerModules`, but `src/main/resources/prestige_ui/manifest_live.json` contains all 121 modules and their settings. Source is at `.unlazy/prestige-0.1.0/openprestige/`.
Module count: 121. Categories: Combat/Mace/Spear/Movement/Visual/Misc.

## Full module inventory

| Category | Module | Description |
|---|---|---|
| Combat | Aim Assist | Aims at targets |
| Visual | Ambience | Changes the ambience of the game |
| Combat | Anchor Exploder | Automatically explodes respawn anchors for you |
| Combat | Anchor Macro | Explodes and places anchors automatically |
| Combat | Anchor Pearl Catch | Pre-places and detonates a respawn anchor where enemy pearls land |
| Combat | Anchor Placer | Automatically places respawn anchors for you |
| Visual | Animations | Renders custom smooth swing animations |
| Combat | Anti Action | Prevents certain bad actions from interrupting your pvp |
| Combat | Anti Bot | Removes bots from the game |
| Visual | Anti Resource Pack | Prevents servers from forcing a resource pack |
| Misc | AntiTrap | Hides entities commonly used to bait trap-TPAs (armor stands, minecarts, etc). |
| Combat | Anti Web | Escapes cobwebs automatically: waters the web away and scoops it back up |
| Combat | Auto Anchor | Full auto-anchor: places, covers, charges, and detonates with human-like delays |
| Misc | Auto Armor | Automatically equips the best armor from your inventory |
| Combat | Auto Cart | Automatically places minecarts at your feet for cart-mode combat |
| Misc | Auto Clicker | Automatically clicks your mouse |
| Combat | Auto Crystal | Automatically places and explodes crystals |
| Combat | Auto Drain | Automatically collects water/lava with a bucket |
| Combat | Auto Elytra | Automatically puts on an elytra (and rockets) |
| Combat | Auto Hit Crystal | Automatically hit crystals and attempts to d-tap them by syncing with enemy damage ticks |
| Movement | Auto Jump Reset | Automatically jumps when taking knockback to reduce knockback |
| Misc | Auto Loot | Helps with looting items from the ground |
| Mace | Auto Mace | Swaps the mace in your hand with a different item |
| Combat | Auto Obby Crystal | Full auto-crystal with real damage predictions, silent aim, and safe break modes |
| Mace | Auto Pearl Catch | Automatically throws a pearl and a windcharge up in the sky |
| Misc | Auto Pickaxe | Automatically switches to a pickaxe in your hotbar when mining the block below you |
| Misc | Auto Pot | Automatically pots for you |
| Mace | Auto Re Mace | Automatically re-maces someone after you mace them using elytra mace |
| Combat | Auto Safe Cart | Automatically covers threatening minecarts with blocks |
| Combat | Auto Shield | Automatically blocks with your shield in combat |
| Combat | Auto Shield Breaker | Automatically breaks shields by silently attacking them |
| Movement | Auto Short Pearl | Basically anti knockback |
| Misc | Auto Text | Automatically sends a chat message |
| Misc | Auto Tool | Automatically swaps to the best tool possible |
| Combat | Auto Totem | Automatically re-totems when popped |
| Combat | Backtrack | Backtracks packets for the target entity |
| Mace | Breach Swap | Automatically swaps to a breach mace when hitting someone |
| Combat | Cart Aura | Automatically attacks minecarts near you with human-like delays |
| Combat | Cart Pearl Catch | Detonates a minecart where enemy pearls land |
| Misc | Cart Refill | Auto-tops-up a chosen hotbar slot with TNT minecarts |
| Misc | Cart Stealer | Automatically pulls minecarts out of shulkers |
| Misc | Chest Stealer | Steals items out of chests |
| Combat | Cobweb Placer | Places cobwebs on the block your looking at |
| Misc | Criticals | Turns hits into critical hits |
| Misc | Crystal Optimizer | Does not wait for server-side confirmation when breaking crystals |
| Mace | Diagonal Pearl Catch | Catches a diagonally-thrown pearl and follows up with a wind charge |
| Combat | Double Anchor | Automatically places another anchor (in the air) after anchoring |
| Visual | ESP | Renders various things through walls |
| Mace | Elytra Wind Charge | Goes on elytra and windcharges underneath you when you approach the ground to go up rapidly. |
| Misc | Enemy Faker | Fakes your enemy |
| Spear | Extended Reach | Increases reach by attribute swapping to spear |
| Movement | Fake Lag | Lags your packets to make it seem like you are lagging |
| Movement | Fast Bridge | Automatically sneaks on block edges |
| Misc | Fast EXP | Spams EXP bottles |
| Mace | Fast Pearl Catch | Pearl and wind charge back-to-back with no swap between the throws |
| Misc | Fast Place | Allows you to place blocks faster |
| Visual | Free Look | Allows you to look around without rotating |
| Movement | Freecam | Allows you to move your camera around without actually moving your player |
| Misc | Friends | Manages what to do with friends |
| Combat | Ghost Place | Right-clicks blocks behind enemies instead of interacting with them |
| Visual | Health Indicators | Shows health on players |
| Visual | Hit Effect | Draws particles when hitting entities |
| Combat | Hit Fix | Fixes bad hits |
| Combat | Hit Flick | Flicks the camera off-target around each hit to obscure aim |
| Combat | Hitboxes | Expands entity hitboxes |
| Visual | Hud Editor | Opens the Hud Editor |
| Combat | Instant Crossbow | Instantly swaps to a crossbow (even from your inventory) and auto-restores your slot |
| Spear | Instant Lunge | Instantly lunges with the spear without needing to swap or click |
| Combat | Instant Shield | One keybind to swap to a shield (even from your inventory), press again to swap back |
| Visual | Item ESP | Highlights dropped items through walls |
| Visual | Jump Circles | Draws circles when players jump |
| Combat | Keep Sprint | Re-presses sprint after attacking to avoid losing the server-side sprint state |
| Misc | Key Pearl | Swaps to pearl, throws it and then swaps back whenever enabled |
| Mace | Key Wind Charge | Throws a windcharge upon enabling |
| Combat | Kill Aura | Automatically attacks entities within range |
| Mace | Mace Pot | Throws speed and strength pots from your inventory when needed |
| Mace | Mace Prediction | Shows your opponents reach and predicts their falling/flying path when macing |
| Misc | Middle Click Friend | Adds friends when middle clicking on them |
| Misc | Name Hider | Attempts to replace your name in chat and F5 |
| Visual | Name Tags | Renders a name tag above players |
| Visual | No Bounce | Removes the bobbing animation in your hotbar when using any form of crystal modules |
| Movement | No Jump Delay | Removes the delay between jumps |
| Combat | No Miss Delay | Removes the sword delay after missing |
| Visual | Ore Simulation | Simulates ore veins by using the seed for xray |
| Movement | Parkour | Automatically jumps at the edges of blocks. |
| Combat | Pearl Follow | Auto-chases enemy pearls by matching where theirs is about to land |
| Visual | Pearl Trajectory | Shows pearl paths and landing positions |
| Mace | Pearl Wind Charge | Throws a pearl and instantly windcharge when the pearl lands |
| Misc | Potion Refill | Refills your hotbar with splash potions |
| Combat | Predict Double Hand | Predicts when you will pop and mainhand totems for you |
| Misc | Reach | Increases your reach |
| Misc | Refill | Tops off hotbar stacks from the rest of your inventory |
| Visual | Render Optimizer | Removes certain visuals from your screen |
| Misc | Right Clicker | Automatically right clicks for you |
| Combat | Safe Anchor | Prevents anchors from dealing damage to you |
| Misc | Self Destruct | Destructs the client to hopefully prevent detection when screenshared |
| Mace | Shield Drain | Repeatedly hits a target's shield to drain its durability during mace combat |
| Visual | Shield Renderer | Modifies the look of your and other peoples shields |
| Movement | Short Pearl | Throws a pearl at your feet |
| Mace | Short Wind Charge | Throws a wind charge at your feet |
| Combat | Silent Aim | Redirects missed hits to hit ones |
| Spear | Spear Damage Indicator | Shows how much damage you have accumulated for the spear |
| Spear | Spear Mace Double Tap | Double taps people with a spear then mace combination |
| Movement | Sprint | Automatically sprints for you |
| Visual | Storage ESP | Highlights storage blocks through walls |
| Misc | Streamer Mode | Hides everyones names on your screen |
| Combat | Swap Hit | Briefly swaps to a sword to hit, then swaps back to your previous slot |
| Visual | Target Renderer | Highlights your target during combat |
| Misc | Teams | Prevents you from attacking teammates in certain game modes |
| Visual | Totem Animation | Increases the speed of totem animations |
| Combat | Totem Hit | More knockback when hitting players with totems |
| Visual | Trails | Leaves a trail behind players |
| Visual | Trajectories | Shows trajectories of certain items |
| Combat | Triggerbot | Attacks entities when looking at them |
| Visual | Two DESP | Draws 2D boxes around players |
| Movement | Velocity | Reduces knockback you take |
| Movement | W Tap | Releases W and holds it again to reset server-side sprinting for more knockback |
| Visual | Weather | Renders custom weather effects |
| Mace | Wind Charge Aura | Automatically hits wind charges around you |
| Visual | XRay | See ores and valuables through walls |
| Combat | Xbow Cart | Places a minecart and detonates it with a charged crossbow |

## High-value implementation notes for NOX/DonutSMP

### Aim Assist (dev.zprestige.prestige.module.combat.AimAssist)
Aims at targets

| Setting | Default | Details |
|---|---|---|
| Mode | Players | Aims at players or end crystals. options=[Players,Crystals] |
| Target | Closest | Closest = nearest; Crosshair = smallest angle to aim; Lowest HP/Armor = weakest player. options=[Closest,Crosshair,Lowest HP,Lowest Armor] |
| Fov | 90.0 | Considers targets within this view angle (degrees). 360 = full sphere, allowing flicks behind you. min=0.1; max=360.0 |
| Range | 5.0 | Considers targets within this distance (blocks). min=0.0; max=10.0 |
| Sticky Targeting | true | Keeps the current target until it dies or leaves range.  |
| Through Walls | false | Allows targets hidden behind blocks.  |
| Only On Rotate | true | Assists only while you are moving the mouse.  |
| Stop On Block Break | true | Pauses while you are mining a block.  |
| Weapon Only | false | Assists only while holding a sword or axe.  |
| Crystal Only | false | Assists only while holding an end crystal.  |
| Require Left Click | false | Assists only while left click is held.  |
| Require Right Click | false | Assists only while right click is held.  |
| Reaction Delay | 0.0 | Waits this long after acquiring a target before aiming (ms). min=0.0; max=500.0 |
| Speed | 50.0 | Sets how fast the aim pulls to the target. Higher = snappier. min=0.1; max=100.0 |
| Randomness | 70.0 | Adds per-frame jitter so the aim never moves dead straight. min=0.1; max=100.0 |
| Smoothen | false | Replaces speed-based aim with a smoothness curve; glides instead of snapping.  |
| Smoothness | 75.0 | Sets how buttery the glide is. 100 = very slow drift. min=0.0; max=100.0 |
| Predict Movement | true | Leads moving players by their velocity.  |
| Predict Multiply | 1.0 | Multiplies the lead. 1 = exact velocity; higher offsets ping (x). min=1.0; max=4.0 |
| Vertical Only | false | Corrects pitch only for crystals; yaw stays yours.  |
| Stop On Hitbox | true | Freezes correction once your crosshair is on the hitbox.  |

### Triggerbot (dev.zprestige.prestige.module.combat.Triggerbot)
Attacks entities when looking at them

| Setting | Default | Details |
|---|---|---|
| Targets |  | Attacks players, crystals, or anything. options=[Any,Players,Crystals]; selected=[false,true,true]; indexByOption={Any=0, Players=1, Crystals=2} |
| Sticky Target | false | Locks the first player hit until they die or leave range.  |
| Sticky Range | 5.0 | Distance at which a locked sticky target is released. Was hardcoded 5.0 — expose it so users can tighten (kite-heavy fights, avoid re-lock over a wall) or loosen (long-reach setups). Range 3–8: 3 is roughly a sword swing, 8 covers a mace / spear-reach extension. min=3.0; max=8.0 |
| Sword Settings |  | Toggles sword rules: weapon only, crit timing, invisibles, crit only. options=[Weapon Only,Criticals Timing,Attack Invisibles,Crit Only]; selected=[true,true,false,false]; indexByOption={Attack Invisibles=2, Crit Only=3, Criticals Timing=1, Weapon Only=0} |
| Crystal Settings |  | Toggles crystal rules: crystal only, on-ground only, pause on kill. options=[Crystal Only,On Ground Only,Pause On Kill]; selected=[true,true,true]; indexByOption={On Ground Only=1, Crystal Only=0, Pause On Kill=2} |
| Require Left Click | false | Fires only while left click is held.  |
| Pause In Screen | true | Pauses while a screen is open.  |
| Ignore Friends | true | Skips players on your Socials friend list. Off = Triggerbot will happily attack friends whose name matches your list (previous behavior — no socials guard existed).  |
| Debug Targets | false | When a crosshair entity is rejected, prints its class + which gate failed to chat (rate-limited per entity).  |
| Delay | 0.0 | Waits a random time in this range after seeing the target (ms). min=0.0; max=500.0; low=0.0; high=0.0; rolled=0.0 |
| Cooldown | 80.0 | Fires within this attack-cooldown window (%). 80–100 is the default. min=0.0; max=100.0; low=80.0; high=100.0; rolled=80.0 |
| TPS Sync | true | Raises the cooldown threshold on laggy servers to avoid double swings.  |
| Miss Chance | 0.0 | Percentage chance for a fireable player acquisition to be missed. A missed player is not retried until the crosshair leaves or switches target, or Require Left Click is released. Crystals are never missed. 5–15% is a plausible human miss rate. min=0.0; max=25.0 |
| Custom Cooldown | 100.0 | Millisecond gate that replaces the vanilla attack-cooldown check when Weapon Only is OFF. Before this, holding a shovel / totem / bow / fist against a player let Triggerbot fire every tick because the cooldown branch was gated on `weapon`. Rolls a random ms threshold in this window per fire (jitter matches AutoShieldBreaker's breakCooldown pattern — a fixed threshold is trivially fingerprintable). Crystals bypass this gate entirely. min=0.0; max=1000.0; low=100.0; high=200.0; rolled=100.0 |

### Auto Totem (dev.zprestige.prestige.module.combat.AutoTotem)
Automatically re-totems when popped

| Setting | Default | Details |
|---|---|---|
| Mode | Crystal | Crystal runs the full inventory routine; SMP swaps at low health. options=[Crystal,SMP] |
| Delay | 30.0 | Waits a random time in this range between actions (ms). min=0.0; max=500.0; low=30.0; high=50.0; rolled=30.0 |
| Dynamic Delay (BETA) | false | Shortens the delay when you are in danger.  |
| Measures |  | Judges danger by health, distance, Y level, threats, and damage rate. options=[Health,Distance,Y Level,Nearby Threats,Recent Damage Rate]; selected=[true,true,true,true,true]; indexByOption={Health=0, Nearby Threats=3, Y Level=2, Recent Damage Rate=4, Distance=1} |
| Actions |  | Picks which steps of the totem routine run. options=[Double Hand,Open Inventory,Refill Hotbar Totem,Switch,Close Inventory]; selected=[true,true,true,true,true]; indexByOption={Close Inventory=4, Switch=3, Refill Hotbar Totem=2, Open Inventory=1, Double Hand=0} |
| Totem Slot | 8 | Puts the totem in this hotbar slot. min=1; max=9 |
| Legit | false | Switches only while hovering over a totem.  |
| Hover Delay | 30.0 | Waits a random time in this range after hovering (ms). min=0.0; max=300.0; low=30.0; high=50.0; rolled=30.0 |
| Legit Mouse Movement (BETA) | false | Moves your real mouse to the totem in the inventory.  |
| Mouse Speed | 5.0 | Sets the mouse movement speed range (x). min=1.0; max=20.0; low=5.0; high=10.0; rolled=5.0 |
| Mouse Move Delay | 50.0 | Waits a random time in this range after opening the inventory (ms). min=1.0; max=200.0; low=50.0; high=100.0; rolled=50.0 |
| Extra |  | Restricts actions to specific situations: GUI, double pop, totem guard. Pause Interactions blocks world-interact packets during the routine (anti TotemGuard F). options=[Double Hand On GUI,Only Inventory on Both Pops,Anti Totem Guard Test,Pause Interactions]; selected=[false,false,true,true]; indexByOption={Only Inventory on Both Pops=1, Pause Interactions=3, Double Hand On GUI=0, Anti Totem Guard Test=2} |
| Health | 5.0 | Swaps to a totem at or below this health (HP). min=1.0; max=20.0 |
| Wait When Shielding | true | Waits until you stop shielding before switching.  |
| Anti Mace | true | Switches to a totem when an enemy dives to mace you.  |

### Kill Aura (dev.zprestige.prestige.module.combat.KillAura)
Automatically attacks entities within range

| Setting | Default | Details |
|---|---|---|
| Reach | 2.95 | Attacks within this eye-to-hitbox distance (blocks). Server caps at 3.0. min=1.0; max=3.0 |
| Sticky Targeting | true | Keeps the current target until it dies or leaves range.  |
| Humanized Aim | true | Adds a small distance-scaled yaw/pitch jitter to the attack rotation so every hit doesn't ship the exact eye-vector angle — a perfect-center snap on every attack is a Ghost / Vulcan Killaura correlate. Uses RotationUtil.randomizeRotation, which auto-scales spread by 1/distance (short-range hits stay tight) and clamps pitch to ±89.9 for Grim BadPacketsN.  |
| Player Only | true | Attacks players only.  |
| Weapon Only | false | Attacks only while holding a sword or axe.  |
| Cooldown Mode | Range | Vanilla only fires at 100% charge (native MC gate). Range rolls a random threshold in the Cooldown Range window each swing (matches Triggerbot's line-37 pattern) — no two swings land at the same charge, breaking the KillAura fingerprint of a fixed threshold. MinMax pins to the window's min bound as a fixed constant (permissive: attacks fire as soon as charge >= min). options=[Vanilla,Range,MinMax] |
| Cooldown Range | 88.0 | Rolls a random attack-cooldown threshold in this window each swing (%). Constant thresholds like the old 94% are a KillAura fingerprint — every swing releases at the same charge — so this jitters the release across the window to break the pattern. min=0.0; max=100.0; low=88.0; high=100.0; rolled=88.0 |
| Miss Chance | 0.0 | Percentage chance per fireable tick to skip the attack — a 100% hit rate is the exact stat anticheats correlate. IMPORTANT for safety: a miss sends NO packet at all (no swing, no attack, no slot swap). The anticheat sees literally nothing that tick — no wall-swing, no air-swing, no unpaired swing packet, so this can't cause a flag on its own. The only cost is the ~100ms internal cooldown before the next attempt, which is what humanizes the attack-packet cadence. 5–15% is a plausible human miss rate. min=0.0; max=25.0 |
| Max Yaw | 180.0 | Caps rotations at this yaw offset from your view (degrees). min=0.0; max=180.0 |
| Target FOV | 180.0 | Filters candidate targets to those inside this angular cone from your view at ACQUISITION time (degrees). Default 180 = hemisphere (no effective filter, preserves prior behavior). 360 = disabled (short-circuits). Retention is still governed by Max Yaw — a target acquired at 30° that drifts past this cone stays locked while it remains within Max Yaw, so tighten this to prefer front-of-view targets without losing them mid-fight. min=30.0; max=360.0 |
| On Shielding | Ignore | Ignore = hit through the shield (0.5x dmg, target still guarded). Skip = don't attack while the shield is up. Prefer Axe = silent-swap to a hotbar axe for the disable-shield hit, then auto-restore. options=[Ignore,Skip,Prefer Axe] |
| Aim Points |  | Anatomy regions the attack may aim at. Each enabled region contributes a candidate hitbox point (X/Z clamped to the hitbox like eyeReachTo, Y sliced to that anatomy band); the region whose candidate lands closest to your eye is picked. Head is the default aim vector — a headshot every frame is a Ghost / Vulcan / Grim AimEyeLock correlate — so Chest is on by default alongside Head, and the module can pick whichever gives the tighter angle per attack. Enable Legs / Thighs to open low-angle attacks against sneaking or crouched targets. Empty selection falls back to eye. options=[Head,Neck,Chest,Waist,Thighs,Legs]; selected=[true,false,true,false,false,false]; indexByOption={Chest=2, Legs=5, Head=0, Waist=3, Neck=1, Thighs=4} |
| Render Dot | false | Draws a dot at the exact aim point.  |
| Dot Size | 0.1 | Sets the aim dot's radius (blocks). min=0.02; max=0.5 |
| Dot Color | java.awt.Color[r=255,g=64,b=64] | Sets the aim dot color.  |

### Auto Shield (dev.zprestige.prestige.module.combat.AutoShield)
Automatically blocks with your shield in combat

| Setting | Default | Details |
|---|---|---|
| Target Distance | 5.0 | Blocks with a target within this distance (blocks). min=1.0; max=10.0 |
| FOV | 90.0 | Blocks with a target within this view angle (degrees). min=0.0; max=180.0 |
| Movement Threshold | 0.1 | Counts the target as moving above this speed. min=0.0; max=10.0 |
| Sword Cooldown Correction | 10.0 | Counts your sword swing as recovered this much earlier (%). min=0.0; max=30.0 |
| Disable Tracker | true | Detects shield-disable (axe crit) and stops holding useKey for the ~5s server-side lockout so incoming crystal damage isn't 'using-item'-reduced and same-tick swaps aren't blocked.  |
| Swap To Sword | false | Silently switch to a hotbar sword when the shield gets disabled so the dead time becomes offensive time.  |

### Instant Shield (dev.zprestige.prestige.module.combat.InstantShield)
One keybind to swap to a shield (even from your inventory), press again to swap back

| Setting | Default | Details |
|---|---|---|
| Swap Key | -1 | Instantly switches to a shield when pressed; press again to return to the previous slot. If the bind is in Hold mode, release the key to swap back. toggleMode=false |
| From Inventory | true | Also pull a shield out of your main inventory (silent SWAP).  |

### Auto Shield Breaker (dev.zprestige.prestige.module.combat.AutoShieldBreaker)
Automatically breaks shields by silently attacking them

| Setting | Default | Details |
|---|---|---|
| Mode | Automatic | Mode to use to break shields options=[On Hit,Automatic] |
| Stun | false | Double hits to hit the enemy up after breaking their shield  |
| Chance | 100.0 | Chance to break the shield on each attempt min=0.0; max=100.0 |
| From Inventory | true | Also pull an axe out of your main inventory (silent SWAP).  |
| Hit Delay | 100.0 | Randomized delay window between swapping to the axe and delivering the hit (ms). min=0.0; max=300.0; low=100.0; high=150.0; rolled=100.0 |
| Break Cooldown | 900.0 | Waits a random time in this range between consecutive shield breaks (ms). min=0.0; max=3000.0; low=900.0; high=1200.0; rolled=900.0 |
| Swap Back | true | Silently swaps to the axe to break the shield  |
| Silent Aim | false | Silently swaps to the axe to break the shield  |
| Max Yaw | 180.0 | The maximum difference in yaw the player can rotate to min=0.0; max=180.0 |

### Auto Mace (dev.zprestige.prestige.module.mace.AutoMace)
Swaps the mace in your hand with a different item

| Setting | Default | Details |
|---|---|---|
| Horizontal Target Dist | 5.0 | Swaps only with a target within this horizontal distance (blocks). min=0.0; max=6.0 |
| Min Fall Distance | 10.0 | Swaps to the mace only after falling this far (blocks). min=0.0; max=100.0 |
| Stun Slam | false | Hits with the axe to stun, then maces.  |
| Stun Slam Mode | Chance | Chance fires on a random roll; Hold Key fires only while the bind is held. options=[Chance,Hold Key] |
| Stun Slam Bind | -1 | Hold to allow stun slams (Hold Key mode). toggleMode=false |
| Chance | 100.0 | Rolls this chance on each stun slam (%). min=0.0; max=100.0 |
| Scale With Fall | false | Scales the chance with fall distance; big drops fire more often.  |
| Stun Min Fall | 0.0 | Stun-slams only after falling this far (blocks). 0 = module minimum. min=0.0; max=100.0 |
| Axe Hold Delay | 0 | Holds the axe visibly this many ticks before hitting. 2–4 reads as legit. min=0; max=10 |
| Breach Check | false | Swaps to Breach instead of Density on low fall distance.  |
| Trigger | true | Attacks with the mace automatically.  |
| Silent Aim | false | Aims at the target server-side; your camera never moves.  |
| Max Yaw | 180.0 | Caps silent aim at this yaw offset from your view (degrees). min=0.0; max=180.0 |
| Takeoff Elytra | false | Unequips the elytra when diving on a maceable target.  |
| Swap Back | false | Returns to the previous slot after the mace hit lands.  |
| Swap Back Delay | 50 | Waits this long after the hit before swapping back (ms). min=0; max=500 |
| Expand Hitbox | false | Grows the target hitbox for the hit. Easier hits, higher flag risk.  |
| Hitbox Expansion | 0.5 | Expands the target hitbox by this amount (blocks). min=0.0; max=5.0 |

### Mace Prediction (dev.zprestige.prestige.module.mace.MacePrediction)
Shows your opponents reach and predicts their falling/flying path when macing

| Setting | Default | Details |
|---|---|---|
| Mode | Outline | Draws predictions as a box, an outline, or both. options=[Box,Outline,Both] |
| Predict Air Path | true | Traces the target's airborne arc to its landing point.  |
| Max Air Pred. Ticks | 100 | Simulates the air path up to this many ticks ahead. Higher = more CPU. min=1; max=500 |
| Air Path Color | java.awt.Color[r=255,g=255,b=0] | Sets the air path color.  |
| Air Landing Color | java.awt.Color[r=0,g=255,b=0] | Sets the air landing marker color.  |
| Predict Ground Path | true | Traces the target's on-ground movement ahead.  |
| Ground Pred. Ticks | 6 | Simulates the ground path this many ticks ahead. min=1; max=15 |
| Ground Path Color | java.awt.Color[r=0,g=150,b=255] | Sets the ground path color.  |
| Range Circles | true | Draws circles at current and predicted landing positions.  |
| Circle Inner | java.awt.Color[r=255,g=0,b=0] | Sets the inner circle color.  |
| Circle Outer | java.awt.Color[r=0,g=255,b=0] | Sets the outer circle color.  |
| Circle Alpha | 255.0 | Sets circle opacity (0–255). min=0.0; max=255.0 |

### Breach Swap (dev.zprestige.prestige.module.mace.BreachSwap)
Automatically swaps to a breach mace when hitting someone

| Setting | Default | Details |
|---|---|---|
| Chance | 100.0 | Rolls this chance on each Breach swap opportunity (%). min=0.0; max=100.0 |

### Wind Charge Aura (dev.zprestige.prestige.module.mace.WindChargeAura)
Automatically hits wind charges around you

| Setting | Default | Details |
|---|---|---|
| Reach | 2.95 | Attacks within this eye-to-hitbox distance (blocks). Server caps at 3.0. min=1.0; max=3.0 |
| Humanized Aim | true | Adds a small distance-scaled yaw/pitch jitter to the attack rotation so every hit doesn't ship the exact eye-vector angle. Same jitter KillAura uses; auto-scales spread by 1/distance and clamps pitch to ±89.9 for Grim BadPacketsN.  |
| Max Yaw | 180.0 | Caps rotations at this yaw offset from your view (degrees). min=0.0; max=180.0 |
| In Air Only | true | Only attacks wind charges while you are airborne.  |

### Spear Mace Double Tap (dev.zprestige.prestige.module.spear.SpearMaceDoubleTap)
Double taps people with a spear then mace combination

| Setting | Default | Details |
|---|---|---|
| Trigger Fall Distance | 3.0 | Swaps to the mace after falling this far (blocks). min=0.0; max=20.0 |

### Instant Lunge (dev.zprestige.prestige.module.spear.InstantLunge)
Instantly lunges with the spear without needing to swap or click

| Setting | Default | Details |
|---|---|---|
| Swap Back | true | Returns to the previous slot after the lunge.  |
| Swap Back Delay | 20.0 | Waits a random time in this range before swapping back (ms). min=0.0; max=300.0; low=20.0; high=70.0; rolled=20.0 |

### W Tap (dev.zprestige.prestige.module.movement.WTap)
Releases W and holds it again to reset server-side sprinting for more knockback

| Setting | Default | Details |
|---|---|---|
| Chance | 100.0 | Rolls this chance on each W-tap (%). min=0.0; max=100.0 |
| Hold Length | 100.0 | Releases W for a random time in this range (ms). min=0.0; max=400.0; low=100.0; high=200.0; rolled=100.0 |
| Reaction | 10.0 | Waits a random reaction time in this range after the hit (ms). min=0.0; max=50.0; low=10.0; high=30.0; rolled=10.0 |

### Keep Sprint (dev.zprestige.prestige.module.combat.KeepSprint)
Re-presses sprint after attacking to avoid losing the server-side sprint state

| Setting | Default | Details |
|---|---|---|
| Restore Delay | 1.0 | Randomizes the tick delay between releasing W and re-pressing it. A fixed +1-tick handoff is a Killaura fingerprint — Vulcan / Verus flag the deterministic cadence. min=0.0; max=3.0; low=1.0; high=2.0; rolled=1.0 |

### Velocity (dev.zprestige.prestige.module.movement.Velocity)
Reduces knockback you take

| Setting | Default | Details |
|---|---|---|
| Chance | 60.0 | Rolls this chance on each knockback reduction (%). min=0.0; max=100.0 |
| Ignore Explosions | true | Skips reduction while flying away from explosions.  |
| Vertical | 80.0 | Takes a random share in this range of vertical knockback (%). min=0.0; max=100.0; low=80.0; high=100.0; rolled=80.0 |
| Horizontal | 80.0 | Takes a random share in this range of horizontal knockback (%). min=0.0; max=100.0; low=80.0; high=100.0; rolled=80.0 |

### AntiTrap (dev.zprestige.prestige.module.misc.AntiTrap)
Hides entities commonly used to bait trap-TPAs (armor stands, minecarts, etc).

| Setting | Default | Details |
|---|---|---|
| Entities |  | Hides these entity types; armor stands and carts are the TPA-trap staples. options=[Armor Stands,Minecarts,Item Frames,Boats,End Crystals]; selected=[true,true,false,false,false]; indexByOption={Boats=3, Minecarts=1, End Crystals=4, Armor Stands=0, Item Frames=2} |
| Range | 128.0 | Affects entities within this distance (blocks). min=0.0; max=256.0 |
| Cancel Spawn Packets | true | Drops spawn packets so trap entities never load.  |
| Discard Existing | true | Removes already-loaded matching entities every tick.  |
| Anti Sign | true | Blocks the sign-edit screen from opening so a sign placed in your face can't trap you.  |

### Chest Stealer (dev.zprestige.prestige.module.misc.ChestStealer)
Steals items out of chests

| Setting | Default | Details |
|---|---|---|
| Delay | 100.0 | Waits a random time in this range between item pulls (ms). min=0.0; max=1000.0; low=100.0; high=200.0; rolled=100.0 |
| Close | true | Closes the chest once it is empty.  |
| Activate Key | -1 | Press to start stealing from the open chest. toggleMode=false |

### Refill (dev.zprestige.prestige.module.misc.Refill)
Tops off hotbar stacks from the rest of your inventory

| Setting | Default | Details |
|---|---|---|
| Mode | Always | Always refills while the inventory is open; Keybind waits for the key. options=[Always,Keybind] |
| Refill Key | -1 | Press to refill (Keybind mode). toggleMode=false |
| Threshold | 32 | Tops off hotbar stacks at or below this count (items). min=1; max=63 |
| Delay | 100 | Waits at least this long between refill clicks (ms). min=0; max=1000 |

### Potion Refill (dev.zprestige.prestige.module.misc.PotionRefill)
Refills your hotbar with splash potions

| Setting | Default | Details |
|---|---|---|
| Health Pot Only | false | Refills healing potions only.  |
| Delay | 30.0 | Waits a random time in this range between potion swaps (ms). min=0.0; max=300.0; low=30.0; high=50.0; rolled=30.0 |

### Auto Armor (dev.zprestige.prestige.module.misc.AutoArmor)
Automatically equips the best armor from your inventory

| Setting | Default | Details |
|---|---|---|
| Mode | Always | Always swaps anytime; Inventory only in the screen; Keybind only on key. options=[Always,Inventory,Keybind] |
| Key | -1 | Hold to allow armor swaps (Keybind mode). toggleMode=false |
| Avoid Cursed | true | Skips armor with Curse of Binding or Vanishing.  |
| Delay | 100 | Waits at least this long between swaps (ms). min=0; max=1000 |

### Auto Tool (dev.zprestige.prestige.module.misc.AutoTool)
Automatically swaps to the best tool possible

| Setting | Default | Details |
|---|---|---|

### Fast Place (dev.zprestige.prestige.module.misc.FastPlace)
Allows you to place blocks faster

| Setting | Default | Details |
|---|---|---|
| Blocks Only | false | Speeds up block items only, not all usable items.  |
| Min Speed | 0 | Sets the lowest use cooldown rolled per placement (ticks). 0 = every tick. min=0; max=4 |
| Max Speed | 1 | Sets the highest use cooldown rolled per placement (ticks). min=0; max=4 |

### Right Clicker (dev.zprestige.prestige.module.misc.RightClicker)
Automatically right clicks for you

| Setting | Default | Details |
|---|---|---|
| Min CPS | 5.0 | Lowest clicks per second. min=0.0; max=25.0 |
| Max CPS | 15.0 | Highest clicks per second. min=0.0; max=25.0 |

### ESP (dev.zprestige.prestige.module.visual.ESP)
Renders various things through walls

| Setting | Default | Details |
|---|---|---|
| Mode | Normal | Selects the shader used to draw entity outlines/fills. options=[Normal,Chams,Aura] |
| Targets |  | Outlines these entity types. options=[Players,Crystals,Items,Monsters,Ambient,Friendly,Aquatic,Nether,End,Bosses,Tameable,Projectiles,Vehicles,Decorations]; selected=[true,true,true,false,false,false,false,false,false,false,false,false,false,false]; indexByOption={Friendly=5, Tameable=10, Projectiles=11, Crystals=1, Nether=7, Bosses=9, Vehicles=12, Decorations=13, Ambient=4, Aquatic=6, Monsters=3, Items=2, End=8, Players=0} |
| Menu Color | true | Follows the menu accent color instead of a custom one.  |
| Color | java.awt.Color[r=0,g=200,b=255] | Custom outline color.  |
| Quality | 3 | Raises outline shader quality. Default 3 balances smoothness and FPS; 6 is the safe sampling cap. min=1; max=6 |
| Radius | 15 | Widens the outline glow (px). min=1; max=20 |
| Fill | false | Fills the silhouette instead of outlining only.  |
| Opacity | 0.5 | Body alpha of the flat fill. min=0.1; max=1.0 |
| Rim Width | 2.0 | Darker separator rim; 0 disables the edge search. min=0.0; max=4.0 |
| Line Width | 1.0 | Thickness of the crisp core line. min=0.1; max=2.0 |
| Halo Opacity | 0.7 | Diffuse halo strength around the silhouette. min=0.0; max=1.0 |
| Core Boost | 0.8 | How white-hot the line center gets; 0 = pure accent. min=0.0; max=1.0 |
| Invisible | true | Force-renders invisible entities so their outline shows.  |

### Target Renderer (dev.zprestige.prestige.module.visual.TargetRenderer)
Highlights your target during combat

| Setting | Default | Details |
|---|---|---|
| Mode | Ghost | Draws the target effect as a ghost or a square. options=[Ghost,Square] |

### Trajectories (dev.zprestige.prestige.module.visual.Trajectories)
Shows trajectories of certain items

| Setting | Default | Details |
|---|---|---|
| Render | All | Predicts all projectiles, or only crossbows, bows, or pearls. options=[All,Crossbow,Bow,Bows,Pearl] |
| Color | java.awt.Color[r=131,g=118,b=252] | Sets the color of the trajectory beam and impact rings.  |

### Pearl Trajectory (dev.zprestige.prestige.module.visual.PearlTrajectory)
Shows pearl paths and landing positions

| Setting | Default | Details |
|---|---|---|
| Render Line | true | Draws the predicted flight path.  |
| Theme Color | false | Uses the menu theme color for the line.  |
| Line Color | java.awt.Color[r=14,g=14,b=14] | Sets the trajectory line color.  |
| Landing Tag | true | Shows a nametag at the predicted landing point.  |
| Tag Scale | 1.0 | Scales the landing nametag (x). min=0.1; max=2.0 |
| Tag Background | true | Draws a panel behind the landing nametag.  |
| Tag Bg Color | java.awt.Color[r=14,g=14,b=14] | Sets the landing nametag panel color.  |

### Health Indicators (dev.zprestige.prestige.module.visual.HealthIndicators)
Shows health on players

| Setting | Default | Details |
|---|---|---|

### Storage ESP (dev.zprestige.prestige.module.visual.StorageESP)
Highlights storage blocks through walls

| Setting | Default | Details |
|---|---|---|
| Targets |  | Glows these storage block types. options=[Chests,Trapped Chests,Ender Chests,Shulker Boxes,Barrels,Hoppers,Dispensers,Droppers,Furnaces,Brewing Stands]; selected=[true,true,true,true,true,false,false,false,false,false]; indexByOption={Trapped Chests=1, Ender Chests=2, Dispensers=6, Chests=0, Barrels=4, Furnaces=8, Shulker Boxes=3, Hoppers=5, Droppers=7, Brewing Stands=9} |
| Fill | true | Fills blocks with the glow color instead of outline only.  |
| Chests Color | java.awt.Color[r=255,g=165,b=0] | Sets the chest glow color.  |
| Trapped Chests Color | java.awt.Color[r=220,g=50,b=50] | Sets the trapped chest glow color.  |
| Ender Chests Color | java.awt.Color[r=130,g=60,b=220] | Sets the ender chest glow color.  |
| Shulkers Color | java.awt.Color[r=235,g=100,b=235] | Sets the shulker box glow color.  |
| Barrels Color | java.awt.Color[r=180,g=140,b=90] | Sets the barrel glow color.  |
| Hoppers Color | java.awt.Color[r=160,g=160,b=160] | Sets the hopper glow color.  |
| Dispensers Color | java.awt.Color[r=120,g=120,b=120] | Sets the dispenser glow color.  |
| Droppers Color | java.awt.Color[r=140,g=110,b=90] | Sets the dropper glow color.  |
| Furnaces Color | java.awt.Color[r=220,g=90,b=30] | Sets the furnace glow color.  |
| Brewing Stands Color | java.awt.Color[r=80,g=200,b=80] | Sets the brewing stand glow color.  |

### Ore Simulation (dev.zprestige.prestige.module.visual.OreSimulation)
Simulates ore veins by using the seed for xray

| Setting | Default | Details |
|---|---|---|
| Ores |  | Highlights these simulated ore types. options=[Coal,Copper,Iron,Lapis,Redstone,Gold,Diamond,Emerald,Quartz,Ancient Debris]; selected=[true,true,true,true,true,true,true,true,true,true]; indexByOption={Gold=5, Iron=2, Diamond=6, Quartz=8, Redstone=4, Emerald=7, Ancient Debris=9, Coal=0, Lapis=3, Copper=1} |
| Seed |  | Simulates ore generation from this world seed. placeholder=Seed to use for the simulation |
| Chunks | 5 | Simulates this many chunks around you. Higher = slower. min=1; max=10 |

### Freecam (dev.zprestige.prestige.module.movement.Freecam)
Allows you to move your camera around without actually moving your player

| Setting | Default | Details |
|---|---|---|
| Speed | 1.0 | Sets camera fly speed (x). min=0.1; max=10.0 |
| Render Previous | true | Keeps drawing your body at its real position.  |

### Free Look (dev.zprestige.prestige.module.visual.FreeLook)
Allows you to look around without rotating

| Setting | Default | Details |
|---|---|---|
| Third Person | true | Switches to third person while free-looking.  |

### Streamer Mode (dev.zprestige.prestige.module.misc.StreamerMode)
Hides everyones names on your screen

| Setting | Default | Details |
|---|---|---|
| Exclude Friends | false | Keeps friend names unmasked.  |
| Prefix | PrestigeClient | Starts every alias with this text. placeholder=Prefix |
| Mode | Numbered | Numbered counts aliases up; Random generates fresh ones. options=[Numbered,Random] |
| Include Self | true | Replaces your own name too.  |

### Teams (dev.zprestige.prestige.module.misc.Teams)
Prevents you from attacking teammates in certain game modes

| Setting | Default | Details |
|---|---|---|

### Anti Bot (dev.zprestige.prestige.module.combat.AntiBot)
Removes bots from the game

| Setting | Default | Details |
|---|---|---|
| Mode |  | Detects bots by packet order, UUID version, tab-list presence, and sustained zero-ping. options=[Packet,UUID,TabList,Ping]; selected=[true,true,true,true]; indexByOption={Packet=0, TabList=2, UUID=1, Ping=3} |
| Validation Threshold | 1 | Requires this many EntityPositionS2CPackets from a player before whitelisting them. 1 = current single-packet trust; 2–3 hardens against crafted single-packet Grim bypasses at the cost of a slightly longer trust window. min=1; max=5 |
| Tab-List Grace | 500 | Waits this long (ms) after a player spawns before rejecting them for missing a tab-list entry — avoids flagging legit players for the one tick between spawn and tab-list packets. min=0; max=2000 |
| Ping Grace | 3000 | Requires a player to hold latency == 0 for at least this long (ms) before flagging as a bot. One server keepalive cycle is enough for a real client to reply. min=0; max=10000 |

### No Miss Delay (dev.zprestige.prestige.module.combat.NoMissDelay)
Removes the sword delay after missing

| Setting | Default | Details |
|---|---|---|
| Humanize % | 0 | Chance per air-swing to behave like vanilla: reset cooldown AND play the swing animation. 0 = always suppress (fingerprint: no player ever preserves 100% of miss charges), 100 = module effectively off. A few percent (5-15) is enough to defeat Vulcan / Verus / Intave 'zero air-swing charge loss' correlates while still buying most of the DPS advantage. min=0; max=100 |
| In Combat Only | false | Only preserves the cooldown / hides the swing when a hostile player (alive, not self, not friend, passes AntiBot) is within Range. Out of combat, defers to vanilla so open-world air-swings look normal — otherwise every miss on a mob, a fence, or empty air ships a suppressed reset that has no PvP purpose and stands out on server logs.  |
| Range | 5.0 | Radius (blocks) around you to search for a hostile player when In Combat Only is on. min=3.0; max=8.0 |

### Hit Fix (dev.zprestige.prestige.module.combat.HitFix)
Fixes bad hits

| Setting | Default | Details |
|---|---|---|
| Weapon Only | true | Attacks only while holding a weapon.  |
| Only On Ground | true | Delays the hit until the target is on the ground.  |
| Damage Tick | true | Waits for the target's hurt time to clear before hitting.  |

### Swap Hit (dev.zprestige.prestige.module.combat.SwapHit)
Briefly swaps to a sword to hit, then swaps back to your previous slot

| Setting | Default | Details |
|---|---|---|
| Totem Only | false | Swaps only while holding a totem.  |
| Swap Delay | 50.0 | Waits this long between the sword swap and the hit (ms). min=0.0; max=300.0 |
| Swap Back Delay | 50.0 | Waits this long between the hit and the swap back (ms). min=0.0; max=300.0 |
| Shield Aware | true | If the target is actively shielding into you, a sword swap does 0 damage AND wastes the disable-shield stun an axe would apply. When on, skip the sword swap in that case (or divert to Prefer Axe below).  |
| Prefer Axe | true | Instead of skipping when the target is shielding, swap to an axe hotbar slot so the hit disables the shield + applies its 5s cooldown. Falls back to skip if no axe is in the hotbar.  |

### Totem Hit (dev.zprestige.prestige.module.combat.TotemHit)
More knockback when hitting players with totems

| Setting | Default | Details |
|---|---|---|

## Architectural lessons

- `TargetSelector` centralizes target choice instead of every combat module reimplementing distance sorting.
- `ThreatAssessor` + `ExplosionDamageCalculator` drive reactive defensive logic instead of fixed timers.
- `InventorySwapQueue` serializes inventory mutation per owner, avoids overlapping swap state machines, and supports swap-back/settle ticks.
- `SilentRotationManager`/`VisualRotationManager` split server-visual rotation state from camera-visible rotation. In NOX any rotation must still ride through MoveGuard rather than adding packets.
- Prestige uses ranged randomized delays everywhere (`RangeSetting` rerolled after actions), not fixed metronome CPS.
- SMP mode AutoTotem is meaningfully different from crystal mode: it watches health, mace threat, shield state, damage packets and only then forces offhand restock.
- Mace modules are a whole ecosystem: prediction of fall damage, wind charge momentum, pearl catches, breach swapping, shield draining. This is exactly the DonutSMP mace meta and is missing from NOX.
- Spear modules indicate 1.21.11+/future combat meta: lunge timing, reach behavior, spear+mace double tap. NOX on 26.3 should investigate native spear items before copying assumptions.
- AntiTrap is DonutSMP-relevant: hides/discards armor stands/minecarts/sign traps used in trap-TPA bait.
- The GUI is technically impressive (native ImGui/injector), but it is not the main feature lesson; porting it would be disproportionate and risky compared with combat intelligence.
