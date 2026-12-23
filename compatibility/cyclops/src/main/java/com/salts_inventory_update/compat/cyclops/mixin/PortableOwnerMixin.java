package com.salts_inventory_update.compat.cyclops.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageItem", remap = false)
abstract class PortableOwnerMixin implements DesktopNativeItemSource {
    @Shadow public abstract ItemStack getItemStack(Player player);

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return getItemStack(owner);
    }
}
