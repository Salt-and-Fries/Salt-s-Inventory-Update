package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.compat.mekanism.mixin.ButtonAccess;
import com.salts_inventory_update.compat.mekanism.mixin.FrequencyAccess;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.network.to_server.PacketGuiButtonPress;
import mekanism.common.network.to_server.PacketGuiButtonPress.ClickedItemButton;
import mekanism.common.network.to_server.PacketGuiSetFrequency;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import static com.salts_inventory_update.compat.mekanism.HeldDevices.accessible;
import static com.salts_inventory_update.compat.mekanism.HeldDevices.hand;

final class HeldControls {
    private HeldControls() {}

    static void bind(MenuType<AbstractContainerMenu> type, String path, boolean portable, boolean selector) {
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
