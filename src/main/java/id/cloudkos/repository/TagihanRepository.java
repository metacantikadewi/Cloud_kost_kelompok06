package id.cloudkos.repository;

import id.cloudkos.model.DetailTagihan;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** Akses pembuatan tagihan dan rincian biaya dalam satu transaksi. */
public final class TagihanRepository implements TagihanDao {
    private static final String ACTIVE_LEASES =
            "SELECT s.id_sewa, tk.harga_sewa FROM sewa s "
                    + "JOIN kamar k ON k.id_kamar = s.id_kamar "
                    + "JOIN tipe_kamar tk ON tk.id_tipe = k.id_tipe "
                    + "WHERE s.status = 'AKTIF' ORDER BY s.id_sewa FOR UPDATE";
    private static final String EXISTS =
            "SELECT id_tagihan FROM tagihan WHERE id_sewa = ? AND periode = ?";
    private static final String INSERT =
            "INSERT INTO tagihan (id_sewa, periode, jatuh_tempo) VALUES (?, ?, ?)";
    private static final String INSERT_DETAIL =
            "INSERT INTO detail_tagihan (id_tagihan, jenis, kuantitas, tarif) VALUES (?, ?, ?, ?)";
    private static final String LIST =
            "SELECT t.id_tagihan, t.id_sewa, t.periode, t.jatuh_tempo, t.status, "
                    + "v.total_tagihan, v.total_bayar, v.sisa, p.nama AS nama_penghuni, k.nomor AS nomor_kamar "
                    + "FROM tagihan t JOIN v_total_tagihan v ON v.id_tagihan = t.id_tagihan "
                    + "JOIN sewa s ON s.id_sewa = t.id_sewa "
                    + "JOIN penghuni p ON p.id_penghuni = s.id_penghuni "
                    + "JOIN kamar k ON k.id_kamar = s.id_kamar "
                    + "WHERE (? IS NULL OR t.periode = ?) AND (? IS NULL OR t.status = ?) "
                    + "ORDER BY t.periode DESC, t.id_tagihan";
    private static final String DETAILS =
            "SELECT id_detail, id_tagihan, jenis, kuantitas, tarif "
                    + "FROM detail_tagihan WHERE id_tagihan = ? ORDER BY id_detail";
    private final DataSource dataSource;

    public TagihanRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<ActiveLease> findActiveLeases(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(ACTIVE_LEASES);
             ResultSet result = statement.executeQuery()) {
            List<ActiveLease> leases = new ArrayList<>();
            while (result.next()) {
                leases.add(new ActiveLease(result.getInt("id_sewa"), result.getBigDecimal("harga_sewa")));
            }
            return leases;
        }
    }

    public boolean exists(Connection connection, int leaseId, YearMonth period) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(EXISTS)) {
            statement.setInt(1, leaseId);
            statement.setString(2, period.toString());
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public int insert(Connection connection, int leaseId, YearMonth period, LocalDate dueDate)
            throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, leaseId);
            statement.setString(2, period.toString());
            statement.setDate(3, java.sql.Date.valueOf(dueDate));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID tagihan tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }

    public void insertDetail(
            Connection connection,
            int billId,
            DetailTagihan.Jenis jenis,
            BigDecimal quantity,
            BigDecimal rate) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_DETAIL)) {
            statement.setInt(1, billId);
            statement.setString(2, jenis.name());
            statement.setBigDecimal(3, quantity);
            statement.setBigDecimal(4, rate);
            statement.executeUpdate();
        }
    }

    public List<BillSummary> list(String period, String status) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LIST)) {
            setNullable(statement, 1, period);
            setNullable(statement, 2, period);
            setNullable(statement, 3, status);
            setNullable(statement, 4, status);
            try (ResultSet result = statement.executeQuery()) {
                List<BillSummary> bills = new ArrayList<>();
                while (result.next()) {
                    bills.add(new BillSummary(
                            result.getInt("id_tagihan"),
                            result.getInt("id_sewa"),
                            YearMonth.parse(result.getString("periode").trim()),
                            result.getDate("jatuh_tempo").toLocalDate(),
                            result.getString("status"),
                            result.getBigDecimal("total_tagihan"),
                            result.getBigDecimal("total_bayar"),
                            result.getBigDecimal("sisa"),
                            result.getString("nama_penghuni"),
                            result.getString("nomor_kamar")));
                }
                return bills;
            }
        }
    }

    public List<DetailTagihan> findDetails(int billId) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(DETAILS)) {
            statement.setInt(1, billId);
            try (ResultSet result = statement.executeQuery()) {
                List<DetailTagihan> details = new ArrayList<>();
                while (result.next()) {
                    details.add(new DetailTagihan(
                            result.getInt("id_detail"),
                            result.getInt("id_tagihan"),
                            DetailTagihan.Jenis.valueOf(result.getString("jenis")),
                            result.getBigDecimal("kuantitas"),
                            result.getBigDecimal("tarif")));
                }
                return details;
            }
        }
    }

    private static void setNullable(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setNull(index, java.sql.Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }

    /** Ringkasan sewa aktif dengan tarif sewa yang berlaku. */
    public record ActiveLease(int leaseId, BigDecimal monthlyRent) {
    }

    /** Nilai tagihan yang digunakan untuk daftar, laporan, dan pembayaran. */
    public record BillSummary(
            int billId,
            int leaseId,
            YearMonth period,
            LocalDate dueDate,
            String status,
            BigDecimal total,
            BigDecimal paid,
            BigDecimal remaining,
            String occupantName,
            String roomNumber) {
    }
}
