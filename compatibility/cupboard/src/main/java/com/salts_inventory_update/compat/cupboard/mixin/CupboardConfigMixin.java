package com.salts_inventory_update.compat.cupboard.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Minecraft;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The publisher's new guard returns before its own first client registration. */
@Pseudo
@Mixin(targets = "com.cupboard.config.CupboardConfig", remap = false)
abstract class CupboardConfigMixin {
    @ModifyExpressionValue(method = "initloadAll()V", at = @At(value = "FIELD", opcode = Opcodes.GETSTATIC,
            target = "Lcom/cupboard/config/CupboardConfig;initializedALl:Z"), require = 1, allow = 1)
    private static boolean siu$allowFirstClientRegistration(boolean initialized) {
        // The same entry point runs on SERVER_STARTED. Keep that caller out of the UI setup.
        return !initialized && Minecraft.getInstance().isSameThread();
    }
}
