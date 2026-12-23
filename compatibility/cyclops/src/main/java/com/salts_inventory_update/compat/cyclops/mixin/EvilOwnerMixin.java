package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.cyclops.cyclopscore.inventory.container.ItemInventoryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

@Pseudo
@Mixin(targets = {
        "org.cyclops.evilcraft.inventory.container.ContainerPrimedPendant",
        "org.cyclops.evilcraft.inventory.container.ContainerExaltedCrafter",
        "org.cyclops.evilcraft.inventory.container.ContainerOriginsOfDarkness"
}, remap = false)
abstract class EvilOwnerMixin implements DesktopNativeItemSource {
    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return ((ItemInventoryContainer<?>) (Object) this).getItemStack(owner);
    }
}
