package com.project.home_system.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class MediaCacheKey {

    private MediaCacheKey() {}

    public static String generate(
        Path file,
        String variant
    ) throws IOException {

        String value =
            file.toAbsolutePath().normalize()
            + "|" + Files.size(file)
            + "|" + Files.getLastModifiedTime(file)
            + "|" + variant;

        try {

            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                value.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(exception);
        }
    }
}