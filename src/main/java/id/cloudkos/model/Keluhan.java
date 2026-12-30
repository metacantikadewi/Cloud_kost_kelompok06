package id.cloudkos.model;

import java.time.LocalDate;

/** Keluhan yang dilaporkan untuk sebuah kamar. */
public record Keluhan(
        int id,
        int kamarId,
        String deskripsi,
        LocalDate tanggalLapor,
        Status status) {
    public enum Status {
        BARU,
        DIPROSES,
        SELESAI
    }
}
