# Epic Fight 20.15.2 — Fabric 1.20.1 port

Personal port of the official **Epic Fight 20.15.2** (Forge, 1.20.1, GPL) source to
**Fabric 1.20.1**. Built on top of the community Fabric port `20.14.17`, with the
20.15.2 model-rebake / armor-deformation system merged in.

- Minecraft **1.20.1**, Fabric Loader **0.19.2+**, Java **17+**
- Requires **Fabric API 0.92.8+1.20.1**
- **Download:** [v20.15.2 release](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v20.15.2)
- Build output: `fabric/build/libs/epic-fight-20.15.2-mc1.20.1-fabric.jar`

## Build

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
cd fabric
gradlew.bat build
```

Toolchain is Java 21 with `release 17`. Loom resolves every dependency from Modrinth —
no local jars or private paths needed.

## Layout

| Path | Contents |
|---|---|
| `fabric/` | The Gradle project (this is what you build) |
| `tools/` | Helper scripts (MC asset download, source grab) |
| `PORTING-NOTES.md` | Detailed porting notes, what changed, known log noise |

## What's in the 20.15.2 merge

- New armor "rebake" system — `yesman/epicfight/api/client/model/rebake/**` (28 classes)
- `SyncedModelLayer`, rewritten `PatchedLivingEntityRenderer` / `PresetRenderer` layer flow
- 20.15.2 `WearableItemLayer` (ArmorRebaker + skinned armor)
- New client mixins: `MixinRenderBuffers`, `AccessorRenderBuffersHolder$*`, `MixinRenderLayer`,
  plus the `shouldShowEntityOutlines` guard in `MixinLevelRenderer`
- Forge imports replaced with the local `forgecompat` shim; 1.20.5+ `ResourceLocation` API
  calls converted to 1.20.1 equivalents

Not ported: Curios and AzureLib compat (no Fabric 1.20.1 dependency available).
See `PORTING-NOTES.md` for the full list.

## Legal

- Java source is derived from the official Epic Fight sources, licensed **GPLv3** —
  see `fabric/LICENSE`.
- **All assets** (textures, models, sounds, animations, native libs) are
  **All Rights Reserved** by the Epic Fight Team — see `fabric/LICENSE-ASSETS`.
  They are included only for personal use. Do not redistribute this jar or its assets.

Epic Fight is created by Yesman and contributors: <https://github.com/Epic-Fight/epicfight>
