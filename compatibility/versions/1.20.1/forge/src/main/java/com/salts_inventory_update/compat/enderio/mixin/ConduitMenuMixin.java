package com.salts_inventory_update.compat.enderio.mixin;

import com.enderio.conduits.common.init.EIOConduitTypes;
import com.enderio.conduits.common.menu.ConduitMenu;
import com.enderio.conduits.common.menu.ConduitSlot;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.enderio.ForgeConduit;
import java.nio.ByteBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.enderio.conduits.common.menu.ConduitMenu", remap = false)
abstract class ConduitMenuMixin {
    // Only the client branch of the setter sends the vanilla current-menu packet.
    @Inject(method = "setConduitType", at = @At(value = "INVOKE",
            target = "Lcom/enderio/core/common/network/CoreNetwork;sendToServer(Lcom/enderio/core/common/network/Packet;)V"),
            cancellable = true)
    private void siu$select(CallbackInfo callback) {
        var menu = (ConduitMenu) (Object) this;
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu) return;
        callback.cancel();
        menu.getConduitSlots().forEach(ConduitSlot::updateVisibilityPosition);
        int selected = EIOConduitTypes.getConduitId(menu.getConduitType());
        DesktopClientApi.sendNativePayload(menu.getClass(), ForgeConduit.SELECT,
                () -> ByteBuffer.allocate(Integer.BYTES).putInt(selected).array());
    }
}
