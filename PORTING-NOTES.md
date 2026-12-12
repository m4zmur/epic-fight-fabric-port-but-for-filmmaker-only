# Epic Fight 20.15.2 — Fabric 1.20.1 port

Status: **working build** (client-tested in dev, server-tested in dev).
Output: `dist/epic-fight-20.15.2-mc1.20.1-fabric.jar` (SHA-256 `8F8EAB941B59C2481DFF6D64CED5EB9ACE46CBA271ABBEBDCAD38D4FF3BD72D8`).

## Install

1. Minecraft **1.20.1**, Fabric Loader **0.19.2+**, Java **17+**.
2. Fabric API **0.92.8+1.20.1** (required).
3. Drop the jar into `.minecraft/mods`.

Optional mods that have compat code in the jar: Better Combat, Controlify, GeckoLib, Iris,
Player Animator, Shoulder Surfing Reloaded, First Person Model, 3D Skin Layers, JEI,
Trinkets, Forge Config API Port, Mod Menu. None are required to start.

## Legal

- Java source is a port of the official Epic Fight 20.15.2 Forge sources (GPL).
- All assets (textures, models, sounds, animations) remain **All Rights Reserved** by the
  Epic Fight authors; they are included only because the jar was supplied for personal use.
  Do **not** redistribute this jar or its assets.

## What was ported

Base: community Fabric port `20.14.17` (Mojmap, Fabric entrypoints, `yesman.epicfight.forgecompat`
shim). The 20.15.2 delta that matters in code was merged on top:

- New armor "rebake" system — `yesman/epicfight/api/client/model/rebake/**` (28 classes).
- `SyncedModelLayer` (fallback layer that keeps unclaimed vanilla layers in sync with EF poses).
- `PatchedLivingEntityRenderer` rewritten to 20.15.2 (`claimLayer`, `handlerFor`, fallback layer).
- `PresetRenderer` updated to the same layer-resolution flow.
- `WearableItemLayer` replaced with the 20.15.2 version (ArmorRebaker + skinned armor).
- `ClientModBusEvent`: `ModelRebaker.clear()` + `BodyDeformation.invalidateRest()` on renderer reload.
- `EpicFightGraphicOptionScreen`: model export now uses `ArmorRebaker.exportModels`.
- New client mixins: `MixinRenderBuffers`, `AccessorRenderBuffersHolder$OfLevelRenderer/$OfMinecraft`,
  `MixinRenderLayer`; `MixinLevelRenderer` got the `shouldShowEntityOutlines` guard so the
  offscreen capture path never enables outline rendering.
- `EntitySnapshot` / `FirstPersonRenderer` adapted to the new APIs.
- Removed Forge-only imports (replaced with `forgecompat` equivalents) and 1.20.5+
  `ResourceLocation.fromNamespaceAndPath/parse` calls (1.20.1 uses constructors / `tryParse`).

Not ported / disabled:

- Curios compat (`CuriosCompat.java` is excluded from compilation; no Curios dependency).
- AzureLib compat (excluded; AzureLib is not available as a Fabric 1.20.1 dependency here).
- `net.minecraftforge` TRender/TRansition jars are `compileOnly`; 3D Skin Layers ships its own
  Fabric versions.

## Build

```
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
gradlew.bat build
```

Toolchain is Java 21 with `release 17`. Loom downloads/remaps every dependency from Modrinth;
no private paths or local jars are needed.

## Verification done

- `compileJava`, `build`, `remapJar` pass; jar contains remapped (intermediary) classes,
  refmap entries for all new mixins, access widener and full asset tree.
- `runServer` reaches `Done (4.6s)` with Epic Fight registries loaded.
- `runClient` (flat dev world, quick-play): main menu, world join, third-person camera,
  diamond armor rendering (rebake path), walking animation deforming armor correctly,
  sword in hand, mob rendering, death screen — no exceptions in the log.

Known benign log noise:

- `No data fixer registered for ...` (custom entities).
- `Can't load layer file ... waveycapes.json` (Wavey Capes not installed).
- `@Final field ... MixinWitherBoss` warnings (Forge-style fields, harmless).
- `MixinEntity` `onAddedToWorld()V` target is Forge-only; that hook is inert on Fabric.

## Workspace layout

- `fabric/` — working Gradle project (this is what you build).
- `reference/src/` — extracted official 20.15.2 Forge sources (reference only).
- `reference/flood/`, `reference/remmaou/` — community ports used as references.
- `backup-20.14.17/` — source snapshot of the pre-merge baseline.
- `dist/` — built jars.
