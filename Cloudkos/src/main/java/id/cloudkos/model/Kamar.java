package id.cloudkos.model;

/** Kamar kos beserta informasi penghuni aktif bila tersedia. */
public record Kamar(
        int id,
        String nomor,
        int tipeId,
        String namaTipe,
        java.math.BigDecimal hargaSewa,
        Status status,
        Integer penghuniId,
        String namaPenghuni) {
    public enum Status {
        KOSONG,
        TERISI,
        PERBAIKAN
    }
}
