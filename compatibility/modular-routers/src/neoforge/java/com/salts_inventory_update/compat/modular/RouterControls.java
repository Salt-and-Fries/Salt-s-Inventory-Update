package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import me.desht.modularrouters.container.AbstractSmartFilterMenu;
import me.desht.modularrouters.item.smartfilter.ModFilter;
import me.desht.modularrouters.item.smartfilter.TagFilter;
import me.desht.modularrouters.network.messages.BulkFilterUpdateMessage;
import me.desht.modularrouters.network.messages.FilterUpdateMessage;
import me.desht.modularrouters.network.messages.GuiSyncMessage;
import me.desht.modularrouters.network.messages.ModuleFilterMessage;
import me.desht.modularrouters.network.messages.ModuleSettingsMessage;
import me.desht.modularrouters.network.messages.OpenGuiMessage;
import me.desht.modularrouters.network.messages.RouterSettingsMessage;
import me.desht.modularrouters.util.MFLocator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class RouterControls {
    private RouterControls() {}

    static boolean same(MFLocator left, MFLocator right) {
        return left.equals(right);
    }

    static boolean needsInstalledList() {
        var version = ModList.get().getModContainerById("modularrouters").orElseThrow().getModInfo().getVersion().toString();
        return version.equals("26.1.2.2") || version.equals("26.2.0.1");
    }

    static void bind(MenuType<AbstractContainerMenu> type, String id) {
        route(type, OpenGuiMessage.TYPE, OpenGuiMessage.STREAM_CODEC, OpenGuiMessage::handleData,
                (c, p) -> RouterLinks.allows(c.menu(), c.player(), p.op().name(), p.locator()));
        if (RouterMenus.ROUTER.equals(id)) {
            route(type, RouterSettingsMessage.TYPE, RouterSettingsMessage.STREAM_CODEC, RouterSettingsMessage::handleData,
                    (c, p) -> p.pos().equals(RouterMenus.position(c.menu())));
            return;
        }
        route(type, ModuleFilterMessage.TYPE, ModuleFilterMessage.STREAM_CODEC, ModuleFilterMessage::handleData,
                (c, p) -> RouterLinks.ghost(c.menu(), p.slot()));
        if (RouterMenus.MODULES.contains(id)) {
            route(type, ModuleSettingsMessage.TYPE, ModuleSettingsMessage.STREAM_CODEC, ModuleSettingsMessage::handleData,
                    (c, p) -> p.locator().equals(RouterMenus.locator(c.menu())) && settings(id, p));
        } else if (id.equals("modularrouters:bulk_item_filter")) {
            route(type, BulkFilterUpdateMessage.TYPE, BulkFilterUpdateMessage.STREAM_CODEC, BulkFilterUpdateMessage::handleData,
                    (c, p) -> p.locator().equals(RouterMenus.locator(c.menu())));
        } else {
            // Only the locator normally travels with the menu. The 26.x client
            // router doesn't have a live copy of the installed module's filters.
            if (needsInstalledList()) {
                DesktopServerApi.registerOpeningData(type, (owner, menu, data) -> {
                    var filter = (AbstractSmartFilterMenu) menu;
                    var stack = filter.getFilterStack();
                    if (stack.isEmpty() || !(stack.getItem() instanceof ModFilter || stack.getItem() instanceof TagFilter))
                        throw new IllegalArgumentException("Missing filter at opening");
                    filter.getLocator().toNetwork(data);
                    if (filter.getRouter() != null) ItemStack.STREAM_CODEC.encode(data, stack);
                });
            }
            DesktopServerApi.registerNativePayload(type, FilterUpdateMessage.TYPE.id(),
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) RouterControls::filter);
        }
    }

    private static void filter(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !context.menu().stillValid(player)) return;
        var update = DesktopPayloadCodecs.decode(player.registryAccess(), FilterUpdateMessage.STREAM_CODEC, context.data());
        var target = update.locator();
        if (!target.equals(RouterMenus.locator(context.menu()))) {
            context.reject("Filter is not attached to this editor");
            return;
        }
        var current = target.getTargetItem(player);
        var proposed = update.newFilterStack();
        if (current.isEmpty() || !proposed.is(current.getItem())) return;
        // Vanilla replaces the held stack with the entire proposed stack, which
        // would invalidate the physical source lock. Only the list is editable.
        if (current.getItem() instanceof ModFilter) {
            var mods = ModFilter.getModList(proposed);
            if (mods.size() > ModFilter.MAX_SIZE) return;
            ModFilter.setModList(current, mods);
        } else if (current.getItem() instanceof TagFilter) {
            TagFilter.setTagList(current, TagFilter.getTagList(proposed));
        } else return;
        target.setFilterStack(player, current);
        var saved = target.getTargetItem(player);
        if (saved.is(proposed.getItem()))
            context.sendToClient(GuiSyncMessage.TYPE.id(), new GuiSyncMessage(saved), GuiSyncMessage.STREAM_CODEC);
        context.broadcastChanges();
    }

    static net.minecraft.world.item.ItemStack readSync(net.minecraft.core.RegistryAccess registries, byte[] data) {
        return DesktopPayloadCodecs.decode(registries, GuiSyncMessage.STREAM_CODEC, data).newStack();
    }

    // A module editor may change its own settings, never its installed upgrades,
    // targets or an unrelated component from the held stack.
    private static boolean settings(String id, ModuleSettingsMessage packet) {
        String kind = switch (id) {
            case "mekanisticrouters:chemical_module" -> "mekanisticrouters:chemical_settings";
            case "mekanisticrouters:chemical_refill_module" -> "mekanisticrouters:refill_settings";
            default -> id.replace(":module_", ":") + "_settings";
        };
        for (var entry : packet.patch().entrySet()) {
            var key = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(entry.getKey());
            if (key == null || !key.toString().equals("modularrouters:common_module_settings")
                    && !key.toString().equals(kind)) return false;
        }
        return true;
    }

    private static <P extends CustomPacketPayload> void route(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            BiConsumer<P, IPayloadContext> handler,
            BiPredicate<DesktopServerPayloadContext<AbstractContainerMenu>, P> allowed) {
        DesktopServerApi.registerNativePayload(type, channel.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !context.menu().stillValid(player)) return;
            P message = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            if (!allowed.test(context, message)) {
                context.reject("Router control does not belong to this menu");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> handler.accept(message, new ServerPayloadContext(player.connection, channel.id())));
            context.broadcastChanges();
        });
    }
}
