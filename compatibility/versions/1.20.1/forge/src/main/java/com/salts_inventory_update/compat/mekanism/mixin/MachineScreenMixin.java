package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.mekanism.MachineGeometry;
import com.salts_inventory_update.compat.mekanism.MekanismMachines;
import mekanism.client.gui.VirtualSlotContainerScreen;
import mekanism.client.render.IFancyFontRenderer;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "mekanism.client.gui.GuiMekanism", remap = false)
abstract class MachineScreenMixin extends VirtualSlotContainerScreen<AbstractContainerMenu>
        implements MachineGeometry, IFancyFontRenderer {
    protected MachineScreenMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Shadow(aliases = "m_97744_") protected abstract Slot findSlot(double x, double y);

    private boolean siu$repeatedLabel(Component label) {
        return (label == title || label == playerInventoryTitle) && DesktopNativeRenderTarget.current().isPresent()
                && MekanismMachines.isRegisteredMachine(menu);
    }

    // 10.4 draws captions directly in each subclass. Override only the two
    // inherited defaults where the owning screen hands off its own labels.
    // Use 10.4's original delegates. Forge's Mixin rewrites an interface-super
    // invokespecial to an invalid Methodref on the target class.
    @Override public int drawString(GuiGraphics graphics, Component text, int x, int y, int color) {
        return siu$repeatedLabel(text) ? x : graphics.drawString(getFont(), text, x, y, color, false);
    }

    @Override public void drawTitleText(GuiGraphics graphics, Component text, float y) {
        if (!siu$repeatedLabel(text)) drawCenteredTextScaledBound(graphics, text, getXSize() - 8, y, titleTextColor());
    }

    @Override public int desktopSlotAt(double x, double y) {
        if (menu instanceof ModuleTweakerContainer) return -1;
        var slot = findSlot(x + getGuiLeft(), y + getGuiTop());
        return slot == null ? -1 : slot.index;
    }
}
