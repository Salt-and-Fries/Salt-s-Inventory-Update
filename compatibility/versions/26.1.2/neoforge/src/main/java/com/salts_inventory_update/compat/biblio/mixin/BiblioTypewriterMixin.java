package com.salts_inventory_update.compat.biblio.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The 26.1.2 port returns copies from BCBlockEntity.getItem. Editing
 * those stacks loses additional paper and never consumes the final sheet. */
@Pseudo
@Mixin(targets = "at.minecraftschurli.mods.bibliocraft.content.typewriter.TypewriterBlockEntity", remap = false)
abstract class BiblioTypewriterMixin {
    @Unique
    private ItemStacksResourceHandler siu$paperTray() {
        return (ItemStacksResourceHandler) ForeignMenuAccess.invoke(this, "getItemHandler");
    }

    // Reading a draft must be side-effect free. Empty output is the normal
    // state while typing. setPage already resets the draft on completion.
    @ModifyExpressionValue(method = "getPage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private boolean siu$preserveDraft(boolean outputEmpty) {
        return false;
    }

    @Redirect(method = "insertPaper", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;grow(I)V"))
    private void siu$insertSheet(ItemStack paper, int amount) {
        siu$paperTray().set(0, ItemResource.of(paper), paper.getCount() + amount);
    }

    @Inject(method = "setPage", at = @At("HEAD"), cancellable = true)
    private void siu$requirePaper(CallbackInfo ci) {
        var tray = siu$paperTray();
        if (tray.getAmountAsInt(0) == 0 || tray.getAmountAsInt(1) != 0) ci.cancel();
    }

    @Redirect(method = "setPage", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void siu$finishSheet(ItemStack paper, int amount) {
        int left = paper.getCount() - amount;
        siu$paperTray().set(0, left == 0 ? ItemResource.EMPTY : ItemResource.of(paper), left);
    }
}
