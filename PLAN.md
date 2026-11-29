# NOX rethink

Baseline: Minecraft 26.3, Mojang mappings, repository `main` at `82e219f`.
GitHub `origin/HEAD` resolves to the same commit. The worktree contains prior,
uncommitted suite, module, HUD and packaging changes; compare against that
worktree, not a clean checkout. `GATES.md` separates this pass from earlier
finder work.

## Evidence and decisions

The table is the decision ledger for the first client-side slice, not a claim
that the whole module audit is finished.

| Surface | Competitor evidence | NOX baseline | Decision |
|---|---|---|---|
| HUD cards and fade | Anubis documents individual HUD and armor appearance controls; Corz advertises draggable HUD and a Spotify card | `Gui.card`, `hudFade`, theme tokens and discrete widget controls already exist | KEEP the visual system and the individual overlay renderers. No new card family. |
| HUD layout and snapping | RusherHack documents screen clamping, configurable corner snapping and visual guides; Laby documents edge, center and widget snapping | Editor stops at the first peer once either axis has a guide; edge snaps show no guide; inactive placeholder boxes can catch a drag | UPGRADE: use the nearest valid adjustment per axis, prefer screen guides on ties, and consider only live peer bounds. |
| Editor visibility | Meteor separates editing from activation; RusherHack documents representation of empty HUD elements | 19 edit boxes render at once; several inactive placeholders share the same location and can steal clicks from live widgets | UPGRADE: show only live bounds by default; opt in to inactive previews. Keep right-click reset and keyboard nudging. |
| Editor widget coverage | Meteor separates each draggable HUD element | `NoxOverlay` reports `keystrokes` and `fpsgraph` but `HudEditorScreen` has no matching entries | ADD editor entries for these two existing local widgets; no new module or data access. |
| Typography and UI style | Local Corz archive includes multiple HUD font atlases; local SixSeven archive includes Monocraft/Xuong, themes and typed UI widgets | NOX already owns its font assets, tokens and theme infrastructure | KEEP; no imported assets or cloned code. |
| ClickGUI curation | Corz documents search across name, description and category; Meteor documents separate toggle/settings actions | Existing `SuiteModule` groups cards; group activation and module consolidation need separate audits | UPGRADE in a later slice; folders are navigation, never a bulk-toggle substitute or proof of a merge. |
| Network/security mechanisms | Not evaluated for adoption | Outside this work | Excluded: no server vulnerability reproduction, anti-cheat evasion or offensive automation. |

Sources: [Corz GUI](https://www.corz.gg/guides/gui-configuration),
[Corz visuals](https://www.corz.gg/visuals),
[Anubis HUD settings](https://www.anubisclient.cc/modules/hud),
[Meteor HUD workflow](https://github.com/MeteorDevelopment/meteor-client/wiki),
[RusherHack HUD settings](https://rusherhack.org/features/modules/HUD.html),
[RusherHack changelog](https://rusherhack.org/changelog.html),
[Laby HUD editor](https://laby.net/client/mods/hud).
The local `dsmpultimate-FINAL.jar` listing did not establish a comparable HUD
editor. No Borealis editor behavior has been verified. Neither is scored as
missing a feature from lack of evidence.

## Sequence

1. Capture the existing HUD editor with `noxctl ... framegrab` (the regular
   render target can omit the NanoVG post-pass).
2. Implement and exercise the editor-only slice. No changes to movement,
   networking, the HUD render pipeline, or saved position format.
3. Compare the same editor at the same scale. Verify the compiler/artifact and
   doctor; install only through the Prism `NOX(1)` devloop.
4. Reconcile module inventory, approved competitor comparisons and top-level
   curation separately. Keep those gates open until independently verified.
