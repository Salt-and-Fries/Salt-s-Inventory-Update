package com.salts_inventory_update.compat.fieldnet.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.fieldnet.FieldWire;
import dev.su5ed.mffs.menu.FortronMenu;
import dev.su5ed.mffs.network.SetItemInSlotPacket;
import net.minecraftforge.network.simple.SimpleChannel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.su5ed.mffs.compat.BasicGhostIngredientHandler$SlotTarget", remap = false)
abstract class SampleMixin {
    @WrapWithCondition(method = "accept", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/network/simple/SimpleChannel;sendToServer(Ljava/lang/Object;)V"))
    private boolean siu$sample(SimpleChannel channel, Object packet) {
        return !(packet instanceof SetItemInSlotPacket control
                && DesktopClientApi.currentNativeMenu() instanceof FortronMenu<?> menu
                && DesktopClientApi.sendNativePayload(menu.getClass(), FieldWire.SAMPLE,
                        () -> FieldWire.encode(control::encode)));
    }
}
