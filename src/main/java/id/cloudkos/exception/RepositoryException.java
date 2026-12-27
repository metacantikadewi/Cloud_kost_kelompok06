package id.cloudkos.exception;

/** Kesalahan akses basis data yang dapat dicatat tanpa membocorkan kredensial. */
public class RepositoryException extends DomainException {
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
