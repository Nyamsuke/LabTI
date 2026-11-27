package util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordHash {

    private PasswordHash() {
    }

    public static boolean isHashed(String nilai) {
        return nilai != null
                && (nilai.startsWith("$2a$") || nilai.startsWith("$2b$") || nilai.startsWith("$2y$"));
    }

    public static String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt(12));
    }

    public static boolean verify(String plain, String tersimpan) {
        if (plain == null || tersimpan == null) {
            return false;
        }
        if (!isHashed(tersimpan)) {
            return tersimpan.equals(plain);
        }
        try {
            return BCrypt.checkpw(plain, tersimpan);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
