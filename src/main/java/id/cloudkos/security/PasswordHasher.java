package id.cloudkos.security;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Membuat dan memeriksa hash kata sandi PBKDF2-HMAC-SHA256. */
public final class PasswordHasher {
    public static final int ITERATIONS = 120_000;
    public static final int SALT_LENGTH = 16;
    public static final int HASH_LENGTH = 32;

    private final SecureRandom secureRandom;

    public PasswordHasher() {
        this(new SecureRandom());
    }

    PasswordHasher(SecureRandom secureRandom) {
        this.secureRandom = secureRandom;
    }

    public Hash create(char[] password) {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return new Hash(salt, derive(password, salt));
    }

    public boolean verify(char[] password, byte[] salt, byte[] expectedHash) {
        if (salt == null || salt.length != SALT_LENGTH
                || expectedHash == null || expectedHash.length != HASH_LENGTH) {
            return false;
        }
        byte[] actualHash = derive(password, salt);
        try {
            return MessageDigest.isEqual(actualHash, expectedHash);
        } finally {
            Arrays.fill(actualHash, (byte) 0);
        }
    }

    private byte[] derive(char[] password, byte[] salt) {
        PBEKeySpec specification = new PBEKeySpec(password, salt, ITERATIONS, HASH_LENGTH * 8);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(specification)
                    .getEncoded();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Fitur hash kata sandi tidak tersedia.", exception);
        } finally {
            specification.clearPassword();
        }
    }

    public record Hash(byte[] salt, byte[] value) {
        public Hash {
            salt = salt.clone();
            value = value.clone();
        }

        @Override
        public byte[] salt() {
            return salt.clone();
        }

        @Override
        public byte[] value() {
            return value.clone();
        }
    }
}
