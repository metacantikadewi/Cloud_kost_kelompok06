package id.cloudkos.repository;

import id.cloudkos.model.Penghuni;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** Akses data penghuni dengan pernyataan SQL berparameter. */
public final class PenghuniRepository implements PenghuniDao {
    private static final String INSERT =
            "INSERT INTO penghuni (nama, nik, no_hp) VALUES (?, ?, ?)";
    private static final String UPDATE =
            "UPDATE penghuni SET nama = ?, nik = ?, no_hp = ? WHERE id_penghuni = ?";
    private static final String EXISTS =
            "SELECT id_penghuni FROM penghuni WHERE id_penghuni = ?";
    private static final String LOCK_EXISTS =
            "SELECT id_penghuni FROM penghuni WHERE id_penghuni = ? FOR UPDATE";
    private static final String DELETE =
            "DELETE FROM penghuni WHERE id_penghuni = ?";
    private static final String LIST =
            "SELECT id_penghuni, nama, nik, no_hp FROM penghuni "
                    + "WHERE (? = '' OR nama LIKE ?) AND (? = '' OR nik LIKE ?) ORDER BY nama";
    private static final String AVAILABLE =
            "SELECT p.id_penghuni, p.nama, p.nik, p.no_hp FROM penghuni p "
                    + "WHERE NOT EXISTS (SELECT 1 FROM sewa s "
                    + "WHERE s.id_penghuni = p.id_penghuni AND s.status = 'AKTIF') ORDER BY p.nama";
    private final DataSource dataSource;

    public PenghuniRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int insert(Connection connection, String name, String nik, String phone) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setString(2, nik);
            statement.setString(3, phone);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID penghuni tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }

    public boolean update(Connection connection, Penghuni penghuni) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            statement.setString(1, penghuni.nama());
            statement.setString(2, penghuni.nik());
            statement.setString(3, penghuni.noHp());
            statement.setInt(4, penghuni.id());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean exists(Connection connection, int occupantId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setInt(1, occupantId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean lockExists(Connection connection, int occupantId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCK_EXISTS)) {
            statement.setInt(1, occupantId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean delete(Connection connection, int occupantId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE)) {
            statement.setInt(1, occupantId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<Penghuni> search(String name, String nik, boolean onlyWithoutActiveLease) throws SQLException {
        String sql = onlyWithoutActiveLease ? AVAILABLE : LIST;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (!onlyWithoutActiveLease) {
                String nameTerm = name == null || name.isBlank() ? "" : "%" + name.trim() + "%";
                String nikTerm = nik == null || nik.isBlank() ? "" : "%" + nik.trim() + "%";
                statement.setString(1, nameTerm);
                statement.setString(2, nameTerm);
                statement.setString(3, nikTerm);
                statement.setString(4, nikTerm);
            }
            try (ResultSet result = statement.executeQuery()) {
                List<Penghuni> tenants = new ArrayList<>();
                while (result.next()) {
                    tenants.add(new Penghuni(
                            result.getInt("id_penghuni"),
                            result.getString("nama"),
                            result.getString("nik"),
                            result.getString("no_hp")));
                }
                return tenants;
            }
        }
    }
}
