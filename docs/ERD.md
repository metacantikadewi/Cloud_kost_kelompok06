# ERD Cloud Kos

Skema ini memuat tepat sembilan tabel domain yang ditetapkan. ID menggunakan `INT UNSIGNED AUTO_INCREMENT`; relasi memakai foreign key `ON DELETE RESTRICT ON UPDATE CASCADE`.

## Mermaid ERD

```mermaid
erDiagram
    PENGGUNA {
        INT id_pengguna PK
        VARCHAR username UK
        VARBINARY salt
        VARBINARY password_hash
        ENUM peran
    }
    TIPE_KAMAR {
        INT id_tipe PK
        VARCHAR nama UK
        DECIMAL harga_sewa
    }
    KAMAR {
        INT id_kamar PK
        VARCHAR nomor UK
        INT id_tipe FK
        ENUM status
    }
    PENGHUNI {
        INT id_penghuni PK
        VARCHAR nama
        CHAR nik UK
        VARCHAR no_hp
    }
    SEWA {
        INT id_sewa PK
        INT id_penghuni FK
        INT id_kamar FK
        DATE tgl_masuk
        DATE tgl_keluar
        ENUM status
    }
    TAGIHAN {
        INT id_tagihan PK
        INT id_sewa FK
        CHAR periode
        DATE jatuh_tempo
        ENUM status
    }
    DETAIL_TAGIHAN {
        INT id_detail PK
        INT id_tagihan FK
        ENUM jenis
        DECIMAL kuantitas
        DECIMAL tarif
    }
    PEMBAYARAN {
        INT id_bayar PK
        INT id_tagihan FK
        DATE tanggal
        DECIMAL jumlah
    }
    KELUHAN {
        INT id_keluhan PK
        INT id_kamar FK
        TEXT deskripsi
        DATE tgl_lapor
        ENUM status
    }
    TIPE_KAMAR ||--o{ KAMAR : "mengelompokkan"
    KAMAR ||--o{ SEWA : "memiliki riwayat sewa"
    PENGHUNI ||--o{ SEWA : "menjalani sewa"
    SEWA ||--o{ TAGIHAN : "ditagih per periode"
    TAGIHAN ||--|{ DETAIL_TAGIHAN : "dirinci menjadi biaya"
    TAGIHAN ||--o{ PEMBAYARAN : "dibayar melalui cicilan"
    KAMAR ||--o{ KELUHAN : "memiliki laporan"
```

## DBML

```dbml
Table pengguna {
  id_pengguna int [pk, increment]
  username varchar(50) [not null, unique]
  salt varbinary(16) [not null]
  password_hash varbinary(32) [not null]
  peran enum('ADMIN', 'PENGELOLA') [not null]
}

Table tipe_kamar {
  id_tipe int [pk, increment]
  nama varchar(50) [not null, unique]
  harga_sewa decimal(12,2) [not null]
}

Table kamar {
  id_kamar int [pk, increment]
  nomor varchar(20) [not null, unique]
  id_tipe int [not null, ref: > tipe_kamar.id_tipe]
  status enum('KOSONG', 'TERISI', 'PERBAIKAN') [not null, default: 'KOSONG']
  indexes { id_tipe }
}

Table penghuni {
  id_penghuni int [pk, increment]
  nama varchar(100) [not null]
  nik char(16) [not null, unique]
  no_hp varchar(20) [not null]
}

Table sewa {
  id_sewa int [pk, increment]
  id_penghuni int [not null, ref: > penghuni.id_penghuni]
  id_kamar int [not null, ref: > kamar.id_kamar]
  tgl_masuk date [not null]
  tgl_keluar date
  status enum('AKTIF', 'SELESAI') [not null, default: 'AKTIF']
  indexes {
    id_penghuni
    id_kamar
    status
    (id_penghuni, status) [unique, note: 'Diimplementasikan sebagai unique functional index untuk sewa AKTIF']
    (id_kamar, status) [unique, note: 'Diimplementasikan sebagai unique functional index untuk sewa AKTIF']
  }
}

Table tagihan {
  id_tagihan int [pk, increment]
  id_sewa int [not null, ref: > sewa.id_sewa]
  periode char(7) [not null]
  jatuh_tempo date [not null]
  status enum('BELUM', 'CICIL', 'LUNAS') [not null, default: 'BELUM']
  indexes {
    (id_sewa, periode) [unique]
    status
  }
}

Table detail_tagihan {
  id_detail int [pk, increment]
  id_tagihan int [not null, ref: > tagihan.id_tagihan]
  jenis enum('SEWA', 'LISTRIK', 'LAUNDRY') [not null]
  kuantitas decimal(10,2) [not null, default: 1]
  tarif decimal(12,2) [not null]
  indexes { id_tagihan }
}

Table pembayaran {
  id_bayar int [pk, increment]
  id_tagihan int [not null, ref: > tagihan.id_tagihan]
  tanggal date [not null]
  jumlah decimal(12,2) [not null]
  indexes { id_tagihan }
}

Table keluhan {
  id_keluhan int [pk, increment]
  id_kamar int [not null, ref: > kamar.id_kamar]
  deskripsi text [not null]
  tgl_lapor date [not null]
  status enum('BARU', 'DIPROSES', 'SELESAI') [not null, default: 'BARU']
  indexes {
    id_kamar
    status
  }
}
```

Kardinalitas `TAGIHAN` ke `DETAIL_TAGIHAN` pada diagram menandakan minimal satu detail sebagai invariant aplikasi; MySQL tidak dapat menegakkan syarat agregat lintas baris ini dengan constraint biasa. Rincian implementasi dibahas di [KETERBATASAN.md](KETERBATASAN.md).
