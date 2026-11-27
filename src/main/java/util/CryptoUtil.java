package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public final class CryptoUtil {

    private static final String PREFIX = "ENC:";
    private static final byte[] KUNCI = sha256("ValorantJoki-2026::identitas-akun");

    private CryptoUtil() {
    }

    public static boolean isEncrypted(String nilai) {
        return nilai != null && nilai.startsWith(PREFIX);
    }

    public static String encrypt(String plain) {
        if (plain == null) {
            return null;
        }
        if (isEncrypted(plain)) {
            return plain;
        }
        try {
            byte[] iv = new byte[12];
            new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(KUNCI, "AES"),
                    new GCMParameterSpec(128, iv));
            byte[] ciphertext = cipher.doFinal(plain.getBytes(StandardCharsets.UTF_8));
            byte[] gabungan = new byte[iv.length + ciphertext.length];
            System.arraycopy(iv, 0, gabungan, 0, iv.length);
            System.arraycopy(ciphertext, 0, gabungan, iv.length, ciphertext.length);
            return PREFIX + Base64.getEncoder().encodeToString(gabungan);
        } catch (Exception ex) {
            throw new IllegalStateException("Gagal mengenkripsi data akun.", ex);
        }
    }

    public static String decrypt(String tersimpan) {
        if (tersimpan == null) {
            return null;
        }
        if (!isEncrypted(tersimpan)) {
            return tersimpan;
        }
        try {
            byte[] gabungan = Base64.getDecoder().decode(tersimpan.substring(PREFIX.length()));
            byte[] iv = Arrays.copyOfRange(gabungan, 0, 12);
            byte[] ciphertext = Arrays.copyOfRange(gabungan, 12, gabungan.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(KUNCI, "AES"),
                    new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            return "[Data terenkripsi tidak dapat dibaca]";
        }
    }

    private static byte[] sha256(String teks) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(teks.getBytes(StandardCharsets.UTF_8));
        } catch (Exception ex) {
            throw new IllegalStateException("Gagal menyiapkan kunci enkripsi.", ex);
        }
    }
}
