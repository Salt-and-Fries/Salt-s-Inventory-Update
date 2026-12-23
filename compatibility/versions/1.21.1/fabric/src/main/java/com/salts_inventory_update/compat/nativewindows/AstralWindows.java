package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Resonance changes size when the supporting structure expands. Follow the
 * native screen's actual dimensions, including its animated recipe preview. */
final class AstralWindows {
    private AstralWindows() {}

    static void install() {
        DesktopClientApi.onClientStarted(client -> AstralMenus.register());
        NativeWindowPolish.install(AstralMenus.MOD, AstralMenus.PAPERS, view ->
                DesktopNativeLayout.builder().keep("papers", new DesktopWindowBounds(0, 4, 176, 71), 0, 0).build());
        for (String altar : AstralMenus.ALTARS) {
            NativeWindowPolish.install(AstralMenus.MOD, altar, view -> {
                var image = view.imageBounds();
                return DesktopNativeLayout.builder()
                        .keep("altar", new DesktopWindowBounds(0, 0, image.width(), image.height() - 90), 0, 0)
                        .build();
            });
        }
    }
}
