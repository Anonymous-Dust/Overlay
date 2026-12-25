# ZTE B760H — Android 4.4.2

Target: API 19, 1920×1080, density 240. Alamat ADB terakhir: 192.168.8.138:5555 (dapat berubah).

Folder ini khusus ZTE; APK DRN511 tidak ditimpa. Launcher merupakan adaptasi ringan dengan jam, latar gelap dan kartu aplikasi yang dapat dipilih menggunakan remote. Bukan salinan visual identik launcher sebelumnya. Tidak memerlukan Google Services.

Source launcher ada di launcher/. Build: `gradle :app:assembleDebug` dari folder launcher, menggunakan JDK 17 dan Android SDK 34. APK akan muncul di app/build/outputs/apk/debug/. Belum diuji di perangkat.

Barqibox yang tersedia memerlukan API 23. Belum ada versi API 19 yang berhasil dibangun atau dipasang. Jangan menurunkan minSdk saja: dependensi dan pemanggilan API juga harus kompatibel.

Jangan menonaktifkan launcher bawaan sebelum launcher baru diuji dan tombol Home berfungsi.
