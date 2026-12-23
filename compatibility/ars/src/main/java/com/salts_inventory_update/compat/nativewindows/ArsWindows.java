package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;

final class ArsWindows {
    private ArsWindows() {}

    static void install() {
        ArsLecternWindow.install();
        for (var type : ArsMenus.TYPES) {
            if (!DesktopEnvironment.isModLoaded(type.mod())) continue;
            DesktopClientApi.onClientStarted(client -> type.register());
            if (type.path().equals("spirit_wrapper") || type.path().equals("spirit_transport_wrapper")) {
                NativeWindowPolish.installTemplate(type.mod(), type.id(), OccultSpiritWindow::new);
            } else {
                NativeWindowPolish.install(type.mod(), type.id(), view -> layout(type, view));
            }
        }
    }

    private static DesktopNativeLayout layout(ArsMenus type, DesktopNativeView view) {
        return switch (type.mod()) {
            case ArsMenus.GLYPHS -> DesktopNativeLayout.builder()
                // The binding projects below the leaves and above the separate inventory artwork.
                .keep("leaves", new DesktopWindowBounds(-40, -40, 256, 166), 0, 0)
                .keep("binding", new DesktopWindowBounds(74, 126, 28, 4), 114, 166)
                .build();
            case ArsMenus.ELEMENTAL -> {
                // The newer caster bag doubles the row count under the same purple trim.
                int bottom = view.slots().stream().filter(slot -> !slot.player())
                    .mapToInt(slot -> slot.bounds().y() + slot.bounds().height()).max().orElseThrow();
                yield DesktopNativeLayout.builder()
                    .keep("bag", new DesktopWindowBounds(5, 7, 166, bottom - 6), 0, 0).build();
            }
            case ArsMenus.OCULTAS -> NativeWindowPolish.slots(view);
            default -> throw new IllegalArgumentException(type.id());
        };
    }
}
