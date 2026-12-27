# Keterbatasan dan Keputusan Implementasi

## Batasan yang berasal dari skema

- **R9 — tagihan minimal memiliki satu detail:** constraint standar tidak dapat memastikan setiap tagihan memiliki baris anak. Aplikasi membuat tagihan dan detailnya dalam transaksi yang sama; kegagalan operasi membatalkan transaksi.
- **R10 — otorisasi peran:** skema tidak mempunyai tabel hak akses. Pemeriksaan dilakukan di service dan menu terkait disembunyikan dari PENGELOLA. Pembatasan privilege akun MySQL tetap perlu diterapkan untuk deployment.
- **Status tagihan turunan:** trigger pembayaran memperbarui status dengan membandingkan jumlah bayar terhadap total rincian. Perubahan detail manual setelah pembayaran tidak otomatis menghitung ulang status; aplikasi tidak menyediakan pengubahan detail setelah tagihan dibuat.
- **Urutan keluhan:** ENUM membatasi nilai, tetapi bukan urutan transisi. `KeluhanService` membandingkan status yang tersimpan dan hanya menerima langkah maju berikutnya.
- **Status kamar:** trigger sewa menyinkronkan status TERISI/KOSONG. Status PERBAIKAN dikelola terpisah dan kamar dengan sewa aktif tidak boleh dialihkan manual.

## Batasan implementasi saat ini

- Penghitung percobaan login bersifat in-memory; restart aplikasi menghapus penghitung dan beberapa instance tidak berbagi status.
- DAO memakai JDBC dan JDBC `DriverManager`; pool koneksi belum digunakan.
- Aplikasi membutuhkan MySQL yang sudah berjalan dan konfigurasi koneksi lokal.
- Migrasi ke Swing menghapus source test JUnit/Testcontainers. `mvn test` saat ini tidak menjalankan tes aplikasi; matriks manual tersedia di [PENGUJIAN.md](PENGUJIAN.md), dan `db/verify.sql` menguji aturan database R1-R7.
- Build telah diperiksa, tetapi seluruh alur Swing dan pencetakan perlu diuji secara interaktif pada lingkungan sasaran.
- Login demo hanya untuk data lokal. Gunakan akun DB dengan privilege minimum dan kredensial yang tidak disimpan di repository.

## Pengembangan lanjutan

Tambahkan pengujian otomatis service dengan dependency yang diizinkan ketentuan proyek, logging berkas yang sesuai ketentuan, penanganan kegagalan koneksi yang lebih operasional, serta proses backup. Perubahan skema harus tetap mengikuti batasan tabel/kolom tugas.
