# Cloud Kos

Aplikasi desktop berbasis Java Swing untuk pemilik atau pengelola kos dalam mengelola data operasional harian, dengan penyimpanan data terpusat di MySQL melalui JDBC.

## Fitur

- Login ADMIN/PENGELOLA dengan verifikasi PBKDF2-HMAC-SHA256 dan pembatasan percobaan login dalam memori.
- Dashboard ringkasan kamar, tagihan bulan berjalan, dan keluhan baru.
- Kelola kamar, penghuni, sewa, tagihan bulanan, cicilan pembayaran, dan keluhan.
- Tagihan memiliki rincian SEWA, LISTRIK, dan LAUNDRY; generator periode melewati tagihan yang sudah dibuat.
- Laporan tagihan dapat difilter per periode, dipratinjau/dicetak, atau diekspor sebagai CSV.
- Pengguna dan tipe kamar hanya dapat dikelola ADMIN; pemeriksaan peran berada di service.
- Operasi I/O UI dijalankan melalui `SwingWorker`, bukan di Event Dispatch Thread.

## Arsitektur

```mermaid
flowchart LR
    UI["Java Swing"] --> S["Service: aturan bisnis & otorisasi"]
    S --> D["DAO interface"]
    D --> R["DAO JDBC: PreparedStatement"]
    R --> DB[("MySQL")]
    CFG["Konfigurasi environment / db.properties"] --> JDBC["JDBC DriverManager"]
    JDBC --> DB
```

Kode berada di `src/main/java/id/cloudkos` dan dipisahkan ke paket `model`, `repository` (DAO), `service`, `security`, `config`, serta `ui`. SQL berada di `db/`; dokumentasi ada di `docs/`. Build memakai Maven Wrapper. Tidak diperlukan Node.js, `npm`, atau `package.json`.

## Persyaratan

- JDK 21 (proyek dikompilasi dengan `--release 21`).
- MySQL 8.0.13+.
- Windows/macOS/Linux dengan lingkungan desktop.
- Maven Wrapper mengunduh Maven dan Connector/J saat dibutuhkan; akses internet mungkin diperlukan pada build pertama.

## Menyiapkan database

Jalankan MySQL, lalu dari Command Prompt pada direktori proyek:

```bat
mysql -u root -p < db\schema.sql
mysql -u root -p cloud_kos < db\seed.sql
mysql -u root -p cloud_kos < db\verify.sql
```

`schema.sql` membuat database `cloud_kos`; `seed.sql` hanya untuk database kosong dan dijalankan satu kali. `verify.sql` mencoba kasus yang seharusnya ditolak untuk aturan R1-R7, lalu membersihkan data uji yang dibuatnya. Jalankan pada MySQL yang mendukung CHECK constraint dan functional index.

### Akun demo

| Peran | Username | Password |
|---|---|---|
| ADMIN | `admin` | `AdminKos!2026` |
| PENGELOLA | `pengelola` | `PengelolaKos!2026` |

Akun ini hanya untuk demo lokal. Seed menyimpan salt dan hash, bukan password plaintext. Ganti/hapus akun demo sebelum memasukkan data nyata.

## Konfigurasi koneksi

Salin `db.properties.example` ke `db.properties` di direktori kerja, kemudian isi:

```properties
db.url=jdbc:mysql://localhost:3306/cloud_kos?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Jakarta
db.username=nama_pengguna_database
db.password=password_database
```

Atau atur environment variable `CLOUD_KOS_DB_URL`, `CLOUD_KOS_DB_USERNAME`, dan `CLOUD_KOS_DB_PASSWORD`. Untuk memilih berkas lain, gunakan `CLOUD_KOS_CONFIG`. Jangan commit file konfigurasi berisi kredensial.
Jika akun MySQL lokal memang tidak memakai password, `db.password=` boleh dibiarkan kosong; jangan mengosongkannya bila MySQL meminta password.

## Build dan menjalankan di Windows

Buka PowerShell pada direktori proyek:

```powershell
.\mvnw.cmd package
java -jar target\CloudKos.jar
```

JAR Connector/J disalin ke `target\dist` dan dirujuk oleh manifest JAR aplikasi. Pastikan konfigurasi tersedia dari direktori kerja dan MySQL sudah aktif sebelum menjalankan. Ini adalah aplikasi Java desktop, jadi `npm run dev` tidak berlaku.

Alternatifnya, jalankan `run.bat` dari File Explorer atau PowerShell. Script akan build lalu membuka aplikasi Swing; bila `db.properties` belum ada, script membuat file contoh dan membukanya di Notepad agar koneksi dapat diisi. Database MySQL tetap harus disiapkan terlebih dahulu.

Untuk memakai direktori build sementara (misalnya jika `target` sedang dikunci):

```powershell
.\mvnw.cmd '-Dcloudkos.buildDirectory=C:\Users\nazal\AppData\Local\Temp\cloud-kos-build' package
java -cp 'C:\Users\nazal\AppData\Local\Temp\cloud-kos-build\CloudKos.jar;C:\Users\nazal\AppData\Local\Temp\cloud-kos-build\dist\mysql-connector-j-9.1.0.jar' id.cloudkos.ui.CloudKosSwingApplication
```

## Verifikasi

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

Saat ini source test Java belum tersedia, jadi `mvn test` bukan bukti bahwa seluruh aturan bisnis sudah diuji. `package` memverifikasi kompilasi dan pembuatan JAR. Jalankan `db\verify.sql` pada MySQL nyata untuk tes database R1-R7. Matriks uji manual untuk fitur aplikasi dan kasus yang masih perlu diuji tercantum di [docs/PENGUJIAN.md](docs/PENGUJIAN.md).

## Status dan kelengkapan

- Skema, seed, trigger, dan view database tersedia.
- Aplikasi Swing dan DAO JDBC telah dikompilasi; jalankan uji alur pada perangkat sasaran sebelum menyatakan aplikasi siap digunakan.
- Belum ada suite otomatis JUnit untuk service pada versi migrasi Swing.
- Dokumen ERD, aturan bisnis, batasan, dan matriks uji tersedia di `docs/`.
- Artefak akademik yang membutuhkan data tim atau template kampus (misalnya proposal, laporan, video demo, dan identitas anggota) harus dilengkapi terpisah.

Rincian: [docs/ERD.md](docs/ERD.md), [docs/ATURAN_BISNIS.md](docs/ATURAN_BISNIS.md), [docs/KETERBATASAN.md](docs/KETERBATASAN.md), dan [docs/PENGUJIAN.md](docs/PENGUJIAN.md).

## Pembagian Peran & Catatan
- Antarmuka desktop dikembangkan menggunakan Java Swing (UI/Frontend) dan terhubung ke MySQL melalui JDBC.
- Pastikan kredensial database lokal tetap disimpan di `db.properties` dan tidak ikut di-*commit*.
- Gunakan `run.bat` atau `mvnw.cmd` untuk menjalankan aplikasi di lingkungan lokal.
