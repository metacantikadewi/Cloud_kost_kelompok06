package id.cloudkos.repository;

import id.cloudkos.exception.DomainException;
import id.cloudkos.exception.RepositoryException;
import id.cloudkos.exception.ValidationException;
import java.sql.Connection;
import java.sql.SQLException;
import javax.sql.DataSource;

/** Menjalankan pekerjaan basis data secara atomik. */
public final class DatabaseTransaction {
    private final DataSource dataSource;

    public DatabaseTransaction(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> T execute(Work<T> work) {
        try (Connection connection = dataSource.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (SQLException | RuntimeException exception) {
                rollback(connection, exception);
                if (exception instanceof DomainException domainException) {
                    throw domainException;
                }
                if (exception instanceof SQLException sqlException) {
                    if (sqlException.getSQLState() != null
                            && sqlException.getSQLState().startsWith("23")) {
                        throw new ValidationException(
                                "Data melanggar aturan atau memiliki nilai yang sudah digunakan.",
                                sqlException);
                    }
                    if ("45000".equals(sqlException.getSQLState())) {
                        throw new ValidationException(sqlException.getMessage(), sqlException);
                    }
                    throw new RepositoryException("Perubahan data gagal disimpan.", sqlException);
                }
                throw exception;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException exception) {
            throw new RepositoryException("Koneksi basis data gagal digunakan.", exception);
        }
    }

    private static void rollback(Connection connection, Exception originalException) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            originalException.addSuppressed(rollbackException);
        }
    }

    @FunctionalInterface
    public interface Work<T> {
        T run(Connection connection) throws SQLException;
    }
}
