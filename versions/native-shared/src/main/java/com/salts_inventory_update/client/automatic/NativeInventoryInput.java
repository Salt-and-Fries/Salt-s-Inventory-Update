package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeInventoryScroll;
import com.salts_inventory_update.api.client.desktop.DesktopNativeInventoryShiftClick;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.internal.desktop.PhysicalPlayerInventory;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** Resolve one unambiguous recipient for a real, detached player slot. */
public final class NativeInventoryInput {
    private NativeInventoryInput() {}

    public static <T> @Nullable T target(List<T> windows, @Nullable T focused, Predicate<T> inventory,
                                         Predicate<T> visibleSession) {
        if (focused != null && !inventory.test(focused)) return visibleSession.test(focused) ? focused : null;
        T only = null;
        for (int i = 0; i < windows.size(); i++) {
            T candidate = windows.get(i);
            if (!visibleSession.test(candidate)) continue;
            if (only != null) return null;
            only = candidate;
        }
        return only;
    }

    static boolean eligible(int index, boolean active, boolean occupied, boolean locked) {
        return index >= 0 && index < 36 && active && occupied && !locked;
    }

    public static void beforeShiftClick(NativeTemplateWindow owner, DesktopInputContext<?, ?> context, Slot source) {
        if (owner.failed || owner.inspecting || !(owner.template instanceof DesktopNativeInventoryShiftClick handler)
                || !(context.state() instanceof AutomaticNativeWindow.State state)) return;
        Slot slot = nativeSlot(context, state, source);
        if (slot != null) NativeTemplateContexts.runNativeAction(context, screen -> handler.beforeInventoryShiftClick(screen, slot));
    }

    public static boolean scroll(DesktopInputContext<?, ?> context, Slot source, double dx, double dy) {
        if (!(context.state() instanceof AutomaticNativeWindow.State state)
                || !(state.screen instanceof DesktopNativeInventoryScroll handler)
                || AutomaticNativeScope.current() != null || !Double.isFinite(dx) || !Double.isFinite(dy)
                || dx == 0 && dy == 0) return false;
        Slot slot = nativeSlot(context, state, source);
        if (slot == null) return false;
        var frame = NativeTemplateContexts.inputFrame(context);
        return frame != null && AutomaticNativeScope.call(frame,
                () -> handler.desktopInventoryScrolled(slot, dx, dy, context.shiftDown()));
    }

    private static @Nullable Slot nativeSlot(DesktopInputContext<?, ?> context,
            AutomaticNativeWindow.State state, Slot source) {
        var player = context.minecraft().player;
        if (player == null || player.isSpectator() || source.container != PhysicalPlayerInventory.get(player)
                || !eligible(source.getContainerSlot(), source.isActive(), source.hasItem(),
                        DesktopItemSources.isSlotLocked(player, source)) || !source.mayPickup(player)) return null;
        for (Slot slot : state.screen.getMenu().slots) {
            if (slot.container != source.container || slot.getContainerSlot() != source.getContainerSlot()) continue;
            return slot.isActive() && slot.mayPickup(player) ? slot : null;
        }
        return null;
    }
}
