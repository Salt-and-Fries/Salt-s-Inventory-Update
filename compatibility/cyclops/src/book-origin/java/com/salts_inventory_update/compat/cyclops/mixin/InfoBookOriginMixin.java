package com.salts_inventory_update.compat.cyclops.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Match the vanilla content rectangle to the final parchment on Cyclops versions
 * that position the pages separately after vanilla initialization. */
@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.infobook.ScreenInfoBook", remap = false)
abstract class InfoBookOriginMixin extends AbstractContainerScreen<ContainerExtended> {
    @Shadow private int left;
    @Shadow private int top;

    protected InfoBookOriginMixin(ContainerExtended menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = {"init", "m_7856_"}, at = @At("TAIL"))
    private void siu$bookOrigin(CallbackInfo ci) {
        // Forge builds the initial native view before its session snapshot is
        // published. Align vanilla's rectangle with the final parchment on
        // these two books even on first init. Native buttons and all original
        // painting use the book's own left/top, which remain untouched.
        String owner = menu.getClass().getName();
        if (owner.equals("org.cyclops.integrateddynamics.inventory.container.ContainerOnTheDynamicsOfIntegration")
                || owner.equals("org.cyclops.evilcraft.inventory.container.ContainerOriginsOfDarkness")) {
            leftPos = left;
            topPos = top;
        }
    }
}
