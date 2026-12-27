package id.cloudkos.service;

import id.cloudkos.exception.RepositoryException;
import id.cloudkos.exception.ValidationException;
import id.cloudkos.model.Kamar;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.KamarDao;
import id.cloudkos.repository.SewaDao;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;

/** Menyajikan kamar dan mengelola status ketersediaan kamar. */
public final class KamarService {
    private final KamarDao kamarRepository;
    private final SewaDao sewaRepository;
    private final DatabaseTransaction transaction;

    public KamarService(DataSource dataSource, KamarDao kamarRepository, SewaDao sewaRepository) {
        this.kamarRepository = kamarRepository;
        this.sewaRepository = sewaRepository;
        transaction = new DatabaseTransaction(dataSource);
    }

    public List<Kamar> list(UserSession actor, String status, Integer typeId, String number) {
        Authorization.requireSignedIn(actor);
        if (status != null && !status.isBlank()) {
            try {
                Kamar.Status.valueOf(status);
            } catch (IllegalArgumentException exception) {
                throw new ValidationException("Status kamar tidak dikenal.");
            }
        }
        try {
            return kamarRepository.listAll(status, typeId, number);
        } catch (SQLException exception) {
            throw new RepositoryException("Daftar kamar tidak dapat dimuat.", exception);
        }
    }

    public int create(UserSession actor, String number, int typeId, Kamar.Status status) {
        Authorization.requireSignedIn(actor);
        if (number == null || number.isBlank() || number.trim().length() > 20 || typeId < 1 || status == null) {
            throw new ValidationException("Nomor, tipe, dan status kamar wajib diisi dengan benar.");
        }
        if (status == Kamar.Status.TERISI) {
            throw new ValidationException("Status TERISI ditentukan oleh data sewa aktif.");
        }
        return transaction.execute(connection ->
                kamarRepository.insert(connection, number.trim(), typeId, status));
    }

    public void changeStatus(UserSession actor, int roomId, Kamar.Status target) {
        Authorization.requireSignedIn(actor);
        if (roomId < 1 || target == null || target == Kamar.Status.TERISI) {
            throw new ValidationException("Status kamar tujuan tidak valid.");
        }
        transaction.execute(connection -> {
            Kamar.Status current = kamarRepository.lockStatus(connection, roomId)
                    .orElseThrow(() -> new ValidationException("Kamar tidak ditemukan."));
            if (sewaRepository.findActiveByRoom(connection, roomId).isPresent()) {
                throw new ValidationException("Status kamar dengan sewa aktif tidak dapat diubah manual.");
            }
            if (current == Kamar.Status.TERISI) {
                throw new ValidationException("Status TERISI harus disinkronkan melalui data sewa.");
            }
            kamarRepository.updateStatus(connection, roomId, target);
            return null;
        });
    }
}
