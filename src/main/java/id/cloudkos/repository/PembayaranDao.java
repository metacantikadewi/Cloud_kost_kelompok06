package id.cloudkos.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;

/** Kontrak DAO untuk pencatatan pembayaran tagihan. */
public interface PembayaranDao {
    BigDecimal lockAndGetRemaining(Connection connection, int billId) throws SQLException;
    BigDecimal remaining(int billId) throws SQLException;
    int insert(Connection connection, int billId, LocalDate date, BigDecimal amount) throws SQLException;
}
