package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Classic Modular Storage paints a translucent checker over the locked cards.
 * Include those items in the same capture, immediately below the native mask. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsstorage.modules.modularstorage.client.GuiModularStorage", remap = false)
abstract class McJtyLockMixin implements DesktopNativeSlotDecorations {
    @Unique private boolean siu$capturedCards;

    @ModifyExpressionValue(method = {"renderLabels", "m_280003_"}, at = @At(value = "INVOKE",
            target = "Lmcjty/rftoolsstorage/modules/modularstorage/blocks/ModularStorageTileEntity;isLocked()Z"),
            require = 1, remap = false)
    private boolean siu$lockedCards(boolean locked, GuiGraphics graphics) {
        siu$capturedCards = locked && DesktopNativeRenderTarget.current().isPresent();
        if (siu$capturedCards) {
            var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
            // The middle card slot is disabled and parked outside the machine.
            for (int id = 0; id <= 2; id += 2) {
                var slot = menu.getSlot(id);
                var stack = slot.getItem();
                if (stack.isEmpty()) continue;
                graphics.renderItem(stack, slot.x, slot.y);
                graphics.renderItemDecorations(Minecraft.getInstance().font, stack, slot.x, slot.y);
            }
        }
        return locked;
    }

    @Override public boolean desktopDecorateEmptySlot(int index) { return false; }

    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int id, int x, int y) {
        return siu$capturedCards && (id == 0 || id == 2);
    }
}
