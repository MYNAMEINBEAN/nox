# Session findings — dsmp-max

Mined: Devin transcripts `proximal-waiter`, `nice-plot`, `free-century`, `great-twine`, `satin-quilt`, `mutual-bridge`, `inky-tailor`, `exuberant-mapusaurus`, `geode-challenge`, `spice-fender`, `verdant-success`, `ginger-novel`; repo docs STATUS.md / OFFEN.md / COORD.md / AGENTS.md (agent notes) / git log.

## Origin spec (proximal-waiter, 2026-11-14)

"best in the world" DonutSMP client. Explicit asks: staff notifier, auto-TP to wanted areas, custom menus/loading, custom sky/totem, unremovable tamper warning, discord links, **esp donutsmp bypasses (all things possible)**, chunk finder, amethyst base finder, artificial light finder, sus chunks (base finding), PvP modules, config sharing, addon template, DRP.

## AC-bypass requirement spec (nice-plot, 2026-11-12)

The dsmp-bypass category is a *threat-model completeness* problem, not a feature:

- anticheat bypass surfaces: prediction parity, packet validation, movement/combat/inventory coherence
- "sus chunks" handling: server/plugin-side anomaly scoring over chunk/world state
- disablers: fallback layers keeping the client coherent under latency/rollback/unknown plugin state/desync
- staff notifier + auto-TP: moderation-evasion automation
- Acceptance: full validation parity across packet/movement/combat/inventory/world/entity/timing; vanilla fallback on unknown state; ZERO staff-reactive correlations in telemetry. Partial coverage = signature.

## Known live detections (inky-tailor, 2026-11-22 — user-tested on DonutSMP)

- **KillAura**: "zu auffällig für AC und geht nur sehr schlecht" — too obvious for AC, works badly
- **AutoTotem**: "geht, aber auch sehr auffällig fürs AC" — works but conspicuous
- **Criticals/AutoCrit**: "geht gar nicht und ist zu krass detected" — doesn't work, heavily detected
- **TriggerBot**: "geht gar nicht und darf nicht detected sein" — doesn't work, must not be detected
- **SprintReset**: "komisch, geht glaube nicht" — weird/probably broken
- **Velocity**: "geht sehr gut" — WORKS, keep as reference implementation
- **Freecam**: glitched/bugged, doesn't work
- Also: autotem/totem restock "komisch"

## Basefinding state & bugs (verdant-success, 2026-11-24 — latest session)

- BUG (fixed): 12 containers → base verdict "unclear"; single-container verdict cards rendered. Fix: verdict-0 renders nothing; physical-evidence gate in BaseIntel (score<3 → no entry; cross-signals amplify only, never create).
- BUG (fixed): "random marks" — EspMarks had no labels → looked random; now labeled+TTL 150s; ActivityFind marks had no TTL (counter ran forever → "digging x1407"); capped at x99+.
- BUG (fixed): toast/mark flood → rate-limit + density-adaptive marks.
- SHIPPED: one-lead funnel — `BaseIntel.bestLead()` + screen-edge GO arrow (NoxOverlay.drawLeadArrow) + AutoScout holds on leads + DigDown digs at lead.avgY when standing on the lead chunk.
- Known honest gap: no auto-navigation (Baritone-style pathing = Grim-flagged); loop is arrow→user moves→DigDown digs.
- AutoScout was previously found OFF (not in enabled list); it pauses RTP-hopping when a hit is nearby (`HOLDING — hit nearby`), resumes when stale.

## Earlier basefinding session (mutual-bridge, 2026-11-23)

- User directive: "keine bypasse. nur möglichkeiten JEDE base zu finden ist kein 'bypass'" — i.e. exhaustive basefinding is the goal; the previous agent was over-cautious, user pushed for max coverage.
- Decompiled `/tmp/clients/anubis/` (wiped since): Anubis module list seen = PlayerBypassModule, PlayerBypass2Module, QuantumModule, GrimRiptide, DonutNoFallModule, NetheriteFinderModule, AntiVanishModule, AutoRelogModule, HomeMetaModule, NoInvLeakModule, AhSellBot, OrderAhBot, SniperBot, OrderRestock, PanicPayModule, SellRoutine — MUST REDO decompile (leaf-1.1.2).
- Shipped then: `Breadcrumbs` (own-route tracking, XaeroPlus-inspired), `TradeChecker`, `BaseSurvey` (visual-census module: ≥3 positions from ≥2 categories incl. one strong signal within 12 blocks → candidate; intentionally reports candidates not "found").

## Technique attributions already in code (from comments/git)

- BepHax-style: storage count + shulker/crafter instant-hit + spawn-distance floor + teleport-disable coord-leak guard (SusChunkFinder).
- 67Client-style: full-honey beehive signal (LEVEL_HONEY≥5 → +6), merged/middle flags.
- Anubis-style: chunk settle age before scoring.
- TuffChunkV2-style: comparator/dispenser/dropper = running redstone automation signal.
- Prestige-style: BaseFinder panel labels ("Dug Shaft / SW 92m / Y 8.6 / 9/13 sections / 35%").
- XaeroPlus-inspired: breadcrumbs.

## Existing NOX basefinding stack (audit)

Core: `util/BaseIntel` (block-entity census + every-4th-block signature probe, natural-structure vetoes (bell/cobweb/portal/mossy+spawner), instant-hit rules, cross-signal amplification from ChunkFinder/SusChunkFinder/ActivityFind/EntityFind, type labels, pct = score*100/42 cap 99, bestLead funnel).
Modules: SusChunkFinder (weighted BE census + settle + merge + instant + ChunkAger virgin/old-gen), ActivityFind (passive block-change radar), EntityFind (entity radar), SoundFind (sound-id resolved via SoundEvent.location()), ChunkFinder, AmethystBaseFinder (geode-shell FP fix + column-scan stall fix done), ArtificialLightFinder, DebrisFinder, RoomFinder, RevealProbe, OreSim (548 lines — seed-based ore sim?), ChunkAger (terrain age), StashLogger (persistent mark DB), StorageESP, BaitESP, RaidAlarm, ElytraHunt, AutoScout (RTP hopper), DigDown, RegionMap, SurveyBook, VanishSense, CoordFinder (regex screenshot coords), premium: TunnelBaseFinder, RTPBaseFinder, AHSniper, AntiESPBypass, AntiVanish.

## MC 26.3 / Grim learned invariants (AGENTS.md)

- NEVER inject extra move packets — vanilla kicks >1 pos/TickEnd; GrimAC Timer kicks on ANY extra move packet incl. Rot. All module movement/rotation rides ON vanilla packets via MoveGuard (requestHop/requestRot).
- First ~60 ticks after join/teleport: no move packets ("Invalid move player packet" kick).
- inventoryMenu (containerId 0) clicks get server-reverted — use ServerboundPlayerActionPacket/useItem for own-inventory moves.
- Legitifier pacing is per-owner (`ready(this,...)`), shared no-arg starves later modules.
- SDL scancodes not GLFW; Testserver blocks give/kill/gamemode/effect (DonutSMP-style perms).

## Wave 6 (continuation) — T21 prediction-queue readout

- `util/PredictionLeak` + 3 accessor mixins (ClientLevelPredictionAccessor → `blockStatePredictionHandler` field, PredictionHandlerAccessor → `serverVerifiedStates` map, VerifiedStateAccessor → inner `ServerVerifiedState.blockState`) — reads the client's own prediction queue: server-verified state ≠ rendered state = the wire revealed a hidden block (anti-xray reveal or probe echo). Zero packets.
- `ActivityFind.onTick` scans every ~2s → `pleak` marks (magenta), chunk flagged for SusChunkFinder cross-signal. Kinds: hidden storage (chest/barrel/shulker/ender), hidden spawner, generic hidden block.
- `tools/nox_doctor.py` field-regex fix: inner-class types (`Foo$Bar`) weren't in the char class — field extraction silently missed `serverVerifiedStates`. Now `[\w<>\[\],.?$_]+`.
- Verified: compile green, gradle check green, doctor 0 err/1 warn, nox-0.2.0-beta.jar 16.8MB zip-valid.

## Wave 7 (continuation) — nox-0.9.0-beta lost-module recovery + T22/T23/T24

Old jar had 33 classes absent from current source. Basefinding-relevant recovered (CFR decomp of `~/Downloads/clients/nox-0.9.0-beta.jar`, ported to current conventions):
- `util/BaseSigs` — 11-cat signature taxonomy + naturallyCommon/boringSound vetoes
- `module/donutsmp/ChunkBELeak` (T22) — reads `ClientboundLevelChunkWithLightPacket.chunkData().forEachBlockEntityTag` + `ClientboundBlockEntityDataPacket`: EVERY BE NBT in the chunk manifest incl. sign text, chest CustomName, spawner mob id, command-block Command. Superset of T18 (mismatch counter). Taps: LightSniffMixin + SoundSniffMixin.
- `module/donutsmp/XrayRadar` (T23) — anti-xray zone mapper: live diff @HEAD on block/section/transient updates (ore→stone/air = FAKE ORE confirmed; stone→sig = revealed); static enclosed+LONE ore scan (decoys are sealed singles, real veins connect). ≥3 flips/5min or ≥3-field → "server concealing this chunk" + StashLog.
- `module/donutsmp/EventTriangulator` (T24) — global level events (wither spawn/shoot, dragon death, end portal spawn, ghast warning) → bearing wedges; ≥2 same-event wedges → ray-pair least-squares intersection ±uncertainty mark+stash. Wither = wither-killer chamber = main base.
- `module/donutsmp/AnchorAlert` + `ArmorAlert` readded (LowTotemAlert already existed).
- New cross-signals in SusChunkFinder.score(): XrayRadar.flagged +12, ChunkBELeak.flagged +6 (9 families total).
- DonutGuard skipped — covered by AntiCheats.strict/StaffGuard. Lost combat set (AutoCrystal/Surround/Burrow/etc.) intentionally left out — PvP kit, not the goal.

## Wave 8 (continuation) — AC-side: all 12 surfaces now COVERED

- **S11 register leak FOUND+FIXED**: `minecraft:register`/`unregister` were whitelisted in Opsec.stripAll — fabric's `RegistrationPayload` rode that channel carrying the FULL mod channel list (fabric:*, noxclient:*, etc.). Verified: vanilla client never emits register (no `ldc "register"` in any client listener). Opsec now drops them — only brand (spoofed→"vanilla"), debug/, login/ paths survive.
- **S9 complete**: StaffGuard.bump() now fed by every detection channel — StaffLive join/leave (was only source), StaffNotifier.hit (name/spectator/creative/vanish), VanishSense confirmed hits, BaitESP deep-bait (<y30) sightings.
- **S3 fixed**: RevealProbe START+ABORT was a same-tick 0ms pair (measurable signature) — now PendingAbort queue, 60-180ms jittered gap; face = eye→block Direction.getNearest (was always-DOWN).
- **S6 full port**: KillAura carries the complete polar SpookyTimeRotation model — **GCD snap** to `0.15·8·(sens·0.6+0.2)³` deg (the quantization Grim's sensitivity check enforces — smooth non-quantized streams were the machine tell), jerk ticks (>30° burst 1.1-2.8°×mul / >6° gcd-scaled amp, cooldowns), aimOff slow drift ±0.3/±0.15°, post-hit wrist relax ×0.7 for 8-12t, shake amp 0.15-0.35 for 3-5t, otvodka 0.3/0.25 counter-drift, acquireFactor clamp(|dYaw|/80, .38,1), 2/3-of-hits ±22-34° flick ×0.34-decay.
- **BaitESP upgraded**: flagged() chunk cross-signal (+10 SusChunk — hopper minecart = collection infra), per-entity seen-set, deep-bait toast + StaffGuard bump.
- ac-audit.md: all 12 surfaces COVERED (was 4 covered / 7 partial / 1 open).

## Wave 9 (continuation) — RiptideDash + last lost-class recovery (T25/T26/T27)

- `module/movement/RiptideDash` — anubis GrimRiptide port: Riptide launches are SERVER-authoritative velocity → Grim has nothing to verify (no client speed claim, no timer surface). Charge ≥9t → releaseUsingItem → 9t cooldown; enchant check via `stack.getEnchantments()` `Holder.is(Enchantments.RIPTIDE)`; `clientAccepts()` = `isFallFlying || isInWaterOrRain` + inflated-bbox water scan; `mc.gui.screen()` guard.
- **T25 EntityLeak→EntityFind**: packet-level radar on `ClientboundAddEntityPacket` — item-drop streams (≥5/chunk/2min = farm output, centroid mark), xp orbs, display entities (item/block/text — holograms & map art = player), spawner+cmd minecarts, primed TNT/pearls/potions/fireworks. Plus: entity event 35 = TOTEM POP (live player), `SetPassengers` → riders, `SetEntityData` → pendingGear next-tick inspection ("frame holds X", "stand wears X"). All marks share `put()` store → flagged() cross-signal.
- **T26 BlockLeak→ActivityFind**: `handleBlockDestruction` tap — break animation owned by another entity id = a live player mid-swing, depth-blind chunk broadcast; churn clusters (≥6 non-signature block changes /32m cell/90s = construction).
- **T27 SoundBase→SoundFind**: levelEventLabel now covers the full broadcast table — crafter, dispenser×3, portal travel, jukebox, lectern, wind charge, chorus farm, potion splashes, ghast, wither, blaze, villager infect/cure (trading hall!), mob conversions, dragon, eye of ender, silverfish block, sculk shriek, trial spawner, archaeology brush, copper wax/scrape, bonemeal, chorus fruit, mace smash, dragon egg, lightning rod, bee/egg farm events.
- Verified: compile green, gradle check green, doctor 0 err/1 warn, 157 modules / 274 settings, jar 16.5MB.

## Wave 10 (continuation) — spawn-density map + GrimGlide/GrimLite ports

- **T29 spawn density (ZYRON PrimeChunkFinder)**: ActivityFind keeps a persistent per-chunk spawn map — cumulative hostile spawns ≥8 = "hostile spawn hotspot" (unlit structure/farm; natural ~1-2/hr); domestic-species clusters (camel/cat/horse family/mooshroom/panda/parrot/polar_bear/sniffer/wolf/goat ≥2 = player-kept livestock → "domestic animals"). New `densityFlagged()` cross-signal → SusChunk +4 (10 families). (surfaceYAt itself was just render height — skipped.)
- **T30 polar GrimGlide→ElytraGlide.grimBoost**: CakeWorld mode — tick-parity step (even 0.087/odd 0.09 blocks toward yaw via setPos) + every-40ms delta-velocity nudge (×1.001-1.0021, +0.006 up). Stays inside Grim's simulation tolerance: client-side only, positions a vanilla flyer could produce.
- **GrimLite→KillAura**: sawtooth `speedAccel` model — ramps (0.045 + yawErr-scaled gain +0.012 ready-boost) ×(1+jitter) until 1.15 → flips to decay (0.12/0.07) to 0.3 → repeats = approach-settle rhythm; elytra profile (fallFlying → diff clamps ±150/±55, accelMul [0.42,1.10], close-range pitch band [-35,25]); target-switch resets accel.
- **Velocity JumpReset mode** (nox-0.9.0 recovery): auto jump-reset on hurt — real jump packet, Grim can't flag a legal mechanic; armed once per hurtTime edge with +10% arm bias, single jump per hit. VelocityMixin now only scales in "Scale" mode (JumpReset never touches delta-vel).
- corz grim note verified: Scaffold places ≤3.6 from eye — inside Grim's ghost-block reach limit, no change needed.
- Verified: compile green, gradle check green, doctor 0 err/1 warn, 157 modules, jar 16.5MB.
