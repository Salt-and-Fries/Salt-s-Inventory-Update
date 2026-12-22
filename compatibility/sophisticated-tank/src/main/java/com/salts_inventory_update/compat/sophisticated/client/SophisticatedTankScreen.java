package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.sophisticated.SophisticatedTank;
import com.salts_inventory_update.compat.sophisticated.mixin.AbstractContainerScreenAccessor;
import java.util.Collection;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/** Keep TankScreen's native gauge, labels, XP formatting, ghost cells, arrows and tooltips. */
public final class SophisticatedTankScreen {
    private static Object drawing;

    private SophisticatedTankScreen() { }

    public static AbstractContainerScreen<?> create(SophisticatedTank route, AbstractContainerMenu menu,
            Inventory inventory, Component title) {
        try {
            Class<?> parameter = route == SophisticatedTank.BLOCK ? StorageContainerMenuBase.class : menu.getClass();
            return (AbstractContainerScreen<?>) Class.forName(route.screenClass)
                .getConstructor(parameter, Inventory.class, Component.class)
                .newInstance(menu, inventory, title);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create Sophisticated Storage tank screen", e);
        }
    }

    /** Only suppress the inherited storage background inside this exact client render call. */
    public static boolean drawingPanel(Object screen) {
        return drawing == screen;
    }

    private static void anchorHorsePanel(AbstractContainerScreen<?> screen) {
        if (!screen.getClass().getName().equals(SophisticatedTank.MOVING.screenClass)) return;
        var access = (AbstractContainerScreenAccessor) (Object) screen;
        access.salts_inventory_update$setInventoryLabelX(TankPanel.HORSE_LABEL_X);
        access.salts_inventory_update$setInventoryLabelY(TankPanel.HORSE_LABEL_Y);
    }

    static void withOrigin(DesktopWindowContext<?, ?> context, AbstractContainerScreen<?> screen,
            Collection<Slot> slots, boolean background, Runnable paint) {
        var access = (AbstractContainerScreenAccessor) (Object) screen;
        int oldX = access.salts_inventory_update$leftPos();
        int oldY = access.salts_inventory_update$topPos();
        int left = context.contentX() - TankPanel.GAUGE_X;
        int top = context.contentY() - TankPanel.NATIVE_TOP;
        // The host already placed these slots in screen space. Preserve their absolute
        // positions when TankScreen paints frames or recomputes the hovered upgrade slot.
        Object previous = drawing;
        try {
            if (background) {
                drawing = screen;
                // Rebuilding the upgrade widgets also resets both inventory label offsets.
                // Anchor the rider controls in the same pass that draws the native gauge.
                anchorHorsePanel(screen);
            }
            access.salts_inventory_update$setLeftPos(left);
            access.salts_inventory_update$setTopPos(top);
            translate(slots, oldX - left, oldY - top);
            paint.run();
        } finally {
            drawing = previous;
            access.salts_inventory_update$setLeftPos(oldX);
            access.salts_inventory_update$setTopPos(oldY);
            translate(slots, left - oldX, top - oldY);
        }
    }

    private static void translate(Collection<Slot> slots, int dx, int dy) {
        for (Slot slot : slots) {
            ((SophisticatedSlotPositionAccess) slot).salts_inventory_update$setPosition(slot.x + dx, slot.y + dy);
        }
    }
}
