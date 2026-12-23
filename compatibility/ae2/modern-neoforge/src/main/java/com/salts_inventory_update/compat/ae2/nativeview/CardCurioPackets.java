package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.compat.ae2.menu.CardSelectionPackets;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

/** Curios selection is sent directly by the native panel, outside AE2's client action queue. */
public final class CardCurioPackets {
    private static final String ROOT = "com.ultramega.ae2importexportcard.";
    private static final String UPLOAD = ROOT + "network.CurioSlotUpdateData";
    private static final String MENU = ROOT + "container.UpgradeContainerMenu";
    private static final String EXPORT = "ae2importexportcard:export_card";

    private CardCurioPackets() {}

    private static final class Native {
        static final CustomPacketPayload.Type<?> CHANNEL;
        static final StreamCodec<FriendlyByteBuf, CustomPacketPayload> CODEC;
        static final Method KEY, FILTER, SLOTS, SLOT_KEY, HOST, SET;

        static {
            try {
                var packet = Class.forName(UPLOAD);
                CHANNEL = (CustomPacketPayload.Type<?>) packet.getField("TYPE").get(null);
                @SuppressWarnings("unchecked")
                var codec = (StreamCodec<FriendlyByteBuf, CustomPacketPayload>) packet.getField("STREAM_CODEC").get(null);
                CODEC = codec;
                KEY = packet.getMethod("key");
                FILTER = packet.getMethod("filter");
                SLOTS = Class.forName(ROOT + "compat.curios.CuriosBridge").getMethod("getSlots", Player.class);
                SLOT_KEY = Class.forName(ROOT + "compat.curios.CuriosBridge$Slot").getMethod("key");
                HOST = Class.forName(MENU).getMethod("getUpgradeHost");
                SET = HOST.getReturnType().getMethod("setSelectedCurioSlot", String.class, int.class);
            } catch (ReflectiveOperationException failure) {
                throw new ExceptionInInitializerError(failure);
            }
        }

        static boolean hasSlot(Player player, String key) throws ReflectiveOperationException {
            for (Object slot : (List<?>) SLOTS.invoke(null, player)) {
                if (key.equals(SLOT_KEY.invoke(slot))) return true;
            }
            return false;
        }
    }

    public static void register(MenuType<AEBaseMenu> type) {
        if (!EXPORT.equals(String.valueOf(BuiltInRegistries.MENU.getKey(type)))
                || !net.neoforged.fml.ModList.get().isLoaded("curios")) return;
        DesktopServerApi.registerPayload(type, Native.CHANNEL.id(), request -> {
            var player = request.player();
            var menu = request.menu();
            if (!menu.getClass().getName().equals(MENU) || menu.getPlayer() != player
                    || !menu.stillValid(player) || !menu.getCarried().isEmpty()) {
                request.reject("No matching export card");
                return;
            }
            var update = DesktopPayloadCodecs.decode(player.registryAccess(), Native.CODEC, request.data());
            try {
                var key = (String) Native.KEY.invoke(update);
                int filter = (int) Native.FILTER.invoke(update);
                if (filter < 0 || filter > CardSelectionPackets.capacity(menu) || !Native.hasSlot(player, key)) {
                    request.reject("Invalid accessory slot or filter");
                    return;
                }
                // A desktop menu can have a different native id on the other side.
                // Only the authenticated session may supply the terminal and player.
                Native.SET.invoke(Native.HOST.invoke(menu), key, filter);
                request.broadcastChanges();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot update the export card's accessory filter", failure);
            }
        });
    }

    public static boolean route(CustomPacketPayload packet) {
        if (!packet.getClass().getName().equals(UPLOAD) || !(MenuPacketScope.current() instanceof AEBaseMenu menu)
                || !AEWindow.ownsPayloadScope(menu) || !menu.getClass().getName().equals(MENU)
                || !EXPORT.equals(String.valueOf(BuiltInRegistries.MENU.getKey(menu.getType())))) return false;
        AEWindow.sendAddonPayload(menu, Native.CHANNEL.id(),
                DesktopPayloadCodecs.encode(menu.getPlayer().registryAccess(), Native.CODEC, packet));
        return true;
    }
}
