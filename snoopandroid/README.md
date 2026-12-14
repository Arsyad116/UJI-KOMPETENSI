# Koneksi API Android

Emulator Android memakai `http://10.0.2.2/snoopkick/api/` secara otomatis.
Untuk menjalankan aplikasi di HP pada jaringan Wi-Fi yang sama dengan XAMPP:

1. Pastikan Apache dan MySQL aktif di XAMPP.
2. Jalankan `ipconfig` di PC dan gunakan alamat IPv4 adapter Wi-Fi yang aktif. Agar alamat tidak berubah, buat DHCP reservation untuk alamat tersebut di router.
3. Simpan `SNOOPKICK_BASE_URL=http://<IP-PC>/snoopkick/api/` di `local.properties` (file ini tidak masuk Git), ganti `<IP-PC>` dengan alamat IPv4 tadi. Alternatifnya, atur environment variable `SNOOPKICK_BASE_URL` saat menjalankan Gradle.
4. Pastikan HP menggunakan Wi-Fi yang sama, tidak ada AP/client isolation, dan Windows Firewall mengizinkan Apache pada jaringan Private.
5. Uji dari browser HP dengan membuka `http://<IP-PC>/snoopkick/api/products/list.php`.

Untuk perangkat fisik, aplikasi menggunakan URL yang dikompilasi dari konfigurasi tersebut. Jika URL belum diatur, aplikasi menghasilkan error konfigurasi yang jelas alih-alih mencoba IP LAN yang kedaluwarsa.

## CAPTCHA Sign In dan Sign Up

Autentikasi password dan registrasi memakai reCAPTCHA Enterprise berbasis skor, dengan assessment token diverifikasi oleh API PHP. CAPTCHA ini tidak menampilkan checkbox; SDK membuat token saat pengguna mengirim formulir. Sign In via OTP dan Google tidak diberi CAPTCHA sesuai cakupan saat ini.

1. Buat reCAPTCHA Enterprise key untuk aplikasi Android `com.example.snoopkick`, termasuk fingerprint sertifikat signing yang dipakai untuk build.
2. Tambahkan `SNOOPKICK_RECAPTCHA_SITE_KEY=<site-key>` ke `snoopandroid/local.properties` (atau environment variable dengan nama yang sama).
3. Aktifkan reCAPTCHA Enterprise API pada Google Cloud project dan buat API key server yang dibatasi hanya untuk reCAPTCHA Enterprise API.
4. Isi `RECAPTCHA_ENTERPRISE_PROJECT_ID`, `RECAPTCHA_ENTERPRISE_SITE_KEY`, dan `RECAPTCHA_ENTERPRISE_API_KEY` di `api/.env`. Nilai `RECAPTCHA_ENTERPRISE_SITE_KEY` harus sama dengan site key Android. Jangan simpan API key server di aplikasi atau Git.
5. Opsional: atur `RECAPTCHA_ENTERPRISE_MIN_SCORE` (default `0.5`) di `api/.env`, lalu build ulang aplikasi.

Jika konfigurasi CAPTCHA hilang atau layanan gagal, backend menolak login password/registrasi secara tertutup (fail closed). Pastikan ekstensi PHP cURL aktif agar backend dapat mengirim assessment ke Google.
