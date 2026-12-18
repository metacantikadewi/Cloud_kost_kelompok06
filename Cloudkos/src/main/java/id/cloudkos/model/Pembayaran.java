package id.cloudkos.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Catatan pembayaran tagihan, termasuk pembayaran cicilan. */
public record Pembayaran(int id, int tagihanId, LocalDate tanggal, BigDecimal jumlah) {
}
