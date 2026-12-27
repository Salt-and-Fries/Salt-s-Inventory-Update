package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.DesktopHotbarChord;
import java.util.function.Predicate;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

/** Leave world scroll and middle click to the publisher while its actual modifier owns the held block. */
public record VariantModifier(KeyMapping binding, Predicate<Item> supports) implements DesktopHotbarChord {
    public static void installZCore() {
        try {
            var keys = Class.forName("net.ricmc.z_core.client.ModKeyMappings");
            var key = (KeyMapping) keys.getField("SCROLL_MODIFIER").get(null);
            var supported = Class.forName("net.ricmc.z_core.api.VariantRegistry").getMethod("isSupported", Block.class);
            DesktopHotbarChord.register(new VariantModifier(key, item -> {
                if (!(item instanceof BlockItem block)) return false;
                try {
                    return (boolean) supported.invoke(null, block.getBlock());
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot resolve Z Core variant", failure);
                }
            }));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Z Core variant controls", failure);
        }
    }

    @Override public @Nullable KeyMapping modifierFor(InputConstants.Key trigger) { return null; }

    @Override public boolean active() {
        if (binding.isUnbound() || !binding.isDown()) return false;
        var player = Minecraft.getInstance().player;
        return player != null && supports.test(player.getMainHandItem().getItem());
    }
}
