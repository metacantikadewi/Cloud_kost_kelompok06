package id.cloudkos.service;

import id.cloudkos.exception.RepositoryException;
import id.cloudkos.exception.ValidationException;
import id.cloudkos.model.Pengguna;
import id.cloudkos.model.Role;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DatabaseTransaction;
import id.cloudkos.repository.PenggunaDao;
import id.cloudkos.security.PasswordHasher;
import java.sql.SQLException;
import java.util.List;
import javax.sql.DataSource;

/** Mengelola akun pengguna; seluruh operasi dibatasi untuk ADMIN. */
public final class ManajemenPenggunaService {
    private final PenggunaDao penggunaRepository;
    private final DatabaseTransaction transaction;
    private final PasswordHasher passwordHasher;

    public ManajemenPenggunaService(DataSource dataSource, PenggunaDao penggunaRepository) {
        this(dataSource, penggunaRepository, new PasswordHasher());
    }

    ManajemenPenggunaService(DataSource dataSource, PenggunaDao penggunaRepository, PasswordHasher passwordHasher) {
        this.penggunaRepository = penggunaRepository;
        transaction = new DatabaseTransaction(dataSource);
        this.passwordHasher = passwordHasher;
    }

    public int create(UserSession actor, String username, char[] password, Role role) {
        Authorization.requireAdmin(actor);
        validateUsername(username);
        validatePassword(password);
        if (role == null) {
            throw new ValidationException("Peran pengguna wajib dipilih.");
        }
        PasswordHasher.Hash hash = passwordHasher.create(password);
        return transaction.execute(connection ->
                penggunaRepository.insert(connection, username.trim(), hash.salt(), hash.value(), role));
    }

    public void changeRole(UserSession actor, int userId, Role role) {
        Authorization.requireAdmin(actor);
        if (userId < 1 || role == null) {
            throw new ValidationException("Pengguna dan peran baru wajib dipilih.");
        }
        boolean updated = transaction.execute(connection -> penggunaRepository.updateRole(connection, userId, role));
        if (!updated) {
            throw new ValidationException("Pengguna tidak ditemukan.");
        }
    }

    public void resetPassword(UserSession actor, int userId, char[] newPassword) {
        Authorization.requireAdmin(actor);
        if (userId < 1) {
            throw new ValidationException("Pengguna tidak ditemukan.");
        }
        validatePassword(newPassword);
        PasswordHasher.Hash hash = passwordHasher.create(newPassword);
        boolean updated = transaction.execute(connection ->
                penggunaRepository.updatePassword(connection, userId, hash.salt(), hash.value()));
        if (!updated) {
            throw new ValidationException("Pengguna tidak ditemukan.");
        }
    }

    public void delete(UserSession actor, int userId) {
        Authorization.requireAdmin(actor);
        if (userId < 1) {
            throw new ValidationException("Pengguna tidak ditemukan.");
        }
        boolean deleted = transaction.execute(connection -> penggunaRepository.delete(connection, userId));
        if (!deleted) {
            throw new ValidationException("Pengguna tidak ditemukan.");
        }
    }

    public List<Pengguna> list(UserSession actor) {
        Authorization.requireAdmin(actor);
        try {
            return penggunaRepository.list();
        } catch (SQLException exception) {
            throw new RepositoryException("Daftar pengguna tidak dapat dimuat.", exception);
        }
    }

    private static void validateUsername(String username) {
        if (username == null || !username.trim().matches("[A-Za-z0-9._-]{3,50}")) {
            throw new ValidationException("Username harus 3-50 karakter dan hanya memakai huruf, angka, titik, _ atau -.");
        }
    }

    private static void validatePassword(char[] password) {
        if (password == null || password.length < 12) {
            throw new ValidationException("Kata sandi harus terdiri dari sedikitnya 12 karakter.");
        }
    }
}
