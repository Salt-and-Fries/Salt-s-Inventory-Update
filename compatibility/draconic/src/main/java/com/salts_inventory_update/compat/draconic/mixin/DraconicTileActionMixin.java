package com.salts_inventory_update.compat.draconic.mixin;

import codechicken.lib.data.MCDataOutput;
import com.salts_inventory_update.compat.draconic.DraconicWindow;
import java.util.function.Consumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.brandon3055.brandonscore.blocks.TileBCore", remap = false)
abstract class DraconicTileActionMixin {
    @Inject(method = "sendPacketToServer", at = @At("HEAD"), cancellable = true)
    private void siu$panelAction(Consumer<MCDataOutput> write, int action, CallbackInfo callback) {
        if (DraconicWindow.tileAction(this, write, action)) callback.cancel();
    }
}
