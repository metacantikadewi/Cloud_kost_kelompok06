package id.cloudkos.repository;

import id.cloudkos.model.TipeKamar;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

/** Akses tipe kamar dengan pernyataan SQL berparameter. */
public final class TipeKamarRepository implements TipeKamarDao {
    private static final String INSERT = "INSERT INTO tipe_kamar (nama, harga_sewa) VALUES (?, ?)";
    private static final String UPDATE = "UPDATE tipe_kamar SET nama = ?, harga_sewa = ? WHERE id_tipe = ?";
    private static final String DELETE = "DELETE FROM tipe_kamar WHERE id_tipe = ?";
    private static final String LIST =
            "SELECT id_tipe, nama, harga_sewa FROM tipe_kamar ORDER BY nama";
    private final DataSource dataSource;

    public TipeKamarRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int insert(Connection connection, String name, BigDecimal rent) throws SQLException {
        try (PreparedStatement statement =
                connection.prepareStatement(INSERT, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.setBigDecimal(2, rent);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID tipe kamar tidak dikembalikan oleh basis data.");
                }
                return keys.getInt(1);
            }
        }
    }

    public boolean update(Connection connection, TipeKamar type) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE)) {
            statement.setString(1, type.nama());
            statement.setBigDecimal(2, type.hargaSewa());
            statement.setInt(3, type.id());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(Connection connection, int typeId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(DELETE)) {
            statement.setInt(1, typeId);
            return statement.executeUpdate() == 1;
        }
    }

    public List<TipeKamar> list() throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(LIST);
             ResultSet result = statement.executeQuery()) {
            List<TipeKamar> types = new ArrayList<>();
            while (result.next()) {
                types.add(new TipeKamar(
                        result.getInt("id_tipe"),
                        result.getString("nama"),
                        result.getBigDecimal("harga_sewa")));
            }
            return types;
        }
    }
}
