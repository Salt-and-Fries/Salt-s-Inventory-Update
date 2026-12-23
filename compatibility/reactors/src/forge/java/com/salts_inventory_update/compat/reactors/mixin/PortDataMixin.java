package com.salts_inventory_update.compat.reactors.mixin;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.reactors.ExtremeWindows;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The first integer is the ZeroCore container ID. Peek without moving the
 * reader index so the original decoder still verifies it before applying data. */
@Pseudo
@Mixin(targets = "it.zerono.mods.zerocore.internal.network.ContainerDataMessage", remap = false)
abstract class PortDataMixin {
    @Shadow @Final FriendlyByteBuf _buffer;

    @Inject(method = "lambda$processMessage$0", at = @At("HEAD"), cancellable = true)
    private void siu$apply(CallbackInfo callback) {
        if (!DesktopEnvironment.isModLoaded("bigreactors") || _buffer.readableBytes() < Integer.BYTES) return;
        var menu = ExtremeWindows.find(_buffer.getInt(_buffer.readerIndex()));
        if (menu == null) return;
        menu.readContainerData(_buffer);
        callback.cancel();
    }
}
