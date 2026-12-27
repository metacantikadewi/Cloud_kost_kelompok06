package id.cloudkos.model;

/** Ringkasan akun pengguna tanpa bahan hash kata sandi. */
public record Pengguna(int id, String username, Role role) {
}
