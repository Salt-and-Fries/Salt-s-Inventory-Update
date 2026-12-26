package com.salts_inventory_update.compat.create;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The standalone Ponder library bundled by Create 6 on 1.20.1 and 1.21.1. */
public final class PonderFocus implements DesktopMouseFocus {
    private static final String ROOT = "net.createmod.ponder.";
    private final KeyMapping binding;
    private final Object shortcut;
    private final Field enabled;
    private final Method isDown, registry, hasScenes;

    private PonderFocus() throws ReflectiveOperationException {
        var keys = Class.forName(ROOT + "enums.PonderKeybinds");
        shortcut = keys.getField("PONDER").get(null);
        isDown = keys.getMethod("isDown");
        var mapping = keys.getDeclaredField("mapping");
        mapping.setAccessible(true);
        binding = (KeyMapping) mapping.get(shortcut);
        enabled = Class.forName(ROOT + "foundation.PonderTooltipHandler").getField("enable");
        registry = Class.forName(ROOT + "foundation.PonderIndex").getMethod("getSceneAccess");
        hasScenes = registry.getReturnType().getMethod("doScenesExistForId", BuiltInRegistries.ITEM.getKey(Items.AIR).getClass());
    }

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> {
            try {
                DesktopMouseFocus.register(new PonderFocus());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot bind Ponder's item shortcut", failure);
            }
        });
    }

    @Override public boolean reserved(int code, boolean mouseButton, ItemStack item) {
        if (mouseButton || binding.isUnbound()) return false;
        var key = InputConstants.getKey(binding.saveString());
        if (key.getValue() != code || key.getType() == InputConstants.Type.MOUSE) return false;
        try {
            // Let the loader enforce the publisher's key context and modifiers.
            return enabled.getBoolean(null) && (boolean) isDown.invoke(shortcut)
                    && (boolean) hasScenes.invoke(registry.invoke(null), BuiltInRegistries.ITEM.getKey(item.getItem()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot query Ponder's item shortcut", failure);
        }
    }
}
