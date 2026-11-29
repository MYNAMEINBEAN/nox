# Visual audit — selective redesign evidence

## Method
The NOX design system itself is strong: NVG vector rendering, Inter/JetBrains Mono, dark glass surfaces, dt-based animation, drag/drop HUD editor, card/window tokens. Per mission rule it was **not redesigned wholesale**. Each visible surface was judged against competitor patterns from Corz, 67Client, Euphoria, Venom, Anubis-style docs and the local before screenshots.

## Audited surfaces

| Surface | Competitor benchmark | NOX before | Verdict | Action |
|---|---|---|---|---|
| Main menu / loading chrome | polished clients use branded but quiet launch surfaces | already coherent NOX Studio branding, modern dark surface, no vanilla-box look | kept | not redesigned |
| HudEditorScreen | competitor HUDs often fixed or only partially draggable | real drag/drop editor, snapping, persisted layout, per-element reset | kept | not redesigned |
| HUD lead arrow | Corz top-down radar / Anubis region map clarity | direct "type + confidence + distance" answer without forcing map reading | kept | not redesigned |
| SusMap card | Corz SusChunkFinderV2 top-down map | already chunk grid, score colors, instant rims, player arrow, nearest footer | kept for this pass | not redesigned; functional radar path retained |
| Studio ClickGUI information architecture | Meteor/Anubis-style organized module browsing; Euphoria polished grouped GUI | **loser**: raw legacy category list exposed individual modules (`KillAura`, `AutoTotem`, `Criticals`, `Velocity`...) despite curated suites | loser | structural redesign |

## Confirmed loser and redesign
The ClickGUI problem was not color or spacing. It was information architecture: the monster-client suite model existed in `ModuleManager`, but the active Studio UI flattened it back into a raw module pile. That defeated curation and made NOX look like a feature pile.

Redesign implemented in `src/main/java/dev/noxclient/gui/NoxClickGui.java`:
- top-level browsing now hides grouped member modules and shows curated suite cards;
- suite rows display member counts;
- clicking a suite body drills into its member folder;
- folder view gets a `← Suite` back header;
- the far-right toggle still arms/disarms the suite;
- search intentionally flattens all modules so power users can jump directly to a member;
- RMB still exposes the suite anchor's own settings.

This is a selective structural redesign using the existing NVG/design tokens, not a wholesale visual rewrite.

## Before evidence
- `.unlazy/nox-monster/visual/before-menu.png` — valid PNG, title/menu baseline.
- `.unlazy/nox-monster/visual/before-clickgui.png` — valid PNG, raw legacy module list; shows the losing behavior.

## After evidence
- `.unlazy/nox-monster/visual/after-clickgui.png` — valid PNG, curated top-level suite rows (`Combat`, `Movement`, `Elytra`...) with member counts.
- `.unlazy/nox-monster/visual/after-suite-folder.png` — valid PNG, drilled Combat folder showing member modules with direct controls and a back header.

## Result
NOX now keeps the polished surfaces that already beat or match competitors and redesigns only the proven loser. The visual system remains consistent; the meaningful upgrade is curation and navigation depth.
