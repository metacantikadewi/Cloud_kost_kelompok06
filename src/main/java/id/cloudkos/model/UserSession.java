package id.cloudkos.model;

/** Identitas pengguna yang berhasil masuk dan menjadi konteks otorisasi. */
public record UserSession(int userId, String username, Role role) {
}
