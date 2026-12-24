package id.cloudkos.service;

import id.cloudkos.exception.RepositoryException;
import id.cloudkos.model.DashboardSummary;
import id.cloudkos.model.UserSession;
import id.cloudkos.repository.DashboardDao;
import java.sql.SQLException;
import java.time.YearMonth;

/** Menyajikan ringkasan dashboard untuk periode bulan berjalan. */
public final class DashboardService {
    private final DashboardDao dashboardRepository;

    public DashboardService(DashboardDao dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    public DashboardSummary summary(UserSession actor, YearMonth month) {
        Authorization.requireSignedIn(actor);
        if (month == null) {
            throw new id.cloudkos.exception.ValidationException("Periode dashboard wajib ditentukan.");
        }
        try {
            return dashboardRepository.summary(month);
        } catch (SQLException exception) {
            throw new RepositoryException("Ringkasan dashboard tidak dapat dimuat.", exception);
        }
    }
}
