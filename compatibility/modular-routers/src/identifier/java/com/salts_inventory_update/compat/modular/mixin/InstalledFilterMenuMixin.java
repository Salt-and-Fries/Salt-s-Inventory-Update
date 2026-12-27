package com.salts_inventory_update.compat.modular.mixin;

import me.desht.modularrouters.container.AbstractInvSmartFilterMenu;
import me.desht.modularrouters.util.MFLocator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A list editor copies getFilterStack() at construction to populate its
 * initial list and to encode updates. Only SIU's installed opening appends
 * the server's copy after the native locator. */
@Pseudo
@Mixin(targets = {"me.desht.modularrouters.container.ModFilterMenu",
        "me.desht.modularrouters.container.TagFilterMenu"}, remap = false)
abstract class InstalledFilterMenuMixin extends AbstractInvSmartFilterMenu {
    @Unique private ItemStack siu$source;

    protected InstalledFilterMenuMixin(MenuType<?> type, int id, Inventory inventory, MFLocator locator) {
        super(type, id, inventory, locator);
    }

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/FriendlyByteBuf;)V",
            at = @At("RETURN"))
    private void siu$readInstalled(int id, Inventory inventory, FriendlyByteBuf data, CallbackInfo ci) {
        if (data instanceof RegistryFriendlyByteBuf buffer && buffer.isReadable() && getLocator().routerAndSlot().isPresent())
            siu$source = ItemStack.STREAM_CODEC.decode(buffer);
    }

    @Override public ItemStack getFilterStack() {
        return siu$source == null ? super.getFilterStack() : siu$source;
    }
}
