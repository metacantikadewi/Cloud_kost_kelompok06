package id.cloudkos.service;

import id.cloudkos.exception.ValidationException;
import id.cloudkos.model.Kamar;
import id.cloudkos.model.Sewa;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.KamarDao;
import id.cloudkos.repository.PenghuniDao;
import id.cloudkos.repository.SewaRepository.LeaseRow;
import id.cloudkos.repository.SewaDao;
import java.time.LocalDate;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;

/** Membuat dan mengakhiri sewa dengan pemeriksaan transaksi dan aturan kamar. */
public final class SewaService {
    private final DatabaseTransaction transaction;
    private final PenghuniDao penghuniRepository;
    private final KamarDao kamarRepository;
    private final SewaDao sewaRepository;

    public SewaService(
            DataSource dataSource, PenghuniDao penghuniRepository, KamarDao kamarRepository, SewaDao sewaRepository) {
        transaction = new DatabaseTransaction(dataSource);
        this.penghuniRepository = penghuniRepository;
        this.kamarRepository = kamarRepository;
        this.sewaRepository = sewaRepository;
    }

    public List<LeaseRow> listActive(UserSession actor) {
        Authorization.requireSignedIn(actor);
        try {
            return sewaRepository.listActive();
        } catch (SQLException exception) {
            throw new id.cloudkos.exception.RepositoryException("Daftar sewa aktif tidak dapat dimuat.", exception);
        }
    }

    public int create(UserSession actor, int occupantId, int roomId, LocalDate startDate) {
        Authorization.requireSignedIn(actor);
        if (occupantId < 1 || roomId < 1 || startDate == null) {
            throw new ValidationException("Penghuni, kamar, dan tanggal masuk wajib dipilih.");
        }
        return transaction.execute(connection -> {
            if (!penghuniRepository.lockExists(connection, occupantId)) {
                throw new ValidationException("Penghuni tidak ditemukan.");
            }
            Kamar.Status roomStatus = kamarRepository.lockStatus(connection, roomId)
                    .orElseThrow(() -> new ValidationException("Kamar tidak ditemukan."));
            if (roomStatus != Kamar.Status.KOSONG) {
                throw new ValidationException("Sewa hanya dapat dibuat untuk kamar berstatus KOSONG.");
            }
            if (sewaRepository.findActiveByOccupant(connection, occupantId).isPresent()) {
                throw new ValidationException("Penghuni sudah memiliki sewa aktif.");
            }
            if (sewaRepository.findActiveByRoom(connection, roomId).isPresent()) {
                throw new ValidationException("Kamar sudah memiliki sewa aktif.");
            }
            return sewaRepository.insert(connection, occupantId, roomId, startDate);
        });
    }

    public void end(UserSession actor, int leaseId, LocalDate endDate) {
        Authorization.requireSignedIn(actor);
        if (leaseId < 1 || endDate == null) {
            throw new ValidationException("Sewa dan tanggal keluar wajib dipilih.");
        }
        transaction.execute(connection -> {
            Sewa activeLease = sewaRepository.findActiveById(connection, leaseId)
                    .orElseThrow(() -> new ValidationException("Sewa aktif tidak ditemukan."));
            if (endDate.isBefore(activeLease.tanggalMasuk())) {
                throw new ValidationException("Tanggal keluar tidak boleh sebelum tanggal masuk.");
            }
            if (!sewaRepository.end(connection, leaseId, endDate)) {
                throw new ValidationException("Sewa sudah berakhir atau tidak ditemukan.");
            }
            return null;
        });
    }
}
