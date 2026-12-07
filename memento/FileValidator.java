package memento;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

public final class FileValidator {
    public static final String SIGNATURE = "SHOP_SAVE_V1";
    public static final int SUPPORTED_VERSION = 1;

    private FileValidator() {
    }

    public static String computeSha256Hex(String payload) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Алгоритм SHA-256 недоступен", e);
        }
    }

    public static boolean validateSignature(String signatureLine) {
        return signatureLine != null && signatureLine.trim().equals(SIGNATURE);
    }

    public static boolean validateVersion(String versionLine) {
        if (versionLine == null) {
            return false;
        }
        String trimmed = versionLine.trim();
        if (!trimmed.startsWith("VERSION=")) {
            return false;
        }
        try {
            int version = Integer.parseInt(trimmed.substring("VERSION=".length()).trim());
            return version == SUPPORTED_VERSION;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean validateChecksum(String checksumLine, String payload) {
        if (checksumLine == null || payload == null) {
            return false;
        }
        String trimmed = checksumLine.trim();
        if (!trimmed.startsWith("SHA256=")) {
            return false;
        }
        String expected = trimmed.substring("SHA256=".length()).trim().toLowerCase();
        String actual = computeSha256Hex(payload).toLowerCase();
        return !expected.isEmpty() && expected.equals(actual);
    }

    public static boolean validateSignature(BufferedReader reader) throws IOException {
        if (reader == null) {
            return false;
        }
        return validateSignature(reader.readLine());
    }

    public static boolean validateVersion(BufferedReader reader) throws IOException {
        if (reader == null) {
            return false;
        }
        return validateVersion(reader.readLine());
    }

    public static boolean validateChecksum(BufferedReader reader, String payload) throws IOException {
        if (reader == null) {
            return false;
        }
        return validateChecksum(reader.readLine(), payload);
    }

    public static boolean validate(String filename) {
        if (filename == null || filename.isBlank()) {
            return false;
        }
        Path path = Path.of(filename.trim());
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            return false;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            if (!validateSignature(reader)) {
                return false;
            }
            if (!validateVersion(reader)) {
                return false;
            }
            String checksumLine = reader.readLine();
            List<String> bodyLines = reader.lines().toList();
            if (bodyLines.isEmpty()) {
                return false;
            }
            String jsonPayload = String.join("\n", bodyLines);
            return validateChecksum(checksumLine, jsonPayload);
        } catch (IOException e) {
            return false;
        }
    }
}