package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.justdirethings.common.blockentities.basebe.AreaAffectingBE;
import com.direwolf20.justdirethings.common.blockentities.basebe.FilterableBE;
import com.direwolf20.justdirethings.common.blockentities.basebe.RedstoneControlledBE;
import com.direwolf20.justdirethings.common.containers.ToolSettingContainer;
import com.direwolf20.justdirethings.common.containers.basecontainers.BaseMachineContainer;
import com.direwolf20.justdirethings.common.containers.handlers.PlayerHandler;
import com.direwolf20.justdirethings.common.containers.slots.FilterBasicSlot;
import com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool;
import com.direwolf20.justdirethings.common.network.data.*;
import com.direwolf20.justdirethings.common.network.handler.*;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

/** Reuse the publisher's network codecs, action validation and resulting world updates. */
final class DireMessages {
    private DireMessages() {}

    static void bind(String name, MenuType<AbstractContainerMenu> menu) {
        if (name.equals("tool_settings")) {
            bind(menu, ToggleToolLeftRightClickPayload.TYPE, ToggleToolLeftRightClickPayload.STREAM_CODEC,
                    ToggleToolLeftRightClickPacket.get()::handle,
                    (ctx, p) -> p.button() >= 0 && p.button() <= 2 && tool(ctx, p.slot(), p.abilityName()));
            bind(menu, ToggleToolSlotPayload.TYPE, ToggleToolSlotPayload.STREAM_CODEC, ToggleToolSlotPacket.get()::handle,
                    (ctx, p) -> p.typeTool() >= 0 && p.typeTool() <= 4 && tool(ctx, p.slot(), p.settingName()));
            bind(menu, ToggleToolRefreshSlots.TYPE, ToggleToolRefreshSlots.STREAM_CODEC, ToggleToolRefreshSlotsPacket.get()::handle,
                    (ctx, p) -> tool(ctx, p.slot(), null));
            return;
        }
        if (!DireMenus.BLOCKS.contains(name)) return;

        bind(menu, TickSpeedPayload.TYPE, TickSpeedPayload.STREAM_CODEC, TickSpeedPacket.get()::handle);
        bind(menu, AreaAffectingPayload.TYPE, AreaAffectingPayload.STREAM_CODEC, AreaAffectingPacket.get()::handle,
                (ctx, p) -> machine(ctx).baseMachineBE instanceof AreaAffectingBE);
        bind(menu, FilterSettingPayload.TYPE, FilterSettingPayload.STREAM_CODEC, FilterSettingPacket.get()::handle,
                (ctx, p) -> machine(ctx).baseMachineBE instanceof FilterableBE);
        bind(menu, RedstoneSettingPayload.TYPE, RedstoneSettingPayload.STREAM_CODEC, RedstoneSettingPacket.get()::handle,
                (ctx, p) -> machine(ctx).baseMachineBE instanceof RedstoneControlledBE
                        && p.redstoneMode() >= 0 && p.redstoneMode() < 4);
        bind(menu, GhostSlotPayload.TYPE, GhostSlotPayload.STREAM_CODEC, GhostSlotPacket.get()::handle,
                (ctx, p) -> p.slotNumber() >= 0 && p.slotNumber() < ctx.menu().slots.size()
                        && ctx.menu().getSlot(p.slotNumber()) instanceof FilterBasicSlot slot
                        && p.count() >= 0 && p.count() <= slot.getMaxStackSize());
        if (DIRECTION.contains(name))
            bind(menu, DirectionSettingPayload.TYPE, DirectionSettingPayload.STREAM_CODEC, DirectionSettingPacket.get()::handle,
                    (ctx, p) -> direction(p.direction()));
        switch (name) {
            case "blockbreakert1", "blockbreakert2" ->
                    bind(menu, BreakerPayload.TYPE, BreakerPayload.STREAM_CODEC, BreakerPacket.get()::handle);
            case "blockswappert1", "blockswappert2" ->
                    bind(menu, SwapperPayload.TYPE, SwapperPayload.STREAM_CODEC, SwapperPacket.get()::handle);
            case "clickert1", "clickert2" ->
                    bind(menu, ClickerPayload.TYPE, ClickerPayload.STREAM_CODEC, ClickerPacket.get()::handle);
            case "droppert1", "droppert2" ->
                    bind(menu, DropperSettingPayload.TYPE, DropperSettingPayload.STREAM_CODEC, DropperSettingPacket.get()::handle);
            case "energytransmitter" ->
                    bind(menu, EnergyTransmitterSettingPayload.TYPE, EnergyTransmitterSettingPayload.STREAM_CODEC, EnergyTransmitterPacket.get()::handle);
            case "sensort1", "sensort2" -> {
                bind(menu, SensorPayload.TYPE, SensorPayload.STREAM_CODEC, SensorPacket.get()::handle);
                bind(menu, BlockStateFilterPayload.TYPE, BlockStateFilterPayload.STREAM_CODEC, BlockStateFilterPacket.get()::handle,
                        (ctx, p) -> p.slot() >= 0 && p.slot() < machine(ctx).FILTER_SLOTS);
            }
            case "experienceholder" -> {
                bind(menu, ExperienceHolderPayload.TYPE, ExperienceHolderPayload.STREAM_CODEC, ExperienceHolderPacket.get()::handle);
                bind(menu, ExperienceHolderSettingsPayload.TYPE, ExperienceHolderSettingsPayload.STREAM_CODEC, ExperienceHolderSettingsPacket.get()::handle);
            }
            case "inventory_holder" -> {
                bind(menu, InventoryHolderSaveSlotPayload.TYPE, InventoryHolderSaveSlotPayload.STREAM_CODEC, InventoryHolderSaveSlotPacket.get()::handle,
                        (ctx, p) -> p.slot() >= 0 && p.slot() < 41);
                bind(menu, InventoryHolderSettingsPayload.TYPE, InventoryHolderSettingsPayload.STREAM_CODEC, InventoryHolderSettingsPacket.get()::handle);
                bind(menu, InventoryHolderMoveItemsPayload.TYPE, InventoryHolderMoveItemsPayload.STREAM_CODEC, InventoryHolderMoveItemsPacket.get()::handle,
                        (ctx, p) -> p.moveType() >= 0 && p.moveType() <= 2 && !DesktopItemSources.hasLockedSourceInRange(ctx.player(), 0, 41));
            }
            case "itemcollector" ->
                    bind(menu, ItemCollectorSettingsPayload.TYPE, ItemCollectorSettingsPayload.STREAM_CODEC, ItemCollectorSettingsPacket.get()::handle);
            case "paradoxmachine" -> {
                bind(menu, ParadoxMachineSnapshotPayload.TYPE, ParadoxMachineSnapshotPayload.STREAM_CODEC, ParadoxSnapshotPacket.get()::handle);
                bind(menu, ParadoxRenderPayload.TYPE, ParadoxRenderPayload.STREAM_CODEC, ParadoxRenderPacket.get()::handle);
            }
            case "playeraccessor" ->
                    bind(menu, PlayerAccessorPayload.TYPE, PlayerAccessorPayload.STREAM_CODEC, PlayerAccessorPacket.get()::handle,
                            (ctx, p) -> direction(p.direction()) && p.accessType() >= 0 && p.accessType() < PlayerHandler.InventoryType.values().length);
        }
    }

    private static final java.util.Set<String> DIRECTION = java.util.Set.of(
            "clickert1", "clickert2", "droppert1", "droppert2", "fluidplacert2",
            "blockbreakert2", "blockplacert1", "blockplacert2");

    private static boolean direction(int side) { return side >= 0 && side < 6; }

    private static BaseMachineContainer machine(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        return (BaseMachineContainer) context.menu();
    }

    private static boolean tool(DesktopServerPayloadContext<AbstractContainerMenu> context, int slot, String ability) {
        var inventory = context.player().getInventory();
        if (slot < 0 || slot >= inventory.getContainerSize() || !(context.menu() instanceof ToolSettingContainer)
                || !(inventory.getItem(slot).getItem() instanceof ToggleableTool item)) return false;
        return ability == null || item.getAbilities().stream().anyMatch(value -> value.getName().equalsIgnoreCase(ability));
    }

    private static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> menu,
            CustomPacketPayload.Type<P> id, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            BiConsumer<P, IPayloadContext> handle) {
        bind(menu, id, codec, handle, (context, message) -> true);
    }

    private static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> menu,
            CustomPacketPayload.Type<P> id, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            BiConsumer<P, IPayloadContext> handle, BiPredicate<DesktopServerPayloadContext<AbstractContainerMenu>, P> matches) {
        DesktopServerApi.registerNativePayload(menu, id.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !context.menu().stillValid(player)) return;
            if (context.menu() instanceof BaseMachineContainer machine) {
                var source = machine.baseMachineBE;
                if (source == null || source.isRemoved() || player.level().getBlockEntity(source.getBlockPos()) != source) return;
            } else if (!(context.menu() instanceof ToolSettingContainer)) return;
            var message = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            if (!matches.test(context, message)) return;
            var packet = new ServerPayloadContext(player.connection, id.id());
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> handle.accept(message, packet));
            context.broadcastChanges();
        });
    }
}
