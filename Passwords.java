import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

final class Passwords {
    private static final int ITERATIONS = 600_000;
    private static final String FORMAT = "pbkdf2-sha256:" + ITERATIONS + ":";
    private static final SecureRandom RANDOM = new SecureRandom();

    private Passwords() {}

    private static byte[] derive(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    static String hash(String password) throws GeneralSecurityException {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        Base64.Encoder enc = Base64.getEncoder();
        return FORMAT + enc.encodeToString(salt) + ":" + enc.encodeToString(derive(password, salt));
    }

    static boolean matches(String password, String stored) throws GeneralSecurityException {
        if (stored == null || !stored.startsWith(FORMAT) || stored.length() > 128) return false;
        String[] parts = stored.substring(FORMAT.length()).split(":", -1);
        if (parts.length != 2) return false;
        try {
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            return salt.length == 16 && expected.length == 32
                    && MessageDigest.isEqual(expected, derive(password, salt));
        } catch (IllegalArgumentException invalid) {
            return false;
        }
    }
}
