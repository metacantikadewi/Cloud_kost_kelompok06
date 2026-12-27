package id.cloudkos.model;

import java.time.LocalDate;
import java.time.YearMonth;

/** Tagihan sewa untuk satu periode bulanan. */
public record Tagihan(
        int id,
        int sewaId,
        YearMonth periode,
        LocalDate jatuhTempo,
        Status status) {
    public enum Status {
        BELUM,
        CICIL,
        LUNAS
    }
}
