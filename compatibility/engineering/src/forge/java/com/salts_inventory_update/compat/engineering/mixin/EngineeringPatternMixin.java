package com.salts_inventory_update.compat.engineering.mixin;

import blusunrize.immersiveengineering.common.gui.AssemblerMenu;
import blusunrize.immersiveengineering.common.network.MessageSetGhostSlots;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.compat.engineering.EngineeringMenus;
import com.salts_inventory_update.compat.engineering.EngineeringWire;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import net.minecraft.client.Minecraft;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The native handler knows the assembler but omits it from the wire message. */
@Pseudo
@Mixin(targets = "blusunrize.immersiveengineering.common.util.compat.jei.AssemblerRecipeTransferHandler", remap = false)
abstract class EngineeringPatternMixin {
    @WrapOperation(method = "transferRecipe", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V"))
    private void siu$pattern(SimpleChannel channel, Object message, Operation<Void> original,
            @Local(argsOnly = true) AssemblerMenu menu) {
        var player = Minecraft.getInstance().player;
        if (!(message instanceof MessageSetGhostSlots ghost) || player != null && player.containerMenu == menu) {
            original.call(channel, message);
            return;
        }
        var owner = (NativeCraftingOwner) (Object) menu;
        if (owner.siu$hasRecipeTarget() && owner.siu$recipeOwner() instanceof DesktopInputContext<?, ?> input)
            input.sendPayload(EngineeringMenus.GHOST, EngineeringWire.samples(ghost));
    }
}
