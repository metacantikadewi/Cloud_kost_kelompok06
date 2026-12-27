package id.cloudkos.repository;

import id.cloudkos.model.Keluhan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** Akses pencatatan dan perubahan status keluhan. */
public final class KeluhanRepository implements KeluhanDao {
    private static final String INSERT =
            "INSERT INTO keluhan (id_kamar, deskripsi, tgl_lapor) VALUES (?, ?, ?)";
    private static final String FIND_FOR_UPDATE =
            "SELECT id_keluhan, id_kamar, deskripsi, tgl_lapor, status "
                    + "FROM keluhan WHERE id_keluhan = ? FOR UPDATE";
    private static final String UPDATE_STATUS =
            "UPDATE keluhan SET status = ? WHERE id_keluhan = ? AND status = ?";
    private static final String LIST =
            "SELECT id_keluhan, id_kamar, deskripsi, tgl_lapor, status "
                    + "FROM keluhan WHERE (? IS NULL OR status = ?) ORDER BY tgl_lapor DESC, id_keluhan DESC";
    private final DataSource dataSource;

    public KeluhanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int insert(Connection connection, int roomId, String description, LocalDate reportDate)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, roomId);
            statement.setString(2, description);
            statement.setDate(3, java.sql.Date.valueOf(reportDate));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID keluhan tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }

    public Optional<Keluhan> findForUpdate(Connection connection, int complaintId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_FOR_UPDATE)) {
            statement.setInt(1, complaintId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Keluhan(
                        result.getInt("id_keluhan"),
                        result.getInt("id_kamar"),
                        result.getString("deskripsi"),
                        result.getDate("tgl_lapor").toLocalDate(),
                        Keluhan.Status.valueOf(result.getString("status"))));
            }
        }
    }

    public boolean updateStatus(
            Connection connection, int complaintId, Keluhan.Status expected, Keluhan.Status target)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS)) {
            statement.setString(1, target.name());
            statement.setInt(2, complaintId);
            statement.setString(3, expected.name());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Keluhan> list(Keluhan.Status status) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LIST)) {
            if (status == null) {
                statement.setNull(1, java.sql.Types.VARCHAR);
                statement.setNull(2, java.sql.Types.VARCHAR);
            } else {
                statement.setString(1, status.name());
                statement.setString(2, status.name());
            }
            try (ResultSet result = statement.executeQuery()) {
                List<Keluhan> complaints = new ArrayList<>();
                while (result.next()) {
                    complaints.add(new Keluhan(
                            result.getInt("id_keluhan"),
                            result.getInt("id_kamar"),
                            result.getString("deskripsi"),
                            result.getDate("tgl_lapor").toLocalDate(),
                            Keluhan.Status.valueOf(result.getString("status"))));
                }
                return complaints;
            }
        }
    }
}
