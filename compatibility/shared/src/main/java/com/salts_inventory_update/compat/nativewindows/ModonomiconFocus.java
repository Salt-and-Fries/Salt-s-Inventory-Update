package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopMouseFocus;
import java.lang.reflect.Method;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.item.ItemStack;

/** Only an unlocked, linked tooltip may take precedence over camera control. */
final class ModonomiconFocus implements DesktopMouseFocus {
    private static final String ROOT = "com.klikli_dev.modonomicon.";
    private final KeyMapping binding;
    private final Method find, lookup, resolve, locked;

    private ModonomiconFocus(Class<?> helper) throws ReflectiveOperationException {
        binding = (KeyMapping) Class.forName(ROOT + "client.ModonomiconKeys").getField("OPEN_ASSOCIATED_ENTRY").get(null);
        // Match the tooltip's own page and tab visibility rules. Calling
        // gatherImage would also format and allocate a second tooltip.
        find = helper.getDeclaredMethod("find", ItemStack.class);
        find.setAccessible(true);
        var index = Class.forName(ROOT + "book.associated.AssociatedItemLookup");
        lookup = index.getMethod("get");
        resolve = index.getMethod("resolveEntry", find.getReturnType());
        locked = helper.getMethod("isLocked", resolve.getReturnType());
    }

    static void install() {
        Class<?> helper;
        try {
            helper = Class.forName(ROOT + "client.gui.book.associated.AssociatedTooltipHelper",
                false, ModonomiconFocus.class.getClassLoader());
        } catch (ClassNotFoundException earlierRelease) {
            // Earlier releases on the same game version have no linked item shortcut.
            return;
        }
        try {
            DesktopMouseFocus.register(new ModonomiconFocus(helper));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind Modonomicon's linked item shortcut", failure);
        }
    }

    @Override public boolean reserved(int code, boolean mouseButton, ItemStack hovered) {
        if (binding.isUnbound()) return false;
        var key = InputConstants.getKey(binding.saveString());
        if (key.getValue() != code || (key.getType() == InputConstants.Type.MOUSE) != mouseButton) return false;
        try {
            Object association = find.invoke(null, hovered);
            if (association == null) return false;
            Object entry = resolve.invoke(lookup.invoke(null), association);
            return entry != null && !(boolean) locked.invoke(null, entry);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot query Modonomicon's linked item", failure);
        }
    }
}
