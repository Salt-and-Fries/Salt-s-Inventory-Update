package com.salts_inventory_update.compat.engineering;

import blusunrize.immersiveengineering.common.blocks.wooden.ModWorkbenchBlockEntity;
import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import blusunrize.immersiveengineering.common.gui.MaintenanceKitContainer;
import blusunrize.immersiveengineering.common.gui.IScreenMessageReceive;
import blusunrize.immersiveengineering.common.network.MessageContainerData;
import blusunrize.immersiveengineering.common.network.MessageContainerUpdate;
import blusunrize.immersiveengineering.common.network.MessageMaintenanceKit;
import blusunrize.immersiveengineering.common.network.MessageSetGhostSlots;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;

public final class EngineeringWire {
    static final boolean EDITABLE_CRATES = true;
    static final net.minecraft.resources.ResourceLocation KIT = MessageMaintenanceKit.ID.id();
    private EngineeringWire() {}

    public static boolean detachedOpen(Object raw) {
        var event = (PlayerContainerEvent.Open) raw;
        return event.getEntity() instanceof ServerPlayer player && EngineeringMenus.detached(player, event.getContainer());
    }

    static byte[] encode(MessageContainerData data, ServerPlayer player) {
        return DesktopPayloadCodecs.encode(player.registryAccess(), MessageContainerData.CODEC, data);
    }

    static void receive(IEContainerMenu menu, RegistryAccess registries, byte[] data) {
        menu.receiveSync(DesktopPayloadCodecs.decode(registries, MessageContainerData.CODEC, data).synced());
    }

    static java.util.Map<Integer, net.minecraft.world.item.ItemStack> samples(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        return DesktopPayloadCodecs.decode(context.player().registryAccess(), MessageSetGhostSlots.CODEC, context.data()).stacksToSet();
    }

    static boolean update(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (context.menu() instanceof MaintenanceKitContainer kit) {
            var update = DesktopPayloadCodecs.decode(context.player().registryAccess(), MessageMaintenanceKit.CODEC, context.data());
            if (kit.getEquipmentSlot() != update.slot()) return false;
            ModWorkbenchBlockEntity.applyConfigTo(kit.getSlot(0).getItem(), update.nbt());
            return true;
        }
        var update = DesktopPayloadCodecs.decode(context.player().registryAccess(), MessageContainerUpdate.CODEC, context.data());
        if (update.windowId() != context.menu().containerId || !(context.menu() instanceof IScreenMessageReceive target)) return false;
        target.receiveMessageFromScreen(update.nbt());
        return true;
    }
}
