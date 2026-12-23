package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Research uses the full screen with no player slots. Leave it native. */
public final class ForbiddenClient {
    private ForbiddenClient() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> ForbiddenMachines.register());
        NativeWindowPolish.installTemplate(ForbiddenMachines.MOD, ForbiddenMachines.FORGE,
                () -> new Panel(new DesktopWindowBounds(-26, 15, 227, 57)));
        NativeWindowPolish.installTemplate(ForbiddenMachines.MOD, ForbiddenMachines.CLIBANO, ClibanoWindow::new);
        if (ForbiddenVersion.WAND_DESK)
            NativeWindowPolish.installTemplate(ForbiddenMachines.MOD, ForbiddenMachines.WAND,
                    () -> new Panel(new DesktopWindowBounds(0, 15, 205, 119)));
    }

    static class Panel implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        private final DesktopWindowBounds artwork;
        Panel(DesktopWindowBounds artwork) {
            this.artwork = artwork;
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            int width = Math.max(artwork.width(), context.fontWidth(context.originalTitle()) + 36);
            return DesktopNativeLayout.builder().canvas(width, artwork.height())
                    .keep("machine", artwork, (width - artwork.width()) / 2, 0).build();
        }
    }
}
