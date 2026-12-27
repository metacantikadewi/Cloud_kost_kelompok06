package id.cloudkos.service;

import id.cloudkos.exception.ValidationException;
import id.cloudkos.model.DetailTagihan;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.TagihanRepository.ActiveLease;
import id.cloudkos.repository.TagihanRepository.BillSummary;
import id.cloudkos.repository.TagihanDao;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import javax.sql.DataSource;

/** Membuat tagihan massal secara atomik dan idempoten per sewa dan periode. */
public final class TagihanService {
    private final DatabaseTransaction transaction;
    private final TagihanDao tagihanRepository;

    public TagihanService(DataSource dataSource, TagihanDao tagihanRepository) {
        transaction = new DatabaseTransaction(dataSource);
        this.tagihanRepository = tagihanRepository;
    }

    public GenerationResult generateMonthly(
            UserSession actor,
            YearMonth period,
            LocalDate dueDate,
            BigDecimal electricityQuantity,
            BigDecimal electricityRate,
            BigDecimal laundryQuantity,
            BigDecimal laundryRate) {
        Authorization.requireSignedIn(actor);
        if (period == null || dueDate == null) {
            throw new ValidationException("Periode dan tanggal jatuh tempo wajib diisi.");
        }
        requirePositive(electricityQuantity, "Kuantitas listrik");
        requirePositive(electricityRate, "Tarif listrik");
        requirePositive(laundryQuantity, "Kuantitas laundry");
        requirePositive(laundryRate, "Tarif laundry");

        return transaction.execute(connection -> {
            int created = 0;
            int skipped = 0;
            for (ActiveLease lease : tagihanRepository.findActiveLeases(connection)) {
                if (lease.monthlyRent() == null || lease.monthlyRent().signum() <= 0) {
                    throw new ValidationException("Harga sewa kamar tidak valid.");
                }
                if (tagihanRepository.exists(connection, lease.leaseId(), period)) {
                    skipped++;
                    continue;
                }

                int billId = tagihanRepository.insert(connection, lease.leaseId(), period, dueDate);
                tagihanRepository.insertDetail(
                        connection, billId, DetailTagihan.Jenis.SEWA, BigDecimal.ONE, lease.monthlyRent());
                tagihanRepository.insertDetail(
                        connection, billId, DetailTagihan.Jenis.LISTRIK, electricityQuantity, electricityRate);
                tagihanRepository.insertDetail(
                        connection, billId, DetailTagihan.Jenis.LAUNDRY, laundryQuantity, laundryRate);
                created++;
            }
            return new GenerationResult(created, skipped);
        });
    }

    public java.util.List<BillSummary> list(UserSession actor, YearMonth period, String status) {
        Authorization.requireSignedIn(actor);
        if (status != null && !status.isBlank()) {
            try {
                id.cloudkos.model.Tagihan.Status.valueOf(status);
            } catch (IllegalArgumentException exception) {
                throw new ValidationException("Status tagihan tidak dikenal.");
            }
        }
        try {
            return tagihanRepository.list(period == null ? null : period.toString(), status);
        } catch (java.sql.SQLException exception) {
            throw new id.cloudkos.exception.RepositoryException("Daftar tagihan tidak dapat dimuat.", exception);
        }
    }

    public java.util.List<DetailTagihan> details(UserSession actor, int billId) {
        Authorization.requireSignedIn(actor);
        if (billId < 1) {
            throw new ValidationException("Tagihan tidak valid.");
        }
        try {
            return tagihanRepository.findDetails(billId);
        } catch (java.sql.SQLException exception) {
            throw new id.cloudkos.exception.RepositoryException("Rincian tagihan tidak dapat dimuat.", exception);
        }
    }

    private static void requirePositive(BigDecimal value, String field) {
        if (Objects.isNull(value) || value.signum() <= 0) {
            throw new ValidationException(field + " harus lebih dari nol.");
        }
    }

    public record GenerationResult(int created, int skipped) {
    }
}
