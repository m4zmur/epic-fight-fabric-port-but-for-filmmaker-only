# Epic Fight Fabric Port but for Filmmaker Only

Personal-use Fabric port of **Epic Fight 21.17.3** for Minecraft **1.21.1**, tuned for
**film-making**: Flashback replays record the combat and locomotion animations, and the
camera automation that gets in the way of a shot (auto lock-on, target outline) is gone.
This repo is the **ingredient list**: the GPLv3 Java source, the porting notes and the
exact build steps. Clone it, build it yourself, and you get your own jar.

**All assets (textures, models, sounds, animations, native libs) are All Rights Reserved**
by the Epic Fight Team, so they are *not* included here. Only the code is shared.

- Release / progress log: [v21.17.3-mc1.21.1](https://github.com/m4zmur/epic-fight-fabric-port-but-for-filmmaker-only/releases/tag/v21.17.3-mc1.21.1)
- Build logs and test reports: [issue #1](https://github.com/m4zmur/epic-fight-fabric-port-but-for-filmmaker-only/issues/1)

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
- Client startup, world load and **dedicated server** boot verified locally; see issue #1
- **Pure Epic Fight build.** The Nightfall add-on (Crimson Moon scythe, Shadow, Yamato,
  its skills, animations, particles and 3D meshes) has been removed entirely, so the
  creative tab, skill book and recipes only contain Epic Fight content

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

### Flashback replays

1. Put **Flashback** (Fabric, 1.21.x) next to the Epic Fight jar.
2. Start a recording, walk/sprint/sneak, fight with weapons and skills, then stop it and open
   the replay.
3. Attacks, skills, dodges **and locomotion** (walk/run/sneak) should look the same as they
   did live.

While a recording is active Epic Fight keeps client-side prediction and echoes the resulting
animation and movement-input packets back to the recording client, so the replay file contains
the same stream a live client receives. Flashback only records clientbound packets and never
gives the recording client its own tracking updates, hence the echo.

For third-person replay shots, set `advanced.disableThirdPersonCancel` to `true` in
`config/flashback/flashback.json` — Flashback otherwise forces the replay camera back to first
person — then press F5 inside the replay.

### Flashback Actors

Flashback Actors takes are supported on a best-effort basis:

- Actor clones now derive WALK/RUN from their actual recorded movement, so takes animate even
  though clones never receive the live movement-input packets.
- Epic Fight attack animations are forwarded to the take recorder as swing events, because
  Epic Fight cancels the vanilla swing. Enable **Actor combat** in the Flashback Actors settings
  when a live take should also register hits/damage; with combat off the swing is still recorded,
  but targets are not damaged. A take replayed from an existing recording captures the swing only,
  since replay playback does not re-simulate damage.
- The clone replays a vanilla arm swing, not the exact Epic Fight weapon animation; Flashback
  Actors has no public hook for custom attack animations yet.
- Skill-data packets such as `epicfight:sheath` no longer throw when a replay restores a key
  this client did not register.

### Filmmaker mode

- The whole Epic Fight in-game HUD (stamina bar, skill icons, passives, charging bar) is hidden
  by default. Re-enable it with **Hide In-Game HUD** in the Epic Fight settings screen (UI tab)
  or `ingame.ui.hide_ingame_hud=false` in `config/epicfight-client.toml`. The HUD editor still
  previews every element, so positions stay editable.
- The creative tab lists Epic Fight items and skills only. The Nightfall add-on is gone from
  the build (registrations, client renderers, datapack files and `assets/efn`), so no extra
  weapons, skill books, particles or sounds sit next to the vanilla set.

### Notes

- The upstream port had never been compiled by its author; the first build here
  needed two compile fixes (Nightfall data-key registry name, missing `LOCKON_ROTATE`
  entity state). See the commit history for the exact patches.
- **Dedicated servers are supported.** The platform layer is Fabric-native: packets are
  registered and sent with `PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`,
  clientbound handlers live in client-only classes, and client events are dispatched through
  Epic Fight's own typed event hooks instead of a NeoForge-style bus. Registries use Fabric
  registry callbacks, so a server never loads client classes.
- **Flashback replays** work by echoing Epic Fight's client-predicted animations back to the
  recording client while a recording is active (`compat/flashback/FlashbackCompat`), so the
  recorded payload stream contains the same packets a normal client receives.
- Geckolib, AzureLib, Controlify, JEI, Shoulder Surfing, KubeJS and Curios compat are
  not ported.

## Layout

| Path | Contents |
|---|---|
| `.` (repo root) | The 1.21.1 Gradle project — build from here |
| `src/` | Mod source (Java + resources) |
| `libs/` | Local dependency jars |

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

# Epic Fight Fabric Port but for Filmmaker Only — port Fabric 1.21.1 (pribadi)

Port Fabric untuk pemakaian pribadi dari **Epic Fight 21.17.3** untuk Minecraft
**1.21.1**, dioptimalkan buat **bikin film**: replay Flashback merekam animasi combat dan
animasi gerak, dan otomatisasi kamera yang mengganggu pengambilan gambar (auto lock-on,
outline target) sudah dihilangkan. Repo ini isinya **bahan-bahannya**: source Java GPLv3,
catatan porting, dan langkah build yang jelas. Clone, build sendiri, hasilnya jar kamu sendiri.

**Semua aset (tekstur, model, suara, animasi, native lib) All Rights Reserved** milik
Epic Fight Team, jadi *tidak* disertakan di sini. Yang dibagikan cuma kodenya.

- Release / catatan progres: [v21.17.3-mc1.21.1](https://github.com/m4zmur/epic-fight-fabric-port-but-for-filmmaker-only/releases/tag/v21.17.3-mc1.21.1)
- Log build dan laporan uji: [issue #1](https://github.com/m4zmur/epic-fight-fabric-port-but-for-filmmaker-only/issues/1)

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
- Startup client, load dunia, dan boot **dedicated server** sudah diverifikasi lokal; lihat issue #1
- **Build Epic Fight murni.** Add-on Nightfall (sabit Crimson Moon, Shadow, Yamato, skill,
  animasi, partikel, dan mesh 3D-nya) dihapus seluruhnya, jadi creative tab, skill book, dan
  recipe hanya berisi konten Epic Fight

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

### Replay Flashback

1. Taruh **Flashback** (Fabric, 1.21.x) di samping jar Epic Fight.
2. Mulai rekam, jalan/lari/jongkok, bertarung pakai senjata/skill, lalu stop dan buka replay-nya.
3. Serangan, skill, dodge, **dan animasi gerak** (jalan/lari/jongkok) harus tampil sama seperti
   saat dimainkan langsung.

Selama merekam, Epic Fight tetap memakai prediksi di sisi client dan menggemakan paket animasi
serta paket input gerak kembali ke client yang merekam, jadi file replay berisi stream yang sama
dengan yang diterima client saat bermain. Flashback hanya merekam paket clientbound dan tidak
pernah mengirim update tracking ke client yang merekam, karena itu perlu digemakan.

Untuk shot replay sudut ketiga (third person), set `advanced.disableThirdPersonCancel` ke `true`
di `config/flashback/flashback.json` — kalau tidak, Flashback memaksa kamera replay kembali ke
first person — lalu tekan F5 di dalam replay.

### Flashback Actors

Take di Flashback Actors didukung secara best-effort:

- Clone actor sekarang mengambil WALK/RUN dari gerakan rekamannya, jadi take tetap beranimasi
  walaupun clone tidak pernah menerima paket input gerak secara live.
- Animasi serangan Epic Fight diteruskan ke perekam take sebagai event swing, karena Epic Fight
  membatalkan swing vanilla. Nyalakan **Actor combat** di setting Flashback Actors kalau take
  live juga perlu mencatat hit/damage; kalau combat mati, swing tetap terekam tetapi target tidak
  menerima damage. Take yang diputar ulang dari rekaman lama hanya menangkap swing-nya, karena
  playback replay tidak menyimulasikan damage.
- Clone memutar swing tangan vanilla, bukan animasi senjata Epic Fight yang persis sama;
  Flashback Actors belum menyediakan hook publik untuk animasi serangan custom.
- Paket skill-data seperti `epicfight:sheath` tidak lagi melempar error saat replay memulihkan
  key yang belum terdaftar di client.

### Mode pembuat film

- Seluruh HUD Epic Fight di dalam game (bar stamina, ikon skill, passive, bar charging) disembunyikan
  secara default. Nyalakan lagi lewat **Hide In-Game HUD** di layar setting Epic Fight (tab UI)
  atau `ingame.ui.hide_ingame_hud=false` di `config/epicfight-client.toml`. Editor posisi HUD tetap
  menampilkan semua elemen, jadi posisinya masih bisa diatur.
- Creative tab hanya berisi item dan skill Epic Fight. Add-on Nightfall sudah hilang dari
  build (registrasi, renderer client, file datapack, dan `assets/efn`), jadi tidak ada senjata,
  skill book, partikel, atau suara tambahan yang nyempil di sebelah set vanilla.

### Catatan

- Port upstream belum pernah dikompilasi oleh pembuatnya; build pertama di sini butuh
  dua perbaikan kompilasi (nama registry data-key Nightfall, `LOCKON_ROTATE` entity state
  yang hilang). Patch detailnya ada di riwayat commit.
- **Dedicated server didukung.** Lapisan platform sudah Fabric-native: paket didaftarkan dan
  dikirim lewat `PayloadTypeRegistry` + `ServerPlayNetworking`/`ClientPlayNetworking`, handler
  clientbound ada di kelas client-only, dan event client dikirim lewat event hook bertipe milik
  Epic Fight sendiri, bukan bus gaya NeoForge. Registry memakai callback registry Fabric, jadi
  server tidak pernah memuat kelas client.
- **Replay Flashback** jalan dengan menggemakan animasi hasil prediksi client Epic Fight kembali
  ke client yang sedang merekam (`compat/flashback/FlashbackCompat`), jadi paket yang terekam
  sama dengan yang diterima client normal.
- Kompat Geckolib, AzureLib, Controlify, JEI, Shoulder Surfing, KubeJS, dan Curios belum
  diporting.

## Struktur

| Path | Isi |
|---|---|
| `.` (root repo) | Proyek Gradle 1.21.1 — build dari sini |
| `src/` | Source mod (Java + resources) |
| `libs/` | Jar dependency lokal |

## Legal

- Source Java diturunkan dari source resmi Epic Fight, lisensi **GPLv3** —
  lihat `LICENSE`.
- **Semua aset** (tekstur, model, suara, animasi, native lib) berstatus
  **All Rights Reserved** milik Epic Fight Team — lihat `LICENSE-ASSETS`.
  Asetnya tidak ada di repo ini dan tidak dilampirkan di release.
- Halaman release hanya catatan progres. Kalau mau coba build-nya, DM **mura#5666**
  (`murawashere`) di Discord.

Epic Fight dibuat oleh Yesman dan kontributor: <https://github.com/Epic-Fight/epicfight>
