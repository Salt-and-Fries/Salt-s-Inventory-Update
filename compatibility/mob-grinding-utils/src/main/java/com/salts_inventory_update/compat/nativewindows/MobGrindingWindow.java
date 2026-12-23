package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The tall machines put their right-hand controls above the first work slot.
 * Preserve their vertical alignment without keeping the duplicated heading. */
record MobGrindingWindow(MobGrindingMenus machine) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(boolean forge) {
        if (!DesktopEnvironment.isModLoaded(MobGrindingMenus.MOD)) return;
        MobGrindingMenus.bind(forge);
        for (var machine : MobGrindingMenus.values())
            NativeWindowPolish.installTemplate(MobGrindingMenus.MOD, machine.id, () -> new MobGrindingWindow(machine));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return NativeBatchLayouts.center(layout(), context.fontWidth(context.originalTitle()) + 100);
    }

    DesktopNativeLayout layout() {
        return switch (machine) {
            case FAN -> DesktopNativeLayout.builder()
                    .keep("fan", new DesktopWindowBounds(43, 17, 90, 41), 0, 0).build();
            case SAW -> DesktopNativeLayout.builder()
                    .keep("masher", new DesktopWindowBounds(17, 17, 143, 18), 0, 0).build();
            case HOPPER -> split(151, 7, 241, 129);
            case SPAWNER -> split(99, 14, 169, 129);
            case SOLIDIFIER -> split(96, 8, 169, 89);
        };
    }

    private static DesktopNativeLayout split(int controls, int top, int right, int bottom) {
        return DesktopNativeLayout.builder()
                .keep("work", new DesktopWindowBounds(7, 16, controls - 7, bottom - 16), 0, 16 - top)
                .keep("controls", new DesktopWindowBounds(controls, top, right - controls, bottom - top),
                        controls - 7, 0).build();
    }
}
