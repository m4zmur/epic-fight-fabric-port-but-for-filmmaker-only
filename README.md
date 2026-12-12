# Epic Fight — Fabric 1.21.1 port (personal)

Personal-use Fabric port of **Epic Fight 21.17.3** for Minecraft **1.21.1**. This repo is
the **ingredient list**: the GPLv3 Java source, the porting notes and the exact build
steps. Clone it, build it yourself, and you get your own jar.

**All assets (textures, models, sounds, animations, native libs) are All Rights Reserved**
by the Epic Fight Team, so they are *not* included here. Only the code is shared.

- Release / progress log: [v21.17.3-mc1.21.1](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v21.17.3-mc1.21.1)
- Build logs and test reports: [issue #1](https://github.com/m4zmur/epic-fight-port-fabric/issues/1)

> **No jar is attached anywhere** — the idea is that you build it yourself from this
> source. If you just want the finished jar, DM **mura#5666** (`murawashere`) on
> Discord. Personal use only; please don't redistribute the jar or its assets.
>
> A fresh clone has no `assets/` folder: it compiles fine, but the jar will have no
> textures, sounds or animations. If you have the ARR assets, drop them into
> `src/main/resources/assets/` locally before building.

---

## Epic Fight 21.17.3 — Minecraft 1.21.1

Fabric port based on the community 1.21.1 port `remmaou/EpicFight`
(`21.17.3-fabric.1`), fixed and verified locally in this repository.

- Minecraft **1.21.1**, Fabric Loader **0.16.14+**, Java **21**
- Requires **Fabric API 0.116.11+1.21.1**
- **Forge Config API Port 21.1.6 is bundled** inside the jar (jar-in-jar)
- Optional: Mod Menu for the in-game config screen
- Build output: `build/libs/epicfight-fabric-21.17.3-fabric.1.jar`
- Client startup and world load verified locally (integrated server); see issue #1
- Includes the Nightfall add-on: Crimson Moon scythe, Shadow, Yamato, skills,
  animations, particles and 3D weapon meshes

### Build

Needs **Java 21** on your `PATH` (nothing else to configure):

```bat
gradlew.bat build
```

Output: `build/libs/epicfight-fabric-21.17.3-fabric.1.jar` (and `-sources.jar`).
If `java -version` is not 21, set `JAVA_HOME` to a JDK 21 first:

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
```

Run the game:

```bat
gradlew.bat runClient
gradlew.bat runClient --args="--quickPlaySingleplayer world"
```

Optional compat modules: `gradlew.bat build -Pcompat=iris,playeranimator,firstperson,skinlayers3d`.

### Notes

- The upstream port had never been compiled by its author; the first build here
  needed two compile fixes (Nightfall data-key registry name, missing `LOCKON_ROTATE`
  entity state) plus one runtime fix (three animation builders sharing the `efn`
  namespace). Details in [`PORTING-REPORT.md`](PORTING-REPORT.md).
- **Dedicated servers are not supported yet.** Common classes still reference client
  classes (`LocalPlayer`), which Fabric rejects in a server environment. Singleplayer
  and LAN worlds (integrated server) are unaffected.
- Geckolib, AzureLib, Controlify, JEI, Shoulder Surfing, KubeJS and Curios compat are
  not ported; see the upstream `PORTING_STATUS.md`.

## Layout

| Path | Contents |
|---|---|
| `.` (repo root) | The 1.21.1 Gradle project — build from here |
| `src/` | Mod source (Java + resources) |
| `libs/` | Local dependency jars |
| `tools/` | Helper scripts (MC asset download, source grab) |
| `PORTING-REPORT.md` | 1.21.1 porting report |
| `NIGHTFALL_PORT.md` | Nightfall weapons port notes |
| `README-UPSTREAM.md` | Upstream Epic Fight README |

## Legal

- Java source is derived from the official Epic Fight sources, licensed **GPLv3** —
  see `LICENSE`.
- **All assets** (textures, models, sounds, animations, native libs) are
  **All Rights Reserved** by the Epic Fight Team — see `LICENSE-ASSETS`.
  They are not part of this repository and are not attached to the releases.
- Release pages are kept as a progress record only. Want to try a build?
  DM **mura#5666** (`murawashere`) on Discord.

Epic Fight is created by Yesman and contributors: <https://github.com/Epic-Fight/epicfight>

---

# Terjemahan Indonesia

# Epic Fight — port Fabric 1.21.1 (pribadi)

Port Fabric untuk pemakaian pribadi dari **Epic Fight 21.17.3** untuk Minecraft
**1.21.1**. Repo ini isinya **bahan-bahannya**: source Java GPLv3, catatan porting, dan
langkah build yang jelas. Clone, build sendiri, hasilnya jar kamu sendiri.

**Semua aset (tekstur, model, suara, animasi, native lib) All Rights Reserved** milik
Epic Fight Team, jadi *tidak* disertakan di sini. Yang dibagikan cuma kodenya.

- Release / catatan progres: [v21.17.3-mc1.21.1](https://github.com/m4zmur/epic-fight-port-fabric/releases/tag/v21.17.3-mc1.21.1)
- Log build dan laporan uji: [issue #1](https://github.com/m4zmur/epic-fight-port-fabric/issues/1)

> **Jar tidak dilampirkan di mana pun** — niatnya biar kalian build sendiri dari source
> ini. Kalau cuma mau jar siap pakai, DM **mura#5666** (`murawashere`) di Discord.
> Hanya untuk pemakaian pribadi; jangan didistribusikan ulang jar atau asetnya.
>
> Clone baru tidak punya folder `assets/`: kodenya tetap bisa dikompilasi, tapi jar-nya
> tanpa tekstur, suara, atau animasi. Kalau punya aset ARR-nya, taruh lokal di
> `src/main/resources/assets/` sebelum build.

## Epic Fight 21.17.3 — Minecraft 1.21.1

Port Fabric berbasis port 1.21.1 komunitas `remmaou/EpicFight` (`21.17.3-fabric.1`),
diperbaiki dan diverifikasi secara lokal di repo ini.

- Minecraft **1.21.1**, Fabric Loader **0.16.14+**, Java **21**
- Wajib **Fabric API 0.116.11+1.21.1**
- **Forge Config API Port 21.1.6 sudah dibundel** di dalam jar (jar-in-jar)
- Opsional: Mod Menu untuk layar config di dalam game
- Hasil build: `build/libs/epicfight-fabric-21.17.3-fabric.1.jar`
- Startup client dan load dunia sudah diverifikasi lokal (integrated server); lihat issue #1
- Termasuk add-on Nightfall: sabit Crimson Moon, Shadow, Yamato, skill, animasi,
  partikel, dan mesh senjata 3D

### Build

Butuh **Java 21** di `PATH` (nggak perlu set apa-apa lagi):

```bat
gradlew.bat build
```

Hasil: `build/libs/epicfight-fabric-21.17.3-fabric.1.jar` (dan `-sources.jar`).
Kalau `java -version` bukan 21, set `JAVA_HOME` ke JDK 21 dulu:

```bat
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot
```

Jalanin game:

```bat
gradlew.bat runClient
gradlew.bat runClient --args="--quickPlaySingleplayer world"
```

Modul kompat opsional: `gradlew.bat build -Pcompat=iris,playeranimator,firstperson,skinlayers3d`.

### Catatan

- Port upstream belum pernah dikompilasi oleh pembuatnya; build pertama di sini butuh
  dua perbaikan kompilasi (nama registry data-key Nightfall, `LOCKON_ROTATE` entity state
  yang hilang) plus satu perbaikan runtime (tiga animation builder memakai namespace `efn`
  yang sama). Detail di [`PORTING-REPORT.md`](PORTING-REPORT.md).
- **Dedicated server belum didukung.** Kelas common masih mereferensikan kelas client
  (`LocalPlayer`), yang ditolak Fabric di environment server. Dunia singleplayer dan LAN
  (integrated server) tidak terpengaruh.
- Kompat Geckolib, AzureLib, Controlify, JEI, Shoulder Surfing, KubeJS, dan Curios belum
  diporting; lihat `PORTING_STATUS.md` upstream.

## Struktur

| Path | Isi |
|---|---|
| `.` (root repo) | Proyek Gradle 1.21.1 — build dari sini |
| `src/` | Source mod (Java + resources) |
| `libs/` | Jar dependency lokal |
| `tools/` | Skrip bantu (download aset MC, ambil source) |
| `PORTING-REPORT.md` | Laporan porting 1.21.1 |
| `NIGHTFALL_PORT.md` | Catatan port senjata Nightfall |
| `README-UPSTREAM.md` | README asli Epic Fight |

## Legal

- Source Java diturunkan dari source resmi Epic Fight, lisensi **GPLv3** —
  lihat `LICENSE`.
- **Semua aset** (tekstur, model, suara, animasi, native lib) berstatus
  **All Rights Reserved** milik Epic Fight Team — lihat `LICENSE-ASSETS`.
  Asetnya tidak ada di repo ini dan tidak dilampirkan di release.
- Halaman release hanya catatan progres. Kalau mau coba build-nya, DM **mura#5666**
  (`murawashere`) di Discord.

Epic Fight dibuat oleh Yesman dan kontributor: <https://github.com/Epic-Fight/epicfight>
