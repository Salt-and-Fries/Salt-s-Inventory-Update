package com.salts_inventory_update.compat.draconic.mixin;

import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorComponent;
import com.salts_inventory_update.compat.draconic.ReactorControls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorCore", remap = false)
abstract class DraconicReactorMixin {
    @Inject(method = "onComponentClicked", at = @At("RETURN"))
    private void siu$componentSelection(Player player, TileReactorComponent component, CallbackInfo callback) {
        if (player instanceof ServerPlayer server) ReactorControls.selected(server, this, component);
    }
}
