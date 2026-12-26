package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.compat.nativewindows.ReliquaryBeltLayout;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Keep the native sockets, textures and slot IDs. Only the crowded desktop coordinates change. */
@Pseudo
@Mixin(targets = {"reliquary.client.gui.MobCharmBeltScreen", "reliquary.client.gui.MobCharmBeltGui"}, remap = false)
public abstract class ReliquaryBeltMixin {
    @Unique private boolean salts$expanded;

    @ModifyExpressionValue(method = "updateMobCharmSlots", remap = false,
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;min(II)I"))
    private int salts$layout(int count) {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        salts$expanded = count > ReliquaryBeltLayout.RING
                && DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
        return count;
    }

    // Local ints in all three generations are center X, center Y, charm count and the one-based loop index.
    @ModifyExpressionValue(method = "updateMobCharmSlots", remap = false,
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;round(D)J", ordinal = 0))
    private long salts$x(long nativeOffset, @Local(ordinal = 3) int index) {
        return salts$expanded ? ReliquaryBeltLayout.x(index - 1) : nativeOffset;
    }

    @ModifyExpressionValue(method = "updateMobCharmSlots", remap = false,
            at = @At(value = "INVOKE", target = "Ljava/lang/Math;round(D)J", ordinal = 1))
    private long salts$y(long nativeOffset, @Local(ordinal = 3) int index) {
        return salts$expanded ? ReliquaryBeltLayout.y(index - 1) : nativeOffset;
    }
}
