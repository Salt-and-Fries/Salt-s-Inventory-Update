package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import java.lang.reflect.Field;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class MagnetWindow extends CoreLibWidget {
    private static final Component HELD_TITLE = Component.translatable("simplemagnets.gui.magnet.title");
    private final HeldStack held;

    private MagnetWindow(MagnetControls panel) {
        super(panel == MagnetControls.HELD ? 21 : 23, switch (panel) {
            case HELD -> 100;
            case BASIC -> 77;
            case FILTERED -> 109;
        });
        held = panel == MagnetControls.HELD ? HeldStack.bind() : null;
    }

    // Server clicks renew ObjectBaseContainer.object through validateObjectOrClose.
    // On the client a slot snapshot replaces the stack, while the dummy filter
    // slots ignore set() and keep reading the menu's cached object.
    private record HeldStack(Field index, Field object) {
        static HeldStack bind() {
            try {
                var type = Class.forName("com.supermartijn642.simplemagnets.gui.MagnetContainer");
                var object = Class.forName("com.supermartijn642.core.gui.ObjectBaseContainer").getDeclaredField("object");
                object.setAccessible(true);
                return new HeldStack(type.getField("slot"), object);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot resolve the magnet item binding", error);
            }
        }
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (held == null) return;
        var player = context.minecraft().player;
        if (player == null) return;
        var menu = context.model();
        try {
            var current = player.getInventory().getItem(held.index().getInt(menu));
            if (current != held.object().get(menu) && !current.isEmpty()) held.object().set(menu, current);
        } catch (IllegalAccessException error) {
            throw new IllegalStateException("Cannot refresh magnet filters", error);
        }
    }

    static void install() {
        for (var panel : MagnetControls.values())
            NativeWindowPolish.installTemplate(MagnetControls.MOD, panel.id,
                    () -> new MagnetWindow(panel));
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return held == null ? blockCaption(context, "getBlockEntityPos") : HELD_TITLE;
    }
}
