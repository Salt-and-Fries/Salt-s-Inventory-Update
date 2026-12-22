package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.sophisticated.MobileStorageRoute;
import com.salts_inventory_update.compat.sophisticated.mixin.AbstractContainerScreenAccessor;
import java.lang.reflect.Method;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/** Use the optional publishers' actual screens and barrel capacity calculations. */
public final class SophisticatedMobileScreen {
    private static final ClassValue<Method> FILL = new ClassValue<>() {
        @Override protected Method computeValue(Class<?> type) {
            try {
                return type.getMethod("getSlotFillPercentage", int.class);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Missing mobile barrel fill method on " + type, e);
            }
        }
    };
    private static Object drawing;

    private SophisticatedMobileScreen() { }

    static UUID riddenSource(DesktopWindowSetupContext<?> context) {
        return MobileStorageRoute.riddenSource(context.model().getClass().getName(), context.sourceKey(),
                riddenVehicle(context.minecraft()));
    }

    static UUID riddenVehicle(Minecraft client) {
        var vehicle = client.player == null ? null : client.player.getVehicle();
        return vehicle == null ? null : vehicle.getUUID();
    }

    public static AbstractContainerScreen<?> create(MobileStorageRoute route, AbstractContainerMenu menu,
            Inventory inventory, Component title) {
        try {
            Class<?> screen = Class.forName(route.screenClass());
            Class<?> parameter = route.settings() ? SettingsContainerMenu.class
                : route.limited() ? menu.getClass().getSuperclass() : menu.getClass();
            if (route.limited()) {
                return (AbstractContainerScreen<?>) screen.getConstructor(parameter, Inventory.class, Component.class)
                    .newInstance(menu, inventory, title);
            }
            return (AbstractContainerScreen<?>) screen.getMethod("constructScreen", parameter, Inventory.class, Component.class)
                .invoke(null, menu, inventory, title);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot construct " + route.screenClass(), e);
        }
    }

    static float fill(StorageContainerMenuBase<?> menu, int slot) {
        try {
            return (float) FILL.get(menu.getClass()).invoke(menu, slot);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read mobile barrel capacity", e);
        }
    }

    static boolean hasHorse(AbstractContainerMenu menu, Class<?> horseType) {
        return menu instanceof StorageContainerMenuBase<?> storage
            && menu.getClass().getName().startsWith("net.p3pp3rf1y.sophisticatedstorageinmotion.common.gui.Moving")
            && storage.getEntity().filter(horseType::isInstance).isPresent();
    }

    // Keep the portrait below the frame, away from the variable-height upgrade rail and tabs.
    static Rect2i horsePanel(DesktopWindowContext<?, ?> context) {
        return new Rect2i(context.windowX(), context.windowY() + context.windowHeight() - 3, 88, 66);
    }

    public static boolean drawingHorse(Object screen) { return drawing == screen; }

    static void drawHorse(AbstractContainerScreen<?> screen, Rect2i panel, Runnable paint) {
        var access = (AbstractContainerScreenAccessor) (Object) screen;
        access.salts_inventory_update$setInventoryLabelX(panel.getX() - access.salts_inventory_update$leftPos() + 98);
        access.salts_inventory_update$setInventoryLabelY(panel.getY() - access.salts_inventory_update$topPos() - 28);
        Object previous = drawing;
        try {
            drawing = screen;
            paint.run();
        } finally {
            drawing = previous;
        }
    }
}
