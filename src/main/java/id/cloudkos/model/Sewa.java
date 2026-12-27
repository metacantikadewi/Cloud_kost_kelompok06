package id.cloudkos.model;

import java.time.LocalDate;

/** Riwayat sewa kamar. */
public record Sewa(
        int id,
        int penghuniId,
        int kamarId,
        LocalDate tanggalMasuk,
        LocalDate tanggalKeluar,
        Status status) {
    public enum Status {
        AKTIF,
        SELESAI
    }
}
