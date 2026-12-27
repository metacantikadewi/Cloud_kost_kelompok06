package id.cloudkos.repository;

import id.cloudkos.model.Penghuni;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Kontrak DAO untuk pencarian dan perubahan data penghuni. */
public interface PenghuniDao {
    int insert(Connection connection, String name, String nik, String phone) throws SQLException;
    boolean update(Connection connection, Penghuni penghuni) throws SQLException;
    boolean exists(Connection connection, int occupantId) throws SQLException;
    boolean lockExists(Connection connection, int occupantId) throws SQLException;
    boolean delete(Connection connection, int occupantId) throws SQLException;
    List<Penghuni> search(String name, String nik, boolean onlyWithoutActiveLease) throws SQLException;
}
