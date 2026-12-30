package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReference;
import com.refinedmods.refinedstorage.common.support.slotreference.InventorySlotReference;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jspecify.annotations.Nullable;

public final class RefinedLaunchers {
    private RefinedLaunchers() {}

    public static @Nullable ResourceLocation owner(Class<?> provider, SlotReference reference) {
        String kind = provider.getSimpleName().toLowerCase(Locale.ROOT);
        if (reference instanceof RefinedSources.Equipped slot) {
            // Curios group names need not be valid resource paths. Preserve their exact identity.
            String group = HexFormat.of().formatHex(slot.identifier().getBytes(StandardCharsets.UTF_8));
            return ResourceLocation.fromNamespaceAndPath("refinedstorage", "worn/" + kind + "/" + group + "/" + slot.index());
        }
        if (reference instanceof InventorySlotReference) {
            // RS exposes a slot predicate, including offhand, but no public index.
            for (int index = 0; index <= Inventory.SLOT_OFFHAND; index++) {
                if (reference.isDisabledSlot(index))
                    return ResourceLocation.fromNamespaceAndPath("refinedstorage", "inventory/" + kind + "/" + index);
            }
        }
        return null;
    }
}
