package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.sophisticated.mixin.AbstractContainerScreenAccessor;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/** Keep TankScreen's native gauge, labels, XP formatting, ghost cells, arrows and tooltips. */
public final class SophisticatedTankScreen {
    private static final String SCREEN = "net.p3pp3rf1y.sophisticatedstorage.client.gui.TankScreen";
    private static Object drawing;

    private SophisticatedTankScreen() { }

    public static AbstractContainerScreen<?> create(AbstractContainerMenu menu, Inventory inventory, Component title) {
        try {
            return (AbstractContainerScreen<?>) Class.forName(SCREEN)
                .getConstructor(StorageContainerMenuBase.class, Inventory.class, Component.class)
                .newInstance(menu, inventory, title);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot create Sophisticated Storage tank screen", e);
        }
    }

    /** Only suppress the inherited storage background inside this exact client render call. */
    public static boolean drawingPanel(Object screen) {
        return drawing == screen;
    }

    static void withOrigin(DesktopWindowContext<?, ?> context, AbstractContainerScreen<?> screen,
            boolean background, Runnable paint) {
        var access = (AbstractContainerScreenAccessor) (Object) screen;
        int oldX = access.salts_inventory_update$leftPos();
        int oldY = access.salts_inventory_update$topPos();
        int left = context.contentX() - TankPanel.GAUGE_X;
        int top = context.contentY();
        List<Slot> slots = ((StorageContainerMenuBase<?>) context.model()).getExtraSlots();
        // The host already placed these slots in screen space. Preserve their absolute
        // positions when changing the origin used by TankScreen to paint their frames.
        Object previous = drawing;
        try {
            if (background) drawing = screen;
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

    private static void translate(List<Slot> slots, int dx, int dy) {
        for (Slot slot : slots) {
            ((SophisticatedSlotPositionAccess) slot).salts_inventory_update$setPosition(slot.x + dx, slot.y + dy);
        }
    }
}
