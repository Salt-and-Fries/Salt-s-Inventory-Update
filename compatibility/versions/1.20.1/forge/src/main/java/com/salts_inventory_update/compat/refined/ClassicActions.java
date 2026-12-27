package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.api.network.grid.GridType;
import com.refinedmods.refinedstorage.api.network.security.Permission;
import com.refinedmods.refinedstorage.apiimpl.network.node.GridNetworkNode;
import com.refinedmods.refinedstorage.blockentity.craftingmonitor.WirelessCraftingMonitor;
import com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationManager;
import com.refinedmods.refinedstorage.container.*;
import com.refinedmods.refinedstorage.container.slot.filter.FilterSlot;
import com.refinedmods.refinedstorage.container.slot.filter.FluidFilterSlot;
import com.refinedmods.refinedstorage.container.slot.legacy.LegacyFilterSlot;
import com.refinedmods.refinedstorage.network.SecurityManagerUpdateMessage;
import com.refinedmods.refinedstorage.network.SetFilterSlotMessage;
import com.refinedmods.refinedstorage.network.SetFluidFilterSlotMessage;
import com.refinedmods.refinedstorage.network.craftingmonitor.WirelessCraftingMonitorSettingsUpdateMessage;
import com.refinedmods.refinedstorage.network.grid.*;
import com.refinedmods.refinedstorage.network.sync.BlockEntitySynchronizationParamaterUpdateMessage;
import com.refinedmods.refinedstorage.util.StackUtils;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fluids.FluidStack;

/** Only addresses and controls belonging to the current session may run.
 * Validate collection counts before the original decoders allocate their arrays. */
final class ClassicActions {
    private ClassicActions() {}

    static boolean allowed(ServerPlayer player, BaseContainerMenu menu, Class<?> type, FriendlyByteBuf data) {
        var block = menu.getBlockEntity();
        if (type == BlockEntitySynchronizationParamaterUpdateMessage.class) {
            var parameter = BlockEntitySynchronizationManager.getParameter(data.readResourceLocation());
            return block != null && block.getDataManager() != null && parameter != null
                    && parameter.getValueConsumer() != null && block.getDataManager().getParameters().contains(parameter);
        }
        if (type == SecurityManagerUpdateMessage.class) {
            if (block == null || !block.getBlockPos().equals(data.readBlockPos())) return false;
            int permission = data.readInt();
            for (var value : Permission.values()) if (value.getId() == permission) return true;
            return false;
        }
        if (type == GridPatternCreateMessage.class)
            return block != null && block.getBlockPos().equals(data.readBlockPos())
                    && ((GridContainerMenu) menu).getGrid().getGridType() == GridType.PATTERN;
        if (type == WirelessCraftingMonitorSettingsUpdateMessage.class)
            return ((CraftingMonitorContainerMenu) menu).getCraftingMonitor() instanceof WirelessCraftingMonitor;
        if (type == SetFilterSlotMessage.class || type == SetFluidFilterSlotMessage.class) {
            int index = data.readInt();
            if (index < 0 || index >= menu.slots.size()) return false;
            var slot = menu.getSlot(index);
            return type == SetFluidFilterSlotMessage.class ? slot instanceof FluidFilterSlot
                    : slot instanceof FilterSlot || slot instanceof LegacyFilterSlot;
        }
        if (type == GridItemInventoryScrollMessage.class) {
            int index = data.readInt();
            return index >= 0 && index < 36 && menu instanceof GridContainerMenu grid
                    && grid.getGrid().getGridType() != GridType.FLUID && grid.getDisabledSlotNumber() != index
                    && !player.getInventory().getItem(index).isEmpty() && !DesktopItemSources.isInventorySlotLocked(player, index);
        }
        if (type == GridCraftingPreviewRequestMessage.class || type == GridCraftingStartRequestMessage.class) {
            data.readUUID();
            return data.readInt() > 0;
        }
        if (type == GridTransferMessage.class) {
            int slots = data.readInt();
            if (slots < 1 || slots > 9) return false;
            for (int i = 0; i < slots; i++) {
                int count = data.readInt();
                if (count < 0 || count > data.readableBytes()) return false;
                for (int j = 0; j < count; j++) StackUtils.readItemStack(data);
            }
            return !data.isReadable();
        }
        if (type == GridProcessingTransferMessage.class) {
            var grid = ((GridContainerMenu) menu).getGrid();
            if (!(grid instanceof GridNetworkNode) || grid.getGridType() != GridType.PATTERN) return false;
            for (int i = 0; i < 4; i++) {
                int count = data.readInt();
                if (count < 0 || count > GridNetworkNode.PROCESSING_MATRIX_SIZE) return false;
                for (int j = 0; j < count; j++) {
                    if (i < 2) StackUtils.readItemStack(data);
                    else FluidStack.readFromPacket(data);
                }
            }
            return !data.isReadable();
        }
        return true;
    }
}
