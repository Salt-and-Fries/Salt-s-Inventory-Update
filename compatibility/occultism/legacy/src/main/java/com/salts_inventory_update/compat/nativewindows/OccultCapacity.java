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

/** The classic screens pass 0x404040 as LabelWidget's margin, leaving the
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
        color = ink(sample(resources, "storage_controller_" + (FORGE ? "droparea" : "bottom"), 180, FORGE ? 119 : 14));
        OccultSpiritLabels.reload(sample(resources, "inventory_spirit", 86, 20),
                sample(resources, "inventory_spirit_transporter_tagfilter", 86, 20));
    }

    private static int sample(ResourceManager resources, String name, int x, int y) {
        var texture = ResourceLocation.tryParse("occultism:textures/gui/" + name + ".png");
        try (var input = resources.open(texture); var image = NativeImage.read(input)) {
            // The atlases are 256 units wide. Sample under the label, scaling for HD packs.
            return image.getPixelRGBA(x * image.getWidth() / 256, y * image.getHeight() / 256);
        } catch (IOException error) {
            CompatibilityLog.LOGGER.warn("Cannot read {} for Occultism labels, using default panel ink", texture, error);
            return 0xffc6c6c6;
        }
    }

    static double luminance(int abgr) {
        return 0.2126 * linear(abgr) + 0.7152 * linear(abgr >>> 8) + 0.0722 * linear(abgr >>> 16);
    }

    static int ink(int abgr) {
        double light = luminance(abgr);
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
