package id.cloudkos.repository;

import id.cloudkos.model.Sewa;
import id.cloudkos.repository.SewaRepository.LeaseRow;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Kontrak DAO untuk sewa aktif dan riwayat penyewaan. */
public interface SewaDao {
    Optional<Sewa> findActiveByOccupant(Connection connection, int occupantId) throws SQLException;
    Optional<Sewa> findActiveByRoom(Connection connection, int roomId) throws SQLException;
    Optional<Sewa> findActiveById(Connection connection, int leaseId) throws SQLException;
    int insert(Connection connection, int occupantId, int roomId, LocalDate startDate) throws SQLException;
    boolean end(Connection connection, int leaseId, LocalDate endDate) throws SQLException;
    List<LeaseRow> listActive() throws SQLException;
}
