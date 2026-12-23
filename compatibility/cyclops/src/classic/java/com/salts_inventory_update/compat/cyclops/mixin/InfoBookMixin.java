package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.cyclops.cyclopscore.infobook.ScreenInfoBook;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Older Cyclops books compute their own origin after vanilla init and draw
 * the mirrored page with untransformed vertices. Newer versions use GuiGraphics. */
@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.infobook.ScreenInfoBook", remap = false)
abstract class InfoBookMixin extends AbstractContainerScreen<ContainerExtended> {
    @Shadow private int left;
    @Shadow private int top;
    @Shadow @Final protected ResourceLocation texture;

    protected InfoBookMixin(ContainerExtended menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Unique private boolean siu$hostedBook() {
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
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

    @WrapOperation(method = {"render", "m_88315_"}, at = @At(value = "INVOKE",
            target = "Lorg/cyclops/cyclopscore/infobook/ScreenInfoBook;blitMirrored(IIIIII)V"))
    private void siu$bookPage(ScreenInfoBook<?> book, int x, int y, int u, int v, int w, int h,
                              Operation<Void> original, GuiGraphics gui, int mouseX, int mouseY, float delta) {
        if (siu$hostedBook()) {
            gui.blit(texture, x, y, w, h, (float) u + w, (float) v, -w, h, 256, 256);
        } else {
            original.call(book, x, y, u, v, w, h);
        }
    }
}
