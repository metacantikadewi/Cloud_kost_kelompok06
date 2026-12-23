package id.cloudkos.exception;

/** Kesalahan validasi masukan atau keadaan domain. */
public class ValidationException extends DomainException {
    public ValidationException(String message) {
        super(message);
    }

    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
}