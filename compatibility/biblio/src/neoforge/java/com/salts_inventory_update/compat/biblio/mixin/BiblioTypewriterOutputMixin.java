package com.salts_inventory_update.compat.biblio.mixin;

import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** These releases remove the page before checking if the player can take it. */
@Pseudo
@Mixin(targets = {"com.github.minecraftschurlimods.bibliocraft.content.typewriter.TypewriterBlock",
        "at.minecraftschurli.mods.bibliocraft.content.typewriter.TypewriterBlock"}, remap = false)
abstract class BiblioTypewriterOutputMixin {
    @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
    private void siu$keepUnclaimedPage(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit, CallbackInfoReturnable<InteractionResult> result) {
        // A completed page is a single unstackable item. Keep the publisher's
        // normal path whenever there is a free hotbar or inventory slot.
        for (int slot = 0; slot < 36; slot++) if (player.getInventory().getItem(slot).isEmpty()) return;
        var version = ModList.get().getModContainerById("bibliocraft").orElseThrow().getModInfo().getVersion().toString();
        if (!version.equals("1.6.5") && !version.equals("1.6.6") && !version.equals("1.7.1")) return;
        var writer = level.getBlockEntity(pos);
        if (writer == null || writer.isRemoved()) return;
        var page = (ItemStack) ForeignMenuAccess.invoke(writer, "getItem", new Class<?>[]{int.class}, 1);
        if (page.isEmpty() || page.getCount() != 1) return;
        // A survival player may have additional storage supplied by SIU.
        // Creative addItem silently consumes overflow and reports success.
        if (!level.isClientSide() && !player.isCreative() && player.addItem(page.copy()))
            ForeignMenuAccess.invoke(writer, "takeOutput");
        result.setReturnValue(InteractionResult.SUCCESS);
    }
}
