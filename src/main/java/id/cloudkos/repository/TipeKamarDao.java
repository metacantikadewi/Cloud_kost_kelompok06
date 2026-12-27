package id.cloudkos.repository;

import id.cloudkos.model.TipeKamar;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Kontrak DAO untuk tipe kamar dan tarif sewa. */
public interface TipeKamarDao {
    int insert(Connection connection, String name, BigDecimal rent) throws SQLException;
    boolean update(Connection connection, TipeKamar type) throws SQLException;
    boolean delete(Connection connection, int typeId) throws SQLException;
    List<TipeKamar> list() throws SQLException;
}
