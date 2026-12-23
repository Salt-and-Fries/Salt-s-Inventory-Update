package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MerchantMenu;

public final class VillagerWindows {
    private VillagerWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(VillagerMenus.MOD, VillagerMenus::install));
        for (var id : VillagerMenus.PROCESSORS) NativeWindowPolish.install(VillagerMenus.MOD, id, view -> processor());
        NativeWindowPolish.install(VillagerMenus.MOD, VillagerMenus.OUTPUT, view -> output());
        NativeWindowPolish.install(VillagerMenus.MOD, VillagerMenus.VIEWER, view -> viewer());
        NativeWindowPolish.installTemplate(VillagerMenus.MOD, VillagerMenus.AUTO, VillagerClient.Trader::new);
        DesktopClientApi.registerBuiltinAttachment(VillagerVersion.CYCLE, DesktopWorkspaceWindow.Kind.OTHER,
                owner -> owner instanceof MerchantMenu, VillagerClient.Cycle::new);
    }

    // Retain the centered inventory labels including their translation space.
    static DesktopNativeLayout processor() { return interior(7, 68); }
    static DesktopNativeLayout output() { return interior(7, 37); }
    static DesktopNativeLayout viewer() { return interior(7, 86); }
    static DesktopNativeLayout trader() { return interior(16, 105); }

    private static DesktopNativeLayout interior(int top, int bottom) {
        return DesktopNativeLayout.builder().keep("machine",
                new DesktopWindowBounds(7, top, 162, bottom - top), 0, 0).build();
    }

    static int direction(double x, double y) {
        if (y < 19 || y >= 39) return -1;
        if (x >= 8 && x < 24) return 0;
        return x >= 152 && x < 168 ? 1 : -1;
    }

    static void click(DesktopInputContext<AbstractContainerMenu, Void> context) {
        context.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
    }

    abstract static class AutoTrader implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return trader();
        }

        final boolean select(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y) {
            if (!(c instanceof DesktopNativeContext<?, ?> nativeContext)) return false;
            var point = nativeContext.nativeSourceAt(x, y).orElse(null);
            if (point == null) return false;
            int direction = direction(point.x(), point.y());
            if (direction < 0) return false;
            // Never fall through to the original player.containerMenu packet.
            if (c.sendPayload(VillagerVersion.SELECT, new byte[]{(byte) direction})) click(c);
            return true;
        }
    }
}
