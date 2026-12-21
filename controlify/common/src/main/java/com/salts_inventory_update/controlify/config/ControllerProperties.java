package com.salts_inventory_update.controlify.config;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Finish writing to a sibling file before replacing any controller preferences. */
public final class ControllerProperties {
    private ControllerProperties() { }

    public static void save(Path path, Properties properties, String comment) throws IOException {
        Path destination = path.toAbsolutePath();
        Path parent = destination.getParent();
        Files.createDirectories(parent);
        Path temporary = Files.createTempFile(parent, ".salts-controlify-", ".properties");
        try {
            try (var output = Files.newOutputStream(temporary)) {
                properties.store(output, comment);
            }
            try {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
