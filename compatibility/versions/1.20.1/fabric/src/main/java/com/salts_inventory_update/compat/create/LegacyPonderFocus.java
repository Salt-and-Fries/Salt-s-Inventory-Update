package com.salts_inventory_update.compat.create;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;

/** Create 0.5.1 embeds Ponder and polls the current forward key, including for script-added scenes. */
final class LegacyPonderFocus {
    private LegacyPonderFocus() {}

    static void install(Minecraft client) {
        try {
            var enabled = Class.forName("com.simibubi.create.foundation.ponder.PonderTooltipHandler").getField("enable");
            var scenes = (Map<?, ?>) Class.forName("com.simibubi.create.foundation.ponder.PonderRegistry").getField("ALL").get(null);
            DesktopMouseFocus.register((code, mouse, stack) -> {
                if (mouse || client.options.keyUp.isUnbound()) return false;
                var key = InputConstants.getKey(client.options.keyUp.saveString());
                if (key.getType() != InputConstants.Type.KEYSYM || key.getValue() != code) return false;
                try {
                    return enabled.getBoolean(null) && scenes.containsKey(BuiltInRegistries.ITEM.getKey(stack.getItem()))
                            && InputConstants.isKeyDown(client.getWindow().getWindow(), code);
                } catch (IllegalAccessException failure) {
                    throw new IllegalStateException("Cannot read Create's Ponder tooltip setting", failure);
                }
            });
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind Create's embedded Ponder shortcut", failure);
        }
    }
}
