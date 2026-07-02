# SensoryPlayQuest-Native 🎮

Halo! Ini adalah proyek aplikasi Android native yang dibuat memakai **Kotlin** dan **Jetpack Compose (Material 3)**. Isinya adalah kumpulan mini-game seru yang dirancang buat melatih refleks, memori, logika, dan motorik anak/pemain lewat cara yang interaktif (sensory play).

---

## 🕹️ Game Apa Saja yang Ada di Sini?

Di dalam aplikasi ini sudah ada 10 game yang siap dimainkan:
1. **Tebak Warna** (`color-match`): Pemain harus mencocokkan warna yang muncul di layar.
2. **Sentuh Angka** (`number-touch`): Mengurutkan angka dari 1 sampai 9 dengan cara menyentuhnya berurutan.
3. **Cari Bentuk** (`shape-finder`): Mencari bentuk geometri (seperti lingkaran, kotak, bintang) yang diminta.
4. **Kartu Memori** (`memory-cards`): Game klasik mencocokkan pasangan kartu yang sama untuk melatih daya ingat.
5. **Tirukan Kata** (`voice-match`): Game interaktif yang menggunakan suara HP untuk membacakan kata, lalu pemain menebak tulisan yang cocok.
6. **Hitung Benda** (`count-objects`): Menghitung objek gambar yang muncul secara acak di layar.
7. **Benar atau Salah** (`true-false`): Game tebak-tebakan logika/pernyataan sederhana.
8. **Reaksi Cepat** (`reaction-speed`): Mengetuk tombol dengan cepat ketika warnanya berubah. Bagus untuk melatih kecepatan refleks tangan.
9. **Pilih Kategori** (`word-category`): Mengelompokkan kata-kata (misal: "Kucing" masuk ke kategori "Hewan").
10. **Pola Warna** (`color-pattern`): Menebak warna kelanjutan dari sebuah pola logika barisan warna.

---

## 🛠️ Apa Saja yang Harus Disiapkan? (Persyaratan)

Supaya aplikasi ini bisa jalan lancar tanpa error waktu proses *build*, pastikan laptop atau komputer Anda sudah terinstal:
* **JDK 17**: Wajib pakai Java 17 karena proyek ini dikonfigurasi menggunakan Java versi ini.
* **Android SDK 35**: Compiler utamanya menggunakan Android 15 (API 35).
* **Android 8.0 (API 26) ke atas**: HP atau emulator Anda minimal harus bersistem Android 8.0 agar aplikasi bisa dipasang.
* **Koneksi Internet**: Dibutuhkan di awal buka proyek untuk men-download library Gradle otomatis.

*(Detail versinya bisa dilihat di berkas `requirements.txt`)*

---

## 📥 Langkah Awal: Mengunduh Proyek dari GitHub

Sebelum Anda bisa membuka dan menjalankan aplikasi ini, Anda harus mengunduh kode sumber (*source code*) proyek ini terlebih dahulu. Silakan pilih salah satu cara di bawah ini:

### Opsi A: Unduh ZIP (Sangat Mudah untuk Pemula)
1. Di bagian atas halaman GitHub repository ini, klik tombol **Code** yang berwarna hijau.
2. Pilih **Download ZIP**.
3. Setelah file `.zip` selesai diunduh, ekstrak file tersebut ke folder yang Anda inginkan di komputer Anda (misalnya di folder `Documents` atau `Projects`).

### Opsi B: Menggunakan Git Clone (Direkomendasikan)
Jika Anda sudah menginstal Git di komputer Anda, silakan ikuti langkah berikut:
1. Buka Terminal (macOS/Linux) atau Command Prompt/PowerShell (Windows).
2. Arahkan ke folder tempat Anda ingin menyimpan proyek ini.
3. Jalankan perintah kloning berikut:
   ```bash
   git clone https://github.com/bentenz/Sensor-Play-Quest.git
   ```
4. Masuk ke direktori hasil kloning:
   ```bash
   cd Sensor-Play-Quest
   ```

---

## 💻 Cara Menjalankan Aplikasi di Berbagai IDE

### 1. Pakai Android Studio (Sangat Direkomendasikan)
Ini adalah cara paling gampang karena Android Studio sudah menyiapkan emulator dan perangkat build bawaan.

1. **Buka Android Studio** di laptop Anda.
2. Pilih **Open** (Buka proyek), lalu cari folder proyek ini (`SensoryPlayQuest-Native`).
3. Tunggu sebentar sampai proses **Gradle Sync** selesai (proses ini otomatis men-download file yang kurang. Cek indikator loading di pojok kanan bawah).
4. **Siapkan HP / Emulator**:
   * **Jika pakai HP Asli**: Colok HP ke laptop pakai kabel data, aktifkan **Developer Options** dan **USB Debugging** di pengaturan HP Anda sampai nama HP-nya muncul di toolbar atas Android Studio.
   * **Jika pakai Emulator**: Buka **Device Manager** (ikon HP di kanan atas), buat emulator baru (misal: Pixel 6 dengan API 33/34/35), lalu jalankan emulatornya.
5. Jika perangkat sudah terdeteksi di atas, klik tombol **Run** (ikon segitiga hijau 🟢) atau tekan tombol `Shift + F10` pada keyboard. Aplikasi akan otomatis terinstal dan terbuka di HP/Emulator Anda!

---

### 2. Pakai IntelliJ IDEA
Jika Anda lebih terbiasa pakai IntelliJ IDEA, caranya mirip:

1. Buka IntelliJ IDEA, pilih **Open** dan buka folder proyek ini.
2. Pastikan **Android Plugin** di IntelliJ sudah aktif (`Settings -> Plugins -> cari "Android"`).
3. Atur Java JDK-nya: Buka menu `File -> Project Structure -> Project`, pilih SDK ke **Java 17**.
4. Di bagian `Gradle Settings` (cari di pencarian settings), pastikan Gradle JDK juga diarahkan ke **Java 17**.
5. Setelah loading sinkronisasi Gradle selesai, buat konfigurasi jalankan aplikasi lewat menu dropdown di atas -> **Edit Configurations** -> klik tanda **+** -> pilih **Android App** -> pilih modul `app`.
6. Klik tombol **Run** untuk menginstal ke HP/emulator.

---

### 3. Pakai VS Code (Visual Studio Code)
Kalau Anda ingin yang lebih ringan tanpa membuka IDE berat:

1. Pastikan Anda sudah menginstal **Android SDK** dan **JDK 17** secara manual di sistem Windows/macOS Anda, dan path-nya sudah masuk ke variabel environment komputer (`ANDROID_HOME` dan `JAVA_HOME`).
2. Instal ekstensi **Kotlin** dan **Extension Pack for Java** di VS Code.
3. Buka folder proyek ini di VS Code.
4. Buka terminal di VS Code (tekan `Ctrl + ~` atau `Ctrl + Shift + \``) lalu jalankan perintah ini:
   * **Untuk build dan pasang langsung ke HP/Emulator yang sedang aktif**:
     ```bash
     ./gradlew installDebug
     ```
     *(Jika di Windows PowerShell, jalankan: `.\gradlew installDebug`)*
   * **Untuk cuma membuat file mentahan aplikasi (.apk debug)** tanpa langsung diinstal:
     ```bash
     ./gradlew assembleDebug
     ```
     Hasil filenya nanti bisa Anda temukan di folder: `app/build/outputs/apk/debug/app-debug.apk`.
5. Untuk memantau error atau log aplikasi saat berjalan, jalankan perintah:
   ```bash
   adb logcat
   ```

---

## 📝 Penyimpanan Data Progres
Semua skor terbaik (*high score*) dan hari bermain (*streak*) disimpan di dalam memori internal HP menggunakan fitur bawaan bernama `SharedPreferences`. Kalau Anda ingin mengulang dari awal, Anda bisa menekan tombol **Reset Semua Progres** di dalam menu **Pengaturan** di aplikasi.
