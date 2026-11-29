# CorzClient — RE digest

Source: `VMs/tools/jars/CorzClient.jar` (112MB, 2709 classes). Decomp: `.unlazy/dsmp-max/decomp/corz-src/` (1316 java). Obfuscated: `gg/corz/**` single-letter names, string-heavy.

## What it is
- `gg/corz/iIlIilIlIllIilIl.java` (46k lines): schematic/build engine — "schematic piston", build-access planner, frontier, restock container. Base BUILDER bot, not finder.
- Named mixins reveal the real subsystems: `MixinClientPlayerInteractionManagerProbe` (same START_DESTROY probe family as Anubis — confirms the technique is Corz-derived/shared), `AccessorPendingUpdateManager`, `AccessorClientWorldPending`, `MixinClientWorldBlockUpdate`, `MixinWorldSetBlockState`, `MixinEntityMobEsp`, `MixinWorldRendererTracers`, `FarmLag` culls, `FakeCoords`, `Brainrot`, `CustomSky`, `ThemeMusic`, `NameProtect`, `CreamyKeys`, `KnifePack`, `MixinScoreboardFakeStats`, `MixinItemModelManager`.
- `com.corz.client.mixins` + `EngineHandler`, `CorzPreLaunch` loader.
- Chunk-level finders: none — no SusChunk/prime-chunk/base-finder classes anywhere in either jar (verified by listing grep below). The only chunk-adjacent mixins are `MixinClientWorldBlockUpdate`/`MixinWorldSetBlockState` (per-block taps for the builder, not a chunk scanner).

## Basefinding-relevant takeaways
1. The probe exploit (`...ManagerProbe`) exists in Corz too — the *InteractionManager probe accessor* pattern (`AccessorPendingUpdate*`/`AccessorClientWorldPending`) is how they read the prediction queue to confirm block-state leaks without extra packets. Worth studying if T6 is ever implemented: read pending-update manager instead of blind re-probes.
2. MobEsp/tracers/fake-coords are donor SMP troll features, no intel value.
3. No SusChunk/light-cache family visible at class level — Corz's finder surface is thin vs Anubis/67; its strength is the builder.
4. `MixinClientWorldBlockUpdate`/`MixinWorldSetBlockState` = per-block-update taps feeding the builder + esp — same hook family our ActivityFind uses.

## Jar variant comparison: CorzClient.jar vs CorzClientCrackedBYM4.jar
Two different jars were compared class-listing-wise (`.unlazy/dsmp-max/decomp/corz-m4/jar-listing.txt`):

- **CorzClient.jar** (105MB, 3182 entries): obfuscated `gg/corz/**` single-letter classes — the 46k-line schematic base-builder engine lives here.
- **CorzClientCrackedBYM4.jar** (138MB, 3693 entries): deobfuscated/renamed `com/corz/**` + `corzbot/**` packages — `corzbot/Bot`, `corzbot/Aim`, `LocalCombat`, `LocalBuilderSelector`, `LocalBranding`, `Bridge*` loader chain. The crack renamed classes but it's the SAME client family: `MixinClientPlayerInteractionManagerProbe` present in both.
- Finder-surface grep on the M4 listing (chunk|finder|light|base|scan|amethyst|geode|suspic|prime|probe|bypass|grim|timer|aura|packet): only `AccessorEntityS2CPacket`, `AccessorPlayerInteractEntityC2SPacket`, `MixinClientPlayerInteractionManagerProbe`, `MixinLightmapCustomWorld`, `MixinLightmapTextureManager` — NO SusChunk/light-cache/base-finder classes in either variant.
- The `corzbot` package is a combat/build aim-bot layer (not chunk basefinding). Neither variant adds basefinding intel over Anubis/67/ZYRON.

## Verdict
Corz is a builder/troll client: the shared technique worth keeping is the pending-update-queue probe readout (T6 probe confirmation channel). Neither jar variant ships a chunk scanner, light cache, or base finder comparable to Anubis PrimeChunkFinder / 67Client ServerLightCache. No new passive signals beyond the matrix.
