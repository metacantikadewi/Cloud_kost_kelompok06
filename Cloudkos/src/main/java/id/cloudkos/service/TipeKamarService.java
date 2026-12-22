package id.cloudkos.service;

import id.cloudkos.exception.RepositoryException;
import id.cloudkos.exception.ValidationException;
import id.cloudkos.model.TipeKamar;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.TipeKamarDao;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;

/** Mengelola tipe kamar dan harga sewa; akses hanya untuk ADMIN. */
public final class TipeKamarService {
    private final TipeKamarDao tipeKamarRepository;
    private final DatabaseTransaction transaction;

    public TipeKamarService(DataSource dataSource, TipeKamarDao tipeKamarRepository) {
        this.tipeKamarRepository = tipeKamarRepository;
        transaction = new DatabaseTransaction(dataSource);
    }

    public int create(UserSession actor, String name, BigDecimal rent) {
        Authorization.requireAdmin(actor);
        validate(name, rent);
        return transaction.execute(connection -> tipeKamarRepository.insert(connection, name.trim(), rent));
    }

    public void update(UserSession actor, TipeKamar roomType) {
        Authorization.requireAdmin(actor);
        if (roomType == null || roomType.id() < 1) {
            throw new ValidationException("Tipe kamar tidak valid.");
        }
        validate(roomType.nama(), roomType.hargaSewa());
        boolean updated = transaction.execute(connection -> tipeKamarRepository.update(
                connection, new TipeKamar(roomType.id(), roomType.nama().trim(), roomType.hargaSewa())));
        if (!updated) {
            throw new ValidationException("Tipe kamar tidak ditemukan.");
        }
    }

    public void delete(UserSession actor, int typeId) {
        Authorization.requireAdmin(actor);
        if (typeId < 1) {
            throw new ValidationException("Tipe kamar tidak valid.");
        }
        boolean deleted = transaction.execute(connection -> tipeKamarRepository.delete(connection, typeId));
        if (!deleted) {
            throw new ValidationException("Tipe kamar tidak ditemukan.");
        }
    }

    public List<TipeKamar> list(UserSession actor) {
        Authorization.requireSignedIn(actor);
        try {
            return tipeKamarRepository.list();
        } catch (SQLException exception) {
            throw new RepositoryException("Daftar tipe kamar tidak dapat dimuat.", exception);
        }
    }

    private static void validate(String name, BigDecimal rent) {
        if (name == null || name.isBlank() || name.trim().length() > 50) {
            throw new ValidationException("Nama tipe kamar wajib diisi (maksimal 50 karakter).");
        }
        if (rent == null || rent.signum() <= 0 || rent.precision() > 12 || rent.scale() > 2) {
            throw new ValidationException("Harga sewa harus lebih dari nol dan maksimal dua angka desimal.");
        }
    }
}
