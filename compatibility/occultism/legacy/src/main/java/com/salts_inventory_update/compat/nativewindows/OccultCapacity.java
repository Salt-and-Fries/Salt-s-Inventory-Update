package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.NativeImage;
import com.salts_inventory_update.compat.CompatibilityLog;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

/** The two classic screens pass 0x404040 as LabelWidget's margin, leaving the
 * text white. Choose ink against the actual panel, including resource packs. */
public final class OccultCapacity {
    private static final boolean FORGE = OccultWire.PACKETS.equals(OccultStorage.ROOT + "network.");
    private static volatile int color;

    private OccultCapacity() {}

    static void install(Minecraft client) {
        var resources = client.getResourceManager();
        reload(resources);
        if (resources instanceof ReloadableResourceManager manager)
            manager.registerReloadListener((ResourceManagerReloadListener) OccultCapacity::reload);
    }

    private static void reload(ResourceManager resources) {
        var texture = ResourceLocation.tryParse("occultism:textures/gui/storage_controller_"
            + (FORGE ? "droparea" : "bottom") + ".png");
        try (var input = resources.open(texture); var image = NativeImage.read(input)) {
            // Both atlases are 256 units wide. Sample under the capacity text,
            // above the crafting output, scaling for HD texture replacements.
            int abgr = image.getPixelRGBA(180 * image.getWidth() / 256, (FORGE ? 119 : 14) * image.getHeight() / 256);
            color = ink(abgr);
        } catch (IOException error) {
            color = 0x404040;
            CompatibilityLog.LOGGER.warn("Cannot read {} for Occultism capacity text, using default panel ink", texture, error);
        }
    }

    static int ink(int abgr) {
        double light = 0.2126 * linear(abgr) + 0.7152 * linear(abgr >>> 8) + 0.0722 * linear(abgr >>> 16);
        // Prefer the publisher's intended ink when it reaches 4.5:1.
        return light >= 0.406 ? 0x404040 : light >= 0.18 ? 0x000000 : 0xffffff;
    }

    private static double linear(int channel) {
        double value = (channel & 255) / 255.0;
        return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
    }

    public static int color() { return color; }

    public static void apply(Object screen, int color, int shift) {
        try {
            var type = Class.forName(OccultStorage.ROOT + "client.gui.storage.StorageControllerGuiBase");
            var space = paint(screen, type, "storageSpaceLabel", color);
            if (!FORGE) {
                // Leave one GUI unit between 100.00% and the clear button.
                space.setX(space.getX() + shift);
                paint(screen, type, "storageTypesLabel", color);
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Occultism capacity label", error);
        }
    }

    private static AbstractWidget paint(Object screen, Class<?> type, String name, int ink)
            throws ReflectiveOperationException {
        var field = type.getDeclaredField(name);
        field.setAccessible(true);
        var label = (AbstractWidget) field.get(screen);
        label.getClass().getMethod("setFGColor", int.class).invoke(label, ink);
        return label;
    }
}
