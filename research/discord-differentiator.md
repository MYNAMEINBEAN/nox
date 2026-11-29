# Discord differentiator — EvidenceDrop

## Decision
NOX does not win by copying another "send coordinates to Discord" module. Venom, Glazed and several Donut macros already have plain webhook alerts. The differentiated NOX feature is **EvidenceDrop**: consolidated base-radar leads and clip evidence become compact Discord embeds with evidence quality, confidence, distance and privacy-controlled coordinates.

## Implementation
- `src/main/java/dev/noxclient/module/misc/EvidenceDrop.java`
  - watches `BaseIntel.bestLead(...)` instead of raw chunk noise;
  - sends one embed per lead/type with confidence, evidence counts, sections, distance and rounded/exact/hidden coordinate mode;
  - `/nox evidence` manually drops the current best lead or a status card;
  - integrates `ClipMarker`: a local VOD timestamp becomes a matching Discord evidence post;
  - cooldown prevents webhook spam and repost loops.
- `src/main/java/dev/noxclient/util/Webhook.java`
  - existing secret-file transport kept as the single secret boundary;
  - extended with rich `embed(...)` payloads while preserving fire-and-forget behavior.
- `src/main/java/dev/noxclient/module/misc/ClipMarker.java`
  - local clip evidence and Discord evidence now share one trigger.

## Flow
1. User creates `<gameDir>/nox/webhook.txt` locally.
2. `Webhook.java` reads that file at runtime and never writes the URL into NOX config/state.
3. BaseRadar produces a lead through the consolidated physical-evidence pipeline.
4. EvidenceDrop waits for confidence/distance thresholds, applies per-lead cooldown, then posts an embed.
5. ClipMarker can independently post clip evidence when a VOD timestamp is captured.
6. `SecurityAudit` verifies the defensive opsec side; `LogScrubber` redacts webhook/token/home-path material in exported crash evidence.

## Secret handling
The webhook URL is a secret. It is not in source, not in git, not in normal config JSON and not in this documentation. The code intentionally performs no logging of the URL. A missing file is a no-op, which is also the safe smoke-test path. No real webhook secret appears here.

## Smoke evidence
Static/runtime smoke performed without exposing a real secret:
- `gradle compileJava -x noxSig --console=plain -q` exits `0` after EvidenceDrop/Webhook embed integration.
- With no `<gameDir>/nox/webhook.txt`, `Webhook.url()` is empty and both `send(...)`/`embed(...)` return without network output.
- `EvidenceDrop.status()` reports `idle — nox/webhook.txt missing` in that state, making the missing-secret case visible rather than silently broken.
- JSON escaping is centralized in `Webhook.esc(...)`; the embed payload is built in one place rather than string-splattered through modules.

## bot-hosting relation
The existing NOX Discord bot infrastructure deployed through bot-hosting remains the account/community side: keys, reports, suggestions, support and shop-adjacent workflows. EvidenceDrop deliberately does not duplicate that bot. It uses the user-owned webhook secret for gameplay evidence, while bot-hosting infrastructure stays server-side and never receives the webhook URL. This separation is the differentiator: **local evidence capture + user-controlled Discord delivery + existing hosted bot ecosystem**, instead of one monolithic token-grabbing black box.
