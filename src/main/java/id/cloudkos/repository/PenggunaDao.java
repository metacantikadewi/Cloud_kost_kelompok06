package id.cloudkos.repository;

import id.cloudkos.model.Pengguna;
import id.cloudkos.model.Role;
import id.cloudkos.repository.PenggunaRepository.LoginRecord;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Kontrak DAO untuk autentikasi dan administrasi pengguna. */
public interface PenggunaDao {
    Optional<LoginRecord> findLogin(String username) throws SQLException;
    Optional<LoginRecord> findLogin(Connection connection, String username) throws SQLException;
    int insert(Connection connection, String username, byte[] salt, byte[] hash, Role role) throws SQLException;
    boolean updateRole(Connection connection, int userId, Role role) throws SQLException;
    boolean updatePassword(Connection connection, int userId, byte[] salt, byte[] hash) throws SQLException;
    boolean delete(Connection connection, int userId) throws SQLException;
    List<Pengguna> list() throws SQLException;
}
