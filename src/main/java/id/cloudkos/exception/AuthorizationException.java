package id.cloudkos.exception;

/** Kesalahan saat pengguna tidak memiliki hak untuk menjalankan tindakan. */
public class AuthorizationException extends DomainException {
    public AuthorizationException(String message) {
        super(message);
    }
}
