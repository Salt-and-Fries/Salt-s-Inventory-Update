package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Use each mod's own channel and registry-aware codec. Resolve only classes
 * belonging to the current route, since either mod can be installed alone. */
final class ApothNetwork {
    static final boolean CLASSIC = false;
    private static final String ENCH = ApothMenus.ROOT + "apothic_enchanting.payloads.";
    private static final String ADVENTURE = ApothMenus.ROOT + "apotheosis.net.";
    static final String STATS = ENCH + "StatsPayload", CLUE = ENCH + "CluePayload";
    static final String REROLL = ADVENTURE + "RerollResultPayload";
    private static final String SELECT = ADVENTURE + "GemCaseSelectPayload";
    private static final String RAVEN = ENCH + "SetRavenStatsPayload";
    private static final String BUTTON = ApothMenus.ROOT + "placebo.payloads.ButtonClickPayload";

    private ApothNetwork() {}

    private static Object member(String name, String field) {
        try {
            return Class.forName(name).getField(field).get(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing " + name + "." + field, error);
        }
    }

    private static CustomPacketPayload.Type<?> type(String name) {
        return (CustomPacketPayload.Type<?>) member(name, "TYPE");
    }

    @SuppressWarnings("unchecked")
    private static StreamCodec<RegistryFriendlyByteBuf, Object> codec(String name) {
        return (StreamCodec<RegistryFriendlyByteBuf, Object>) member(name, "CODEC");
    }

    static void register(ApothMenus.Handler handler, MenuType<AbstractContainerMenu> menu) {
        var route = handler.route();
        if (route.table()) {
            // 1.21.1 writes these fields as openMenu extras. In 26.1.2 they live
            // on the provider, which is bypassed by an explicit session factory.
            DesktopServerApi.registerOpeningData(menu, (player, table, data) -> {
                data.writeBlockPos((BlockPos) ApothUpdates.field(table, "pos"));
                if (route != ApothMenus.RAVEN) return;
                var stats = ForeignMenuAccess.invoke(table, "getRavenStats");
                data.writeInt((int) ForeignMenuAccess.invoke(stats, "eterna"));
                data.writeInt((int) ForeignMenuAccess.invoke(stats, "quanta"));
                data.writeInt((int) ForeignMenuAccess.invoke(stats, "arcana"));
            });
        }
        if (route == ApothMenus.LIBRARY || route == ApothMenus.GEM_CASE) {
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action = context ->
                handler.button(context, (int) ForeignMenuAccess.invoke(request(context, BUTTON), "button"));
            DesktopServerApi.registerNativePayload(menu, type(BUTTON).id(), action);
        }
        if (route == ApothMenus.GEM_CASE) {
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action = context -> {
                if (!handler.active(context)) return;
                var selection = request(context, SELECT);
                try {
                    // Placebo 10 moved DynamicHolder from reload to dynreg.
                    var accessor = selection.getClass().getMethod("gem");
                    ForeignMenuAccess.invoke(context.menu(), "setSelectedGem",
                        new Class<?>[]{accessor.getReturnType()}, accessor.invoke(selection));
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Placebo gem holder missing", error);
                }
            };
            DesktopServerApi.registerNativePayload(menu, type(SELECT).id(), action);
        }
        if (route == ApothMenus.RAVEN) {
            DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu> action = context -> {
                if (!handler.active(context)) return;
                var packet = request(context, RAVEN);
                // setPlayerStats applies the player's actual Eterna cap and recalculates offers.
                ForeignMenuAccess.invoke(context.menu(), "setPlayerStats", new Class<?>[]{int.class, int.class, int.class},
                    ForeignMenuAccess.invoke(packet, "eterna"), ForeignMenuAccess.invoke(packet, "quanta"),
                    ForeignMenuAccess.invoke(packet, "arcana"));
            };
            DesktopServerApi.registerNativePayload(menu, type(RAVEN).id(), action);
        }
    }

    private static Object request(DesktopServerPayloadContext<AbstractContainerMenu> context, String name) {
        return DesktopPayloadCodecs.decode(context.player().registryAccess(), codec(name), context.data());
    }

    static void send(DesktopServerSessionContext<AbstractContainerMenu, Void> context, Object packet) {
        String name = packet.getClass().getName();
        context.sendToClient(type(name).id(), packet, codec(name));
    }

    static Object decode(Player player, ApothMenus route, Object channel, byte[] data) {
        String name;
        if (route.table() && type(STATS).id().equals(channel)) name = STATS;
        else if (route.table() && type(CLUE).id().equals(channel)) name = CLUE;
        else if (route == ApothMenus.AUGMENTING && type(REROLL).id().equals(channel)) name = REROLL;
        else return null;
        return DesktopPayloadCodecs.decode(player.registryAccess(), codec(name), data);
    }
}
