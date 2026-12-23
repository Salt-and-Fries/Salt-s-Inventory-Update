package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import me.almana.logisticsnetworks.component.RecipeCardData;
import me.almana.logisticsnetworks.item.RecipeCardItem;
import me.almana.logisticsnetworks.menu.FilterMenu;
import me.almana.logisticsnetworks.menu.NodeMenu;
import me.almana.logisticsnetworks.menu.RecipeCardMenu;
import me.almana.logisticsnetworks.network.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Admit only actions belonging to the originating menu. The publisher remains
 * responsible for network permissions, upgrade costs and channel rules. */
final class LogisticsActions {
    private LogisticsActions() {}

    static void bind(String name, MenuType<AbstractContainerMenu> type) {
        switch (name) {
            case "filter" -> {
                LogisticsWire.bind(type, ModifyFilterModPayload.TYPE, ModifyFilterModPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleModifyFilterMod);
                LogisticsWire.bind(type, SetFilterEntryAmountPayload.TYPE, SetFilterEntryAmountPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterEntryAmount);
                LogisticsWire.bind(type, SetFilterEntryEnchantedPayload.TYPE, SetFilterEntryEnchantedPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterEntryEnchanted);
                LogisticsWire.bind(type, SetFilterEntrySlotMappingPayload.TYPE, SetFilterEntrySlotMappingPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterEntrySlotMapping);
                LogisticsWire.bind(type, SetFilterEntrySidePayload.TYPE, SetFilterEntrySidePayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterEntrySide);
                LogisticsWire.bind(type, SetFilterEntryTagPayload.TYPE, SetFilterEntryTagPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterEntryTag);
                LogisticsWire.bind(type, SetFilterEntryNbtPayload.TYPE, SetFilterEntryNbtPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterEntryNbt);
                LogisticsWire.bind(type, SetFilterEntryDurabilityPayload.TYPE, SetFilterEntryDurabilityPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterEntryDurability);
                LogisticsWire.bind(type, SetFilterFluidEntryPayload.TYPE, SetFilterFluidEntryPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterFluidEntry);
                LogisticsWire.bind(type, SetFilterChemicalEntryPayload.TYPE, SetFilterChemicalEntryPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterChemicalEntry);
                LogisticsWire.bind(type, SetFilterItemEntryPayload.TYPE, SetFilterItemEntryPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetFilterItemEntry);
                LogisticsWire.bind(type, SetNameFilterPayload.TYPE, SetNameFilterPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetNameFilter);
                LogisticsWire.bind(type, ScanAttachedStoragePayload.TYPE, ScanAttachedStoragePayload.STREAM_CODEC,
                        ServerPayloadHandler::handleScanAttachedStorage);
                LogisticsWire.bind(type, OpenNodeMenuPayload.TYPE, OpenNodeMenuPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleOpenNodeMenu);
            }
            case "recipe_card" -> {
                LogisticsWire.bind(type, SetRecipeCardPayload.TYPE, SetRecipeCardPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetRecipeCard);
                LogisticsWire.bind(type, OpenNodeFilterPayload.TYPE, OpenNodeFilterPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleOpenNodeFilter);
            }
            case "pattern_setter" -> {
                LogisticsWire.bind(type, ApplyPatternPayload.TYPE, ApplyPatternPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleApplyPattern);
            }
            case "clipboard" -> {
                LogisticsWire.bind(type, RequestChannelListPayload.TYPE, RequestChannelListPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleRequestChannelList);
                LogisticsWire.bind(type, RequestNetworkLabelsPayload.TYPE, RequestNetworkLabelsPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleRequestNetworkLabels);
                LogisticsWire.bind(type, DeleteNetworkLabelPayload.TYPE, DeleteNetworkLabelPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleDeleteNetworkLabel);
                LogisticsWire.clipboard(type);
            }
            case "node" -> {
                LogisticsWire.bind(type, AddNodeFilterItemPayload.TYPE, AddNodeFilterItemPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleAddNodeFilterItem);
                LogisticsWire.bind(type, AssignNetworkPayload.TYPE, AssignNetworkPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleAssignNetwork);
                LogisticsWire.bind(type, DeleteNetworkLabelPayload.TYPE, DeleteNetworkLabelPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleDeleteNetworkLabel);
                LogisticsWire.bind(type, InstallStorageUpgradePayload.TYPE, InstallStorageUpgradePayload.STREAM_CODEC,
                        ServerPayloadHandler::handleInstallStorageUpgrade);
                LogisticsWire.bind(type, OpenNodeFilterPayload.TYPE, OpenNodeFilterPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleOpenNodeFilter);
                LogisticsWire.bind(type, RenameNetworkPayload.TYPE, RenameNetworkPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleRenameNetwork);
                LogisticsWire.bind(type, RequestNetworkLabelsPayload.TYPE, RequestNetworkLabelsPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleRequestNetworkLabels);
                LogisticsWire.bind(type, RequestStorageUpgradeCatalogPayload.TYPE, RequestStorageUpgradeCatalogPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleRequestStorageUpgradeCatalog);
                LogisticsWire.bind(type, SelectNodeChannelPayload.TYPE, SelectNodeChannelPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSelectNodeChannel);
                LogisticsWire.bind(type, SetChannelFilterItemPayload.TYPE, SetChannelFilterItemPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetChannelFilterItem);
                LogisticsWire.bind(type, SetChannelNamePayload.TYPE, SetChannelNamePayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetChannelName);
                LogisticsWire.bind(type, SetNetworkColorPayload.TYPE, SetNetworkColorPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetNetworkColor);
                LogisticsWire.bind(type, SetNodeLabelPayload.TYPE, SetNodeLabelPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleSetNodeLabel);
                LogisticsWire.bind(type, ToggleNodeVisibilityPayload.TYPE, ToggleNodeVisibilityPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleToggleVisibility);
                LogisticsWire.bind(type, UpdateChannelPayload.TYPE, UpdateChannelPayload.STREAM_CODEC,
                        ServerPayloadHandler::handleUpdateChannel);
            }
            default -> throw new IllegalArgumentException("Unknown logistics editor " + name);
        }
    }

    static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context, Object packet, Runnable handle) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
        if (menu instanceof FilterMenu filter && !filterTarget(filter, packet)) return;
        if (menu instanceof NodeMenu node && !nodeTarget(node, packet)) return;
        if (menu instanceof RecipeCardMenu recipe && packet instanceof OpenNodeFilterPayload back
                && (!recipe.isNodeTarget() || recipe.entityId() != back.entityId()
                    || recipe.channel() != back.channel() || recipe.filterSlot() != back.filterSlot())) return;
        DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
            if (menu instanceof RecipeCardMenu recipe && packet instanceof SetRecipeCardPayload edit
                    && !recipe.isEntryTarget()) {
                // The stock handler replaces the held stack with a copy. Update
                // only its recipe data so the same physical card stays locked.
                var card = recipe.card(player);
                var data = edit.data().sanitized();
                if (RecipeCardItem.is(card) && !data.equals(RecipeCardData.of(card))) {
                    LogisticsWire.store(card, data);
                    recipe.setData(data);
                }
            } else handle.run();
        });
        context.broadcastChanges();
    }

    private static boolean filterTarget(FilterMenu menu, Object packet) {
        if (packet instanceof OpenNodeMenuPayload back)
            return menu.getNodeSource() != null && menu.getNodeSource().getId() == back.entityId();
        if (packet instanceof ScanAttachedStoragePayload) return menu.canScanAttachedStorage();
        if (packet instanceof ModifyFilterModPayload) return menu.isModMode();
        if (packet instanceof SetNameFilterPayload) return menu.isNameMode();
        if (menu.isSpecialMode()) return false;
        int slot;
        if (packet instanceof SetFilterEntryEnchantedPayload p) slot = p.entryIndex();
        else if (packet instanceof SetFilterEntrySidePayload p) slot = p.entryIndex();
        else if (packet instanceof SetFilterEntrySlotMappingPayload p) slot = p.entryIndex();
        else if (packet instanceof SetFilterEntryNbtPayload p) slot = p.slot();
        else if (packet instanceof SetFilterItemEntryPayload p) slot = p.slot();
        else if (packet instanceof SetFilterChemicalEntryPayload p) slot = p.slot();
        else if (packet instanceof SetFilterFluidEntryPayload p) slot = p.slot();
        else slot = LogisticsWire.filterIndex(packet);
        return slot >= 0 && slot < menu.getFilterSlots();
    }

    private static boolean nodeTarget(NodeMenu node, Object packet) {
        int entity = node.getNodeId();
        if (packet instanceof OpenNodeFilterPayload p) return p.entityId() == entity;
        if (packet instanceof AssignNetworkPayload p) return p.entityId() == entity;
        if (packet instanceof AddNodeFilterItemPayload p) return p.entityId() == entity;
        if (packet instanceof SelectNodeChannelPayload p) return p.entityId() == entity;
        if (packet instanceof SetChannelFilterItemPayload p) return p.entityId() == entity;
        if (packet instanceof SetChannelNamePayload p) return p.entityId() == entity;
        if (packet instanceof SetNodeLabelPayload p) return p.entityId() == entity;
        if (packet instanceof ToggleNodeVisibilityPayload p) return p.entityId() == entity;
        if (packet instanceof UpdateChannelPayload p) return p.entityId() == entity;
        if (packet instanceof RequestStorageUpgradeCatalogPayload p)
            return p.entityId() == entity && p.containerId() == node.containerId;
        if (packet instanceof InstallStorageUpgradePayload p)
            return p.entityId() == entity && p.containerId() == node.containerId;
        return true;
    }
}
