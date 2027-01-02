package id.cloudkos.repository;

import id.cloudkos.model.Sewa;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;

/** Akses data penyewaan dan status sewa aktif. */
public final class SewaRepository implements SewaDao {
    private static final String INSERT =
            "INSERT INTO sewa (id_penghuni, id_kamar, tgl_masuk) VALUES (?, ?, ?)";
    private static final String FIND_ACTIVE_BY_OCCUPANT =
            "SELECT id_sewa, id_penghuni, id_kamar, tgl_masuk, tgl_keluar, status "
                    + "FROM sewa WHERE id_penghuni = ? AND status = 'AKTIF' FOR UPDATE";
    private static final String FIND_ACTIVE_BY_ROOM =
            "SELECT id_sewa, id_penghuni, id_kamar, tgl_masuk, tgl_keluar, status "
                    + "FROM sewa WHERE id_kamar = ? AND status = 'AKTIF' FOR UPDATE";
    private static final String FIND_ACTIVE_BY_ID =
            "SELECT id_sewa, id_penghuni, id_kamar, tgl_masuk, tgl_keluar, status "
                    + "FROM sewa WHERE id_sewa = ? AND status = 'AKTIF' FOR UPDATE";
    private static final String END =
            "UPDATE sewa SET tgl_keluar = ?, status = 'SELESAI' WHERE id_sewa = ? AND status = 'AKTIF'";
    private static final String LIST_ACTIVE =
            "SELECT s.id_sewa, s.id_penghuni, p.nama AS nama_penghuni, s.id_kamar, k.nomor AS nomor_kamar, "
                    + "s.tgl_masuk, tk.harga_sewa FROM sewa s "
                    + "JOIN penghuni p ON p.id_penghuni = s.id_penghuni "
                    + "JOIN kamar k ON k.id_kamar = s.id_kamar "
                    + "JOIN tipe_kamar tk ON tk.id_tipe = k.id_tipe "
                    + "WHERE s.status = 'AKTIF' ORDER BY s.tgl_masuk, k.nomor";
    private final DataSource dataSource;

    public SewaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Optional<Sewa> findActiveByOccupant(Connection connection, int occupantId) throws SQLException {
        return findOne(connection, FIND_ACTIVE_BY_OCCUPANT, occupantId);
    }

    public Optional<Sewa> findActiveByRoom(Connection connection, int roomId) throws SQLException {
        return findOne(connection, FIND_ACTIVE_BY_ROOM, roomId);
    }

    public Optional<Sewa> findActiveById(Connection connection, int leaseId) throws SQLException {
        return findOne(connection, FIND_ACTIVE_BY_ID, leaseId);
    }

    public int insert(Connection connection, int occupantId, int roomId, LocalDate startDate)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, occupantId);
            statement.setInt(2, roomId);
            statement.setDate(3, java.sql.Date.valueOf(startDate));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID sewa tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }

    public boolean end(Connection connection, int leaseId, LocalDate endDate) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(END)) {
            statement.setDate(1, java.sql.Date.valueOf(endDate));
            statement.setInt(2, leaseId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<LeaseRow> listActive() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LIST_ACTIVE);
             ResultSet result = statement.executeQuery()) {
            List<LeaseRow> leases = new ArrayList<>();
            while (result.next()) {
                leases.add(new LeaseRow(
                        result.getInt("id_sewa"),
                        result.getInt("id_penghuni"),
                        result.getString("nama_penghuni"),
                        result.getInt("id_kamar"),
                        result.getString("nomor_kamar"),
                        result.getDate("tgl_masuk").toLocalDate(),
                        result.getBigDecimal("harga_sewa")));
            }
            return leases;
        }
    }

    private static Optional<Sewa> findOne(Connection connection, String sql, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                java.sql.Date endDate = result.getDate("tgl_keluar");
                return Optional.of(new Sewa(
                        result.getInt("id_sewa"),
                        result.getInt("id_penghuni"),
                        result.getInt("id_kamar"),
                        result.getDate("tgl_masuk").toLocalDate(),
                        endDate == null ? null : endDate.toLocalDate(),
                        Sewa.Status.valueOf(result.getString("status"))));
            }

        }
    }

    /** Ringkasan sewa aktif untuk pilihan dan tabel pengelolaan. */
    public record LeaseRow(
            int id,
            int occupantId,
            String occupantName,
            int roomId,
            String roomNumber,
            LocalDate startDate,
            java.math.BigDecimal monthlyRent) {
    }
}
