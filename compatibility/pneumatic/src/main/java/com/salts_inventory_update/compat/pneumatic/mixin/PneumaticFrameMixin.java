package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.inventory.LogisticsMenu", remap = false)
abstract class PneumaticFrameMixin implements DesktopNativeItemSource {
    @Shadow public abstract boolean isItemContainer();
    @Shadow private ItemStack getHeldLogisticsFrame(Player owner) { throw new AssertionError(); }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return isItemContainer() ? getHeldLogisticsFrame(owner) : ItemStack.EMPTY;
    }
}
