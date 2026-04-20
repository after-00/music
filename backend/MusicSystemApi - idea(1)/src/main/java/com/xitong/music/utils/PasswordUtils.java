package com.xitong.music.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtils {
    private static final String PREFIX = "sha256$";

    private PasswordUtils() {
    }

    public static String hash(String rawPassword) {
        if (rawPassword == null) {
            return null;
        }
        if (!needsHashing(rawPassword)) {
            return rawPassword;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(PREFIX);
            for (byte value : hash) {
                builder.append(String.format("%02x", value));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public static boolean matches(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (needsHashing(storedPassword)) {
            return storedPassword.equals(rawPassword);
        }
        return storedPassword.equals(hash(rawPassword));
    }

    public static boolean needsHashing(String password) {
        return password != null && !password.startsWith(PREFIX);
    }
}
