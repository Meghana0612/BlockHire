package com.blockhire.desktop.ui.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Computes SHA-256 locally on the desktop app, independently of the
 * backend. This mirrors com.blockhire.backend.util.FileHashUtil exactly
 * (same algorithm, same hex encoding) so a hash computed here can be
 * directly compared against the hash the backend stored at upload time.
 * Computing it independently — rather than asking the backend to
 * recompute and tell us "yes it matches" — is what makes this a real
 * tamper check rather than the server grading its own homework.
 */
public final class ClientHashUtil {

    private ClientHashUtil() {
    }

    public static String sha256Hex(Path filePath) throws IOException {
        byte[] content = Files.readAllBytes(filePath);
        return sha256Hex(content);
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
            throw new IllegalStateException("SHA-256 not available on this JVM", e);
        }
    }
}