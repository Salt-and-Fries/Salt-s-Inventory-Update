package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.ClassicHeartSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** In the original menu, removed() looks at the active hand several times
 * to save inventory NBT and heart totals. A detached window can outlive the
 * selected hand. Keep the native serializer and point it at the exact owner. */
@Pseudo
@Mixin(targets = {
    "com.traverse.bhc.common.container.HeartAmuletContainer",
    "com.traverse.bhc.common.container.SoulHeartAmuletContainer",
    "com.traverse.bhc.common.container.BladeOfVitalityContainer"
}, remap = false)
abstract class ClassicHeartSourceMixin implements ClassicHeartSource {
    @Unique private ItemStack siu$openingItem;
    @Unique private boolean siu$hosted;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1, remap = false)
    private void siu$retainSource(int id, Inventory inventory, ItemStack stack, CallbackInfo callback) {
        siu$openingItem = stack;
    }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        siu$hostHeartContainer();
        return siu$openingItem;
    }

    @Override public void siu$hostHeartContainer() { siu$hosted = true; }
    @Override public boolean siu$isHeartContainerHosted() { return siu$hosted; }

    @ModifyExpressionValue(method = {"removed", "m_6877_"}, require = 1, remap = false, at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getMainHandItem()Lnet/minecraft/world/item/ItemStack;"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_21205_()Lnet/minecraft/world/item/ItemStack;"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;getItemInHand(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;"),
        @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_21120_(Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/item/ItemStack;")
    })
    private ItemStack siu$saveToOwner(ItemStack selected) {
        return siu$hosted ? siu$openingItem : selected;
    }
}
