package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class JeiCategoryIconsTest {
    @Test void firstStationInPublisherOrderRepresentsTheCategory() {
        var anvil = new RecipeBrowserEntry("item", "item", "minecraft:anvil");
        var chipped = new RecipeBrowserEntry("item", "item", "minecraft:chipped_anvil");
        var icon = JeiCategoryIcons.resolve("Anvil", List.of(anvil, chipped));
        assertSame(anvil, icon.station());
        assertEquals("", icon.label());
    }

    @Test void stationlessTabsCanUseShortOrSupplementaryLocalizedTitles() {
        assertEquals("?", JeiCategoryIcons.resolve("", List.of()).label());
        assertEquals("鍛", JeiCategoryIcons.resolve("鍛", List.of()).label());
        assertEquals("An", JeiCategoryIcons.resolve("Anvil", List.of()).label());
        assertEquals("🔨A", JeiCategoryIcons.resolve("🔨Anvil", List.of()).label());
    }
}
