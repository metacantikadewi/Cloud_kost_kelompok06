package id.cloudkos.model;

import java.math.BigDecimal;

/** Rincian biaya tagihan. */
public record DetailTagihan(
        int id,
        int tagihanId,
        Jenis jenis,
        BigDecimal kuantitas,
        BigDecimal tarif) {
    public enum Jenis {
        SEWA,
        LISTRIK,
        LAUNDRY
    }
}
