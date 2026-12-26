package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import java.lang.reflect.Field;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Simple Magnets 1.1.13 passes three dimensions but the bundled translations repeat the first. */
public final class CoilRange {
    private static final String KEY = "simplemagnets.gui.demagnetization_coil.range";
    // Minecraft normalizes numeric placeholders to %s when loading the language.
    private static final String DUPLICATED = "%1$sx%1$sx%1$s";
    private static final ClassValue<Field> OWNER = new ClassValue<>() {
        @Override protected Field computeValue(Class<?> widget) {
            for (Class<?> type = widget; type != null; type = type.getSuperclass()) {
                if (!type.getName().equals("com.supermartijn642.core.gui.widget.BaseContainerWidget")) continue;
                try {
                    var field = type.getDeclaredField("container");
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException error) {
                    throw new IllegalStateException("Missing Core Lib widget owner", error);
                }
            }
            throw new IllegalStateException("Unexpected coil widget " + widget);
        }
    };

    private CoilRange() {}

    public static MutableComponent label(Object widget, MutableComponent original) {
        if (!(original.getContents() instanceof TranslatableContents message) || !KEY.equals(message.getKey())
                || !original.getSiblings().isEmpty()) return original;
        var args = message.getArgs();
        if (args.length != 3 || (args[0].equals(args[1]) && args[0].equals(args[2]))) return original;
        try {
            var menu = (AbstractContainerMenu) OWNER.get(widget.getClass()).get(widget);
            if (menu == null || DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return original;
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot read coil widget owner", error);
        }
        String rendered = dimensions(Language.getInstance().getOrDefault(KEY), args);
        return rendered == null ? original : Component.literal(rendered).withStyle(original.getStyle());
    }

    static String dimensions(String pattern, Object[] args) {
        int start = pattern.indexOf(DUPLICATED);
        if (start < 0 || pattern.indexOf('%') != start || pattern.indexOf('%', start + DUPLICATED.length()) >= 0)
            return null;
        return pattern.substring(0, start) + args[0] + "x" + args[1] + "x" + args[2]
                + pattern.substring(start + DUPLICATED.length());
    }
}
