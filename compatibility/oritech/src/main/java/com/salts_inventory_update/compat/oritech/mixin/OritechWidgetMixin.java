package com.salts_inventory_update.compat.oritech.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import rearth.oritech.api.screen.UIComponent;
import rearth.oritech.api.screen.widgets.ButtonWidget;
import rearth.oritech.api.screen.widgets.OverlayWidget;
import rearth.oritech.client.ui.ItemFilterScreen;

/** The publisher's components are separate from Screen.children(). Its
 * recipe viewer exclusions already describe each visible extension panel. */
@Pseudo
@Mixin(targets = "rearth.oritech.client.ui.OritechWidgetScreen", remap = false)
abstract class OritechWidgetMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeSlotGeometry, DesktopNativeModal {
    @Shadow @Final protected List<UIComponent> components;
    @Shadow public abstract List<Rect2i> getExclusionZones();
    @Shadow protected abstract boolean hasActiveOverlay();

    protected OritechWidgetMixin(AbstractContainerMenu menu, Inventory player, Component title) {
        super(menu, player, title);
    }

    @Override public @Nullable DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        return hasActiveOverlay() ? null : original;
    }

    @Override public int desktopSlotAt(double x, double y) {
        if (hasActiveOverlay()) return -1;
        for (var slot : menu.slots)
            if (slot.isActive() && x >= slot.x - 1 && x < slot.x + 17
                    && y >= slot.y - 1 && y < slot.y + 17) return slot.index;
        return -1;
    }

    @Override public boolean desktopGhostWidget(DesktopWindowBounds bounds) {
        if (!((Object) this instanceof ItemFilterScreen filter) || hasActiveOverlay()) return false;
        for (var component : components) {
            if (!(component instanceof FilterCellAccessor cell) || !component.isVisible()) continue;
            // Oritech offsets the drawn widget one pixel above and left
            // of its JEI sample rectangle on both releases.
            var target = filter.getItemContainer(cell.siuOritechFilterIndex());
            if (target.x() - leftPos == bounds.x() && target.y() - topPos == bounds.y()
                    && target.width() == bounds.width() && target.height() == bounds.height()
                    && component.getX() + 1 == bounds.x() && component.getY() + 1 == bounds.y()) return true;
        }
        return false;
    }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var popup = desktopNativeModalBounds();
        if (popup != null) {
            // Only the modal is projected while it is open. The normal
            // translucent dimmer reveals clipped text from the detached
            // Details panel in the narrow gap between the two widgets.
            for (var component : components) {
                if (component instanceof OverlayWidget overlay && overlay.isVisible())
                    overlay.withBackgroundColor(0xff404040);
            }
            return List.of(new DesktopNativeView.Widget("ori-overlay", "oritech:overlay", null, popup, true, true));
        }
        var panels = new ArrayList<DesktopNativeView.Widget>(3);
        for (var zone : getExclusionZones()) {
            int x = zone.getX() - leftPos;
            if (x >= 0 && x + zone.getWidth() <= imageWidth) continue;
            var bounds = new DesktopWindowBounds(x, zone.getY() - topPos, zone.getWidth(), zone.getHeight());
            panels.add(new DesktopNativeView.Widget("ori-panel-" + panels.size(), "oritech:panel", null, bounds, true, true));
        }
        for (var component : components) {
            if (component instanceof ButtonWidget && component.isVisible()
                    && component.getX() == -10 && component.getY() == imageHeight - 13) {
                var bounds = new DesktopWindowBounds(component.paddedX(), component.paddedY(),
                        component.paddedWidth(), component.paddedHeight());
                panels.add(new DesktopNativeView.Widget("ori-help", "oritech:help", null, bounds, true, true));
                break;
            }
        }
        return panels;
    }

    @Override public @Nullable DesktopWindowBounds desktopNativeModalBounds() {
        if (!hasActiveOverlay()) return null;
        // The backdrop extends over the entire physical screen. Its actual
        // children define the movable modal, including the addon preview.
        for (int i = components.size() - 1; i >= 0; i--) {
            if (!(components.get(i) instanceof OverlayWidget popup) || !popup.isVisible()) continue;
            var bounds = new ArrayList<DesktopWindowBounds>();
            for (var child : popup.getChildren()) {
                if (child.isVisible() && child.getWidth() > 0 && child.getHeight() > 0)
                    bounds.add(new DesktopWindowBounds(child.paddedX(), child.paddedY(),
                            child.paddedWidth(), child.paddedHeight()));
            }
            // A click outside the children is the publisher's dismissal
            // gesture. Keep a live strip of the dark backdrop on each edge.
            return DesktopNativeView.union(bounds).map(b -> new DesktopWindowBounds(
                    b.x() - 6, b.y() - 6, b.width() + 12, b.height() + 12)).orElse(null);
        }
        return null;
    }
}
