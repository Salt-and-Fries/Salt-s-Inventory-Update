package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopHotbarChord;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.KeyMapping;
import org.jspecify.annotations.Nullable;

/** Leave bookmarks, toggle mode, release and the radial itself to Keybind Bundles. */
final class KeybindBundleFocus implements DesktopHotbarChord {
    private static final String ROOT = "com.matyrobbrt.keybindbundles.";
    private final KeyMapping modifier;
    private final Method keys;
    private final Object overlay;
    private final Method displayed;

    private KeybindBundleFocus(String provider) throws ReflectiveOperationException {
        modifier = (KeyMapping) Class.forName(ROOT + provider).getField("OPEN_RADIAL_MENU_MAPPING").get(null);
        keys = Class.forName(ROOT + "KeyBindBundleManager").getMethod("getKeys");
        var renderer = Class.forName(ROOT + "render.KeybindSelectionOverlay");
        overlay = renderer.getField("INSTANCE").get(null);
        displayed = renderer.getMethod("getDisplayedMapping");
    }

    static void install(String provider) {
        try {
            DesktopHotbarChord.register(new KeybindBundleFocus(provider));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Keybind Bundles controls", failure);
        }
    }

    @Override public @Nullable KeyMapping modifierFor(InputConstants.Key trigger) {
        if (modifier.isUnbound()) return null;
        try {
            // Rebinding, adding and deleting bundles can all happen without a world change.
            for (var current : (List<?>) keys.invoke(null)) {
                var mapping = (KeyMapping) current;
                if (!mapping.isUnbound() && trigger.equals(InputConstants.getKey(mapping.saveString()))) return modifier;
            }
            return null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read current bundles", failure);
        }
    }

    @Override public boolean active() {
        try {
            return displayed.invoke(overlay) != null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read active bundle", failure);
        }
    }
}
