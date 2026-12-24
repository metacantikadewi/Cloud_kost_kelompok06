package id.cloudkos.service;

import id.cloudkos.exception.AuthenticationException;
import id.cloudkos.exception.AuthorizationException;
import id.cloudkos.model.Role;
import id.cloudkos.model.UserSession;

/** Pemeriksaan identitas dan peran untuk setiap operasi layanan. */
public final class Authorization {
    private Authorization() {
    }

    public static UserSession requireSignedIn(UserSession actor) {
        if (actor == null) {
            throw new AuthenticationException("Silakan masuk terlebih dahulu.");
        }
        return actor;
    }

    public static void requireAdmin(UserSession actor) {
        UserSession session = requireSignedIn(actor);
        if (session.role() != Role.ADMIN) {
            throw new AuthorizationException("Fitur ini hanya dapat diakses oleh ADMIN.");
        }
    }
}
