package id.cloudkos.exception;

/** Kesalahan aturan bisnis dengan pesan yang aman ditampilkan kepada pengguna. */
public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
