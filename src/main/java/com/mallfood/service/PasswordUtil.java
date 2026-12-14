package com.mallfood.service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {
    private static final String PREFIX = "pbkdf2_sha256";
    private static final int ITERASI = 120000;
    private static final int PANJANG_BIT = 256;

    private PasswordUtil() {
    }

    public static String hash(String password) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERASI, PANJANG_BIT);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return PREFIX + "$" + ITERASI + "$"
                    + Base64.getEncoder().encodeToString(salt) + "$"
                    + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Gagal membuat hash password", e);
        }
    }

    public static boolean verifikasi(String password, String tersimpan) {
        if (password == null || tersimpan == null) {
            return false;
        }
        String[] bagian = tersimpan.split("\\$");
        if (bagian.length != 4 || !PREFIX.equals(bagian[0])) {
            return false;
        }
        try {
            int iterasi = Integer.parseInt(bagian[1]);
            byte[] salt = Base64.getDecoder().decode(bagian[2]);
            byte[] harapan = Base64.getDecoder().decode(bagian[3]);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterasi, harapan.length * 8);
            byte[] hasil = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
            return MessageDigest.isEqual(harapan, hasil);
        } catch (Exception e) {
            return false;
        }
    }
}
