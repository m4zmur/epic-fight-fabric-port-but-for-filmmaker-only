# Epic Fight 21.17.3 — Fabric 1.21.1 port

Personal-use Fabric port of **Epic Fight 21.17.3** for Minecraft **1.21.1**.

- Base: community Fabric 1.21.1 port `remmaou/EpicFight` (`21.17.3-fabric.1`)
- Toolchain: Java 21, Gradle 8.14.3, Fabric Loom 1.11.8, Mojang mappings
- Runtime: Fabric Loader 0.16.14+, Fabric API 0.116.11+1.21.1
- Forge Config API Port 21.1.6 is bundled jar-in-jar; only Fabric API is needed
- Built jar: `build/libs/epicfight-fabric-21.17.3-fabric.1.jar`
- Source jar: `build/libs/epicfight-fabric-21.17.3-fabric.1-sources.jar`

## Build

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
cd fabric-1.21.1
gradlew.bat build
```

Optional compat modules are compiled only when requested:

```bat
gradlew.bat build -Pcompat=iris,playeranimator,firstperson,skinlayers3d
```

## What was fixed in this repository

The upstream port had never been compiled or run by its author. This repo is the
first locally verified build.

### Compile

1. `nightfall/NightfallSkillDataKeys.java` used `NightfallRegistries.SKILL_DATA_KEYS`;
   the actual field is `DATA_KEYS`.
2. `nightfall/YamatoAnimations.java` used `EntityState.LOCKON_ROTATE`, which does not
   exist in 1.21.1 (it is absent from the official 1.21.1 branch too). Added the state
   factor with default `true`; only the Nightfall Yamato animations read it.

### Runtime

3. `Animation builder namespace 'efn' already exists!` — three Nightfall animation
   classes each registered their own builder for the same namespace. They are now
   composed into a single `newBuilder("efn", ...)` in `NightfallMod`.
4. Client crash in `EpicFightFabricClient.registerRenderers`:
   `AuthenticationHelperImpl.loadPlayerSkin()` calls `PlayerInfo.getSkin()` while
   `Minecraft.skinManager` is still null (the client entrypoint runs inside the
   `Minecraft` constructor). The call now runs on `CLIENT_STARTED`, when the skin
   manager exists.

### Existing upstream fixes kept

- Deferred registry registration order follows the vanilla registry iteration order.
- Forge Config API Port listeners are attached before `register()`.
- Nightfall holder classes are bootstrapped before registries are frozen.
- Everything from `PORTING_STATUS.md` (rounds 1–17).

## Nightfall content

The 1.21.1 build includes the previously ported Nightfall add-on:

- `efn:crimson_moon` scythe, `efn:shadow` variant, `efn:yamato`
- Scythe / Yamato animations, skills, Blood Power, Shadow Step
- Custom particles, sounds, item skins and 3D WeaponRenderer meshes

Details: `NIGHTFALL_PORT.md`, performance notes: `OPTIMASI.md`.

## Verification

| Test | Result |
|---|---|
| `gradlew build` | PASS (after fixes above) |
| `runClient` (quick play, superflat world, integrated server) | PASS — resource reload finished, player joined the world, no crash |
| Dedicated server | FAIL — known limitation, see below |

Verified client run: `Player368 joined the game`, `Loaded 1399 advancements`,
`Sound engine started`, no exception/crash report. Non-fatal log noise kept from
upstream: `epicfight:weapon_data` empty on first load, some leftover
`efn:biped/yamato/*` datapack animations without constructor info (skipped in dev),
and the cosmetics web server connection failing while offline.

### Dedicated server limitation

`runServer` currently stops during `EpicFightFabric.onInitialize` with:

```
java.lang.RuntimeException: Cannot load class net.minecraft.client.player.LocalPlayer
in environment type SERVER
```

The upstream code marks client-only members with `@ClientOnly`, but that annotation
has no effect on class loading. Fabric rejects client classes on a dedicated server,
while several common classes (`EpicFightCapabilities`, skill classes, reload
listeners, ...) still reference them directly. Fixing it requires moving every
client-only method into client-side classes (or a side-split source set), which is a
larger refactor. Singleplayer and LAN worlds run the integrated server inside the
client environment and are unaffected.

## Layout

| Path | Contents |
|---|---|
| `src/main/java/` | Common + client code (Fabric port) |
| `src/main/resources/` | Assets, data, mixins, access widener |
| `src/compat/` | Optional compat modules, compiled with `-Pcompat=` |
| `_pending/` | Upstream compat sources not wired into the build yet |
| `libs/` | Local jars for optional compat (3D Skin Layers) |
| `.github/workflows/build.yml` | CI build (core + compat matrix) |

## Legal

- Java source derives from the official Epic Fight sources, **GPLv3** — `LICENSE`.
- **All assets** (textures, models, sounds, animations, meshes) are **All Rights
  Reserved** by the Epic Fight Team / Nightfall authors — `LICENSE-ASSETS`.
  They are included for personal use only. Do not redistribute the jar or assets.
- Nightfall weapons and assets are from Epic Fight Nightfall (personal-use port).

Epic Fight: <https://github.com/Epic-Fight/epicfight>
