package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.compat.nativewindows.McJtyMenus;
import com.salts_inventory_update.compat.nativewindows.McJtyWindows;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The original formats embedded item icons, line breaks and edge clamping.
 * Only change the draw pass and translate from its GUI-relative coordinates. */
@Pseudo
@Mixin(targets = "mcjty.lib.gui.GenericGuiContainer", remap = false)
abstract class McJtyHintMixin extends AbstractContainerScreen<AbstractContainerMenu> implements McJtyWindows.Hint {
    @Unique private List<String> siu$lines;
    @Unique private List<ItemStack> siu$icons;

    protected McJtyHintMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow public abstract void drawHoveringText(GuiGraphics graphics, List<String> lines,
            List<ItemStack> icons, int x, int y, Font font);

    @Inject(method = {"renderLabels", "m_280003_"}, at = @At("HEAD"), require = 1)
    private void siu$clearHint(GuiGraphics graphics, int x, int y, CallbackInfo callback) {
        if (menu instanceof McJtyWindows.HintOwner owner) owner.siu$hint(null);
        siu$lines = null;
        siu$icons = null;
    }

    @Inject(method = "drawHoveringText", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$queueHint(GuiGraphics graphics, List<String> lines, List<ItemStack> icons,
            int x, int y, Font font, CallbackInfo callback) {
        if (lines.isEmpty() || DesktopNativeRenderTarget.current().isEmpty()
                || !(menu instanceof McJtyWindows.HintOwner owner) || !McJtyMenus.registered(menu.getType())) return;
        siu$lines = lines;
        siu$icons = icons;
        owner.siu$hint(this);
        callback.cancel();
    }

    @Override public void siu$drawHint(DesktopRenderContext<?, ?> context, int x, int y) {
        var graphics = context.nativeGraphics();
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(leftPos, topPos, 0);
            drawHoveringText(graphics, siu$lines, siu$icons, x - leftPos, y - topPos, font);
        } finally {
            graphics.pose().popPose();
            siu$lines = null;
            siu$icons = null;
        }
    }
}
