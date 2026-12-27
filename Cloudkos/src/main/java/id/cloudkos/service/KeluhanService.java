package id.cloudkos.service;

import id.cloudkos.exception.RepositoryException;
import id.cloudkos.exception.ValidationException;
import id.cloudkos.model.Kamar;
import id.cloudkos.model.Keluhan;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.KamarDao;
import id.cloudkos.repository.KeluhanDao;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.sql.DataSource;

/** Mencatat keluhan dan hanya mengizinkan perpindahan status ke tahap berikutnya. */
public final class KeluhanService {
    private final DatabaseTransaction transaction;
    private final KeluhanDao keluhanRepository;
    private final KamarDao kamarRepository;

    public KeluhanService(DataSource dataSource, KeluhanDao keluhanRepository, KamarDao kamarRepository) {
        transaction = new DatabaseTransaction(dataSource);
        this.keluhanRepository = keluhanRepository;
        this.kamarRepository = kamarRepository;
    }

    public int report(UserSession actor, int roomId, String description, LocalDate reportDate) {
        Authorization.requireSignedIn(actor);
        if (roomId < 1 || description == null || description.isBlank() || reportDate == null) {
            throw new ValidationException("Kamar, deskripsi, dan tanggal laporan wajib diisi.");
        }
        if (description.trim().length() > 65_535) {
            throw new ValidationException("Deskripsi keluhan terlalu panjang.");
        }
        return transaction.execute(connection -> {
            if (kamarRepository.lockStatus(connection, roomId).isEmpty()) {
                throw new ValidationException("Kamar tidak ditemukan.");
            }
            return keluhanRepository.insert(connection, roomId, description.trim(), reportDate);
        });
    }

    public void advanceStatus(UserSession actor, int complaintId, Keluhan.Status target) {
        Authorization.requireSignedIn(actor);
        if (complaintId < 1 || target == null) {
            throw new ValidationException("Keluhan dan status tujuan wajib dipilih.");
        }
        transaction.execute(connection -> {
            Keluhan complaint = keluhanRepository.findForUpdate(connection, complaintId)
                    .orElseThrow(() -> new ValidationException("Keluhan tidak ditemukan."));
            Keluhan.Status expected = next(complaint.status());
            if (expected == null || expected != target) {
                throw new ValidationException("Status keluhan hanya dapat maju dari BARU ke DIPROSES ke SELESAI.");
            }
            if (!keluhanRepository.updateStatus(connection, complaintId, complaint.status(), target)) {
                throw new ValidationException("Status keluhan berubah; muat ulang data dan coba lagi.");
            }
            return null;
        });
    }

    public List<Keluhan> list(UserSession actor, Keluhan.Status status) {
        Authorization.requireSignedIn(actor);
        try {
            return keluhanRepository.list(status);
        } catch (SQLException exception) {
            throw new RepositoryException("Daftar keluhan tidak dapat dimuat.", exception);
        }
    }

    private static Keluhan.Status next(Keluhan.Status current) {
        return switch (current) {
            case BARU -> Keluhan.Status.DIPROSES;
            case DIPROSES -> Keluhan.Status.SELESAI;
            case SELESAI -> null;
        };
    }
}
