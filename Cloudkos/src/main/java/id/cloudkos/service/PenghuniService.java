package id.cloudkos.service;

import id.cloudkos.exception.RepositoryException;
import id.cloudkos.exception.ValidationException;
import id.cloudkos.model.Penghuni;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.PenghuniDao;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;

/** Mengelola pendaftaran dan data penghuni kos. */
public final class PenghuniService {
    private final PenghuniDao penghuniRepository;
    private final DatabaseTransaction transaction;

    public PenghuniService(DataSource dataSource, PenghuniDao penghuniRepository) {
        this.penghuniRepository = penghuniRepository;
        this.transaction = new DatabaseTransaction(dataSource);
    }

    public int register(UserSession actor, String name, String nik, String phone) {
        Authorization.requireSignedIn(actor);
        validate(name, nik, phone);
        return transaction.execute(connection -> penghuniRepository.insert(
                connection, name.trim(), nik.trim(), phone.trim()));
    }

    public void update(UserSession actor, Penghuni occupant) {
        Authorization.requireSignedIn(actor);
        if (occupant == null || occupant.id() < 1) {
            throw new ValidationException("Data penghuni tidak valid.");
        }
        validate(occupant.nama(), occupant.nik(), occupant.noHp());
        boolean updated = transaction.execute(connection -> penghuniRepository.update(
                connection,
                new Penghuni(
                        occupant.id(),
                        occupant.nama().trim(),
                        occupant.nik().trim(),
                        occupant.noHp().trim())));
        if (!updated) {
            throw new ValidationException("Penghuni tidak ditemukan.");
        }
    }

    public void delete(UserSession actor, int occupantId) {
        Authorization.requireSignedIn(actor);
        if (occupantId < 1) {
            throw new ValidationException("Penghuni tidak valid.");
        }
        boolean deleted = transaction.execute(connection -> penghuniRepository.delete(connection, occupantId));
        if (!deleted) {
            throw new ValidationException("Penghuni tidak ditemukan.");
        }
    }

    public List<Penghuni> search(UserSession actor, String name, String nik) {
        Authorization.requireSignedIn(actor);
        try {
            return penghuniRepository.search(name, nik, false);
        } catch (SQLException exception) {
            throw new RepositoryException("Daftar penghuni tidak dapat dimuat.", exception);
        }
    }

    public List<Penghuni> withoutActiveLease(UserSession actor) {
        Authorization.requireSignedIn(actor);
        try {
            return penghuniRepository.search(null, null, true);
        } catch (SQLException exception) {
            throw new RepositoryException("Pilihan penghuni tidak dapat dimuat.", exception);
        }
    }

    private static void validate(String name, String nik, String phone) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Nama penghuni wajib diisi.");
        }
        if (nik == null || !nik.trim().matches("[0-9]{16}")) {
            throw new ValidationException("NIK harus terdiri dari 16 angka.");
        }
        if (phone == null || phone.isBlank()) {
            throw new ValidationException("Nomor HP wajib diisi.");
        }
        if (name.trim().length() > 100 || phone.trim().length() > 20) {
            throw new ValidationException("Nama atau nomor HP terlalu panjang.");
        }
    }
}
