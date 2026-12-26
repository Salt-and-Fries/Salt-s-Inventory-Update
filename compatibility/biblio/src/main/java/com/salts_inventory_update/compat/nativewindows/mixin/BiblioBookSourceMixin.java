package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = {"com.github.minecraftschurlimods.bibliocraft.content.slottedbook.SlottedBookMenu",
        "at.minecraftschurli.mods.bibliocraft.content.slottedbook.SlottedBookMenu"}, remap = false)
abstract class BiblioBookSourceMixin implements DesktopNativeItemSource {
    @Shadow @Final private InteractionHand hand;

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return owner.getItemInHand(hand);
    }
}
