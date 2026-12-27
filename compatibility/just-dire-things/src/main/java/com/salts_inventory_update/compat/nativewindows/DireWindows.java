package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public final class DireWindows {
    private DireWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> DireMenus.install());
        for (var key : DireMenus.BLOCKS) install(key);
        for (var key : DireMenus.ITEMS) install(key);
    }

    /** Both publisher screens retain their opening snapshot. Replace only the display copy,
     * and only while the exact hosted menu still owns the selected canister. */
    public static ItemStack liveCanister(AbstractContainerScreen<?> screen, ItemStack displayed) {
        var player = Minecraft.getInstance().player;
        if (player == null) return displayed;
        var held = player.getMainHandItem();
        if (held.getItem() != displayed.getItem() || ItemStack.matches(held, displayed)) return displayed;
        var menu = screen.getMenu();
        if (DesktopClientApi.findHostedMenu(menu.containerId, menu.getType()) != menu
                || !DesktopItemSources.isSelectedSlotLocked(player)) return displayed;
        return held.copy();
    }

    private static void install(String key) {
        NativeWindowPolish.installTemplate(DireMenus.MOD, DireMenus.id(key), () -> new Editor(key));
    }

    static DesktopNativeLayout machine(String key, boolean statePanel) {
        int extraWidth = switch (key) {
            case "paradoxmachine" -> 80;
            case "energytransmitter" -> 60;
            case "experienceholder", "itemcollector" -> 20;
            default -> key.endsWith("t2") ? 60 : 0;
        };
        boolean holder = key.equals("inventory_holder");
        int extraHeight = holder ? 24 : 0;
        int left = -extraWidth / 2, top = -26 - extraHeight;
        // The original has an isolated title strip, machine surface, then player tray.
        // Keep the indexed equipment exchange buttons and armor cells on the holder.
        var layout = DesktopNativeLayout.builder().keep("machine",
                new DesktopWindowBounds(left + 3, top + 3, 170 + extraWidth, 96 + extraHeight), 0, 0);
        if (holder) layout.keep("equipment", new DesktopWindowBounds(7, 81, 162, 18), 4, 122);
        if (statePanel && key.startsWith("sensor"))
            layout.exterior("properties", new DesktopWindowBounds(left - 100, top, 100, 102),
                    -100, DesktopInsets.SALT.top() - 3);
        return layout.build();
    }

    static DesktopNativeLayout portable(String key, List<DesktopNativeView.Slot> tools) {
        int height = switch (key) {
            case "fuel_canister" -> 66; // Its original inventory caption starts at y=72.
            case "tool_settings" -> 79;
            default -> 76;
        };
        var layout = DesktopNativeLayout.builder().keep("item", new DesktopWindowBounds(4, 4, 168, height), 0, 0);
        // An item press on this screen selects a tool rather than picking it up.
        // Retain only actual choices and compact them below the equipment row.
        for (int i = 0; i < tools.size(); i++) {
            var slot = tools.get(i);
            layout.keep("tool-" + slot.menuSlotId(), slot.bounds(), 3 + (i % 9) * 18, 81 + i / 9 * 18);
        }
        return layout.build();
    }

    private record Editor(String key) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public boolean supportsGhostIngredients() { return DireMenus.BLOCKS.contains(key); }

        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            if (key.equals("tool_settings")) return Component.translatable("justdirethings.key.toggle_tool");
            String kind = DireMenus.ITEMS.contains(key) ? "item" : "block";
            return Component.translatable(kind + "." + DireMenus.MOD + "." + key);
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            if (key.equals("tool_settings")) return portable(key, context.nativeView().slots().stream()
                    .filter(s -> s.player() && s.active() && s.menuSlotId() < 36 && selectable(context.model(), s.menuSlotId()))
                    .toList());
            if (DireMenus.ITEMS.contains(key)) return portable(key, List.of());
            boolean states = key.startsWith("sensor") && context.nativeView().widgets().stream().anyMatch(widget ->
                    widget.visible() && widget.type().endsWith(".BlockStateScrollList"));
            return machine(key, states);
        }

        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
            if (key.equals("inventory_holder")) return id >= 77 && id <= 81;
            return key.equals("tool_settings") && (id >= 36 && id <= 40 || id < 36 && selectable(context.model(), id));
        }

        private boolean selectable(AbstractContainerMenu menu, int id) {
            return menu.getSlot(id).getItem().getItem() instanceof ToggleableTool;
        }
    }
}
