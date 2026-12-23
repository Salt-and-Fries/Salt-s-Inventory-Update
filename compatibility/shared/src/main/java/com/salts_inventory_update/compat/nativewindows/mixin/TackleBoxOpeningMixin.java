package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import java.util.OptionalInt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The stack lives in an anonymous container behind a SimpleMenuProvider.
 * Only the item's use path owns a player slot. Boat and block openings do not. */
@Pseudo
@Mixin(targets = "com.wdiscute.starcatcher.blocks.tacklebox.TackleBoxBlockItem", remap = false)
public abstract class TackleBoxOpeningMixin {
    @WrapOperation(method = {"use", "m_7203_"}, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;m_5893_(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;")
    }, remap = false, require = 1)
    private OptionalInt salts$openTackleBox(Player player, MenuProvider provider, Operation<OptionalInt> open,
                                           @Local(argsOnly = true) InteractionHand hand) {
        return DesktopMenuBindings.openFromItem(player, player.getItemInHand(hand), OptionalInt.empty(),
                () -> open.call(player, provider));
    }
}
