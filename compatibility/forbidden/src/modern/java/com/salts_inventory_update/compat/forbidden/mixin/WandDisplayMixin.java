package com.salts_inventory_update.compat.forbidden.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.stal111.forbidden_arcanus.client.gui.components.tab.ScreenAccess;
import com.stal111.forbidden_arcanus.client.gui.screen.wand.WandDeskScreen;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The desk's read-only wand belongs under the tab's creation animation.
 * The three editable inputs keep the ordinary desktop item and drag path. */
@Pseudo
@Mixin(targets = "com.stal111.forbidden_arcanus.client.gui.screen.TabbedContainerScreen", remap = false)
abstract class WandDisplayMixin implements DesktopNativeSlotDecorations {
    @Shadow(remap = false) @Final private ScreenAccess screenAccess;
    @Unique private boolean siu$wandPainted;

    @Inject(method = "extractContents", at = @At(value = "INVOKE", target =
            "Lcom/stal111/forbidden_arcanus/client/gui/components/tab/AbstractTab;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private void siu$beforeTab(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        siu$wandPainted = false;
        if (!((Object) this instanceof WandDeskScreen desk) || DesktopNativeRenderTarget.current().isEmpty()) return;
        var slot = desk.getMenu().getSlot(0);
        if (!slot.isActive() || !slot.hasItem()) return;
        int x = screenAccess.getGuiLeft() + slot.x;
        int y = screenAccess.getGuiTop() + slot.y;
        graphics.item(slot.getItem(), x, y, slot.index);
        graphics.itemDecorations(Minecraft.getInstance().font, slot.getItem(), x, y);
        siu$wandPainted = true;
    }

    @Override public boolean desktopDecorateEmptySlot(int index) { return false; }

    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int index, int x, int y) {
        if (!((Object) this instanceof WandDeskScreen desk)) return false;
        if (index == 0) return siu$wandPainted;
        if ((index == 1 || index == 2) && desk.getMenu().getSlot(index).getItem().has(ModDataComponents.PROVIDES_WAND_MATERIAL))
            context.sprite(WandDeskScreen.SPRITE_SLOT_HIGHLIGHT, x, y, 16, 16);
        return false;
    }
}
