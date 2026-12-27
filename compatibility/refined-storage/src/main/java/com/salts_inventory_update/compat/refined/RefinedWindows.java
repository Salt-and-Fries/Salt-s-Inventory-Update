package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.support.packet.PacketHandler;
import com.refinedmods.refinedstorage.common.support.packet.c2s.*;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** RS operations address the player's current menu, never a block position or network id.
 * Route only that menu's own operations through the authenticated native window.
 * Use the publisher's original codecs, permissions, resource types and storage strategies. */
public final class RefinedWindows {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    private static final Set<String> GRIDS = Set.of("grid", "crafting_grid", "pattern_grid",
            "portable_grid_block", "portable_grid_item", "wireless_grid", "wireless_crafting_grid");
    private static final List<String> MENUS = RefinedTiers.menus(List.of("controller", "disk_drive", "disk_interface",
            "grid", "crafting_grid", "pattern_grid", "portable_grid_block", "portable_grid_item", "wireless_grid",
            "refinedstorage_mekanism_integration:chemical_storage_block",
            "refinedtypes:energy_storage_block", "refinedtypes:soul_storage_block",
            "refinedtypes:source_storage_block", "refinedtypes:essentia_storage_block",
            "item_storage_block", "fluid_storage_block", "interface", "detector", "wireless_transmitter",
            "network_transmitter", "importer", "exporter", "external_storage", "destructor", "constructor",
            "storage_monitor", "autocrafter", "autocrafter_manager", "autocrafting_monitor",
            "wireless_autocrafting_monitor", "security_manager", "relay", "security_card",
            "fallback_security_card", "regulator_upgrade",
            "refinedstorage_quartz_arsenal:wireless_crafting_grid", "refinedtypes:network_energizer",
            "refinedflowanalytics:flow_grid", "refinedflowanalytics:flow_monitor", "refinedflowanalytics:flow_detector",
            "stepcrafter:step_crafter", "stepcrafter:step_requester", "stepcrafter:step_crafter_manager",
            "stepcrafter:step_requester_manager", "stepcrafter:step_crafting_monitor",
            "rsinsertexportupgrade:insert_upgrade", "rsinsertexportupgrade:export_upgrade",
            "rsinsertexportupgrade:magnet_upgrade"));

    private RefinedWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register("refinedstorage",
                RefinedWindows::install));
    }

    static synchronized Set<MenuType<?>> install() {
        var available = new LinkedHashSet<MenuType<?>>();
        for (String key : MENUS) {
            int split = key.indexOf(':');
            var type = NativeMenuSupport.type(split < 0 ? "refinedstorage:" + key : key);
            if (type == null) continue;
            available.add(type);
            if (!INSTALLED.add(type)) continue;
            String name = key.substring(split + 1);
            if (DesktopEnvironment.isModLoaded("refinedstorage_curios_integration")
                    && switch (name) {
                        case "wireless_grid", "wireless_crafting_grid", "portable_grid_item", "wireless_autocrafting_monitor",
                                "insert_upgrade", "export_upgrade", "magnet_upgrade" -> true;
                        default -> false;
                    }) {
                DesktopExternalItemSources.register(type, (player, menu) -> ((RefinedSources.Owner) menu).siu$equipment(player));
            }
            if ((name.equals("wireless_grid") || name.equals("wireless_crafting_grid"))
                    && DesktopEnvironment.isModLoaded("rsinsertexportupgrade")) RefinedWireless.grid(type);
            // A single priority edit writes INSERT then EXTRACT on the same channel.
            // Keep both edits until acknowledged, without coalescing their different keys.
            bindOrdered(type, PropertyChangePacket.PACKET_TYPE, PropertyChangePacket.STREAM_CODEC, PropertyChangePacket::handle);
            if (key.startsWith("cabletiers:")) RefinedCables.bind(type, name);
            if (key.startsWith("stepcrafter:")) RefinedSteps.bind(type, name);
            if (key.startsWith("extrastorage:") && !name.endsWith("_crafter")) resources(type);
            if ((name.equals("wireless_grid") || name.equals("wireless_crafting_grid")
                    || name.equals("wireless_autocrafting_monitor")) && DesktopEnvironment.isModLoaded("universalgrid"))
                RefinedUniversal.bind(type, name.equals("wireless_autocrafting_monitor"));
            if (GRIDS.contains(name)) {
                if (DesktopEnvironment.isModLoaded("stepcrafter")) RefinedSteps.grid(type);
                RefinedVersion.bindGrid(type);
                bind(type, GridExtractPacket.PACKET_TYPE, GridExtractPacket.STREAM_CODEC, GridExtractPacket::handle);
                bind(type, GridInsertPacket.PACKET_TYPE, GridInsertPacket.STREAM_CODEC, GridInsertPacket::handle);
                bind(type, GridScrollPacket.PACKET_TYPE, GridScrollPacket.STREAM_CODEC, GridScrollPacket::handle);
                bind(type, AutocraftingPreviewRequestPacket.PACKET_TYPE, AutocraftingPreviewRequestPacket.STREAM_CODEC, AutocraftingPreviewRequestPacket::handle);
                bind(type, AutocraftingPreviewMaxAmountRequestPacket.PACKET_TYPE, AutocraftingPreviewMaxAmountRequestPacket.STREAM_CODEC, AutocraftingPreviewMaxAmountRequestPacket::handle);
                // Start submits the order and closes the preview in the same input event.
                // The dialog waits for this second request's acknowledgement to return.
                bindOrdered(type, AutocraftingPreviewCancelRequestPacket.PACKET_TYPE, AutocraftingPreviewCancelRequestPacket.STREAM_CODEC, (packet, ctx) -> AutocraftingPreviewCancelRequestPacket.handle(ctx));
                bind(type, AutocraftingRequestPacket.PACKET_TYPE, AutocraftingRequestPacket.STREAM_CODEC, AutocraftingRequestPacket::handle);
            }
            switch (name) {
                case "crafting_grid", "wireless_crafting_grid" -> {
                    bind(type, CraftingGridClearPacket.PACKET_TYPE, CraftingGridClearPacket.STREAM_CODEC, CraftingGridClearPacket::handle);
                    bind(type, CraftingGridRecipeTransferPacket.PACKET_TYPE, CraftingGridRecipeTransferPacket.STREAM_CODEC, CraftingGridRecipeTransferPacket::handle);
                }
                case "pattern_grid" -> {
                    if (DesktopEnvironment.isModLoaded("cabletiers")) RefinedCables.pattern(type);
                    resources(type);
                    bind(type, PatternGridClearPacket.PACKET_TYPE, PatternGridClearPacket.STREAM_CODEC, (packet, ctx) -> PatternGridClearPacket.handle(ctx));
                    bind(type, PatternGridCreatePatternPacket.PACKET_TYPE, PatternGridCreatePatternPacket.STREAM_CODEC, (packet, ctx) -> PatternGridCreatePatternPacket.handle(ctx));
                    // Confirm writes the amount first. Applying that amount also resets
                    // the slot's tags, so the second packet must follow its acknowledgement.
                    bindOrdered(type, PatternGridAllowedAlternativesChangePacket.PACKET_TYPE, PatternGridAllowedAlternativesChangePacket.STREAM_CODEC, PatternGridAllowedAlternativesChangePacket::handle);
                    bind(type, PatternGridCraftingRecipeTransferPacket.PACKET_TYPE, PatternGridCraftingRecipeTransferPacket.STREAM_CODEC, PatternGridCraftingRecipeTransferPacket::handle);
                    bind(type, PatternGridProcessingRecipeTransferPacket.PACKET_TYPE, PatternGridProcessingRecipeTransferPacket.STREAM_CODEC, PatternGridProcessingRecipeTransferPacket::handle);
                    bind(type, PatternGridSmithingTableRecipeTransferPacket.PACKET_TYPE, PatternGridSmithingTableRecipeTransferPacket.STREAM_CODEC, PatternGridSmithingTableRecipeTransferPacket::handle);
                    bind(type, PatternGridStonecutterRecipeTransferPacket.PACKET_TYPE, PatternGridStonecutterRecipeTransferPacket.STREAM_CODEC, PatternGridStonecutterRecipeTransferPacket::handle);
                }
                case "autocrafting_monitor", "wireless_autocrafting_monitor" -> {
                    bind(type, AutocraftingMonitorCancelPacket.PACKET_TYPE, AutocraftingMonitorCancelPacket.STREAM_CODEC, AutocraftingMonitorCancelPacket::handle);
                    bind(type, AutocraftingMonitorCancelAllPacket.PACKET_TYPE, AutocraftingMonitorCancelAllPacket.STREAM_CODEC, (packet, ctx) -> AutocraftingMonitorCancelAllPacket.handle(ctx));
                }
                case "autocrafter" -> bind(type, AutocrafterNameChangePacket.PACKET_TYPE, AutocrafterNameChangePacket.STREAM_CODEC, AutocrafterNameChangePacket::handle);
                case "flow_grid" -> RefinedFlow.bind(type);
                case "insert_upgrade", "export_upgrade", "magnet_upgrade" -> {
                    resources(type);
                    RefinedWireless.upgrade(type, !name.equals("magnet_upgrade"));
                }
                case "detector", "regulator_upgrade", "flow_detector" -> {
                    resources(type);
                    bind(type, SingleAmountChangePacket.PACKET_TYPE, SingleAmountChangePacket.STREAM_CODEC, SingleAmountChangePacket::handle);
                }
                case "security_card", "fallback_security_card" -> {
                    // Each button edits a distinct permission or bound player. RS updates
                    // its widgets immediately, even while a previous change is in flight.
                    if (name.equals("security_card"))
                        bindOrdered(type, SecurityCardBoundPlayerPacket.PACKET_TYPE, SecurityCardBoundPlayerPacket.STREAM_CODEC, SecurityCardBoundPlayerPacket::handle);
                    bindOrdered(type, SecurityCardPermissionPacket.PACKET_TYPE, SecurityCardPermissionPacket.STREAM_CODEC, SecurityCardPermissionPacket::handle);
                    bindOrdered(type, SecurityCardResetPermissionPacket.PACKET_TYPE, SecurityCardResetPermissionPacket.STREAM_CODEC, SecurityCardResetPermissionPacket::handle);
                }
                case "disk_drive", "disk_interface", "interface", "importer", "exporter", "external_storage",
                     "destructor", "constructor", "storage_monitor", "item_storage_block", "fluid_storage_block",
                     "chemical_storage_block", "energy_storage_block", "soul_storage_block", "source_storage_block",
                     "essentia_storage_block", "flow_monitor" -> resources(type);
            }
        }
        com.salts_inventory_update.compat.CompatibilityBootstrap.initialize("extrastorage",
                "com.salts_inventory_update.compat.refined.RefinedExtraStorage", "install");
        return Set.copyOf(available);
    }

    static void resources(MenuType<AbstractContainerMenu> type) {
        bind(type, ResourceSlotChangePacket.PACKET_TYPE, ResourceSlotChangePacket.STREAM_CODEC, ResourceSlotChangePacket::handle);
        bind(type, ResourceSlotAmountChangePacket.PACKET_TYPE, ResourceSlotAmountChangePacket.STREAM_CODEC, ResourceSlotAmountChangePacket::handle);
        bind(type, ResourceFilterSlotChangePacket.PACKET_TYPE, ResourceFilterSlotChangePacket.STREAM_CODEC, ResourceFilterSlotChangePacket::handle);
        bind(type, FilterSlotChangePacket.PACKET_TYPE, FilterSlotChangePacket.STREAM_CODEC, FilterSlotChangePacket::handle);
    }

    static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, PacketHandler<P> handler) {
        DesktopServerApi.registerNativePayload(type, channel.id(), receiver(codec, handler));
    }

    static <P extends CustomPacketPayload> void bindOrdered(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, PacketHandler<P> handler) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> ordered = receiver(codec, handler)::handle;
        DesktopServerApi.registerNativePayload(type, channel.id(), ordered);
    }

    // The packet addresses a player inventory index, not a menu slot.
    // -1 is the publisher's untargeted wheel gesture over a network resource.
    private static boolean validScroll(ServerPlayer player, AbstractContainerMenu menu, GridScrollPacket scroll) {
        int index = scroll.slotIndex();
        if (index == -1) return true;
        if (index < 0 || index >= 36 || DesktopItemSources.isInventorySlotLocked(player, index)) return false;
        for (var slot : menu.slots) {
            if (slot.container == player.getInventory() && slot.getContainerSlot() == index)
                return slot.isActive() && slot.mayPickup(player) && slot.hasItem()
                        && ItemResource.ofItemStack(slot.getItem()).equals(scroll.resource());
        }
        return false;
    }

    private static <P extends CustomPacketPayload> DesktopServerPayloadHandler<AbstractContainerMenu> receiver(
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec, PacketHandler<P> handler) {
        return context -> {
            P packet = DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data());
            var menu = context.menu();
            if (packet instanceof GridScrollPacket scroll && !validScroll(context.player(), menu, scroll)) {
                context.reject("Unavailable Refined Storage inventory slot");
                return;
            }
            DesktopSessions.withSessionTransition(context.player(), context.sessionId(), () -> {
                menu.setCarried(context.carriedStack());
                try {
                    handler.handle(packet, context::player);
                } finally {
                    // Opening a child or returning to its grid may have replaced
                    // this session. Only the live owner may commit a cursor.
                    if (DesktopSessions.hasOpenSessionMatching(context.player(), open -> open == menu))
                        context.setCarriedStack(menu.getCarried());
                }
            });
            context.broadcastChanges();
        };
    }
}
