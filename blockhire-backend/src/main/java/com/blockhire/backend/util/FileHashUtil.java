package com.blockhire.backend.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class FileHashUtil {

    private FileHashUtil() {
    }

    public static String sha256Hex(byte[] data) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(data);
            StringBuilder sb = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed available on every standard JVM
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}