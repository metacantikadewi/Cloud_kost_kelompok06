# Pemetaan Aturan Bisnis

| Aturan | Penegakan database | Penegakan service/UI | Verifikasi |
|---|---|---|---|
| R1 — Maksimal satu sewa aktif per penghuni | Functional unique index pada `sewa` | `SewaService.create` memeriksa sewa aktif dalam transaksi | `db/verify.sql` R1; matriks [PENGUJIAN.md](PENGUJIAN.md) T08 |
| R2 — Maksimal satu sewa aktif per kamar | Functional unique index pada `sewa` | `SewaService.create` mengunci dan memeriksa kamar | `db/verify.sql` R2; T08 |
| R3 — Sewa hanya untuk kamar KOSONG | Trigger `BEFORE INSERT` pada `sewa` | Form sewa hanya memuat kamar kosong; service mengecek kembali | `db/verify.sql` R3; T07 |
| R4 — Nilai kuantitas, tarif, harga, dan jumlah harus positif | CHECK pada kolom terkait | Validasi input di service | `db/verify.sql` R4 |
| R5 — Tanggal keluar NULL atau tidak sebelum tanggal masuk | CHECK pada `sewa` | `SewaService.end` memvalidasi rentang tanggal | `db/verify.sql` R5; T09 |
| R6 — Periode harus berformat yyyy-MM | CHECK dengan REGEXP pada `tagihan` | Service menerima `YearMonth`; UI memvalidasi periode | `db/verify.sql` R6; T10-T11 |
| R7 — Pembayaran tidak melebihi sisa tagihan | Trigger `BEFORE INSERT` pada `pembayaran` | `PembayaranService` mengunci tagihan dan mengecek sisa | `db/verify.sql` R7; T12-T13 |
| R8 — Status keluhan hanya maju BARU -> DIPROSES -> SELESAI | ENUM membatasi nilai status | `KeluhanService.advanceStatus` menolak lompatan dan perubahan mundur | T14 |
| R9 — Tagihan minimal memiliki satu detail | Tidak dapat dipaksakan dengan constraint lintas baris biasa | `TagihanService` membuat tagihan dan rinciannya dalam satu transaksi | T10-T11 |
| R10 — PENGELOLA tidak mengelola pengguna/tipe kamar | Tidak disimpan dalam skema | Service mensyaratkan ADMIN dan UI menyembunyikan navigasi terkait | T03-T04 |

Hasil `db/verify.sql` diverifikasi pada MySQL nyata saat tahap database sebelumnya; ulangi skrip setelah menyiapkan database sesuai petunjuk README untuk verifikasi pada lingkungan saat ini. Kasus UI/service pada matriks belum dijalankan dan tidak diklaim lulus.
