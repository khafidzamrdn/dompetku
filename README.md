# DompetKu

Aplikasi Android pencatat keuangan pribadi yang ringan dan **offline-first**.
Dibangun dengan **Kotlin**, **Jetpack Compose**, **Material 3**, **Room**, **DataStore**, dan **Navigation Compose** dengan arsitektur **MVVM**.

## Desain

Tampilan mengikuti bentuk buku kas: kertas putih, tinta hitam, garis tipis pemisah baris, angka tabular rata kanan, dan satu aksi utama berwarna terbalik. Mode gelap memakai latar hampir hitam dengan tinta terang. Tanpa gradien, kartu berwarna, atau ikon dekoratif. Prinsip desain mengacu pada [richyrach/antislop](https://github.com/richyrach/antislop).

## Fitur

- **Dashboard** — saldo total, pemasukan & pengeluaran bulan ini, ringkasan grafik 7 hari terakhir, transaksi terbaru, dan tombol tambah transaksi.
- **Transaksi** — tambah, edit, dan hapus dengan konfirmasi; filter Semua/Pemasukan/Pengeluaran; nominal Rupiah, kategori, keterangan, dan tanggal.
- **Kategori bawaan** — Makanan, Transportasi, Pendidikan, Kesehatan, Hiburan, Belanja, Tagihan, Gaji, Hadiah, Lainnya.
- **Statistik** — tampilan mingguan & bulanan, grafik pemasukan/pengeluaran, arus kas bersih, dan distribusi pengeluaran per kategori.
- **Anggaran** — anggaran bulanan, jumlah terpakai, sisa anggaran, peringatan saat mencapai 80%, dan penanda saat anggaran terlampaui.
- **Pengaturan** — mode tema (Ikuti Sistem/Terang/Gelap), ekspor CSV, backup & restore lokal (JSON), dan mata uang IDR.
- **Offline penuh** — seluruh data tersimpan di Room Database dan DataStore perangkat.

## Teknologi

- Minimum SDK 26 (Android 8.0), target SDK 35
- Nominal uang disimpan sebagai `Long` Rupiah (tanpa floating-point)
- Unit test untuk perhitungan keuangan, format Rupiah, CSV, backup/restore, dan Room DAO (Robolectric)

## Build APK lewat GitHub Actions

Build dan pengujian dilakukan otomatis di GitHub, tidak perlu Android SDK di perangkat lokal.

1. Buka tab **Actions** di repository ini.
2. Pilih workflow **Build APK**.
3. Klik **Run workflow** untuk build manual, atau cukup push ke branch `main`.
4. Setelah selesai, unduh APK dari bagian **Artifacts** → `dompetku-debug-apk`.

### Release APK

Push tag versi (contoh `v1.2.0`) untuk membuat GitHub Release yang otomatis melampirkan APK rilis bertanda tangan:

```bash
git tag v1.2.0
git push origin v1.2.0
```

APK rilis ditandatangani dengan keystore rilis yang disimpan sebagai GitHub Secrets (`RELEASE_KEYSTORE_BASE64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`). Keystore dan kata sandinya tidak disimpan di repository ini; simpan salinan cadangannya di tempat aman karena update berikutnya harus memakai keystore yang sama.

## Struktur project

- `app/src/main/java/com/khafidzamrdn/dompetku/domain/` — model, perhitungan keuangan, format Rupiah & tanggal
- `app/src/main/java/com/khafidzamrdn/dompetku/data/` — Room, repository, DataStore, CSV, backup/restore
- `app/src/main/java/com/khafidzamrdn/dompetku/ui/` — ViewModel + layar Compose (dashboard, transaksi, form, statistik, anggaran, pengaturan)
- `app/src/test/` — unit test
- `.github/workflows/build-apk.yml` — test + build APK di GitHub Actions
