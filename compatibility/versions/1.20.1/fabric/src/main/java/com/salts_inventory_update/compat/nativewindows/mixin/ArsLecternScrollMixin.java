package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.nativewindows.NativeCraftingOwner;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The 4.x lectern scrolls over three or seven rows. Its texture and wheel
 * calculation still assume a fixed-size terminal. */
@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.client.container.AbstractStorageTerminalScreen", remap = false)
abstract class ArsLecternScrollMixin extends AbstractContainerScreen<AbstractContainerMenu> {
    @Shadow protected int rowCount;
    @Shadow public abstract ResourceLocation getGui();

    protected ArsLecternScrollMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @ModifyConstant(method = {"mouseScrolled", "m_6050_"}, constant = @Constant(intValue = 5), require = 1)
    private int siu$visibleRows(int original) {
        return menu instanceof NativeCraftingOwner owner && owner.siu$recipeOwner() != null ? rowCount : original;
    }

    @Inject(method = {"renderBg", "m_7286_"}, at = @At("RETURN"), require = 1)
    private void siu$expandedRail(GuiGraphics graphics, float tick, int x, int y, CallbackInfo ci) {
        if (rowCount != 7 || !(menu instanceof NativeCraftingOwner) || DesktopNativeRenderTarget.current().isEmpty())
            return;
        // Tile the original groove over the short end cap, then move the cap
        // four slot pitches down. The native thumb draws afterward.
        var atlas = getGui();
        for (int offset = 0; offset < 72; offset += 24)
            graphics.blit(atlas, leftPos + 186, topPos + 64 + offset, 186, 29, 16, 24);
        graphics.blit(atlas, leftPos + 186, topPos + 136, 186, 64, 16, 13);
    }
}
