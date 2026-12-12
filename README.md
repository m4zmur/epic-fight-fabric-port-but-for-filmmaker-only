# Epic Fight — personal Fabric ports

Two personal-use Fabric ports of the official **Epic Fight** sources (GPL code, All
Rights Reserved assets). Each folder is a complete, buildable Gradle project.

| Port | Minecraft | Version | Download |
|---|---|---|---|
| [`fabric/`](fabric/) | 1.20.1 | Epic Fight 20.15.2 | [v20.15.2](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v20.15.2) |
| [`fabric-1.21.1/`](fabric-1.21.1/) | 1.21.1 | Epic Fight 21.17.3 | [v21.17.3-mc1.21.1](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v21.17.3-mc1.21.1) |

Progress, build logs and test reports: [issue #1](https://github.com/m4zmur/epic-fight-port-fabric/issues/1).

> The release pages stay online as a progress log, but **the jar is not attached** — the
> bundled assets are All Rights Reserved. If you want to try a build, DM **@mura#5666**
> (`murawashere`) on Discord.
>
> A fresh clone only contains the GPLv3 code: there is no `assets/` folder, so it still
> compiles but the resulting jar has no textures, sounds or animations. Personal builds
> need the ARR assets placed locally.

---

## Minecraft 1.21.1 — Epic Fight 21.17.3

Fabric port based on the community 1.21.1 port `remmaou/EpicFight`
(`21.17.3-fabric.1`), fixed and verified locally in this repository.

- Minecraft **1.21.1**, Fabric Loader **0.16.14+**, Java **21**
- Requires **Fabric API 0.116.11+1.21.1**
- **Forge Config API Port 21.1.6 is bundled** inside the jar (jar-in-jar)
- Optional: Mod Menu for the in-game config screen
- Build output: `fabric-1.21.1/build/libs/epicfight-fabric-21.17.3-fabric.1.jar`
- Client startup and world load verified locally (integrated server); see issue #1
- Includes the Nightfall add-on: Crimson Moon scythe, Shadow, Yamato, skills,
  animations, particles and 3D weapon meshes

### Build

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
cd fabric-1.21.1
gradlew.bat build
```

Optional compat modules: `gradlew.bat build -Pcompat=iris,playeranimator,firstperson,skinlayers3d`.

### Notes

- The upstream port had never been compiled by its author; the first build here
  needed two compile fixes (Nightfall data-key registry name, missing `LOCKON_ROTATE`
  entity state) plus one runtime fix (three animation builders sharing the `efn`
  namespace). Details in [`fabric-1.21.1/PORTING-REPORT.md`](fabric-1.21.1/PORTING-REPORT.md).
- **Dedicated servers are not supported yet.** Common classes still reference client
  classes (`LocalPlayer`), which Fabric rejects in a server environment. Singleplayer
  and LAN worlds (integrated server) are unaffected.
- Geckolib, AzureLib, Controlify, JEI, Shoulder Surfing, KubeJS and Curios compat are
  not ported; see the upstream `PORTING_STATUS.md`.

---

## Minecraft 1.20.1 — Epic Fight 20.15.2

Personal port of the official **Epic Fight 20.15.2** (Forge, 1.20.1) source to
**Fabric 1.20.1**. Built on top of the community Fabric port `20.14.17`, with the
20.15.2 model-rebake / armor-deformation system merged in.

- Minecraft **1.20.1**, Fabric Loader **0.19.2+**, Java **17+**
- Requires **Fabric API 0.92.8+1.20.1**
- **Download:** [v20.15.2 release](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v20.15.2)
- Build output: `fabric/build/libs/epic-fight-20.15.2-mc1.20.1-fabric.jar`

### Build

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
cd fabric
gradlew.bat build
```

Toolchain is Java 21 with `release 17`. Loom resolves every dependency from Modrinth —
no local jars or private paths needed.

### What's in the 20.15.2 merge

- New armor "rebake" system — `yesman/epicfight/api/client/model/rebake/**` (28 classes)
- `SyncedModelLayer`, rewritten `PatchedLivingEntityRenderer` / `PresetRenderer` layer flow
- 20.15.2 `WearableItemLayer` (ArmorRebaker + skinned armor)
- New client mixins: `MixinRenderBuffers`, `AccessorRenderBuffersHolder$*`, `MixinRenderLayer`,
  plus the `shouldShowEntityOutlines` guard in `MixinLevelRenderer`
- Forge imports replaced with the local `forgecompat` shim; 1.20.5+ `ResourceLocation` API
  calls converted to 1.20.1 equivalents

Not ported: Curios and AzureLib compat (no Fabric 1.20.1 dependency available).
See `PORTING-NOTES.md` for the full list.

---

## Layout

| Path | Contents |
|---|---|
| `fabric/` | 1.20.1 Gradle project |
| `fabric-1.21.1/` | 1.21.1 Gradle project |
| `tools/` | Helper scripts (MC asset download, source grab) |
| `PORTING-NOTES.md` | 1.20.1 porting notes |
| `fabric-1.21.1/PORTING-REPORT.md` | 1.21.1 porting report |
| `fabric-1.21.1/NIGHTFALL_PORT.md` | Nightfall weapons port notes |

## Legal

- Java source is derived from the official Epic Fight sources, licensed **GPLv3** —
  see `fabric/LICENSE` and `fabric-1.21.1/LICENSE`.
- **All assets** (textures, models, sounds, animations, native libs) are
  **All Rights Reserved** by the Epic Fight Team — see the `LICENSE-ASSETS` files in
  each project. They are included only for personal use.
- **The ARR assets are not part of this repository and are not attached to the
  releases.** Only the GPLv3 Java source and the porting notes are published here;
  `assets/` folders exist only in a local build tree. Release pages are kept as a
  progress record. To try a build, DM **@mura#5666** (`murawashere`) on Discord.

Epic Fight is created by Yesman and contributors: <https://github.com/Epic-Fight/epicfight>

---

# Terjemahan Indonesia

# Epic Fight — port Fabric pribadi

Dua port Fabric untuk pemakaian pribadi dari source resmi **Epic Fight** (kode GPL,
aset All Rights Reserved). Tiap folder adalah proyek Gradle lengkap yang bisa di-build.

| Port | Minecraft | Versi | Download |
|---|---|---|---|
| [`fabric/`](fabric/) | 1.20.1 | Epic Fight 20.15.2 | [v20.15.2](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v20.15.2) |
| [`fabric-1.21.1/`](fabric-1.21.1/) | 1.21.1 | Epic Fight 21.17.3 | [v21.17.3-mc1.21.1](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v21.17.3-mc1.21.1) |

Progres, log build, dan laporan uji: [issue #1](https://github.com/m4zmur/epic-fight-port-fabric/issues/1).

> Halaman release tetap ada sebagai catatan progres, tapi **jar-nya tidak dilampirkan** —
> aset di dalamnya All Rights Reserved. Kalau mau coba build-nya, DM **@mura#5666**
> (`murawashere`) di Discord.
>
> Clone baru cuma berisi kode GPLv3: tidak ada folder `assets/`, jadi masih bisa
> dikompilasi tapi jar yang dihasilkan tanpa tekstur, suara, atau animasi. Build pribadi
> butuh aset ARR yang ditaruh sendiri secara lokal.

## Minecraft 1.21.1 — Epic Fight 21.17.3

Port Fabric berbasis port 1.21.1 komunitas `remmaou/EpicFight` (`21.17.3-fabric.1`),
diperbaiki dan diverifikasi secara lokal di repo ini.

- Minecraft **1.21.1**, Fabric Loader **0.16.14+**, Java **21**
- Wajib **Fabric API 0.116.11+1.21.1**
- **Forge Config API Port 21.1.6 sudah dibundel** di dalam jar (jar-in-jar)
- Opsional: Mod Menu untuk layar config di dalam game
- Hasil build: `fabric-1.21.1/build/libs/epicfight-fabric-21.17.3-fabric.1.jar`
- Startup client dan load dunia sudah diverifikasi lokal (integrated server); lihat issue #1
- Termasuk add-on Nightfall: sabit Crimson Moon, Shadow, Yamato, skill, animasi,
  partikel, dan mesh senjata 3D

### Build

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
cd fabric-1.21.1
gradlew.bat build
```

Modul kompat opsional: `gradlew.bat build -Pcompat=iris,playeranimator,firstperson,skinlayers3d`.

### Catatan

- Port upstream belum pernah dikompilasi oleh pembuatnya; build pertama di sini butuh
  dua perbaikan kompilasi (nama registry data-key Nightfall, `LOCKON_ROTATE` entity state
  yang hilang) plus satu perbaikan runtime (tiga animation builder memakai namespace `efn`
  yang sama). Detail di [`fabric-1.21.1/PORTING-REPORT.md`](fabric-1.21.1/PORTING-REPORT.md).
- **Dedicated server belum didukung.** Kelas common masih mereferensikan kelas client
  (`LocalPlayer`), yang ditolak Fabric di environment server. Dunia singleplayer dan LAN
  (integrated server) tidak terpengaruh.
- Kompat Geckolib, AzureLib, Controlify, JEI, Shoulder Surfing, KubeJS, dan Curios belum
  diporting; lihat `PORTING_STATUS.md` upstream.

## Minecraft 1.20.1 — Epic Fight 20.15.2

Port pribadi dari source resmi **Epic Fight 20.15.2** (Forge, 1.20.1) ke
**Fabric 1.20.1**. Dibangun di atas port Fabric komunitas `20.14.17`, dengan sistem
model-rebake / armor-deformation 20.15.2 di-merge.

- Minecraft **1.20.1**, Fabric Loader **0.19.2+**, Java **17+**
- Wajib **Fabric API 0.92.8+1.20.1**
- **Download:** [release v20.15.2](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v20.15.2)
- Hasil build: `fabric/build/libs/epic-fight-20.15.2-mc1.20.1-fabric.jar`

### Build

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
cd fabric
gradlew.bat build
```

Toolchain Java 21 dengan `release 17`. Loom mengambil semua dependency dari Modrinth —
tidak perlu jar lokal atau path privat.

### Isi merge 20.15.2

- Sistem armor "rebake" baru — `yesman/epicfight/api/client/model/rebake/**` (28 kelas)
- `SyncedModelLayer`, alur layer `PatchedLivingEntityRenderer` / `PresetRenderer` yang ditulis ulang
- `WearableItemLayer` 20.15.2 (ArmorRebaker + skinned armor)
- Mixin client baru: `MixinRenderBuffers`, `AccessorRenderBuffersHolder$*`, `MixinRenderLayer`,
  plus guard `shouldShowEntityOutlines` di `MixinLevelRenderer`
- Import Forge diganti shim `forgecompat` lokal; pemanggilan `ResourceLocation` 1.20.5+
  dikonversi ke padanan 1.20.1

Belum diporting: kompat Curios dan AzureLib (tidak ada dependency Fabric 1.20.1).
Lihat `PORTING-NOTES.md` untuk daftar lengkap.

## Struktur

| Path | Isi |
|---|---|
| `fabric/` | Proyek Gradle 1.20.1 |
| `fabric-1.21.1/` | Proyek Gradle 1.21.1 |
| `tools/` | Skrip bantu (download aset MC, ambil source) |
| `PORTING-NOTES.md` | Catatan porting 1.20.1 |
| `fabric-1.21.1/PORTING-REPORT.md` | Laporan porting 1.21.1 |
| `fabric-1.21.1/NIGHTFALL_PORT.md` | Catatan port senjata Nightfall |

## Legal

- Source Java diturunkan dari source resmi Epic Fight, lisensi **GPLv3** —
  lihat `fabric/LICENSE` dan `fabric-1.21.1/LICENSE`.
- **Semua aset** (tekstur, model, suara, animasi, native lib) berstatus
  **All Rights Reserved** milik Epic Fight Team — lihat file `LICENSE-ASSETS` di tiap
  proyek. Disertakan hanya untuk pemakaian pribadi.
- **Aset ARR tidak ada di repo ini dan tidak dilampirkan di release.** Yang dipublikasikan
  hanya source Java GPLv3 dan catatan porting; folder `assets/` cuma ada di build lokal.
  Halaman release tetap dipertahankan sebagai catatan progres. Kalau mau coba build-nya,
  DM **@mura#5666** (`murawashere`) di Discord.

Epic Fight dibuat oleh Yesman dan kontributor: <https://github.com/Epic-Fight/epicfight>
