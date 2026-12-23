package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.LegacyContexts;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Constructor;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import me.desht.pneumaticcraft.common.hacking.secstation.ISimulationController;
import me.desht.pneumaticcraft.common.inventory.AbstractPneumaticCraftMenu;
import me.desht.pneumaticcraft.common.inventory.SecurityStationHackingMenu;
import me.desht.pneumaticcraft.common.inventory.LogisticsMenu;
import me.desht.pneumaticcraft.common.network.PacketGuiButton;
import me.desht.pneumaticcraft.common.network.PacketSyncSmartChest;
import me.desht.pneumaticcraft.common.network.PacketUpdateGui;
import me.desht.pneumaticcraft.common.network.PacketUpdateTextfield;
import me.desht.pneumaticcraft.common.network.SyncedField;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public final class PneumaticWire {
    static final ResourceLocation UPDATE = ResourceIds.of(PneumaticMenus.MOD, "update_gui");
    public static final ResourceLocation BUTTON = ResourceIds.of(PneumaticMenus.MOD, "gui_button");
    public static final ResourceLocation TEXT = ResourceIds.of(PneumaticMenus.MOD, "update_textfield");
    public static final ResourceLocation CHEST = ResourceIds.of(PneumaticMenus.MOD, "sync_smart_chest");

    public interface Update {
        int siu$fieldIndex();
        Object siu$fieldValue();
    }

    public static final ResourceLocation FRAME = ResourceIds.of(PneumaticMenus.MOD, "sync_semiblock");

    private PneumaticWire() {}

    static net.minecraft.world.level.block.entity.BlockEntity station(SecurityStationHackingMenu board) {
        return board.te;
    }

    static ISimulationController simulation(SecurityStationHackingMenu board) {
        return board.te == null ? null : board.te.getSimulationController();
    }

    static net.minecraftforge.fluids.FluidStack filter(net.minecraft.world.level.material.Fluid selected) {
        return new net.minecraftforge.fluids.FluidStack(selected, 1000);
    }

    static void applyFrame(LogisticsMenu menu, Player player, FriendlyByteBuf bytes) {
        var payload = bytes;
        if (menu.isItemContainer()) menu.syncSemiblockItemFromClient(player, payload);
        else menu.logistics.readFromBuf(payload);
    }

    static FriendlyByteBuf buffer(ByteBuf data, Player player) { return new FriendlyByteBuf(data); }

    static void write(FriendlyByteBuf bytes, int index, SyncedField<?> field) {
        new PacketUpdateGui(index, field).toBytes(bytes);
    }

    static void read(FriendlyByteBuf bytes, AbstractPneumaticCraftMenu<?> menu) {
        var update = (Update) new PacketUpdateGui(bytes);
        menu.updateField(update.siu$fieldIndex(), update.siu$fieldValue());
    }

    static void bind(String name, MenuType<AbstractContainerMenu> type) {
        accept(type, BUTTON, PacketGuiButton::new, PacketGuiButton::handle);
        if (PneumaticMachines.editsText(name))
            accept(type, TEXT, PacketUpdateTextfield::new, PacketUpdateTextfield::handle);
        if (name.equals("smart_chest"))
            accept(type, CHEST, chestDecoder(), PacketSyncSmartChest::handle);
    }

    // The 6.x publisher registers this package-private decoder in its SimpleChannel.
    // Resolve once at registration, keeping both the original wire format and handler.
    private static Function<FriendlyByteBuf, PacketSyncSmartChest> chestDecoder() {
        Constructor<PacketSyncSmartChest> constructor;
        try {
            constructor = PacketSyncSmartChest.class.getDeclaredConstructor(FriendlyByteBuf.class);
            constructor.setAccessible(true);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing PneumaticCraft smart chest decoder", failure);
        }
        return bytes -> {
            try {
                return constructor.newInstance(bytes);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalArgumentException("Invalid PneumaticCraft smart chest update", failure);
            }
        };
    }

    private static <P> void accept(MenuType<AbstractContainerMenu> type, ResourceLocation id,
            Function<FriendlyByteBuf, P> decoder, BiConsumer<P, Supplier<NetworkEvent.Context>> handler) {
        DesktopServerApi.registerNativePayload(type, id,
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var bytes = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                var packet = decoder.apply(bytes);
                if (bytes.isReadable()) return;
                var nativeContext = LegacyContexts.play(player.connection.connection, NetworkDirection.PLAY_TO_SERVER);
                DesktopSessions.withSessionTransition(player, context.sessionId(), () ->
                        handler.accept(packet, () -> nativeContext));
                context.broadcastChanges();
            } finally {
                bytes.release();
            }
        });
    }
}
