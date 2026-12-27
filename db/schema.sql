CREATE DATABASE IF NOT EXISTS cloud_kos
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE cloud_kos;

CREATE TABLE pengguna (
    id_pengguna INT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    salt VARBINARY(16) NOT NULL,
    password_hash VARBINARY(32) NOT NULL,
    peran ENUM('ADMIN', 'PENGELOLA') NOT NULL,
    PRIMARY KEY (id_pengguna),
    UNIQUE KEY uk_pengguna_username (username)
) ENGINE=InnoDB COMMENT='Akun pengguna dan bahan verifikasi kata sandi';

CREATE TABLE tipe_kamar (
    id_tipe INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama VARCHAR(50) NOT NULL,
    harga_sewa DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id_tipe),
    UNIQUE KEY uk_tipe_kamar_nama (nama),
    CONSTRAINT chk_tipe_kamar_harga CHECK (harga_sewa > 0)
) ENGINE=InnoDB COMMENT='Tipe kamar beserta harga sewa bulanannya';

CREATE TABLE kamar (
    id_kamar INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nomor VARCHAR(20) NOT NULL,
    id_tipe INT UNSIGNED NOT NULL,
    status ENUM('KOSONG', 'TERISI', 'PERBAIKAN') NOT NULL DEFAULT 'KOSONG',
    PRIMARY KEY (id_kamar),
    UNIQUE KEY uk_kamar_nomor (nomor),
    KEY idx_kamar_id_tipe (id_tipe),
    KEY idx_kamar_status (status),
    CONSTRAINT fk_kamar_tipe
        FOREIGN KEY (id_tipe) REFERENCES tipe_kamar (id_tipe)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Kamar kos dan status ketersediaannya';

CREATE TABLE penghuni (
    id_penghuni INT UNSIGNED NOT NULL AUTO_INCREMENT,
    nama VARCHAR(100) NOT NULL,
    nik CHAR(16) NOT NULL,
    no_hp VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_penghuni),
    UNIQUE KEY uk_penghuni_nik (nik)
) ENGINE=InnoDB COMMENT='Identitas penghuni kos';

CREATE TABLE sewa (
    id_sewa INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_penghuni INT UNSIGNED NOT NULL,
    id_kamar INT UNSIGNED NOT NULL,
    tgl_masuk DATE NOT NULL,
    tgl_keluar DATE NULL,
    status ENUM('AKTIF', 'SELESAI') NOT NULL DEFAULT 'AKTIF',
    PRIMARY KEY (id_sewa),
    KEY idx_sewa_id_penghuni (id_penghuni),
    KEY idx_sewa_id_kamar (id_kamar),
    KEY idx_sewa_status (status),
    UNIQUE KEY uk_sewa_penghuni_aktif ((CASE WHEN status = 'AKTIF' THEN id_penghuni ELSE NULL END)),
    UNIQUE KEY uk_sewa_kamar_aktif ((CASE WHEN status = 'AKTIF' THEN id_kamar ELSE NULL END)),
    CONSTRAINT fk_sewa_penghuni
        FOREIGN KEY (id_penghuni) REFERENCES penghuni (id_penghuni)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_sewa_kamar
        FOREIGN KEY (id_kamar) REFERENCES kamar (id_kamar)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_sewa_tanggal CHECK (tgl_keluar IS NULL OR tgl_keluar >= tgl_masuk)
) ENGINE=InnoDB COMMENT='Riwayat penyewaan kamar oleh penghuni';

CREATE TABLE tagihan (
    id_tagihan INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_sewa INT UNSIGNED NOT NULL,
    periode CHAR(7) NOT NULL,
    jatuh_tempo DATE NOT NULL,
    status ENUM('BELUM', 'CICIL', 'LUNAS') NOT NULL DEFAULT 'BELUM',
    PRIMARY KEY (id_tagihan),
    UNIQUE KEY uk_tagihan_sewa_periode (id_sewa, periode),
    KEY idx_tagihan_status (status),
    CONSTRAINT fk_tagihan_sewa
        FOREIGN KEY (id_sewa) REFERENCES sewa (id_sewa)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_tagihan_periode CHECK (periode REGEXP '^[0-9]{4}-(0[1-9]|1[0-2])$')
) ENGINE=InnoDB COMMENT='Tagihan bulanan untuk setiap penyewaan';

CREATE TABLE detail_tagihan (
    id_detail INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_tagihan INT UNSIGNED NOT NULL,
    jenis ENUM('SEWA', 'LISTRIK', 'LAUNDRY') NOT NULL,
    kuantitas DECIMAL(10,2) NOT NULL DEFAULT 1.00,
    tarif DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id_detail),
    KEY idx_detail_tagihan_id_tagihan (id_tagihan),
    CONSTRAINT fk_detail_tagihan
        FOREIGN KEY (id_tagihan) REFERENCES tagihan (id_tagihan)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_detail_kuantitas CHECK (kuantitas > 0),
    CONSTRAINT chk_detail_tarif CHECK (tarif > 0)
) ENGINE=InnoDB COMMENT='Rincian komponen biaya dalam tagihan';

CREATE TABLE pembayaran (
    id_bayar INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_tagihan INT UNSIGNED NOT NULL,
    tanggal DATE NOT NULL,
    jumlah DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id_bayar),
    KEY idx_pembayaran_id_tagihan (id_tagihan),
    CONSTRAINT fk_pembayaran_tagihan
        FOREIGN KEY (id_tagihan) REFERENCES tagihan (id_tagihan)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT chk_pembayaran_jumlah CHECK (jumlah > 0)
) ENGINE=InnoDB COMMENT='Pembayaran dan cicilan tagihan penghuni';

CREATE TABLE keluhan (
    id_keluhan INT UNSIGNED NOT NULL AUTO_INCREMENT,
    id_kamar INT UNSIGNED NOT NULL,
    deskripsi TEXT NOT NULL,
    tgl_lapor DATE NOT NULL,
    status ENUM('BARU', 'DIPROSES', 'SELESAI') NOT NULL DEFAULT 'BARU',
    PRIMARY KEY (id_keluhan),
    KEY idx_keluhan_id_kamar (id_kamar),
    KEY idx_keluhan_status (status),
    CONSTRAINT fk_keluhan_kamar
        FOREIGN KEY (id_kamar) REFERENCES kamar (id_kamar)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB COMMENT='Keluhan penghuni yang terkait dengan kamar';

DELIMITER $$

-- Trigger menjaga validitas harga tipe kamar, termasuk pada MySQL sebelum CHECK ditegakkan.
CREATE TRIGGER bi_tipe_kamar_validasi
BEFORE INSERT ON tipe_kamar
FOR EACH ROW
BEGIN
    IF NEW.harga_sewa <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Harga sewa harus lebih dari nol';
    END IF;
END$$

-- Trigger menjaga validitas harga tipe kamar saat data diubah.
CREATE TRIGGER bu_tipe_kamar_validasi
BEFORE UPDATE ON tipe_kamar
FOR EACH ROW
BEGIN
    IF NEW.harga_sewa <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Harga sewa harus lebih dari nol';
    END IF;
END$$

-- Trigger memvalidasi sewa baru dan menolak kamar yang tidak kosong.
CREATE TRIGGER bi_sewa_validasi
BEFORE INSERT ON sewa
FOR EACH ROW
BEGIN
    DECLARE v_status ENUM('KOSONG', 'TERISI', 'PERBAIKAN') DEFAULT NULL;

    IF NEW.tgl_keluar IS NOT NULL AND NEW.tgl_keluar < NEW.tgl_masuk THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tanggal keluar tidak boleh sebelum tanggal masuk';
    END IF;

    SELECT status INTO v_status
    FROM kamar
    WHERE id_kamar = NEW.id_kamar
    FOR UPDATE;

    IF v_status IS NULL OR v_status <> 'KOSONG' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Sewa hanya dapat dibuat untuk kamar kosong';
    END IF;
END$$

-- Trigger menjaga validitas tanggal sewa dan ketersediaan kamar saat sewa diubah.
CREATE TRIGGER bu_sewa_validasi
BEFORE UPDATE ON sewa
FOR EACH ROW
BEGIN
    DECLARE v_status ENUM('KOSONG', 'TERISI', 'PERBAIKAN') DEFAULT NULL;

    IF NEW.tgl_keluar IS NOT NULL AND NEW.tgl_keluar < NEW.tgl_masuk THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tanggal keluar tidak boleh sebelum tanggal masuk';
    END IF;

    IF NEW.id_kamar <> OLD.id_kamar THEN
        SELECT status INTO v_status
        FROM kamar
        WHERE id_kamar = NEW.id_kamar
        FOR UPDATE;

        IF v_status IS NULL OR v_status <> 'KOSONG' THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Sewa hanya dapat dipindahkan ke kamar kosong';
        END IF;
    END IF;
END$$

-- Trigger menyinkronkan status kamar ketika sewa dibuat.
CREATE TRIGGER ai_sewa_sinkronisasi_kamar
AFTER INSERT ON sewa
FOR EACH ROW
BEGIN
    UPDATE kamar
    SET status = IF(NEW.status = 'AKTIF', 'TERISI', 'KOSONG')
    WHERE id_kamar = NEW.id_kamar;
END$$

-- Trigger menyinkronkan kamar lama dan baru ketika sewa diubah.
CREATE TRIGGER au_sewa_sinkronisasi_kamar
AFTER UPDATE ON sewa
FOR EACH ROW
BEGIN
    IF NEW.id_kamar <> OLD.id_kamar THEN
        UPDATE kamar
        SET status = 'KOSONG'
        WHERE id_kamar = OLD.id_kamar;
    END IF;

    UPDATE kamar
    SET status = IF(NEW.status = 'AKTIF', 'TERISI', 'KOSONG')
    WHERE id_kamar = NEW.id_kamar;
END$$

-- Trigger memvalidasi format periode tagihan.
CREATE TRIGGER bi_tagihan_validasi_periode
BEFORE INSERT ON tagihan
FOR EACH ROW
BEGIN
    IF NEW.periode NOT REGEXP '^[0-9]{4}-(0[1-9]|1[0-2])$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Periode harus berformat yyyy-MM yang valid';
    END IF;
END$$

-- Trigger menjaga format periode tagihan saat diubah.
CREATE TRIGGER bu_tagihan_validasi_periode
BEFORE UPDATE ON tagihan
FOR EACH ROW
BEGIN
    IF NEW.periode NOT REGEXP '^[0-9]{4}-(0[1-9]|1[0-2])$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Periode harus berformat yyyy-MM yang valid';
    END IF;
END$$

-- Trigger memastikan jumlah dan tarif setiap detail tagihan bernilai positif.
CREATE TRIGGER bi_detail_tagihan_validasi
BEFORE INSERT ON detail_tagihan
FOR EACH ROW
BEGIN
    IF NEW.kuantitas <= 0 OR NEW.tarif <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Kuantitas dan tarif harus lebih dari nol';
    END IF;
END$$

-- Trigger menjaga jumlah dan tarif detail tetap positif saat diubah.
CREATE TRIGGER bu_detail_tagihan_validasi
BEFORE UPDATE ON detail_tagihan
FOR EACH ROW
BEGIN
    IF NEW.kuantitas <= 0 OR NEW.tarif <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Kuantitas dan tarif harus lebih dari nol';
    END IF;
END$$

-- Trigger menolak jumlah pembayaran tidak valid atau melebihi sisa tagihan.
CREATE TRIGGER bi_pembayaran_validasi
BEFORE INSERT ON pembayaran
FOR EACH ROW
BEGIN
    DECLARE v_id_tagihan INT UNSIGNED DEFAULT NULL;
    DECLARE v_total DECIMAL(32,4) DEFAULT 0;
    DECLARE v_terbayar DECIMAL(32,2) DEFAULT 0;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_id_tagihan = NULL;

    IF NEW.jumlah <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Jumlah pembayaran harus lebih dari nol';
    END IF;

    SELECT id_tagihan INTO v_id_tagihan
    FROM tagihan
    WHERE id_tagihan = NEW.id_tagihan
    FOR UPDATE;

    IF v_id_tagihan IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tagihan tidak ditemukan';
    END IF;

    SELECT COALESCE(SUM(kuantitas * tarif), 0)
    INTO v_total
    FROM detail_tagihan
    WHERE id_tagihan = NEW.id_tagihan;

    SELECT COALESCE(SUM(jumlah), 0)
    INTO v_terbayar
    FROM pembayaran
    WHERE id_tagihan = NEW.id_tagihan;

    IF NEW.jumlah > v_total - v_terbayar THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Pembayaran melebihi sisa tagihan';
    END IF;
END$$

-- Trigger memperbarui status tagihan setelah pembayaran berhasil dicatat.
CREATE TRIGGER ai_pembayaran_perbarui_status
AFTER INSERT ON pembayaran
FOR EACH ROW
BEGIN
    DECLARE v_total DECIMAL(32,4) DEFAULT 0;
    DECLARE v_terbayar DECIMAL(32,2) DEFAULT 0;

    SELECT COALESCE(SUM(kuantitas * tarif), 0)
    INTO v_total
    FROM detail_tagihan
    WHERE id_tagihan = NEW.id_tagihan;

    SELECT COALESCE(SUM(jumlah), 0)
    INTO v_terbayar
    FROM pembayaran
    WHERE id_tagihan = NEW.id_tagihan;

    UPDATE tagihan
    SET status = CASE
        WHEN v_terbayar = 0 THEN 'BELUM'
        WHEN v_terbayar < v_total THEN 'CICIL'
        ELSE 'LUNAS'
    END
    WHERE id_tagihan = NEW.id_tagihan;
END$$

DELIMITER ;

CREATE OR REPLACE VIEW v_total_tagihan AS
SELECT
    t.id_tagihan,
    COALESCE(d.total_tagihan, 0) AS total_tagihan,
    COALESCE(p.total_bayar, 0) AS total_bayar,
    GREATEST(COALESCE(d.total_tagihan, 0) - COALESCE(p.total_bayar, 0), 0) AS sisa
FROM tagihan AS t
LEFT JOIN (
    SELECT id_tagihan, SUM(kuantitas * tarif) AS total_tagihan
    FROM detail_tagihan
    GROUP BY id_tagihan
) AS d ON d.id_tagihan = t.id_tagihan
LEFT JOIN (
    SELECT id_tagihan, SUM(jumlah) AS total_bayar
    FROM pembayaran
    GROUP BY id_tagihan
) AS p ON p.id_tagihan = t.id_tagihan;

CREATE OR REPLACE VIEW v_kamar_lengkap AS
SELECT
    k.id_kamar,
    k.nomor,
    k.id_tipe,
    tk.nama AS nama_tipe,
    tk.harga_sewa,
    k.status,
    p.id_penghuni,
    p.nama AS nama_penghuni,
    p.nik,
    p.no_hp
FROM kamar AS k
JOIN tipe_kamar AS tk ON tk.id_tipe = k.id_tipe
LEFT JOIN sewa AS s ON s.id_kamar = k.id_kamar AND s.status = 'AKTIF'
LEFT JOIN penghuni AS p ON p.id_penghuni = s.id_penghuni;
