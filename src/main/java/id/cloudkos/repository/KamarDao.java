package id.cloudkos.repository;

import id.cloudkos.model.Kamar;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Kontrak DAO untuk data dan status kamar. */
public interface KamarDao {
    Optional<Kamar> findById(Connection connection, int id) throws SQLException;
    Optional<Kamar.Status> lockStatus(Connection connection, int id) throws SQLException;
    List<Kamar> findAvailable(Connection connection) throws SQLException;
    int insert(Connection connection, String number, int typeId, Kamar.Status status) throws SQLException;
    boolean updateStatus(Connection connection, int roomId, Kamar.Status status) throws SQLException;
    List<Kamar> listAll(String status, Integer typeId, String number) throws SQLException;
}
