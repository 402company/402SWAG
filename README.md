# 402SWAGXRAT

APK control Android untuk server operator 402 (protokol frame TCP + RC4 yang sama dengan `server.cpp`).

- package: `com.swagxrat402`
- label: `System Service`
- minSdk 26, targetSdk 34, Kotlin
- tanpa dependency AndroidX — semua API platform

## Struktur

```
app/src/main/
├─ assets/config.json          konfigurasi runtime
├─ java/com/swagxrat402/
│  ├─ AgentService.kt          service utama + router perintah
│  ├─ Net.kt                   frame RC4 + client C2
│  ├─ Modules.kt               kamera, mic, sms, kontak, call log, lokasi, file, shell
│  ├─ KeylogService.kt         aksesibilitas: keylog, guard anti-uninstall, screenshot
│  ├─ LockActivity.kt          overlay PIN (`!lockscreen`) — back diblokir, PIN ter-hash
│  ├─ NotifService.kt          listener notifikasi
│  ├─ Receivers.kt             boot, alarm, secret code, sms, device admin
│  ├─ MainActivity.kt          panel izin + hide icon + lepas device owner
│  ├─ Config.kt / Prefs.kt     konfigurasi + toggle runtime
│  └─ Buffer.kt                buffer keylog/notif/sms masuk
└─ res/xml/                    accessibility + device admin policy
```

## Konfigurasi

`app/src/main/assets/config.json`:

```json
{
  "host": "10.0.2.2",
  "port": 4444,
  "hide_icon": false,
  "anti_uninstall": true,
  "keylog": true
}
```

`host`/`port` bisa diganti tanpa rebuild lewat MT Manager (edit di dalam APK, simpan, resign). `10.0.2.2` = host dari emulator; ganti ke IP server sebelum build untuk device fisik.

## Perintah operator

| perintah | hasil |
|---|---|
| `!info` | model, Android, SDK, IP, baterai, admin, a11y, notif, pid |
| `!apps` | daftar package terpasang |
| `!uptime` | uptime, memori, disk |
| `!cam [0/1]` | foto JPEG (depan/belakang) |
| `!mic [detik]` | rekam WAV |
| `!sms` / `!smsin` | inbox / SMS masuk yang ditangkap |
| `!sendsms nomor\|teks` | kirim SMS |
| `!contacts` / `!calls` / `!accounts` | kontak, call log, akun |
| `!call nomor` | panggil langsung |
| `!loc` | lokasi (last known + fix 10 detik) |
| `!ls path` / `!get path` / `!rm path` | file manager |
| `!put local remote` | kirim file dari server (masuk `filesDir/inbox`) |
| `!clip` | clipboard |
| `!notifs` / `!keylog` | dump buffer lalu hapus |
| `!screen` | screenshot via aksesibilitas (API 30+) |
| `!toast` / `!tts` / `!vibe` / `!flash on\|off\|detik` | aksi perangkat |
| `!open url` / `!wall url` / `!lock` | buka URL, wallpaper, kunci layar sistem (admin, `lockNow`) |
| `!lockscreen <pin>\|<pesan>` / `!unlockscreen` | overlay PIN fullscreen (back diblokir, hitungan salah tercatat); buka dari server tanpa PIN, atau PIN benar di layar |
| `!admin` | prompt aktifkan device admin |
| `!antiuninstall 0\|1` | toggle guard installer |
| `!owner block\|unblock\|release` | device owner: blokir uninstall / lepas |
| `!shell cmd` atau baris tanpa `!` | `sh -c` |

File dari device mendarat di `loot\` pada server; file ke device masuk `filesDir/inbox`.

## Build lokal

Butuh JDK 17 + Android SDK 34.

Debug (langsung install, signed debug key):

```bash
gradle assembleDebug
# app/build/outputs/apk/debug/app-debug.apk
```

Release (butuh keystore):

```bash
keytool -genkeypair -v -keystore release.keystore -alias k \
  -keyalg RSA -keysize 2048 -validity 10000
export KEYSTORE_PATH=$PWD/release.keystore
export KEYSTORE_PASS=...
export KEY_ALIAS=k
export KEY_PASS=...
gradle assembleRelease
```

Tanpa `KEYSTORE_PATH`, release dibangun tanpa signing (tidak bisa di-install).

## CI

`.github/workflows/apk.yml` — manual (`workflow_dispatch`). Secrets:

| secret | isi |
|---|---|
| `KEYSTORE_B64` | `base64 -w0 release.keystore` |
| `KEYSTORE_PASS` | password keystore |
| `KEY_ALIAS` | alias |
| `KEY_PASS` | password key |

Artifact: `402SWAGXRAT-apk`.

## Anti-uninstall

Tiga lapis, sama seperti spec:

1. **device admin** — uninstall diblokir selama admin aktif; deaktivasi memunculkan peringatan (`Admin.onDisableRequested`).
2. **guard aksesibilitas** — `KeylogService` mendeteksi dialog uninstall di package installer dan layar deaktivasi admin, lalu `GLOBAL_ACTION_BACK`. Toggle: `!antiuninstall 0`.
3. **device owner** — opsional, sekali per device:

```bash
adb shell dpm set-device-owner com.swagxrat402/.Admin
```

lalu `!owner block`. Lepas: `!owner release`, tombol "Lepas device owner" di MainActivity, atau:

```bash
adb shell dpm remove-active-admin com.swagxrat402/.Admin
adb shell pm uninstall com.swagxrat402
```

## Ikon

Tombol "Sembunyikan ikon" men-disable `Launcher` alias. Buka lagi dengan dial:

```
*#*#402402#*#*
```

## Batas OS

| versi | efek |
|---|---|
| 12+ | FGS tidak bisa start dari background; app harus dibuka sekali |
| 13 | POST_NOTIFICATIONS wajib |
| 14 | FGS type wajib; kamera/mic hanya saat service bertipe itu aktif |
| 11+ | scoped storage; file penuh butuh izin semua file |
| 10+ | clipboard hanya saat app fokus |
| 4.4+ | intersep SMS realtime butuh jadi default SMS |
| 30+ | `!screen` lewat aksesibilitas; di bawahnya balas gagal |

## Uji

1. Build debug, install di device/emulator.
2. Buka app, jalankan langkah 1–6.
3. Nyalakan servis, cek `!info` dari server.
4. Uji per modul: `!cam`, `!mic 5`, `!sms`, `!loc`, `!screen`.
5. Aktifkan admin + aksesibilitas, uji tombol uninstall (harus tertahan), lalu `!antiuninstall 0` untuk melepas.
6. Sebelum device dikembalikan: `!owner release`, nonaktifkan admin, uninstall.

## Berikutnya

Base phishing (landing + capture + relay + cloaking) menyusul setelah APK ini selesai diuji.
