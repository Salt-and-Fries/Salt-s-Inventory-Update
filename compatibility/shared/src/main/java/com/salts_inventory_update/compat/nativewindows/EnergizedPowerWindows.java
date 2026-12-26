package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The tiered generators, tanks and processors share a family of native menu frames. */
final class EnergizedPowerWindows {
    private static final String MOD = "energizedpower";

    private EnergizedPowerWindows() {}

    static void install(Consumer<Set<MenuType<?>>> register) {
        if (!DesktopEnvironment.isModLoaded(MOD)) return;
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(MOD, () -> {
            EnergizedPowerSources.install();
            var types = new HashSet<MenuType<?>>();
            for (var menu : BuiltInRegistries.MENU) {
                var id = BuiltInRegistries.MENU.getKey(menu);
                if (id != null && MOD.equals(id.getNamespace())) types.add(menu);
            }
            if (!types.isEmpty()) register.accept(Set.copyOf(types));
        }));
    }

    // Resolve once at open. Upgrades replace the machine slots, while I/O commands
    // replace the player grid. The active slot count alone cannot identify the rail.
    static MockupNativeTemplate<Void> create(Class<?> menu) {
        Controls controls = controls(menu);
        return new MockupNativeTemplate<>(view -> layout(view, controls)) {
            @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> context) {
                if (context.model() instanceof NativeCraftingOwner target && context instanceof DesktopNativeContext<?, ?> owner)
                    target.siu$recipeOwner(owner);
            }

            @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
                if (context.model() instanceof NativeCraftingOwner target) target.siu$recipeOwner(null);
            }
        };
    }

    enum Controls {
        NONE(), REDSTONE("redstone"), UPGRADE("upgrade"),
        CONFIGURABLE("upgrade", "redstone", "comparator"),
        IO("upgrade", "redstone", "comparator", "io");

        final String[] buttons;
        Controls(String... buttons) { this.buttons = buttons; }
    }

    static Controls controls(Class<?> menu) {
        boolean configurable = false;
        for (Class<?> type = menu; type != null; type = type.getSuperclass()) {
            // In the 2.x releases all configurable upgradable machines share
            // the ordinary superclass. Only the 3.x IO family has the fourth button.
            for (var contract : type.getInterfaces()) {
                if (contract.getSimpleName().equals("IConfigurableMenu")) configurable = true;
            }
            switch (type.getSimpleName()) {
                case "ConfigurableIOUpgradableEnergyStorageMenu": return Controls.IO;
                case "TransformerMenu": return Controls.REDSTONE;
                case "UpgradableEnergyStorageMenu":
                    return configurable ? Controls.CONFIGURABLE : Controls.UPGRADE;
            }
        }
        return Controls.NONE;
    }

    static DesktopNativeLayout layout(DesktopNativeView view, Controls controls) {
        int width = view.imageBounds().width();
        int left = width, top = view.imageBounds().height();
        boolean inventory = false;
        for (var slot : view.slots()) {
            if (!slot.player()) continue;
            left = Math.min(left, slot.bounds().x());
            top = Math.min(top, slot.bounds().y());
            inventory |= slot.active();
        }
        if (left == width || top <= 28 || width < 176) return NativeWindowPolish.machine(view);
        // Preserve the full native gauge heights, pattern selectors and socket rims.
        // The panel spans [6, 172) at stock width. Preserve its one-pixel
        // offset from center without letting it resize the frame horizontally.
        var machine = new DesktopWindowBounds(4, 16, width - 8, top - 28);
        for (var slot : view.slots()) {
            if (slot.player() || !slot.active()) continue;
            var b = slot.bounds();
            if (b.x() < machine.x() || b.y() < machine.y() ||
                    b.x() + b.width() > machine.x() + machine.width() ||
                    b.y() + b.height() > machine.y() + machine.height())
                return NativeWindowPolish.machine(view);
        }
        var layout = DesktopNativeLayout.builder();
        if (width == 248 && view.screenType().endsWith(".AdvancedFluidPumpScreen")) {
            // Tanks 2 and 3 sit beside the original player inventory. Continue
            // the top row from left to right, retaining the original 18 x 54
            // wells, the trailing border and the same source for hit testing.
            layout.keep("machine", new DesktopWindowBounds(4, 16, 237, 54), 0, 0);
            layout.keep("lower-tanks", new DesktopWindowBounds(205, 70, 39, 54), 237, 0);
        } else {
            layout.keep("machine", machine, 0, 0);
        }
        if (controls == Controls.IO && !inventory) {
            // The native I/O label and controls replace the disabled inventory.
            layout.keep("sides", new DesktopWindowBounds(left - 1, top - 11, 166, 88),
                    left - 5, machine.height() + 2);
        }
        for (int i = 0; i < controls.buttons.length; i++) {
            int y = 2 + i * 24;
            layout.exterior(controls.buttons[i], new DesktopWindowBounds(-22, y, 20, 20), -22, y);
        }
        return layout.build();
    }
}
