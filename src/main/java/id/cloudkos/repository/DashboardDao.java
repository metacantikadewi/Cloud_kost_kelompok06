package id.cloudkos.repository;

import id.cloudkos.model.DashboardSummary;
import java.sql.SQLException;
import java.time.YearMonth;

/** Kontrak akses data ringkasan dashboard. */
public interface DashboardDao {
    DashboardSummary summary(YearMonth month) throws SQLException;
}
