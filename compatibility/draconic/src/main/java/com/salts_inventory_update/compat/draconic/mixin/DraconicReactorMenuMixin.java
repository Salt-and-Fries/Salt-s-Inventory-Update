package com.salts_inventory_update.compat.draconic.mixin;

import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorComponent;
import com.brandon3055.draconicevolution.inventory.ReactorMenu;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.draconic.ReactorControls;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.brandon3055.draconicevolution.inventory.ReactorMenu", remap = false)
abstract class DraconicReactorMenuMixin implements ReactorControls.Selection {
    @Unique private @Nullable TileReactorComponent siu$selected;
    @Override public @Nullable TileReactorComponent siu$component() { return siu$selected; }
    @Override public void siu$component(TileReactorComponent component) { siu$selected = component; }

    @Inject(method = {"clicked", "m_150399_"}, at = @At("HEAD"), cancellable = true)
    private void siu$access(int slot, int button, ClickType type, Player player, CallbackInfo callback) {
        if (!(player instanceof ServerPlayer server)) return;
        var menu = (ReactorMenu) (Object) this;
        if (DesktopSessions.activeNetworkMenu(server).orElse(null) != menu) return;
        if (slot < 0 || slot >= 36 && (type != ClickType.PICKUP || button < 0 || button > 1
                || menu.player != player || !ReactorControls.cold(menu) || !ReactorControls.connected(menu)))
            callback.cancel();
    }
}
