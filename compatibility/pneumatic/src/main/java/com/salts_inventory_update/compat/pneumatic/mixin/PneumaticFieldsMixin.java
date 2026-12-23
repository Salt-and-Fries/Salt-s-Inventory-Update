package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.compat.pneumatic.PneumaticMenus;
import java.util.List;
import me.desht.pneumaticcraft.common.network.SyncedField;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.inventory.AbstractPneumaticCraftMenu", remap = false)
abstract class PneumaticFieldsMixin implements PneumaticMenus.Fields {
    @Shadow @Final private List<SyncedField<?>> syncedFields;
    @Unique private boolean siu$hosted;
    @Unique private boolean siu$closed;

    @Override public List<SyncedField<?>> siu$pneumaticFields() { return syncedFields; }
    @Override public void siu$pneumaticHosted(boolean hosted) {
        siu$hosted = hosted;
        siu$closed = !hosted;
    }
    @Override public boolean siu$desktopClosed() { return siu$closed; }

    // 6.x runs this loop directly after super.broadcastChanges(). 8.x extracts
    // it to syncGuiFieldsToPlayers(). Preserve vanilla slot synchronization.
    @Inject(method = {"broadcastChanges", "m_38946_", "syncGuiFieldsToPlayers"},
            at = @At(value = "INVOKE", target = "Ljava/util/List;size()I"), cancellable = true)
    private void siu$deferFields(CallbackInfo ci) {
        if (siu$hosted) ci.cancel();
    }
}
