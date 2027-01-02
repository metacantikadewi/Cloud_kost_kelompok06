package id.cloudkos.repository;

import id.cloudkos.model.Pengguna;
import id.cloudkos.model.Role;
import id.cloudkos.model.UserSession;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** Akses akun pengguna tanpa menyimpan kredensial ke tabel lain. */
public class PenggunaRepository implements PenggunaDao {
    private static final String FIND_LOGIN =
            "SELECT id_pengguna, username, salt, password_hash, peran FROM pengguna WHERE username = ?";
    private static final String INSERT =
            "INSERT INTO pengguna (username, salt, password_hash, peran) VALUES (?, ?, ?, ?)";
    private static final String UPDATE_ROLE =
            "UPDATE pengguna SET peran = ? WHERE id_pengguna = ?";
    private static final String UPDATE_PASSWORD =
            "UPDATE pengguna SET salt = ?, password_hash = ? WHERE id_pengguna = ?";
    private static final String DELETE =
            "DELETE FROM pengguna WHERE id_pengguna = ?";
    private static final String LIST =
            "SELECT id_pengguna, username, peran FROM pengguna ORDER BY username";
    private final DataSource dataSource;

    public PenggunaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Optional<LoginRecord> findLogin(String username) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            return findLogin(connection, username);
        }
    }

    public Optional<LoginRecord> findLogin(Connection connection, String username) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_LOGIN)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(new LoginRecord(
                        new UserSession(
                                result.getInt("id_pengguna"),
                                result.getString("username"),
                                Role.valueOf(result.getString("peran"))),
                        result.getBytes("salt"),
                        result.getBytes("password_hash")));
            }
        }
    }

    public int insert(Connection connection, String username, byte[] salt, byte[] hash, Role role)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, username);
            statement.setBytes(2, salt);
            statement.setBytes(3, hash);
            statement.setString(4, role.name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID pengguna tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }

    public boolean updateRole(Connection connection, int userId, Role role) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_ROLE)) {
            statement.setString(1, role.name());
            statement.setInt(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean updatePassword(Connection connection, int userId, byte[] salt, byte[] hash)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_PASSWORD)) {
            statement.setBytes(1, salt);
            statement.setBytes(2, hash);
            statement.setInt(3, userId);
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(Connection connection, int userId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE)) {
            statement.setInt(1, userId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<Pengguna> list() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LIST);
             ResultSet result = statement.executeQuery()) {
            List<Pengguna> users = new ArrayList<>();
            while (result.next()) {
                users.add(new Pengguna(
                        result.getInt("id_pengguna"),
                        result.getString("username"),
                        Role.valueOf(result.getString("peran"))));
            }
            return users;
        }
    }

    public record LoginRecord(UserSession session, byte[] salt, byte[] passwordHash) {
        public LoginRecord {
            salt = salt.clone();
            passwordHash = passwordHash.clone();
        }

        @Override
        public byte[] salt() {
            return salt.clone();
        }

        @Override
        public byte[] passwordHash() {
            return passwordHash.clone();
        }
    }
}
