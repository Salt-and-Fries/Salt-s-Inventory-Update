package com.salts_inventory_update.compat.create;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.nativewindows.CreateMenuHost;
import com.zurrtum.create.AllPackets;
import com.zurrtum.create.content.logistics.stockTicker.StockKeeperCategoryMenu;
import com.zurrtum.create.foundation.gui.menu.GhostItemMenu;
import com.zurrtum.create.infrastructure.packet.c2s.BlueprintAssignCompleteRecipePacket;
import com.zurrtum.create.infrastructure.packet.c2s.C2SHoldPacket;
import com.zurrtum.create.infrastructure.packet.c2s.ConfigureSchematicannonPacket;
import com.zurrtum.create.infrastructure.packet.c2s.FilterScreenPacket;
import com.zurrtum.create.infrastructure.packet.c2s.GhostItemSubmitPacket;
import com.zurrtum.create.infrastructure.packet.c2s.RedstoneRequesterConfigurationPacket;
import com.zurrtum.create.infrastructure.packet.c2s.SchematicUploadPacket;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Route actions which read player.containerMenu or depend on the menu's save order.
 * Upload chunks belong to the existing file transfer after BEGIN. */
final class FlyActions {
    private FlyActions() {}

    static void initialize() {
        requester();
        bind("filter", FilterScreenPacket.class, FilterScreenPacket.CODEC, p -> true, (m, p) -> true,
                "filter", "attribute_filter", "package_filter");
        bind("clear", C2SHoldPacket.class, StreamCodec.unit(AllPackets.CLEAR_CONTAINER),
                p -> p == AllPackets.CLEAR_CONTAINER, (m, p) -> true, "filter", "attribute_filter",
                "package_filter", "linked_controller", "crafting_blueprint", "schedule");
        bind("ghost", GhostItemSubmitPacket.class, GhostItemSubmitPacket.CODEC, p -> true, FlyActions::validGhost,
                "filter", "attribute_filter", "linked_controller", "schedule", "crafting_blueprint",
                "factory_panel_set_item", "redstone_requester", "stock_keeper_category");
        bind("blueprint", BlueprintAssignCompleteRecipePacket.class, BlueprintAssignCompleteRecipePacket.CODEC,
                p -> true, (m, p) -> p.input().size() <= 9, "crafting_blueprint");
        bind("cannon", ConfigureSchematicannonPacket.class, ConfigureSchematicannonPacket.CODEC,
                p -> true, (m, p) -> true, "schematicannon");
        bind("upload", SchematicUploadPacket.class, SchematicUploadPacket.CODEC,
                p -> p.code() == SchematicUploadPacket.BEGIN, (m, p) -> p.size() > 0, "schematic_table");
    }

    private static void requester() {
        var channel = Identifier.fromNamespaceAndPath("salts_inventory_compat", "create_fly/action/requester");
        var codec = RedstoneRequesterConfigurationPacket.CODEC;
        FlyPacketRoute.register(RedstoneRequesterConfigurationPacket.class, channel, codec, packet -> true);
        DesktopServerApi.registerNativePayload(FlyMenus.TYPES.get("redstone_requester"), channel, context -> {
            var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data());
            if (!((CreateMenuHost) context.menu()).salts$finishRequester(packet.pos(),
                    server -> packet.handle(server.connection))) {
                context.reject("Requester edit does not match the open block");
                return;
            }
            context.broadcastChanges();
        });
    }

    private static boolean validGhost(AbstractContainerMenu menu, GhostItemSubmitPacket packet) {
        int index = packet.slot();
        if (index < 0 || index >= menu.slots.size() - 36) return false;
        if (menu instanceof GhostItemMenu<?> ghost) return index < ghost.ghostInventory.getContainerSize();
        return menu instanceof StockKeeperCategoryMenu category && index < category.proxyInventory.getContainerSize();
    }

    private static <P extends Packet<ServerGamePacketListener>> void bind(String name, Class<P> type,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec, Predicate<P> applies,
            BiPredicate<AbstractContainerMenu, P> valid, String... menus) {
        var id = Identifier.fromNamespaceAndPath("salts_inventory_compat", "create_fly/action/" + name);
        FlyPacketRoute.register(type, id, codec, applies);
        for (String menu : menus) {
            DesktopServerPayloadHandler<AbstractContainerMenu> handler = context -> {
                var player = context.player();
                var packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
                if (!applies.test(packet) || !valid.test(context.menu(), packet)) {
                    context.reject("Invalid Create Fly " + name + " action");
                    return;
                }
                DesktopSessions.withSessionTransition(player, context.sessionId(), () -> packet.handle(player.connection));
                context.broadcastChanges();
            };
            // The package filter's editor emits its complete address on each keystroke.
            // Never coalesce the attribute and list controls that share its packet type.
            if (menu.equals("package_filter") && type.equals(FilterScreenPacket.class))
                handler = (DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu>) handler::handle;
            DesktopServerApi.registerNativePayload(FlyMenus.TYPES.get(menu), id, handler);
        }
    }
}
