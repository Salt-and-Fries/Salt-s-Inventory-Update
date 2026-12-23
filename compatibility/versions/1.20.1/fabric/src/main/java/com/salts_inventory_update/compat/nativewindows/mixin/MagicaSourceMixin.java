package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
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
    "com.github.minecraftschurlimods.arsmagicalegacy.common.item.runebag.RuneBagMenu",
    "com.github.minecraftschurlimods.arsmagicalegacy.common.item.spellbook.SpellBookMenu"
}, remap = false)
abstract class MagicaSourceMixin implements DesktopNativeItemSource {
    // The server constructor keeps the stack inside a nested container. The client's spell
    // book constructor uses a SimpleContainer and receives the authoritative source via Core.
    @Unique private ItemStack siu$magicaSource = ItemStack.EMPTY;

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("RETURN"), require = 1)
    private void siu$bindSource(int id, Inventory inventory, ItemStack source, CallbackInfo callback) {
        siu$magicaSource = source;
    }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return siu$magicaSource;
    }
}
