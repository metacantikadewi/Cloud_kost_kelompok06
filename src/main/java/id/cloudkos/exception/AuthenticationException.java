package id.cloudkos.exception;

/** Kesalahan autentikasi yang tidak membocorkan apakah akun terdaftar. */
public class AuthenticationException extends DomainException {
    public AuthenticationException(String message) {
        super(message);
    }
}
