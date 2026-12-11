# Muse Multi Login — Android

Aplikasi Android buat login banyak akun Muse dalam 1 aplikasi.

Cara kerjanya sederhana dan aman:
- Setiap akun punya **profil WebView sendiri** (pakai `WebView.setDataDirectorySuffix()`).
- Cookie dan sesi login tiap akun disimpan terpisah, jadi akun A tidak ketukar sama akun B.
- Login dilakukan **langsung di halaman resmi Muse** di dalam WebView — aplikasi ini **tidak menyimpan password** siapa pun. Password hanya diketik di halaman login Muse.
- Daftar akun (nama + ID profil saja) disimpan lokal di HP pakai DataStore.

## Fitur
- Tambah akun Muse tanpa batas
- Ganti akun dengan 1 ketukan
- Hapus akun (menghapus juga data WebView profil itu)
- Buka Muse di WebView per akun, tetap login sampai logout dari Muse-nya sendiri

## Cara build
1. Buka folder ini di **Android Studio** (Hedgehog ke atas).
2. Biarkan Gradle sync selesai.
3. Jalankan di HP/emulator Android 9+ (API 28+, karena `setDataDirectorySuffix` butuh API 28).
4. Atau build APK dari terminal:
   ```
   ./gradlew assembleDebug
   ```
   APK ada di `app/build/outputs/apk/debug/app-debug.apk`.

## Catatan penting
- URL Muse yang dibuka: `https://muse.ai` (ubah di `MuseWebActivity.kt` kalau URL login resminya berubah).
- Aplikasi ini bukan aplikasi resmi Meta/Muse, hanya pembungkus WebView dengan isolasi profil.
- Jangan pernah memasukkan password Muse di tempat lain selain halaman login resmi di dalam aplikasi ini.
- Kalau Meta mengubah cara login (misal wajib verifikasi tambahan), login tetap dilakukan manual di WebView seperti di browser biasa.
