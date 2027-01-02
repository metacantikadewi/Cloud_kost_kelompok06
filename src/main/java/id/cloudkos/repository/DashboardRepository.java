package id.cloudkos.repository;

import id.cloudkos.model.DashboardSummary;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import javax.sql.DataSource;

/** Mengambil metrik dashboard tanpa menambah tabel ringkasan. */
public final class DashboardRepository implements DashboardDao {
    private static final String ROOM_COUNTS =
            "SELECT "
                    + "COALESCE(SUM(status = 'KOSONG'), 0) AS kamar_kosong, "
                    + "COALESCE(SUM(status = 'TERISI'), 0) AS kamar_terisi, "
                    + "COALESCE(SUM(status = 'PERBAIKAN'), 0) AS kamar_perbaikan "
                    + "FROM kamar";
    private static final String UNPAID =
            "SELECT COALESCE(SUM(v.sisa), 0) AS belum_lunas "
                    + "FROM tagihan t JOIN v_total_tagihan v ON v.id_tagihan = t.id_tagihan "
                    + "WHERE t.periode = ? AND t.status <> 'LUNAS'";
    private static final String NEW_COMPLAINTS =
            "SELECT COUNT(*) AS keluhan_baru FROM keluhan WHERE status = 'BARU'";
    private final DataSource dataSource;

    public DashboardRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public DashboardSummary summary(YearMonth month) throws SQLException {
        try (Connection connection = dataSource.getConnection()) {
            long empty;
            long occupied;
            long repair;
            try (PreparedStatement roomStatement = connection.prepareStatement(ROOM_COUNTS);
                 ResultSet rooms = roomStatement.executeQuery()) {
                if (!rooms.next()) {
                    throw new SQLException("Ringkasan kamar tidak tersedia.");
                }
                empty = rooms.getLong("kamar_kosong");
                occupied = rooms.getLong("kamar_terisi");
                repair = rooms.getLong("kamar_perbaikan");
            }
            BigDecimal unpaid = unpaidAmount(connection, month);
            long newComplaints = newComplaintCount(connection);
            return new DashboardSummary(empty, occupied, repair, unpaid, newComplaints);
        }
    }

    private static BigDecimal unpaidAmount(Connection connection, YearMonth month) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UNPAID)) {
            statement.setString(1, month.toString());
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SQLException("Total tagihan belum lunas tidak tersedia.");
                }
                return result.getBigDecimal("belum_lunas");
            }
        }
    }

    private static long newComplaintCount(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(NEW_COMPLAINTS);
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("Jumlah keluhan baru tidak tersedia.");
            }
            return result.getLong("keluhan_baru");
        }
    }
}
