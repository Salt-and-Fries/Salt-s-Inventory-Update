package com.salts_inventory_update.api.client.gui;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LegacyEffectBackgroundTest {
    @Test void allEffectPanelsUseTheNative1201InventoryArtwork() throws Exception {
        var factory = GuiGraphicsExtractor.class.getDeclaredMethod("createLegacySprites");
        factory.setAccessible(true);
        var sprites = (Map<?, ?>) factory.invoke(null);
        for (String id : new String[]{"effect_background", "effect_background_ambient"}) {
            Object sprite = sprites.get(new ResourceLocation("minecraft", "container/inventory/" + id));
            assertNotNull(sprite, id);
            assertEquals(new ResourceLocation("minecraft", "textures/gui/container/inventory.png"), value(sprite, "texture"));
            assertEquals(0, value(sprite, "u"));
            assertEquals(166, value(sprite, "v"));
            assertEquals(120, value(sprite, "width"));
            assertEquals(32, value(sprite, "height"));
        }
    }

    private Object value(Object sprite, String component) throws Exception {
        var getter = sprite.getClass().getDeclaredMethod(component);
        getter.setAccessible(true);
        return getter.invoke(sprite);
    }
}
