package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.ArrayList;
import java.util.List;
import me.desht.pneumaticcraft.client.gui.widget.WidgetTooltipArea;
import me.desht.pneumaticcraft.client.util.PointXY;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.client.gui.AbstractPneumaticCraftContainerScreen", remap = false)
abstract class PneumaticTabsMixin implements DesktopNativeSlotGeometry {
    @Shadow public abstract List<Rect2i> getTabRectangles();
    @Shadow protected abstract PointXY getInvNameOffset();
    @Shadow protected abstract PointXY getInvTextOffset();

    @Unique private boolean siu$hosted() {
        var menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
        return DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) == menu;
    }

    // Removing a strip of pixels would also remove the tips of the upgrade
    // arrows, the bottom of fluid tanks and range controls on that same line.
    @Redirect(method = {"renderLabels", "m_280003_"}, at = @At(value = "INVOKE",
            target = "Lme/desht/pneumaticcraft/client/gui/AbstractPneumaticCraftContainerScreen;getInvNameOffset()Lme/desht/pneumaticcraft/client/util/PointXY;"))
    private PointXY siu$desktopTitle(@Coerce Object screen) {
        return siu$hosted() ? null : getInvNameOffset();
    }

    @Redirect(method = {"renderLabels", "m_280003_"}, at = @At(value = "INVOKE",
            target = "Lme/desht/pneumaticcraft/client/gui/AbstractPneumaticCraftContainerScreen;getInvTextOffset()Lme/desht/pneumaticcraft/client/util/PointXY;"))
    private PointXY siu$desktopInventory(@Coerce Object screen) {
        return siu$hosted() ? null : getInvTextOffset();
    }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var tabs = new ArrayList<DesktopNativeView.Widget>();
        // WidgetAnimatedStat keeps getX()/getY() at an anchor. Use its
        // effective bounds, which also move as earlier siblings expand.
        for (var rect : getTabRectangles()) {
            if (rect.getWidth() <= 0 || rect.getHeight() <= 0) continue;
            var bounds = new DesktopWindowBounds(rect.getX() - screen.getGuiLeft(),
                    rect.getY() - screen.getGuiTop(), rect.getWidth(), rect.getHeight());
            tabs.add(new DesktopNativeView.Widget("pnc-tab/" + tabs.size(), "pnc-tab", null, bounds, true, true));
        }
        return tabs;
    }

    @Override public DesktopWindowBounds desktopSlotBounds(int index, DesktopWindowBounds original) {
        return original;
    }

    @Override public int desktopSlotAt(double x, double y) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        for (var child : screen.children()) {
            // The jackhammer's book slot has a non-clickable tooltip on top.
            if (child instanceof WidgetTooltipArea) continue;
            if (child.isMouseOver(x + screen.getGuiLeft(), y + screen.getGuiTop())) return -1;
        }
        for (var slot : screen.getMenu().slots)
            if (slot.isActive() && x >= slot.x - 1 && x < slot.x + 17
                    && y >= slot.y - 1 && y < slot.y + 17) return slot.index;
        return -1;
    }
}
