package id.cloudkos.security;

import id.cloudkos.exception.AuthenticationException;
import id.cloudkos.exception.RepositoryException;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.PenggunaRepository;
import id.cloudkos.repository.PenggunaDao;
import id.cloudkos.repository.PenggunaRepository.LoginRecord;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Mengautentikasi pengguna dan menyediakan sesi aktif untuk otorisasi layanan. */
public final class AuthService {
    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());
    private final PenggunaDao penggunaRepository;
    private final PasswordHasher passwordHasher;
    private final LoginAttemptLimiter attemptLimiter;
    private final byte[] dummySalt = new byte[PasswordHasher.SALT_LENGTH];
    private final byte[] dummyHash;
    private volatile UserSession currentSession;

    public AuthService(PenggunaDao penggunaRepository) {
        this(penggunaRepository, new PasswordHasher(), new LoginAttemptLimiter(5, Duration.ofMinutes(15)));
    }

    AuthService(
            PenggunaDao penggunaRepository,
            PasswordHasher passwordHasher,
            LoginAttemptLimiter attemptLimiter) {
        this.penggunaRepository = penggunaRepository;
        this.passwordHasher = passwordHasher;
        this.attemptLimiter = attemptLimiter;
        PasswordHasher.Hash dummy = passwordHasher.create("cloud-kos-dummy".toCharArray());
        System.arraycopy(dummy.salt(), 0, dummySalt, 0, dummySalt.length);
        dummyHash = dummy.value();
    }

    public UserSession login(String username, char[] password) {
        if (username == null || username.isBlank() || password == null || password.length == 0) {
            throw new AuthenticationException("Username dan kata sandi wajib diisi.");
        }
        String normalizedUsername = username.trim();
        if (attemptLimiter.isLocked(normalizedUsername)) {
            throw new AuthenticationException("Terlalu banyak percobaan. Coba lagi setelah 15 menit.");
        }

        Optional<LoginRecord> record;
        try {
            record = penggunaRepository.findLogin(normalizedUsername);
        } catch (SQLException exception) {
            LOGGER.log(Level.SEVERE, "Gagal mengambil data login pengguna.", exception);
            throw new RepositoryException("Login tidak dapat diproses karena basis data bermasalah.", exception);
        }

        if (record.isEmpty()) {
            passwordHasher.verify(password, dummySalt, dummyHash);
            attemptLimiter.recordFailure(normalizedUsername);
            throw new AuthenticationException("Username atau kata sandi tidak sesuai.");
        }

        LoginRecord loginRecord = record.orElseThrow();
        if (!passwordHasher.verify(password, loginRecord.salt(), loginRecord.passwordHash())) {
            attemptLimiter.recordFailure(normalizedUsername);
            throw new AuthenticationException("Username atau kata sandi tidak sesuai.");
        }

        attemptLimiter.recordSuccess(normalizedUsername);
        currentSession = loginRecord.session();
        return currentSession;
    }

    public Optional<UserSession> currentSession() {
        return Optional.ofNullable(currentSession);
    }

    public void logout() {
        currentSession = null;
    }
}
