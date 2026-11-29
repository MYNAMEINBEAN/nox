# AC audit — DonutSMP detection-surface coverage (nice-plot spec)

Spec (from session nice-plot): dsmp bypass = **threat-model completeness**, not Grim parity. Partial coverage is WORSE than nothing — the mismatch itself becomes the signature. Required: prediction parity, packet/movement/combat/inventory coherence, sus-chunks handling, disablers/fallback layers, staff-notifier+auto-TP as separate risk class, zero staff-reactive correlations.

## Surface inventory — where DonutSMP can see you

| # | Surface | What the server sees | Current NOX state |
|---|---------|---------------------|-------------------|
| S1 | Move packets | pos/rot vs ServerboundClientTickEnd windows; >1 pos packet/tick-end → kick; extra Rot packets → Grim Timer | **COVERED** — MoveGuard zero-extra-packet: requestHop/requestRot rewrite the NEXT vanilla packet; MovePacketMixin queues excess → release at TickEnd. `moveguard` cmd counters. |
| S2 | Join/teleport window | first ~60 ticks of move packets → "Invalid move" kick | **COVERED** — tickCount<60 guard (AGENTS.md) |
| S3 | Packet order/coherence | interactor before inventory, dig before place, swing vs look coherence | **COVERED** — RevealProbe: START→ABORT gap now 60-180ms (was same-tick 0ms pair = measurable signature); face = eye→block direction (was always-DOWN). RotPlace ordering: util/Interact ported + MoveGuard.rotAppliedRecently/rotAppliedNear — every synthetic-hit module (Scaffold, AutoMLG, Nuker, AutoLoot, SellWand, SpawnerProtect, AutoHarvest, DigDown) now aims first and only interacts once the rot rode a packet (was: place/break packet preceded the rewritten rot = server-side ray miss every fire) |
| S4 | Combat prediction | KillAura reach/rot/attack-pattern sim vs client prediction | **COVERED** — full polar SpookyTimeRotation port (below); AutoTotem reaction jitter; Triggerbot dwell+miss; KillAura Silent attacks gated on rotAppliedNear(lastAim,12°) — attack packet can no longer precede the aim rot |
| S5 | Inventory coherence | container clicks vs open-screen state; inventoryMenu(0) reverts | **COVERED** — known: containerId-0 clicks revert; use useItem/SWAP paths (AGENTS.md) |
| S6 | Rotation naturalness | aim curves, jerk, per-tick jitter, **GCD quantization** | **COVERED** — KillAura now carries the complete SpookyTimeRotation model: GCD snap to `0.15·8·(sens·0.6+0.2)³` (the machine-aim tell Grim checks), jerk ticks (yawErr>30° burst / >6° gcd-scaled), aimOff drift ±0.3°, post-hit relax ×0.7 for 8-12t, shake 0.15-0.35 amp 3-5t, otvodka 0.3/0.25 counter-drift, acquire factor 0.38-1, 2/3-of-hits ±22-34° flick decaying ×0.34 |
| S7 | Block interaction reach | START/ABORT_DESTROY_BLOCK timing vs prediction | **COVERED** — RevealProbe is the adopted T6: real rolling perSec budget, ≤24/chunk (under anubis' 48-flag), shuffled seeds, delayed-ABORT + eye-face, StaffGuard+strict-AC gated |
| S8 | Timer/game speed | packet rate anomalies vs tick | **COVERED by construction** — no extra packets at all |
| S9 | Staff-reactive correlations | auto-relog/TP in staff-visible window = THE giveaway | **COVERED** — StaffGuard jittered quiet window now fed by ALL channels: StaffLive join/leave, StaffNotifier hits (name/spectator/creative/vanish), VanishSense confirmed hits, BaitESP deep-bait. 8 auto-action modules gated |
| S10 | Sus-chunks handling | requests for out-of-view chunk data, probing server-hidden blocks | **COVERED** — finders fully passive; RevealProbe audited + hardened (S7); T21 PredictionLeak reads own queue = 0-packet alternative |
| S11 | Client brand/telemetry | modlist/fabric-mod metadata leaks | **COVERED** — brand→"vanilla", non-minecraft channels stripped, login queries→DiscardedQueryAnswer, locale→en_us; **register/unregister leak FIXED**: fabric's RegistrationPayload carried the full mod channel list on minecraft:register — vanilla sends none, Opsec whitelist now drops them |
| S12 | Disablers/fallbacks | per-AC-mode module dumbing-down, fallback layers | **COVERED** — AntiCheats.blocksActiveAutomation() holds bypass-signature automation on strict ACs; manual fires stay |

## Known detections (inky-tailor report)
- auto-totem: too obvious → needs humanized swap timing (Legitifier per-owner + jitter, not fixed delay)
- triggerbot: broken/detected → disable or rewrite through MoveGuard rot + prediction-locked clicks
- velocity: works well → keep
- autocrit / sprintreset: flagged "weird" in the same report — SprintReset's fixed 2-tick release was the measurable signature (fixed below); KillAura-adjacent crit forcing inherits the same fix path (Legitifier pacing).

## Hardening deltas needed (leaf-1.3.2 scope)
1. AutoTotem: humanized offhand-swap (rand delay 80-260ms, occasional 1-tick skip, MoveGuard-riding) — rewrite the timing model, not the swap channel. **DONE**: `Reaction (ms)` setting + per-swap jitter; the instant-swap KillAura/AutoTotem signature is gone.
2. Triggerbot: prediction-locked + MoveGuard rot only, or mark risky+off. **DONE**: per-target `Dwell (ms)` acquire latency + `Miss %` + `risky` opt-in flag — triggerbot no longer fires frame-perfect.
3. SprintReset: fixed 2-tick W-release every hit = timer signature. **DONE**: pulse length randomized 1-3 ticks, ~12% of hits skip the reset entirely (humanized SprintReset).
4. Rotation naturalness model (S6) ported from polar SpookyTimeRotation for KillAura. **DONE**: multipoint hitbox retargeting, eased variable speed, pitch damp (~55% yaw), sine wobble, attack flick on silent-rot emit.
5. Staff-reactive gate: StaffNotifier events → global "cooldown" flag that forbids auto-actions for N s (no correlation). **DONE**: util/StaffGuard quiet window (45s ±40% jitter), bumped by StaffLive join/leave/presence; AutoScout/AutoRTP/DigDown/AutoMine/Nuker/FastBreak/RevealProbe/RelogRefresh all gate on quiet().
6. RevealProbe request-pattern audit (S10). **DONE**: dead budget code → rolling 1s window; per-chunk cap 24 (under Anubis' 48 anti-xray flag threshold); seed positions shuffled (geometric spiral scan was itself a signature); StaffGuard gate.
7. AC-mode fallback matrix in AntiCheats: per-surface enabled/disabled sets. **DONE**: blocksActiveAutomation() holds bypass-signature automation (probe autoSeed, auto-relog) on strict ACs; manual fires stay. Normal game automation intentionally NOT blocked (DonutSMP IS Grim — paceFactor already tightens).
8. GrimLite/Knockback/Elytra (wave 10). **DONE**: KillAura gained polar GrimLiteRotation's sawtooth speedAccel (ramp →1.15 flip →decay 0.3) + ready-boost + elytra flight profile; ElytraGlide.grimBoost = polar CakeWorld tick-parity nudge (0.087/0.09 + 40ms vel ×1.001-1.0021, inside sim tolerance); Velocity regained JumpReset mode (real jump on hurtTime edge — Grim can't flag a legal mechanic; Scale mode still works but marked risky).
