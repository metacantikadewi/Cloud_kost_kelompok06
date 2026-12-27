package id.cloudkos.service;

import id.cloudkos.exception.ValidationException;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.PembayaranDao;
import java.math.BigDecimal;
import java.time.LocalDate;
import javax.sql.DataSource;
import id.cloudkos.model.UserSession;

/** Mencatat pembayaran dan memastikan nominal tidak melampaui sisa tagihan. */
public final class PembayaranService {
    private final DatabaseTransaction transaction;
    private final PembayaranDao pembayaranRepository;

    public PembayaranService(DataSource dataSource, PembayaranDao pembayaranRepository) {
        transaction = new DatabaseTransaction(dataSource);
        this.pembayaranRepository = pembayaranRepository;
    }

    public int record(UserSession actor, int billId, LocalDate date, BigDecimal amount) {
        Authorization.requireSignedIn(actor);
        if (billId < 1 || date == null) {
            throw new ValidationException("Tagihan dan tanggal pembayaran wajib dipilih.");
        }
        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException("Jumlah pembayaran harus lebih dari nol.");
        }
        return transaction.execute(connection -> {
            BigDecimal remaining = pembayaranRepository.lockAndGetRemaining(connection, billId);
            if (remaining == null) {
                throw new ValidationException("Tagihan tidak ditemukan.");
            }
            if (amount.compareTo(remaining) > 0) {
                throw new ValidationException("Pembayaran melebihi sisa tagihan.");
            }
            return pembayaranRepository.insert(connection, billId, date, amount);
        });
    }

    public BigDecimal remaining(UserSession actor, int billId) {
        Authorization.requireSignedIn(actor);
        if (billId < 1) {
            throw new ValidationException("Tagihan tidak valid.");
        }
        try {
            BigDecimal remaining = pembayaranRepository.remaining(billId);
            if (remaining == null) {
                throw new ValidationException("Tagihan tidak ditemukan.");
            }
            return remaining;
        } catch (java.sql.SQLException exception) {
            throw new id.cloudkos.exception.RepositoryException("Sisa tagihan tidak dapat dimuat.", exception);
        }
    }
}
