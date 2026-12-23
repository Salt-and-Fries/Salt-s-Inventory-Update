package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopMenuFactories;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import io.netty.buffer.Unpooled;
import java.util.Collection;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

record SilentGearWindow(String name) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        // Forge 3.x draws the translated block name over an untranslated container key.
        Component title = context.originalTitle();
        return (name.equals("material_grader") || name.equals("salvager"))
                && title.getString().equals("container.silentgear." + name)
                ? Component.translatable("block.silentgear." + name) : title;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        return machine(context.nativeView());
    }

    static void install() {
        String gear = SilentGearMenus.MOD;
        if (DesktopEnvironment.isModLoaded(gear)) {
            for (var name : SilentGearMenus.MACHINES)
                NativeWindowPolish.installTemplate(gear, gear + ":" + name, () -> new SilentGearWindow(name));
            for (var name : SilentGearMenus.MIXERS)
                NativeWindowPolish.install(gear, gear + ":" + name, SilentGearWindow::machine);
            NativeWindowPolish.install(gear, gear + ":" + SilentGearMenus.BOOK, SilentGearWindow::grid);
            DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(gear, SilentGearWindow::crudeMixer));
        }
        String gems = SilentGearMenus.GEMS;
        if (DesktopEnvironment.isModLoaded(gems))
            for (var name : SilentGearMenus.BAGS)
                NativeWindowPolish.install(gems, gems + ":" + name, SilentGearWindow::grid);
    }

    static DesktopNativeLayout machine(DesktopNativeView view) {
        // The work switch and the Charger's structure level occupy the gap
        // between the last machine cell and the first player row at y=83.
        return DesktopNativeLayout.builder().keep("machine", new DesktopWindowBounds(4, 15, 168, 68), 0, 0).build();
    }

    static DesktopNativeLayout grid(DesktopNativeView view) {
        var cells = view.slots().stream().filter(slot -> !slot.player() && slot.active())
                .map(DesktopNativeView.Slot::bounds).toList();
        var grid = DesktopNativeView.union(cells).orElseThrow();
        return DesktopNativeLayout.builder().keep("editor", grid, 0, 0).build();
    }

    private static void crudeMixer() {
        var type = NativeMenuSupport.type(SilentGearMenus.MOD + ":" + SilentGearMenus.CRUDE);
        if (type == null) return;
        // SgMenuTypes.CRUDE_MIXER supplies getSuperMixer() to the shared
        // constructor. Native Minecraft chooses the screen using the packet
        // type, while a desktop rebuild uses the returned menu's own type.
        try {
            var constructor = Class.forName(SilentGearMenus.ALLOY).asSubclass(AbstractContainerMenu.class)
                    .getConstructor(MenuType.class, int.class, Inventory.class, FriendlyByteBuf.class, Collection.class);
            DesktopMenuFactories.register(type, (client, player, id, data) -> {
                if (data.length != 2 || data[0] != 6 || data[1] != 2)
                    throw new IllegalArgumentException("Unexpected Crude Mixer inventory or field count");
                var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
                try {
                    return constructor.newInstance(type, id, player.getInventory(), buffer, List.of());
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot reopen Crude Mixer", failure);
                } finally {
                    buffer.release();
                }
            });
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind Crude Mixer", failure);
        }
    }
}
