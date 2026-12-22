package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.api.client.desktop.DesktopBuiltinAttachment;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspace;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow.Kind;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.compat.sophisticated.SophisticatedCoreCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStashStorageItem;
import net.p3pp3rf1y.sophisticatedcore.api.IStashStorageItem.StashResult;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/** Mirrors the publisher's container foreground event for detached inventories. */
public final class SophisticatedStashIndicators implements DesktopBuiltinAttachment {
    private static final Component HINT = Component.translatable("item.sophisticatedcore.storage.tooltip.right_click_to_add_to_storage");

    public static void register() {
        var id = SophisticatedCoreCompat.STASH_INDICATORS;
        DesktopClientApi.registerBuiltinAttachment(id, Kind.PLAYER_INVENTORY, SophisticatedStashIndicators::new);
        DesktopClientApi.registerBuiltinAttachment(id.withSuffix("/character"), Kind.CHARACTER, SophisticatedStashIndicators::new);
        DesktopClientApi.registerBuiltinAttachment(id.withSuffix("/storage"), Kind.STORAGE,
                menu -> !(menu instanceof StorageContainerMenuBase<?>), SophisticatedStashIndicators::new);
    }

    @Override
    public void render(DesktopRenderContext<AbstractContainerMenu, Void> context) {
        var carried = context.carriedStack();
        if (carried.isEmpty()) return;
        for (var slot : context.model().slots) {
            if (!candidate(slot, carried)) continue;
            var bounds = context.builtinSlotBounds(context.menuSlotId(slot)).orElse(null);
            if (bounds != null) draw(context, carried, slot, bounds.x(), bounds.y());
        }
    }

    static boolean candidate(Slot slot, ItemStack carried) {
        if (!slot.hasItem() || !slot.isActive()) return false;
        var stack = slot.getItem();
        return (stack.getCount() == 1 && stack.getItem() instanceof IStashStorageItem)
                || carried.getItem() instanceof IStashStorageItem;
    }

    static void draw(DesktopRenderContext<?, ?> context, ItemStack carried, Slot slot, int x, int y) {
        var player = context.minecraft().player;
        if (player == null || !slot.mayPickup(player) || DesktopItemSources.isSlotLocked(player, slot)) return;
        var stack = slot.getItem();
        boolean add = stack.getCount() == 1 && stack.getItem() instanceof IStashStorageItem;
        ItemStack storage = add ? stack : carried;
        ItemStack input = add ? carried : stack;
        var item = (IStashStorageItem) storage.getItem();
        StashResult result = SophisticatedCoreCompat.stashResult(player, item, storage, input);
        if (result == StashResult.NO_SPACE) return;

        int mx = context.mouseX(), my = context.mouseY();
        if (mx >= x - 1 && mx < x + 17 && my >= y - 1 && my < y + 17) {
            var workspace = DesktopClientApi.currentWorkspace().orElse(null);
            if (workspace != null && ownsHover(workspace, context, slot, mx, my)
                    && context instanceof DesktopNativeRenderContext nativeContext) {
                nativeContext.rawGraphics().setTooltipForNextFrame(context.minecraft().font, java.util.List.of(HINT),
                        item.getInventoryTooltip(storage), mx, my);
            }
            return;
        }
        context.text(add ? "+" : "-", x + (add ? 10 : 1), y + (add ? 8 : 0),
                result == StashResult.MATCH_AND_SPACE ? 0xFF55FF55 : 0xFFFFFF00, true);
    }

    private static boolean ownsHover(DesktopWorkspace workspace, DesktopRenderContext<?, ?> context,
                                     Slot slot, int x, int y) {
        var id = context.windowHandle().instanceId();
        if (workspace.hoveredSlot(id, x, y) != slot) return false;
        // Built-in attachments already receive a masked pointer. Hosted storage
        // renders its cells directly, including cells below another window.
        if (!(context.model() instanceof StorageContainerMenuBase<?>)) return true;
        var windows = workspace.windows();
        for (int i = windows.size() - 1; i >= 0; i--) {
            var candidate = windows.get(i).handle().instanceId();
            if (candidate.equals(id)) return true;
            if (workspace.containsPointer(candidate, x, y)) return false;
        }
        return false;
    }
}
