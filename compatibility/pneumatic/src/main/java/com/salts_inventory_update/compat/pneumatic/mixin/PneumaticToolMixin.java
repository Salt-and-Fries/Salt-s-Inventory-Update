package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {
        "me.desht.pneumaticcraft.common.inventory.JackhammerSetupMenu",
        "me.desht.pneumaticcraft.common.inventory.MinigunMagazineMenu"
}, remap = false)
abstract class PneumaticToolMixin implements DesktopNativeItemSource {
    @Shadow(remap = false) public abstract InteractionHand getHand();

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return owner.getItemInHand(getHand());
    }
}
