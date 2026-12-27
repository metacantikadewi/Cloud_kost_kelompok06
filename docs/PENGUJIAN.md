# Matriks Pengujian

Matriks ini menyediakan kasus pengujian untuk verifikasi sesuai alur proyek. Status "Belum dijalankan" berarti belum ada hasil aktual yang diklaim; isi hasil aktual dan bukti setelah pengujian interaktif pada database uji.

| ID | Skenario | Hasil yang diharapkan | Status |
|---|---|---|---|
| T01 | Login dengan kredensial ADMIN valid | Dashboard tampil dan fitur administrasi tersedia | Belum dijalankan |
| T02 | Login dengan kata sandi salah | Login ditolak dengan pesan yang jelas | Belum dijalankan |
| T03 | Login sebagai PENGELOLA | Dashboard tampil; menu Pengguna dan Tipe Kamar tidak tersedia | Belum dijalankan |
| T04 | PENGELOLA mencoba membuat pengguna melalui service | Operasi ditolak oleh otorisasi service | Belum dijalankan |
| T05 | ADMIN membuat tipe kamar dengan harga positif | Tipe kamar tersimpan dan muncul di pilihan | Belum dijalankan |
| T06 | Mendaftarkan penghuni dengan NIK 16 digit | Penghuni tersimpan dan bisa dicari | Belum dijalankan |
| T07 | Membuat sewa untuk penghuni dan kamar kosong | Sewa aktif dibuat dan status kamar menjadi TERISI | Belum dijalankan |
| T08 | Membuat sewa untuk penghuni yang sudah memiliki sewa aktif | Operasi ditolak; tidak ada sewa ganda | Belum dijalankan |
| T09 | Mengakhiri sewa dengan tanggal keluar valid | Sewa selesai dan kamar kembali KOSONG | Belum dijalankan |
| T10 | Generate tagihan untuk periode dengan sewa aktif | Tagihan dibuat dengan rincian SEWA, LISTRIK, dan LAUNDRY | Belum dijalankan |
| T11 | Generate ulang periode yang sama | Tagihan yang sudah ada dilewati tanpa duplikasi | Belum dijalankan |
| T12 | Mencatat pembayaran sebagian, lalu pembayaran tepat sejumlah sisa | Status bergerak CICIL lalu LUNAS; sisa menjadi nol | Belum dijalankan |
| T13 | Membayar lebih dari sisa tagihan | Operasi ditolak dan data pembayaran tidak berubah | Belum dijalankan |
| T14 | Membuat keluhan lalu memajukan status | Status dapat maju BARU -> DIPROSES -> SELESAI saja | Belum dijalankan |
| T15 | Memfilter laporan periode, pratinjau/cetak dan ekspor CSV | Isi laporan mengikuti periode; file CSV terbentuk | Belum dijalankan |

`db/verify.sql` merupakan pemeriksaan SQL terpisah untuk kasus yang harus gagal pada aturan R1-R7. `mvn test` belum menjalankan suite tes Java karena source test otomatis belum tersedia dalam migrasi Swing. Jangan menandai skenario UI sebagai lulus tanpa menjalankannya.
