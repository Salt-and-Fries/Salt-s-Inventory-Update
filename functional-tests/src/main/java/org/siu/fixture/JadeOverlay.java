package org.siu.fixture;

import net.minecraft.world.item.ItemStack;

/** Observes the actual Jade HUD, including the icon selected by its registered providers. */
public final class JadeOverlay {
    private JadeOverlay() {}

    public static boolean shown() {
        try {
            return Class.forName("snownee.jade.overlay.OverlayRenderer").getField("shown").getBoolean(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Jade's overlay", failure);
        }
    }

    static boolean hideFromScreens(Boolean change) {
        try {
            var settings = TooltipFixture.jadeSettings();
            if (change != null)
                settings.getClass().getMethod("setHideFromGUIs", boolean.class).invoke(settings, change);
            boolean hidden = (boolean) settings.getClass().getMethod("shouldHideFromGUIs").invoke(settings);
            if (change != null && hidden != change)
                throw new IllegalStateException("Jade did not apply its GUI visibility setting");
            return hidden;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Jade GUI visibility setting", failure);
        }
    }

    static ItemStack icon(boolean modern) {
        try {
            Object handler = modern
                    ? Class.forName("snownee.jade.JadeClient").getMethod("tickHandler").invoke(null)
                    : Class.forName("snownee.jade.overlay.WailaTickHandler").getMethod("instance").invoke(null);
            var box = handler.getClass().getField("rootElement").get(handler);
            if (box == null) return ItemStack.EMPTY;
            var icon = box.getClass().getMethod("getIcon").invoke(box);
            if (icon == null) return ItemStack.EMPTY;
            return (ItemStack) icon.getClass().getMethod("getItem").invoke(icon);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Jade's displayed item", failure);
        }
    }
}
