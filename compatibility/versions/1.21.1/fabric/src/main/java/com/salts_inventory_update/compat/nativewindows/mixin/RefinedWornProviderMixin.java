package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.api.support.slotreference.SlotReference;
import com.salts_inventory_update.api.server.desktop.DesktopMenuProviderIdentity;
import com.salts_inventory_update.compat.refined.RefinedSources;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Locale;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** RS checks access before supplying these providers, then charges the item when the
 * server menu attaches its watcher. Focus an existing worn grid before that charge. */
@Pseudo
@Mixin(targets = {
        "com.refinedmods.refinedstorage.common.grid.WirelessGridExtendedMenuProvider",
        "com.refinedmods.refinedstorage.common.storage.portablegrid.PortableGridItemExtendedMenuProvider",
        "com.refinedmods.refinedstorage.quartzarsenal.common.wirelesscraftinggrid.WirelessCraftingGridExtendedMenuProvider"
}, remap = false)
abstract class RefinedWornProviderMixin implements DesktopMenuProviderIdentity {
    @Shadow(remap = false) @Final private SlotReference slotReference;

    @Override public @Nullable ResourceLocation desktopMenuIdentity() {
        if (!(slotReference instanceof RefinedSources.Equipped slot)) return null;
        // Curios group names need not be valid resource paths. Preserve their exact identity.
        String group = HexFormat.of().formatHex(slot.identifier().getBytes(StandardCharsets.UTF_8));
        String kind = getClass().getSimpleName().toLowerCase(Locale.ROOT);
        return ResourceLocation.fromNamespaceAndPath("refinedstorage", "worn/" + kind + "/" + group + "/" + slot.index());
    }
}
