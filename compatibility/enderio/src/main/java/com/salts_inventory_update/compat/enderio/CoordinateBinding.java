package com.salts_inventory_update.compat.enderio;

import com.enderio.enderio.content.tools.coordinate_selector.CoordinateMenu;
import com.enderio.enderio.content.tools.coordinate_selector.LocationPrintoutItem;
import com.enderio.enderio.foundation.network.packets.ServerboundUpdateCoordinateSelectionNameMenuPacket;
import com.enderio.enderio.init.EIOItems;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.enderio.mixin.CoordinateAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The original menu consumes paper once on removal for selectors, and updates
 * an existing printout in place. Keep both actions on the server. */
final class CoordinateBinding {
    static final String MENU = "enderio:coordinate";

    private CoordinateBinding() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        NativeMenuSupport.bindNative(type, true);
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Integer>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return menu instanceof CoordinateMenu;
            }

            @Override public Integer createState(DesktopServerSessionContext<AbstractContainerMenu, Integer> context) {
                return sourceSlot(context.player(), (CoordinateMenu) context.menu());
            }
        });
        DesktopItemSources.register(type, (player, menu) -> {
            var editor = (CoordinateMenu) menu;
            int slot = sourceSlot(player, editor);
            var stack = player.getInventory().getItem(slot);
            var item = stack.getItem();
            var selection = LocationPrintoutItem.getSelection(stack);
            return new DesktopItemSources.Source(slot, MENU + "/" + slot, stack, candidate ->
                    candidate.is(item) && selection.equals(LocationPrintoutItem.getSelection(candidate)));
        });
        DesktopServerApi.registerNativePayload(type, ServerboundUpdateCoordinateSelectionNameMenuPacket.TYPE.id(),
                (DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu>) context -> {
            if (!context.visible() || !(context.menu() instanceof CoordinateMenu menu)
                    || !menu.stillValid(context.player())) return;
            var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    ServerboundUpdateCoordinateSelectionNameMenuPacket.STREAM_CODEC, context.data());
            if (packet.containerId() != menu.containerId || packet.name().length() > 50) {
                context.reject("Invalid coordinate name or editor");
                return;
            }
            // The original updateName changes every printout in both hands.
            // A detached editor must mutate only its own locked sheet, even after selection changes.
            if (((CoordinateAccess) menu).siu$printout()) {
                if (!(context.state() instanceof Integer slot)) return;
                var sheet = context.player().getInventory().getItem(slot);
                if (!sheet.is(EIOItems.LOCATION_PRINTOUT.get())
                        || LocationPrintoutItem.getSelection(sheet).filter(menu.getSelection()::equals).isEmpty()) {
                    context.reject("Coordinate printout changed");
                    return;
                }
                if (packet.name().isBlank()) sheet.remove(DataComponents.CUSTOM_NAME);
                else sheet.set(DataComponents.CUSTOM_NAME, Component.literal(packet.name()).withStyle(ChatFormatting.AQUA));
                context.player().getInventory().setChanged();
            }
            menu.setName(packet.name());
            context.broadcastChanges();
        });
    }

    private static int sourceSlot(Player player, CoordinateMenu editor) {
        boolean printout = ((CoordinateAccess) editor).siu$printout();
        var item = printout ? EIOItems.LOCATION_PRINTOUT.get() : EIOItems.COORDINATE_SELECTOR.get();
        var held = player.getMainHandItem();
        if (held.is(item) && (!printout || LocationPrintoutItem.getSelection(held).filter(editor.getSelection()::equals).isPresent())) {
            for (int i = 0; i < 9; i++) if (held == player.getInventory().getItem(i)) return i;
        }
        var other = player.getOffhandItem();
        if (other.is(item) && (!printout || LocationPrintoutItem.getSelection(other).filter(editor.getSelection()::equals).isPresent()))
            return Inventory.SLOT_OFFHAND;
        throw new IllegalStateException("Coordinate source is no longer held");
    }
}
