package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.mekanism.mixin.ButtonAccess;
import com.salts_inventory_update.compat.mekanism.mixin.FrequencyAccess;
import com.salts_inventory_update.compat.mekanism.mixin.HeldMenuAccess;
import java.util.List;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.network.to_server.PacketGuiButtonPress;
import mekanism.common.network.to_server.PacketGuiButtonPress.ClickedItemButton;
import mekanism.common.network.to_server.PacketGuiSetFrequency;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class HeldDevices {
    static final List<String> MENUS = List.of("portable_qio_dashboard", "qio_frequency_select_item",
            "personal_storage_item", "dictionary", "portable_teleporter", "seismic_reader");

    private HeldDevices() {}

    static boolean accessible(ServerPlayer player, AbstractContainerMenu menu) {
        if (!(menu instanceof MekanismContainer device) || !device.stillValid(player)
                || !MachinePackets.canAccess(player, device)) return false;
        if (menu instanceof PortableQIODashboardContainer dashboard)
            return player.getItemInHand(dashboard.getHand()) == dashboard.getStack();
        return menu instanceof HeldMenuAccess item && player.getItemInHand(item.siu$hand()) == item.siu$item();
    }

    private static InteractionHand hand(AbstractContainerMenu menu) {
        return menu instanceof PortableQIODashboardContainer dashboard
                ? dashboard.getHand() : ((HeldMenuAccess) menu).siu$hand();
    }

    static void bind(MenuType<AbstractContainerMenu> type, String path) {
        DesktopItemSources.register(type, (player, menu) -> {
            var hand = hand(menu);
            int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : Inventory.SLOT_OFFHAND;
            var source = menu instanceof PortableQIODashboardContainer dashboard ? dashboard.getStack()
                    : ((HeldMenuAccess) menu).siu$item();
            boolean server = player instanceof ServerPlayer;
            if (source.isEmpty() || server && player.getItemInHand(hand) != source)
                throw new IllegalStateException("No backing item for Mekanism device");
            // The publisher decodes a stack copy on the client. On the server, a second
            // copy of the same tool cannot take over the original device's session.
            return new DesktopItemSources.Source(slot, "mekanism:device/" + slot, source,
                    current -> server ? current == source : current.is(source.getItem()));
        });
        boolean portable = path.equals("portable_qio_dashboard");
        boolean selector = path.equals("qio_frequency_select_item");
        if (portable) QioDashboard.bind(type);
        else DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return accessible(player, menu);
            }
            @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
        });
        if (selector || path.equals("portable_teleporter")) {
            var expected = selector ? FrequencyType.QIO : FrequencyType.TELEPORTER;
            MachinePackets.bind(type, PacketGuiSetFrequency.class, PacketGuiSetFrequency::decode, (context, packet) -> {
                if (!accessible(context.player(), context.menu())) return;
                var frequency = (FrequencyAccess) packet;
                if (frequency.siu$hand() != hand(context.menu()) || frequency.siu$type() != expected) {
                    context.reject("Frequency does not belong to the held device");
                    return;
                }
                MachinePackets.handle(context, packet);
            });
        }
        if (!portable && !selector) return;
        var next = portable ? ClickedItemButton.QIO_FREQUENCY_SELECT : ClickedItemButton.BACK_BUTTON;
        MachinePackets.bind(type, PacketGuiButtonPress.class, PacketGuiButtonPress::decode, (context, packet) -> {
            if (!accessible(context.player(), context.menu())) return;
            var click = (ButtonAccess) packet;
            if (click.siu$hand() != hand(context.menu()) || click.siu$item() != next) {
                context.reject("Wrong portable QIO destination");
                return;
            }
            MachinePackets.handle(context, packet);
        });
    }
}
