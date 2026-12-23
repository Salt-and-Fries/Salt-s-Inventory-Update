package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** The old transporter used virtual entries and one text filter. The 26.x filter
 * is a real item and deliberately does not participate in these bindings. */
public final class LegacySpiritFilters {
    private static final String MENU = OccultStorage.ROOT + "common.container.spirit.SpiritTransporterContainer";
    private static final String FAMILIAR = OccultStorage.ROOT + "common.entity.familiar.GreedyFamiliarEntity";
    private static final boolean FORGE = OccultWire.PACKETS.equals(OccultStorage.ROOT + "network.");
    private static final int MODE = 18, TEXT = 23;
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private LegacySpiritFilters() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(OccultStorage.MOD)) DesktopEnvironment.onServerStarting(server -> register());
    }

    private static final class Channels {
        static final ResourceLocation MODE = id("MessageSetFilterMode");
        static final ResourceLocation TEXT = FORGE ? MODE : id("MessageSetTagFilterText");

        private static ResourceLocation id(String message) {
            try {
                return (ResourceLocation) Class.forName(OccultWire.PACKETS + (FORGE ? "OccultismPackets" : message))
                    .getField(FORGE ? "CHANNEL" : "ID").get(null);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing Occultism filter channel", failure);
            }
        }
    }

    static synchronized void register() {
        DesktopEnvironment.registerIntegration(OccultStorage.MOD, () -> {
            var menu = NativeMenuSupport.type("occultism:spirit_transporter");
            if (menu == null || !BOUND.add(menu)) return;
            bind(menu);
        });
    }

    static void bind(MenuType<AbstractContainerMenu> menu) {
        NativeMenuSupport.bindNative(menu, true, new DesktopMenuBindings.SlotAccess() {
            @Override public int size(AbstractContainerMenu owner) { return owner.slots.size(); }
            @Override public boolean isVirtualSlot(AbstractContainerMenu owner, Slot slot) {
                return slot.getClass().getName().equals(MENU + "$FilterSlot");
            }
        }, null);
        DesktopMenuBindings.registerStorage(menu, (owner, slot) -> false);
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = LegacySpiritFilters::receive;
        DesktopServerApi.registerNativePayload(menu, Channels.MODE, handler);
        if (!FORGE) DesktopServerApi.registerNativePayload(menu, Channels.TEXT, handler);
    }

    static Entity spirit(AbstractContainerMenu menu) {
        try {
            return (Entity) menu.getClass().getField("spirit").get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Occultism spirit", failure);
        }
    }

    private static void receive(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        var menu = context.menu();
        boolean jar = ArsJar.isTransporter(menu);
        if (!context.visible() || !(jar || menu.getClass().getName().equals(MENU)) || menu.containerId != context.sessionId()
                || player.isSpectator() || DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !menu.stillValid(player)) return;
        var entity = spirit(menu);
        if (entity == null || !entity.isAlive() || player.distanceToSqr(entity) > 64.0D) return;
        if (jar) {
            if (!ArsJar.owns(player, entity)) return;
        } else {
            if (player.level().getEntity(entity.getId()) != entity) return;
            if (entity instanceof TamableAnimal pet ? pet.getOwner() != player :
                    !entity.getClass().getName().equals(FAMILIAR)
                        || ForeignMenuAccess.invoke(entity, "getFamiliarOwner") != player) return;
        }
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            int action = FORGE ? data.readVarInt() : Channels.MODE.equals(context.channel()) ? MODE : TEXT;
            // A jar's cached entity has distinct ephemeral ids on client and server.
            // Its actual source is the jar at the authenticated menu's position.
            int address = jar ? Long.BYTES : Integer.BYTES;
            if (action == MODE && data.readableBytes() == 1 + address) {
                boolean blacklist = data.readBoolean();
                if (matches(data, entity, jar))
                    ForeignMenuAccess.invoke(entity, "setFilterBlacklist", new Class<?>[] {boolean.class}, blacklist);
            } else if (action == TEXT && data.readableBytes() >= 1 + address) {
                var text = data.readUtf(90);
                if (data.readableBytes() == address && matches(data, entity, jar))
                    ForeignMenuAccess.invoke(entity, "setTagFilter", new Class<?>[] {String.class}, text);
            }
        } finally {
            data.release();
        }
    }

    private static boolean matches(FriendlyByteBuf data, Entity spirit, boolean jar) {
        return jar ? data.readBlockPos().equals(spirit.blockPosition()) : data.readInt() == spirit.getId();
    }

    public static ResourceLocation modeChannel() { return Channels.MODE; }
    public static ResourceLocation textChannel() { return Channels.TEXT; }

    public static byte[] jarMode(AbstractContainerMenu menu, boolean blacklist) {
        return encode(menu, MODE, data -> data.writeBoolean(blacklist));
    }

    public static byte[] textEdit(AbstractContainerMenu menu, String text) {
        return encode(menu, TEXT, data -> data.writeUtf(text, 90));
    }

    private static byte[] encode(AbstractContainerMenu menu, int action, java.util.function.Consumer<FriendlyByteBuf> write) {
        var data = new FriendlyByteBuf(Unpooled.buffer());
        try {
            if (FORGE) data.writeVarInt(action);
            write.accept(data);
            if (ArsJar.isTransporter(menu)) data.writeBlockPos(spirit(menu).blockPosition());
            else data.writeInt(spirit(menu).getId());
            var message = new byte[data.readableBytes()];
            data.readBytes(message);
            return message;
        } finally {
            data.release();
        }
    }
}
