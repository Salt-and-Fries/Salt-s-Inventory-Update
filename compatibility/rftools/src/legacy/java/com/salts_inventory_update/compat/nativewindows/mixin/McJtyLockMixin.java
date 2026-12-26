package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryStack;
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

    @ModifyExpressionValue(method = {"renderLabels", "m_280003_"}, at = @At(value = "INVOKE", ordinal = 0,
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

    // Both faces are opaque below the checker. A direct blit writes half alpha
    // on its grey pixels, which would let the desktop shine through them.
    @WrapOperation(method = {"renderLabels", "m_280003_"}, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;m_280398_(Lnet/minecraft/resources/ResourceLocation;IIIFFIIII)V")
    }, require = 2, remap = false)
    private void siu$lockMask(GuiGraphics graphics, ResourceLocation texture, int x, int y, int z,
                              float u, float v, int w, int h, int tw, int th, Operation<Void> draw) {
        if (!siu$capturedCards) {
            draw.call(graphics, texture, x, y, z, u, v, w, h, tw, th);
            return;
        }
        try (var stack = MemoryStack.stackPush()) {
            var mask = stack.malloc(4);
            GL11.glGetBooleanv(GL11.GL_COLOR_WRITEMASK, mask);
            boolean red = mask.get(0) != 0, green = mask.get(1) != 0, blue = mask.get(2) != 0;
            RenderSystem.colorMask(red, green, blue, false);
            try {
                draw.call(graphics, texture, x, y, z, u, v, w, h, tw, th);
            } finally {
                RenderSystem.colorMask(red, green, blue, mask.get(3) != 0);
            }
        }
    }

    @Override public boolean desktopDecorateEmptySlot(int index) { return false; }

    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int id, int x, int y) {
        return siu$capturedCards && (id == 0 || id == 2);
    }
}
