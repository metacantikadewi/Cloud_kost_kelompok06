package id.cloudkos.model;

import java.math.BigDecimal;

/** Tipe kamar dan harga sewa bulanannya. */
public record TipeKamar(int id, String nama, BigDecimal hargaSewa) {
}
