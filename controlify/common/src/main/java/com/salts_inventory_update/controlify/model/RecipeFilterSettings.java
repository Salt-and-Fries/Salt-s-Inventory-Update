package com.salts_inventory_update.controlify.model;

import com.salts_inventory_update.controlify.config.ControllerProperties;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Recipe preferences persist across windows and worlds. */
public final class RecipeFilterSettings {
    private final Path path;
    private final Properties properties = new Properties();
    private RecipeFilter filter = RecipeFilter.ALL;
    public RecipeFilterSettings(Path path) { this.path = path; }
    public static RecipeFilterSettings load(Path path) throws IOException {
        var settings = new RecipeFilterSettings(path);
        if (Files.isRegularFile(path)) {
            var properties = settings.properties;
            try (var input = Files.newInputStream(path)) { properties.load(input); }
            catch (IllegalArgumentException malformed) { return new RecipeFilterSettings(path); }
            settings.filter = RecipeFilter.parse(properties.getProperty("filter"));
        }
        return settings;
    }
    public RecipeFilter filter() { return filter; }
    public void set(RecipeFilter filter) throws IOException {
        this.filter = java.util.Objects.requireNonNull(filter);
        properties.setProperty("filter", filter.key());
        ControllerProperties.save(path, properties, "Salt's Controlify recipe wheel");
    }
}
