package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Preserve the native machine, status text and real buttons, including its optional recipe drawer.
 * Relocate the power slider out of the original title row into the body beside the machine. */
abstract class ApplianceWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final String SLIDER = FurnitureAppliance.ROOT + "client.gui.widget.OnOffSlider";
    private static final String WITHDRAW = FurnitureAppliance.ROOT + "client.gui.widget.IconButton";
    private static final Component NO_POWER = Component.translatable("gui.refurbished_furniture.no_power");
    private final FurnitureAppliance appliance;
    private Method powered;

    ApplianceWindow(FurnitureAppliance appliance) { this.appliance = appliance; }

    @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return new DesktopWindowSurface(DesktopSurfaceMode.SALT, new DesktopInsets(6, 20, 6, 6), true, List.of(),
            DesktopViewportPolicy.CLAMP);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> c) {
        int banner = 0;
        if (appliance != FurnitureAppliance.GENERATOR && appliance.screen(c.nativeView().screenType())) {
            try {
                if (powered == null) powered = c.model().getClass().getMethod("isPowered");
                if (!(boolean) powered.invoke(c.model())) banner = 23 + c.minecraft().font.width(NO_POWER);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read appliance power state", failure);
            }
        }
        return layout(appliance, c.nativeView(), banner);
    }

    static DesktopNativeLayout layout(FurnitureAppliance appliance, DesktopNativeView view, int banner) {
        if (!appliance.screen(view.screenType())) return NativeWindowPolish.machine(view);
        var body = switch (appliance) {
            case GENERATOR -> new DesktopWindowBounds(19, 21, 134, 43);
            case FREEZER, MICROWAVE -> new DesktopWindowBounds(7, 25, 129, 35);
            case STOVE -> new DesktopWindowBounds(7, 17, 131, 54);
            case RECYCLER -> new DesktopWindowBounds(7, 17, 162, 78);
        };
        boolean recycler = appliance == FurnitureAppliance.RECYCLER;
        int top = recycler ? 15 : 0;
        var builder = DesktopNativeLayout.builder().canvas(164, body.height() + top).keep("machine", body, 0, top);
        for (var widget : view.widgets()) {
            if (!widget.visible()) continue;
            if (widget.type().equals(SLIDER)) builder.keep("power", widget.bounds(), 142,
                recycler ? 0 : (body.height() - widget.bounds().height()) / 2);
        }
        if (banner > 0) {
            // Only the visible translated banner accepts hover for the connection tooltip.
            int x = (176 - banner) / 2;
            builder.exterior("no-power", new DesktopWindowBounds(x, -22, banner, 18), x, -22);
        }
        var layout = builder.build();
        for (var slot : view.slots()) {
            if (!slot.player() && slot.active() && layout.placements(slot.bounds()).size() != 1)
                return NativeWindowPolish.machine(view);
        }
        for (var widget : view.widgets()) {
            if (widget.visible() && layout.placements(widget.bounds()).isEmpty()) return NativeWindowPolish.machine(view);
        }
        return layout;
    }

    protected final int action(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        if (button != 0 || !(c instanceof DesktopNativeContext<?, ?> context)) return -1;
        var source = context.nativeSourceAt(x, y).orElse(null);
        if (source == null || !appliance.screen(context.nativeView().screenType())) return -1;
        for (var widget : context.nativeView().widgets()) {
            if (!widget.visible() || !widget.active() || !DesktopNativeRegion.contains(widget.bounds(), source.x(), source.y()))
                continue;
            if (widget.type().equals(SLIDER)) return FurnitureAppliance.TOGGLE;
            if (appliance == FurnitureAppliance.RECYCLER && widget.type().equals(WITHDRAW))
                return FurnitureAppliance.WITHDRAW;
        }
        return -1;
    }

    protected static void play(DesktopInputContext<AbstractContainerMenu, Void> c) {
        c.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }
}
