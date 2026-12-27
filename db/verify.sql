USE cloud_kos;

DELIMITER $$

-- Prosedur menjalankan uji integritas R1-R7 dalam transaksi yang dibatalkan.
CREATE PROCEDURE verify_r1_r7()
BEGIN
    DECLARE v_tipe INT UNSIGNED;
    DECLARE v_kamar_a INT UNSIGNED;
    DECLARE v_kamar_b INT UNSIGNED;
    DECLARE v_kamar_perbaikan INT UNSIGNED;
    DECLARE v_penghuni_a INT UNSIGNED;
    DECLARE v_penghuni_b INT UNSIGNED;
    DECLARE v_penghuni_c INT UNSIGNED;
    DECLARE v_sewa INT UNSIGNED;
    DECLARE v_tagihan INT UNSIGNED;
    DECLARE v_status VARCHAR(10);
    DECLARE v_suffix VARCHAR(12);

    SELECT id_tipe INTO v_tipe FROM tipe_kamar WHERE nama = 'Standar' LIMIT 1;
    IF v_tipe IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Jalankan seed.sql sebelum verify.sql';
    END IF;

    SET v_suffix = SUBSTRING(REPLACE(UUID(), '-', ''), 1, 12);

    INSERT INTO kamar (nomor, id_tipe, status) VALUES
        (CONCAT('V', v_suffix, 'A'), v_tipe, 'KOSONG'),
        (CONCAT('V', v_suffix, 'B'), v_tipe, 'KOSONG'),
        (CONCAT('V', v_suffix, 'M'), v_tipe, 'PERBAIKAN');

    SELECT id_kamar INTO v_kamar_a FROM kamar WHERE nomor = CONCAT('V', v_suffix, 'A');
    SELECT id_kamar INTO v_kamar_b FROM kamar WHERE nomor = CONCAT('V', v_suffix, 'B');
    SELECT id_kamar INTO v_kamar_perbaikan FROM kamar WHERE nomor = CONCAT('V', v_suffix, 'M');

    INSERT INTO penghuni (nama, nik, no_hp) VALUES
        ('Uji R1-R7 A', SUBSTRING(REPLACE(UUID(), '-', ''), 1, 16), '080000000001'),
        ('Uji R1-R7 B', SUBSTRING(REPLACE(UUID(), '-', ''), 1, 16), '080000000002'),
        ('Uji R1-R7 C', SUBSTRING(REPLACE(UUID(), '-', ''), 1, 16), '080000000003');

    SET v_penghuni_a = LAST_INSERT_ID();
    SET v_penghuni_b = v_penghuni_a + 1;
    SET v_penghuni_c = v_penghuni_a + 2;

    INSERT INTO sewa (id_penghuni, id_kamar, tgl_masuk)
    VALUES (v_penghuni_a, v_kamar_a, '2099-01-01');
    SET v_sewa = LAST_INSERT_ID();

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO sewa (id_penghuni, id_kamar, tgl_masuk)
        VALUES (v_penghuni_a, v_kamar_b, '2099-01-01');
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R1 gagal: penghuni memiliki dua sewa aktif';
    END IF;
    SELECT 'R1 OK: sewa aktif kedua untuk penghuni ditolak' AS hasil;

    -- Bypass status turunan agar uji R2 mencapai unique index, bukan penolakan R3.
    UPDATE kamar SET status = 'KOSONG' WHERE id_kamar = v_kamar_a;
    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO sewa (id_penghuni, id_kamar, tgl_masuk)
        VALUES (v_penghuni_b, v_kamar_a, '2099-01-01');
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R2 gagal: kamar memiliki dua sewa aktif';
    END IF;
    SELECT 'R2 OK: sewa aktif kedua untuk kamar ditolak' AS hasil;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO sewa (id_penghuni, id_kamar, tgl_masuk)
        VALUES (v_penghuni_b, v_kamar_perbaikan, '2099-01-01');
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R3 gagal: sewa pada kamar perbaikan berhasil';
    END IF;
    SELECT 'R3 OK: sewa pada kamar bukan KOSONG ditolak' AS hasil;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        UPDATE tipe_kamar SET harga_sewa = 0 WHERE id_tipe = v_tipe;
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R4 gagal: harga sewa nol diterima';
    END IF;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO tagihan (id_sewa, periode, jatuh_tempo)
        VALUES (v_sewa, '2099-01', '2099-01-10');
    END;
    IF @verify_expected_error = 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Persiapan R4 gagal: tagihan valid ditolak';
    END IF;
    SET v_tagihan = LAST_INSERT_ID();

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO detail_tagihan (id_tagihan, jenis, kuantitas, tarif)
        VALUES (v_tagihan, 'LISTRIK', 0, 100);
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R4 gagal: kuantitas nol diterima';
    END IF;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO detail_tagihan (id_tagihan, jenis, kuantitas, tarif)
        VALUES (v_tagihan, 'LISTRIK', 1, 0);
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R4 gagal: tarif nol diterima';
    END IF;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO pembayaran (id_tagihan, tanggal, jumlah)
        VALUES (v_tagihan, '2099-01-01', 0);
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R4 gagal: pembayaran nol diterima';
    END IF;
    SELECT 'R4 OK: nilai harga, kuantitas, tarif, dan pembayaran wajib positif' AS hasil;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO sewa (id_penghuni, id_kamar, tgl_masuk, tgl_keluar, status)
        VALUES (v_penghuni_c, v_kamar_b, '2099-02-02', '2099-02-01', 'SELESAI');
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R5 gagal: tanggal keluar sebelum tanggal masuk diterima';
    END IF;
    SELECT 'R5 OK: tanggal keluar sebelum tanggal masuk ditolak' AS hasil;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO tagihan (id_sewa, periode, jatuh_tempo)
        VALUES (v_sewa, '2099-13', '2099-12-10');
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R6 gagal: periode tidak valid diterima';
    END IF;
    SELECT 'R6 OK: periode selain yyyy-MM dengan bulan valid ditolak' AS hasil;

    INSERT INTO detail_tagihan (id_tagihan, jenis, kuantitas, tarif)
    VALUES (v_tagihan, 'SEWA', 1, 100);
    INSERT INTO pembayaran (id_tagihan, tanggal, jumlah)
    VALUES (v_tagihan, '2099-01-02', 50);

    SELECT status INTO v_status FROM tagihan WHERE id_tagihan = v_tagihan;
    IF v_status <> 'CICIL' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Status tagihan seharusnya CICIL setelah pembayaran sebagian';
    END IF;

    SET @verify_expected_error = 0;
    BEGIN
        DECLARE CONTINUE HANDLER FOR SQLEXCEPTION SET @verify_expected_error = 1;
        INSERT INTO pembayaran (id_tagihan, tanggal, jumlah)
        VALUES (v_tagihan, '2099-01-03', 51);
    END;
    IF @verify_expected_error = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'R7 gagal: pembayaran melebihi sisa tagihan diterima';
    END IF;

    INSERT INTO pembayaran (id_tagihan, tanggal, jumlah)
    VALUES (v_tagihan, '2099-01-04', 50);
    SELECT status INTO v_status FROM tagihan WHERE id_tagihan = v_tagihan;
    IF v_status <> 'LUNAS' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Status tagihan seharusnya LUNAS pada pembayaran tepat lunas';
    END IF;
    SELECT 'R7 OK: pembayaran lebih dari sisa ditolak; batas lunas diterima' AS hasil;
END$$

DELIMITER ;

START TRANSACTION;
CALL verify_r1_r7();
ROLLBACK;

DROP PROCEDURE verify_r1_r7;
