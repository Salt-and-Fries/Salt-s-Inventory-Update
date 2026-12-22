package com.salts_inventory_update.compat.sophisticated.mixin;

import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The Fabric ports look up a new wrapper on the outer item, losing the parent's synchronized slots. */
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext$ItemSubBackpack", remap = false)
abstract class BackpackChildContextMixin {
    @Shadow private IStorageWrapper parentWrapper;

    @Inject(method = "getParentBackpackWrapper", at = @At("HEAD"))
    private void saltsInventoryUpdate$reuseParent(Player player, CallbackInfoReturnable<Optional<IStorageWrapper>> callback) {
        if (parentWrapper != null || !player.level().isClientSide()) return;
        BackpackContext previous;
        if (player.containerMenu instanceof BackpackContainer backpack) {
            previous = backpack.getBackpackContext();
        } else if (player.containerMenu instanceof BackpackSettingsContainerMenu settings) {
            previous = settings.getBackpackContext();
        } else {
            return;
        }
        var child = (BackpackContext) (Object) this;
        if (previous == child || !(previous instanceof BackpackContextItemAccessor source)
                || previous.getBackpackSlotIndex() != child.getBackpackSlotIndex()) return;
        var target = (BackpackContextItemAccessor) child;
        if (!source.saltsInventoryUpdate$getHandlerName().equals(target.saltsInventoryUpdate$getHandlerName())
                || !source.saltsInventoryUpdate$getResourceLocation().equals(target.saltsInventoryUpdate$getResourceLocation())) return;
        if (previous.getType() == BackpackContext.ContextType.ITEM_BACKPACK
                && player.containerMenu instanceof BackpackContainer backpack) {
            parentWrapper = backpack.getStorageWrapper();
        } else if (previous.getType() == BackpackContext.ContextType.ITEM_SUB_BACKPACK) {
            parentWrapper = previous.getParentBackpackWrapper(player).orElse(null);
        }
    }
}
