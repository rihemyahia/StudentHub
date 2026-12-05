package com.example.spoonful;

import android.annotation.SuppressLint;
import android.util.Base64;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class PasswordUtils {

    private static final int ITERATIONS = 600000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    public static String hashPassword(String password) {
        try {
            byte[] salt = new byte[SALT_LENGTH];
            new SecureRandom().nextBytes(salt);

            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    ITERATIONS,
                    KEY_LENGTH
            );

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();

            String saltBase64 = encode(salt);
            String hashBase64 = encode(hash);

            return "pbkdf2$" + ITERATIONS + "$" + saltBase64 + "$" + hashBase64;

        } catch (Exception e) {
            throw new IllegalStateException("Password hashing failed", e);
        }
    }

    public static boolean verifyPassword(String password, String storedPassword) {
        try {
            if (storedPassword == null) return false;
            String[] parts = storedPassword.split("\\$");

            if (parts.length != 4 || !"pbkdf2".equals(parts[0])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 1 || iterations > 1000000) {
                return false;
            }

            byte[] salt = decode(parts[2]);
            byte[] expectedHash = decode(parts[3]);

            KeySpec spec = new PBEKeySpec(
                    password.toCharArray(),
                    salt,
                    iterations,
                    expectedHash.length * 8
            );

            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] actualHash = factory.generateSecret(spec).getEncoded();

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (Exception e) {
            return false;
        }
    }

    @SuppressLint("NewApi")
    private static String encode(byte[] input) {
        try {
            return java.util.Base64.getEncoder().encodeToString(input);
        } catch (Throwable t) {
            return Base64.encodeToString(input, Base64.NO_WRAP);
        }
    }

    @SuppressLint("NewApi")
    private static byte[] decode(String input) {
        try {
            return java.util.Base64.getDecoder().decode(input);
        } catch (Throwable t) {
            return Base64.decode(input, Base64.NO_WRAP);
        }
    }
}
