package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The index opens a lectern at a distance. A direct block click must retain ordinary range checks. */
@Pseudo
@Mixin(targets = "com.github.jarva.arsadditions.common.item.curios.WarpIndex", remap = false)
abstract class ArsWarpIndexMixin {
    @WrapMethod(method = "activateTerminal", remap = false)
    private InteractionResult siu$open(Level level, ItemStack index, Player owner, InteractionHand hand,
                                       Operation<InteractionResult> original) {
        return DesktopMenuBindings.openFromItem(owner, index, InteractionResult.FAIL,
                () -> original.call(level, index, owner, hand));
    }
}
