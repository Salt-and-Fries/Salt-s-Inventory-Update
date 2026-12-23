package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.LegacyContexts;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.mekanism.mixin.ButtonAccess;
import com.salts_inventory_update.compat.mekanism.mixin.GuiInteractionAccess;
import com.salts_inventory_update.compat.mekanism.mixin.ModuleAccess;
import com.salts_inventory_update.compat.mekanism.mixin.UpdateAccess;
import io.netty.buffer.Unpooled;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;
import mekanism.common.content.miner.ThreadMinerSearch;
import mekanism.common.inventory.container.ISecurityContainer;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.to_client.container.PacketUpdateContainer;
import mekanism.common.network.to_server.PacketGuiButtonPress;
import mekanism.common.network.to_server.PacketGuiButtonPress.ClickedTileButton;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketUpdateModuleSettings;
import mekanism.common.network.to_server.PacketWindowSelect;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.tile.qio.TileEntityQIOComponent;
import mekanism.common.util.SecurityUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.network.NetworkDirection;

/** Each session registers only the controls available on its menu. Use the
 * publisher's codecs and handlers inside the same session for the whole action. */
public final class MachinePackets {
    private MachinePackets() {}

    static boolean canAccess(ServerPlayer player, ISecurityContainer container) {
        var source = container.getSecurityObject();
        return source == null || SecurityUtils.get().canAccess(player, source);
    }

    static ResourceLocation channel(Class<?> type) {
        return ResourceIds.of("salts_inventory_compat", "mekanism/" + type.getSimpleName().toLowerCase(Locale.ROOT));
    }

    static byte[] encode(IMekanismPacket message) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            message.encode(buffer);
            var bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return bytes;
        } finally {
            buffer.release();
        }
    }

    static <P> P decode(byte[] bytes, Function<FriendlyByteBuf, P> decoder) {
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try {
            var packet = decoder.apply(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Mekanism packet bytes");
            return packet;
        } finally {
            buffer.release();
        }
    }

    static <P extends IMekanismPacket> void bind(MenuType<AbstractContainerMenu> menu, Class<P> type,
            Function<FriendlyByteBuf, P> decoder, BiConsumer<DesktopServerPayloadContext<AbstractContainerMenu>, P> handler) {
        DesktopServerApi.registerNativePayload(menu, channel(type),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            if (context.visible() && !context.player().isSpectator() && context.menu().stillValid(context.player()))
                handler.accept(context, decode(context.data(), decoder));
        });
    }

    static void invoke(ServerPlayer player, IMekanismPacket message) {
        message.handle(LegacyContexts.play(player.connection.connection, NetworkDirection.PLAY_TO_SERVER));
    }

    static void handle(DesktopServerPayloadContext<AbstractContainerMenu> context, IMekanismPacket packet) {
        DesktopSessions.withSessionTransition(context.player(), context.sessionId(), () -> invoke(context.player(), packet));
        context.broadcastChanges();
    }

    static void bindModuleTweaker(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return menu instanceof ModuleTweakerContainer && ModuleTweakerContainer.hasTweakableItem(player);
            }
        });
        bind(type, PacketUpdateModuleSettings.class, PacketUpdateModuleSettings::decode, (context, packet) -> {
            var player = context.player();
            int id = ((ModuleAccess) packet).siu$slot();
            if (context.menu().slots.stream().noneMatch(slot -> slot.container == player.getInventory()
                    && slot.getContainerSlot() == id && ModuleTweakerContainer.isTweakableItem(slot.getItem()))
                    || DesktopItemSources.isInventorySlotLocked(player, id)) {
                context.reject("Unavailable module item");
                return;
            }
            handle(context, packet);
        });
    }

    static void bindWindowSelection(MenuType<AbstractContainerMenu> type) {
        bind(type, PacketWindowSelect.class, PacketWindowSelect::decode, (context, packet) -> {
            if (MekanismMachines.accessible(context.player(), context.menu())) handle(context, packet);
        });
    }

    static void bindControls(MenuType<AbstractContainerMenu> type) {
        bind(type, PacketGuiInteract.class, PacketGuiInteract::decode, (context, packet) -> {
            if (MekanismMachines.accessible(context.player(), context.menu()))
                MekanismMachines.handleTile(context, (GuiInteractionAccess) packet);
        });
    }

    static void bindNavigation(MenuType<AbstractContainerMenu> type, String path) {
        var next = switch (path) {
            case "digital_miner" -> ClickedTileButton.DIGITAL_MINER_CONFIG;
            case "qio_drive_array", "qio_dashboard", "qio_importer", "qio_exporter", "qio_redstone_adapter" ->
                    ClickedTileButton.QIO_FREQUENCY_SELECT;
            case "digital_miner_config", "qio_frequency_select_tile", "fusion_reactor_heat",
                    "fusion_reactor_fuel", "fusion_reactor_stats" -> ClickedTileButton.BACK_BUTTON;
            case "thermoelectric_boiler", "induction_matrix" -> ClickedTileButton.TAB_STATS;
            case "boiler_stats", "matrix_stats" -> ClickedTileButton.TAB_MAIN;
            default -> null;
        };
        if (next == null) return;
        bind(type, PacketGuiButtonPress.class, PacketGuiButtonPress::decode, (context, packet) -> {
            if (!MekanismMachines.accessible(context.player(), context.menu())) return;
            var click = (ButtonAccess) packet;
            var tile = MekanismMachines.owner(context.menu());
            if (click.siu$tile() != next || click.siu$value() != 0 || !tile.getBlockPos().equals(click.siu$position())) {
                context.reject("Wrong machine destination");
                return;
            }
            if (next == ClickedTileButton.DIGITAL_MINER_CONFIG && (!(tile instanceof TileEntityDigitalMiner miner)
                    || miner.searcher.state != ThreadMinerSearch.State.IDLE)) return;
            if (next == ClickedTileButton.QIO_FREQUENCY_SELECT && !(tile instanceof TileEntityQIOComponent)) return;
            handle(context, packet);
        });
    }

    public static boolean forward(ServerPlayer player, Object message) {
        if (!(message instanceof PacketUpdateContainer fields)) return false;
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (!MekanismMachines.isRegisteredMachine(menu)
                || ((UpdateAccess) fields).siu$id() != menu.containerId) return false;
        return DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player),
                channel(PacketUpdateContainer.class), encode(fields));
    }
}
