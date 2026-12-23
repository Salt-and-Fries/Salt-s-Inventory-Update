package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ArsBagSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "alexthw.ars_elemental.common.CurioHolderContainer",
    "alexthw.not_enough_glyphs.common.spellbinder.SpellBinderContainer"
}, remap = false)
abstract class ArsBagSourceMixin implements ArsBagSource {
    @Unique private ItemStack siu$openingBag = ItemStack.EMPTY;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;)V",
        at = @At("RETURN"), require = 1)
    private void siu$retainSource(int id, Inventory inventory, ItemStack source, CallbackInfo callback) {
        siu$bindBag(source);
    }

    @Override public void siu$bindBag(ItemStack source) { siu$openingBag = source; }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) { return siu$openingBag; }
}
