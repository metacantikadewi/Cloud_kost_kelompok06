USE cloud_kos;

INSERT INTO pengguna (id_pengguna, username, salt, password_hash, peran) VALUES
(1, 'admin', X'8b920ce78a2e4b04f07799fe385b149a',
    X'1a369b1457d13a465dfe4ce319739d67cc0ad7c551ee20aeb59f2b700db7d6c0', 'ADMIN'),
(2, 'pengelola', X'92ff4d3b3b6ede4a2a92a01f3477e306',
    X'30153a4654dab685304c24825142f359a15b1c78b58cf77becd9dd5fcca16207', 'PENGELOLA');

INSERT INTO tipe_kamar (id_tipe, nama, harga_sewa) VALUES
(1, 'Standar', 1500000.00),
(2, 'Deluxe', 2200000.00),
(3, 'Ekonomi', 1000000.00);

INSERT INTO kamar (id_kamar, nomor, id_tipe, status) VALUES
(1, '101', 1, 'KOSONG'),
(2, '102', 2, 'KOSONG'),
(3, '103', 1, 'KOSONG'),
(4, '104', 3, 'KOSONG'),
(5, '105', 2, 'KOSONG'),
(6, '106', 1, 'KOSONG'),
(7, '107', 3, 'KOSONG'),
(8, '108', 1, 'PERBAIKAN'),
(9, '109', 2, 'KOSONG'),
(10, '110', 3, 'PERBAIKAN');

INSERT INTO penghuni (id_penghuni, nama, nik, no_hp) VALUES
(1, 'Ayu Lestari', '3276011201900001', '081234567801'),
(2, 'Bima Pratama', '3276012201900002', '081234567802'),
(3, 'Citra Maharani', '3276013201900003', '081234567803'),
(4, 'Dedi Saputra', '3276014201900004', '081234567804'),
(5, 'Eka Permata', '3276015201900005', '081234567805');

INSERT INTO sewa (id_sewa, id_penghuni, id_kamar, tgl_masuk, tgl_keluar, status) VALUES
(1, 1, 1, '2026-01-05', NULL, 'AKTIF'),
(2, 2, 4, '2026-03-01', NULL, 'AKTIF'),
(3, 3, 6, '2026-06-15', NULL, 'AKTIF'),
(4, 4, 2, '2025-01-10', '2025-12-20', 'SELESAI'),
(5, 5, 3, '2025-04-01', '2025-11-30', 'SELESAI');

INSERT INTO tagihan (id_tagihan, id_sewa, periode, jatuh_tempo, status) VALUES
(1, 1, '2026-10', '2026-10-10', 'BELUM'),
(2, 1, '2026-11', '2026-11-10', 'BELUM'),
(3, 1, '2026-12', '2026-12-10', 'BELUM'),
(4, 2, '2026-10', '2026-10-10', 'BELUM'),
(5, 2, '2026-11', '2026-11-10', 'BELUM'),
(6, 2, '2026-12', '2026-12-10', 'BELUM'),
(7, 3, '2026-10', '2026-10-10', 'BELUM'),
(8, 3, '2026-11', '2026-11-10', 'BELUM'),
(9, 3, '2026-12', '2026-12-10', 'BELUM');

INSERT INTO detail_tagihan (id_tagihan, jenis, kuantitas, tarif) VALUES
(1, 'SEWA', 1.00, 1500000.00), (1, 'LISTRIK', 100.00, 1500.00), (1, 'LAUNDRY', 2.00, 25000.00),
(2, 'SEWA', 1.00, 1500000.00), (2, 'LISTRIK', 100.00, 1500.00), (2, 'LAUNDRY', 2.00, 25000.00),
(3, 'SEWA', 1.00, 1500000.00), (3, 'LISTRIK', 100.00, 1500.00), (3, 'LAUNDRY', 2.00, 25000.00),
(4, 'SEWA', 1.00, 1000000.00), (4, 'LISTRIK', 80.00, 1500.00), (4, 'LAUNDRY', 1.00, 25000.00),
(5, 'SEWA', 1.00, 1000000.00), (5, 'LISTRIK', 80.00, 1500.00), (5, 'LAUNDRY', 1.00, 25000.00),
(6, 'SEWA', 1.00, 1000000.00), (6, 'LISTRIK', 80.00, 1500.00), (6, 'LAUNDRY', 1.00, 25000.00),
(7, 'SEWA', 1.00, 1500000.00), (7, 'LISTRIK', 120.00, 1500.00), (7, 'LAUNDRY', 3.00, 25000.00),
(8, 'SEWA', 1.00, 1500000.00), (8, 'LISTRIK', 120.00, 1500.00), (8, 'LAUNDRY', 3.00, 25000.00),
(9, 'SEWA', 1.00, 1500000.00), (9, 'LISTRIK', 120.00, 1500.00), (9, 'LAUNDRY', 3.00, 25000.00);

INSERT INTO pembayaran (id_tagihan, tanggal, jumlah) VALUES
(1, '2026-10-05', 1700000.00),
(2, '2026-11-05', 800000.00),
(4, '2026-10-05', 1145000.00),
(5, '2026-11-05', 300000.00);

INSERT INTO keluhan (id_keluhan, id_kamar, deskripsi, tgl_lapor, status) VALUES
(1, 1, 'Lampu kamar perlu diganti', '2026-12-01', 'BARU'),
(2, 4, 'Keran kamar mandi bocor', '2026-11-20', 'DIPROSES'),
(3, 6, 'Kunci pintu sudah diperbaiki', '2026-10-15', 'SELESAI'),
(4, 8, 'Pemeriksaan instalasi listrik', '2026-12-05', 'DIPROSES');
