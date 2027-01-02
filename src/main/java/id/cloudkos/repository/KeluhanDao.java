package id.cloudkos.repository;

import id.cloudkos.model.Keluhan;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Kontrak DAO untuk laporan keluhan kamar. */
public interface KeluhanDao {
    int insert(Connection connection, int roomId, String description, LocalDate reportDate) throws SQLException;
    Optional<Keluhan> findForUpdate(Connection connection, int complaintId) throws SQLException;
    boolean updateStatus(
            Connection connection, int complaintId, Keluhan.Status expected, Keluhan.Status target) throws SQLException;
    List<Keluhan> list(Keluhan.Status status) throws SQLException;
}
