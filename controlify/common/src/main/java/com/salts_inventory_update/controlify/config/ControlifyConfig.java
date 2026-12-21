package com.salts_inventory_update.controlify.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

/** Configuration belonging exclusively to the standalone controller companion. */
public final class ControlifyConfig {
    private final Path path;
    private final Properties properties = new Properties();
    private boolean animationsEnabled = true;
    private boolean toggleWindowWheel;
    private boolean toggleRecipeWheel;

    private ControlifyConfig(Path path) {
        this.path = Objects.requireNonNull(path);
    }

    public static ControlifyConfig defaults(Path path) {
        return new ControlifyConfig(path);
    }

    public static ControlifyConfig load(Path path) throws IOException {
        ControlifyConfig config = new ControlifyConfig(path);
        if (Files.isRegularFile(path)) {
            Properties properties = config.properties;
            try (InputStream input = Files.newInputStream(path)) {
                properties.load(input);
            } catch (IllegalArgumentException malformed) {
                throw new IOException("Invalid controller preferences", malformed);
            }
            // Only an explicit false disables animations; missing/invalid values keep the default.
            config.animationsEnabled = !"false".equalsIgnoreCase(properties.getProperty("animations", "true").trim());
            config.toggleWindowWheel = Boolean.parseBoolean(properties.getProperty("toggleWindowWheel", "false").trim());
            config.toggleRecipeWheel = Boolean.parseBoolean(properties.getProperty("toggleRecipeWheel", "false").trim());
        } else {
            config.save();
        }
        return config;
    }

    public boolean animationsEnabled() {
        return animationsEnabled;
    }

    public void setAnimationsEnabled(boolean enabled) throws IOException {
        animationsEnabled = enabled;
        save();
    }

    public void save() throws IOException {
        properties.setProperty("animations", Boolean.toString(animationsEnabled));
        properties.setProperty("toggleWindowWheel", Boolean.toString(toggleWindowWheel));
        properties.setProperty("toggleRecipeWheel", Boolean.toString(toggleRecipeWheel));
        ControllerProperties.save(path, properties, "Salt's Inventory Update - Controlify companion");
    }

    public boolean toggleWindowWheel() { return toggleWindowWheel; }
    public boolean toggleRecipeWheel() { return toggleRecipeWheel; }
    public void setToggleWindowWheel(boolean value) throws IOException { toggleWindowWheel = value; save(); }
    public void setToggleRecipeWheel(boolean value) throws IOException { toggleRecipeWheel = value; save(); }
}
