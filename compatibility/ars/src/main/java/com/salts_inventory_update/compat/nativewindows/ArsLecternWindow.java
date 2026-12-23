package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.SessionFragments;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The expanded storage list replaces the grid in the same seven-row space. Keep the
 * two layouts aligned and cut the native inventory away at the parchment divider. */
public final class ArsLecternWindow implements DesktopNativeTemplate<AbstractContainerMenu, SessionFragments> {
    private ArsLecternWindow() {}

    static void install() {
        if (!DesktopEnvironment.isModLoaded(ArsLectern.MOD)) return;
        DesktopClientApi.onClientStarted(client -> ArsLectern.register());
        NativeWindowPolish.installTemplate(ArsLectern.MOD, ArsLectern.ID, ArsLecternWindow::new);
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, SessionFragments> context) {
        var frame = DesktopNativeLayout.builder()
                .keep("ledger", new DesktopWindowBounds(0, 0, 186, 153), 0, 0)
                .keep("binding", new DesktopWindowBounds(0, 235, 186, 13), 0, 153)
                .exterior("settings", new DesktopWindowBounds(-18, 12, 18, 46), -18, 32)
                .exterior("slider", new DesktopWindowBounds(186, 16, 16, 133), 194, 36);
        // Up to twelve network tabs extend down the original player panel.
        // Wrap the last five beside the first seven, preserving their native actions.
        int tabs = (int) context.nativeView().widgets().stream()
                .filter(widget -> widget.visible() && widget.type().endsWith("StorageTabButton")).count();
        if (tabs > 0) frame.exterior("tabs", new DesktopWindowBounds(-18, 58, 18, 15 * Math.min(7, tabs)), -18, 78);
        if (tabs > 7) frame.exterior("more", new DesktopWindowBounds(-18, 163, 18, 15 * (tabs - 7)), -36, 78);
        return frame.build();
    }

    @Override public SessionFragments createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return new SessionFragments();
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        if (context instanceof DesktopNativeContext<?, ?> owner)
            ((NativeCraftingOwner) context.model()).siu$recipeOwner(owner);
    }

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context) {
        ((NativeCraftingOwner) context.model()).siu$recipeOwner(null);
        context.state().clear();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, SessionFragments> context,
                                        ResourceLocation id, byte[] data) {
        if (!ArsLecternWire.SNAPSHOT.equals(id)) return;
        var update = context.state().receive(data);
        if (update != null && context instanceof DesktopNativeContext<?, ?> owner)
            owner.runNativeAction(screen -> ArsLecternWire.update(context.model(), screen, context.minecraft().player, update));
    }

    private static final ClassValue<java.lang.reflect.Field> HOVER = new ClassValue<>() {
        @Override protected java.lang.reflect.Field computeValue(Class<?> type) {
            for (Class<?> owner = type; owner != null; owner = owner.getSuperclass()) {
                try {
                    var field = owner.getDeclaredField("slotIDUnderMouse");
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException inherited) {
                    // On Forge, the field belongs to AbstractStorageTerminalScreen.
                }
            }
            throw new IllegalStateException("Missing Ars terminal hover");
        }
    };

    public static void pointAt(Object screen, int slot) {
        try {
            HOVER.get(screen.getClass()).setInt(screen, slot);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot update terminal hover", failure);
        }
    }

    public static EditBox search(Object screen) {
        return (EditBox) ArsLectern.member(screen, "searchField");
    }
}
