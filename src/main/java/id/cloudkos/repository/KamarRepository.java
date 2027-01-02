package id.cloudkos.repository;

import id.cloudkos.model.Kamar;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** Akses baca dan ubah data kamar menggunakan pernyataan SQL berparameter. */
public final class KamarRepository implements KamarDao {
    private static final String FIND_BY_ID =
            "SELECT id_kamar, nomor, id_tipe, nama_tipe, harga_sewa, status, id_penghuni, nama_penghuni "
                    + "FROM v_kamar_lengkap WHERE id_kamar = ?";
    private static final String FIND_AVAILABLE =
            "SELECT id_kamar, nomor, id_tipe, nama_tipe, harga_sewa, status, id_penghuni, nama_penghuni "
                    + "FROM v_kamar_lengkap WHERE status = 'KOSONG' ORDER BY nomor";
    private static final String LOCK_STATUS =
            "SELECT status FROM kamar WHERE id_kamar = ? FOR UPDATE";
    private static final String LIST_ALL =
            "SELECT id_kamar, nomor, id_tipe, nama_tipe, harga_sewa, status, id_penghuni, nama_penghuni "
                    + "FROM v_kamar_lengkap "
                    + "WHERE (? IS NULL OR status = ?) AND (? IS NULL OR id_tipe = ?) "
                    + "AND (? = '' OR nomor LIKE ?) ORDER BY nomor";
    private static final String INSERT =
            "INSERT INTO kamar (nomor, id_tipe, status) VALUES (?, ?, ?)";
    private static final String UPDATE_STATUS =
            "UPDATE kamar SET status = ? WHERE id_kamar = ?";
    private final DataSource dataSource;

    public KamarRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Optional<Kamar> findById(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_BY_ID)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    public Optional<Kamar.Status> lockStatus(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCK_STATUS)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next()
                        ? Optional.of(Kamar.Status.valueOf(result.getString("status")))
                        : Optional.empty();
            }
        }
    }

    public List<Kamar> findAvailable(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(FIND_AVAILABLE);
             ResultSet result = statement.executeQuery()) {
            List<Kamar> rooms = new ArrayList<>();
            while (result.next()) {
                rooms.add(map(result));
            }
            return rooms;
        }
    }

    public int insert(Connection connection, String number, int typeId, Kamar.Status status)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, number);
            statement.setInt(2, typeId);
            statement.setString(3, status.name());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID kamar tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }

    public boolean updateStatus(Connection connection, int roomId, Kamar.Status status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS)) {
            statement.setString(1, status.name());
            statement.setInt(2, roomId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<Kamar> listAll(String status, Integer typeId, String number) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_ALL)) {
            setNullableString(statement, 1, status);
            setNullableString(statement, 2, status);
            if (typeId == null) {
                statement.setNull(3, java.sql.Types.INTEGER);
                statement.setNull(4, java.sql.Types.INTEGER);
            } else {
                statement.setInt(3, typeId);
                statement.setInt(4, typeId);
            }
            String pattern = number == null || number.isBlank() ? "" : "%" + number.trim() + "%";
            statement.setString(5, pattern);
            statement.setString(6, pattern);
            try (ResultSet result = statement.executeQuery()) {
                List<Kamar> rooms = new ArrayList<>();
                while (result.next()) {
                    rooms.add(map(result));
                }
                return rooms;
            }
        }
    }

    private static void setNullableString(PreparedStatement statement, int index, String value)
            throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setNull(index, java.sql.Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    private static Kamar map(ResultSet result) throws SQLException {
        int occupantId = result.getInt("id_penghuni");
        Integer nullableOccupantId = result.wasNull() ? null : occupantId;
        return new Kamar(
                result.getInt("id_kamar"),
                result.getString("nomor"),
                result.getInt("id_tipe"),
                result.getString("nama_tipe"),
                result.getBigDecimal("harga_sewa"),
                Kamar.Status.valueOf(result.getString("status")),
                nullableOccupantId,
                result.getString("nama_penghuni"));
    }
}
