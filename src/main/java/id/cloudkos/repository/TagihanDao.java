package id.cloudkos.repository;

import id.cloudkos.model.DetailTagihan;
import id.cloudkos.repository.TagihanRepository.ActiveLease;
import id.cloudkos.repository.TagihanRepository.BillSummary;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

/** Kontrak DAO untuk tagihan dan rincian biayanya. */
public interface TagihanDao {
    List<ActiveLease> findActiveLeases(Connection connection) throws SQLException;
    boolean exists(Connection connection, int leaseId, YearMonth period) throws SQLException;
    int insert(Connection connection, int leaseId, YearMonth period, LocalDate dueDate) throws SQLException;
    void insertDetail(
            Connection connection, int billId, DetailTagihan.Jenis jenis, BigDecimal quantity, BigDecimal rate)
            throws SQLException;
    List<BillSummary> list(String period, String status) throws SQLException;
    List<DetailTagihan> findDetails(int billId) throws SQLException;
}
