package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The guide places player storage before the hotbar, then uses a menu index to read Inventory. */
@Pseudo
@Mixin(targets = "plus.dragons.createenchantmentindustry.content.contraptions.enchanting.enchanter.EnchantingGuideMenu", remap = false)
abstract class EnchantingGuideMoveMixin {
    @WrapOperation(method = {"quickMoveStack", "m_7648_"}, require = 1, allow = 1, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;getItem(I)Lnet/minecraft/world/item/ItemStack;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;m_8020_(I)Lnet/minecraft/world/item/ItemStack;")
    })
    private ItemStack siu$book(Inventory inventory, int index, Operation<ItemStack> read, Player player, int source) {
        var menu = (AbstractContainerMenu) (Object) this;
        if (index == source && DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) {
            var slot = menu.getSlot(source);
            if (slot.container == inventory) index = slot.getContainerSlot();
        }
        return read.call(inventory, index);
    }
}
