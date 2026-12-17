# Dompetku

Aplikasi Android pencatat keuangan pribadi berbasis **Kotlin + Jetpack Compose**.

## Build APK lewat GitHub Actions

Build dilakukan otomatis di GitHub, tidak perlu Android SDK di perangkat lokal.

1. Buka tab **Actions** di repository ini.
2. Pilih workflow **Build APK**.
3. Klik **Run workflow** untuk build manual, atau cukup push ke branch `main`.
4. Setelah selesai, unduh APK dari bagian **Artifacts** → `dompetku-debug-apk`.

### Release APK

Push tag versi (contoh `v1.0.0`) untuk membuat GitHub Release yang otomatis melampirkan APK:

```bash
git tag v1.0.0
git push origin v1.0.0
```

## Struktur project

- `app/` — kode aplikasi Android (Kotlin, Jetpack Compose, Material 3)
- `.github/workflows/build-apk.yml` — workflow build APK di GitHub Actions
