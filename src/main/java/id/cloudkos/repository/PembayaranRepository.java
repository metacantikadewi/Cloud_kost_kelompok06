package id.cloudkos.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.sql.DataSource;

/** Akses pencatatan pembayaran dan sisa tagihan. */
public final class PembayaranRepository implements PembayaranDao {
    private static final String LOCK_BILL =
            "SELECT id_tagihan FROM tagihan WHERE id_tagihan = ? FOR UPDATE";
    private static final String REMAINING =
            "SELECT sisa FROM v_total_tagihan WHERE id_tagihan = ?";
    private static final String INSERT =
            "INSERT INTO pembayaran (id_tagihan, tanggal, jumlah) VALUES (?, ?, ?)";
    private final DataSource dataSource;

    public PembayaranRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public BigDecimal lockAndGetRemaining(Connection connection, int billId) throws SQLException {
        try (PreparedStatement lock = connection.prepareStatement(LOCK_BILL)) {
            lock.setInt(1, billId);
            try (ResultSet result = lock.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
            }
        }
        try (PreparedStatement statement = connection.prepareStatement(REMAINING)) {
            statement.setInt(1, billId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getBigDecimal("sisa") : null;
            }
        }
    }

    public BigDecimal remaining(int billId) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(REMAINING)) {
            statement.setInt(1, billId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getBigDecimal("sisa") : null;
            }
        }
    }

    public int insert(Connection connection, int billId, LocalDate date, BigDecimal amount)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, billId);
            statement.setDate(2, java.sql.Date.valueOf(date));
            statement.setBigDecimal(3, amount);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID pembayaran tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }
}
