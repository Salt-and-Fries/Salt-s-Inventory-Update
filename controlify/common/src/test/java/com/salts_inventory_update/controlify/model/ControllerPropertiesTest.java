package com.salts_inventory_update.controlify.model;

import com.salts_inventory_update.controlify.config.ControlifyConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class ControllerPropertiesTest {
    @TempDir Path directory;

    @Test void malformedPreferencesCanRecoverWithoutOverwritingOnLoad() throws Exception {
        Path file = directory.resolve("controls.properties");
        String malformed = "toggleRecipeWheel=true\nanimations=\\uXYZW\n";
        Files.writeString(file, malformed);
        var failure = assertThrows(IOException.class, () -> ControlifyConfig.load(file));
        assertInstanceOf(IllegalArgumentException.class, failure.getCause());
        var config = ControlifyConfig.defaults(file);
        assertTrue(config.animationsEnabled());
        assertFalse(config.toggleRecipeWheel());
        assertEquals(malformed, Files.readString(file));
        config.setToggleWindowWheel(true);
        assertTrue(ControlifyConfig.load(file).toggleWindowWheel());
    }

    @Test void updatesPreserveUnknownPreferencesAndTrimWhitespace() throws Exception {
        Path controls = directory.resolve("controls.properties");
        Path recipes = directory.resolve("recipes.properties");
        Files.writeString(controls, "future=keep\ntoggleRecipeWheel= true \ntoggleWindowWheel=TRUE \n");
        Files.writeString(recipes, "future=keep\n");
        var config = ControlifyConfig.load(controls);
        assertTrue(config.toggleRecipeWheel());
        assertTrue(config.toggleWindowWheel());
        config.setToggleWindowWheel(false);
        RecipeFilterSettings.load(recipes).set(RecipeFilter.CRAFTABLE);
        assertTrue(Files.readString(controls).contains("future=keep"));
        assertTrue(Files.readString(recipes).contains("future=keep"));
        try (var files = Files.list(directory)) { assertEquals(2, files.count()); }
    }

    @Test void failedReplacementLeavesExistingContentAndCleansTemporaryFile() throws Exception {
        Path blocked = Files.createDirectory(directory.resolve("occupied"));
        Files.writeString(blocked.resolve("keep"), "current");
        var config = ControlifyConfig.defaults(blocked);
        assertThrows(IOException.class, () -> config.setToggleWindowWheel(true));
        assertTrue(config.toggleWindowWheel(), "The choice still applies to the current session");
        assertEquals("current", Files.readString(blocked.resolve("keep")));
        try (var files = Files.list(directory)) { assertEquals(1, files.count()); }
    }
}
