package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class FishingWindows {
    private FishingWindows() {}

    static void install() {
        if (!DesktopEnvironment.isModLoaded(FishingMenus.STAR)
                && !DesktopEnvironment.isModLoaded(FishingMenus.SELLING)) return;
        DesktopClientApi.onClientStarted(client -> FishingMenus.bind());
        NativeWindowPolish.installTemplate(FishingMenus.STAR, FishingMenus.BOX, Box::new);
        NativeWindowPolish.installTemplate(FishingMenus.SELLING, FishingMenus.BIN, Bin::new);
    }

    private static Component title(Component original, String key) {
        String text = original.getString();
        if (!text.isBlank() && !text.equals("block." + key) && !text.equals("item." + key)
                && !text.equals("tackle_box")) return original;
        // The 26.x translations moved to the block item.
        return Component.translatable((Language.getInstance().has("item." + key) ? "item." : "block.") + key);
    }

    private static final class Bin implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            return FishingWindows.title(context.originalTitle(), "selling_bin.selling_bin");
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            // The publisher centers its 176px art after super.init() centered
            // the 166px menu. The player panel starts at menu-relative y=75.
            return DesktopNativeLayout.builder()
                    .keep("stall", new DesktopWindowBounds(0, -5, 176, 80), 0, 0).build();
        }
    }

    private static final class Box implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            return FishingWindows.title(context.originalTitle(), "starcatcher.tackle_box");
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            // The right wing is painted only while a rod occupies slot zero.
            // Exclude those three hit targets when the publisher hides them.
            return face(context.model().getSlot(0).hasItem() ? 176 : 154, 75);
        }
    }

    static DesktopNativeLayout face(int width, int height) {
        return DesktopNativeLayout.builder()
                .keep("gear", new DesktopWindowBounds(0, 0, width, height), 0, 0).build();
    }
}
