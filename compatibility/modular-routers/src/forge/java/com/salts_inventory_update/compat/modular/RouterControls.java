package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.LegacyContexts;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.modular.mixin.RouterLocatorAccess;
import com.salts_inventory_update.compat.modular.mixin.RouterSettingsReader;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Constructor;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import me.desht.modularrouters.container.AbstractSmartFilterMenu;
import me.desht.modularrouters.container.ModuleMenu;
import me.desht.modularrouters.container.RouterMenu;
import me.desht.modularrouters.network.FilterSettingsMessage;
import me.desht.modularrouters.network.ModuleFilterMessage;
import me.desht.modularrouters.network.ModuleSettingsMessage;
import me.desht.modularrouters.network.OpenGuiMessage;
import me.desht.modularrouters.network.RouterSettingsMessage;
import me.desht.modularrouters.util.MFLocator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

/** Modular Routers 12.1.1, SimpleChannel protocol 2. Only editor packets are admitted. */
final class RouterControls {
    private enum Link { ROUTER, MODULE_HELD, MODULE_INSTALLED, FILTER_HELD, FILTER_INSTALLED }
    private static final Constructor<RouterSettingsMessage> SETTINGS = settingsReader();

    private RouterControls() {}

    // Forge's packet reader is package-private. Keep its enum and wire format
    // with the publisher rather than recreating a second decoder.
    private static Constructor<RouterSettingsMessage> settingsReader() {
        try {
            var reader = RouterSettingsMessage.class.getDeclaredConstructor(FriendlyByteBuf.class);
            reader.setAccessible(true);
            return reader;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Modular Routers settings reader", failure);
        }
    }

    private static RouterSettingsMessage settings(FriendlyByteBuf input) {
        try {
            return SETTINGS.newInstance(input);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalArgumentException("Invalid Modular Routers settings", failure);
        }
    }

    static net.minecraft.world.item.ItemStack readSync(net.minecraft.core.RegistryAccess registries, byte[] data) {
        var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            var stack = buf.readItem();
            if (buf.isReadable()) throw new IllegalArgumentException("Trailing filter update bytes");
            return stack;
        } finally {
            buf.release();
        }
    }

    static boolean same(MFLocator left, MFLocator right) {
        return right != null && left.hand == right.hand && Objects.equals(left.routerPos, right.routerPos)
                && left.routerSlot == right.routerSlot && left.filterSlot == right.filterSlot
                && ((RouterLocatorAccess) left).siu$itemType() == ((RouterLocatorAccess) right).siu$itemType();
    }

    static void bind(MenuType<AbstractContainerMenu> type, String id) {
        DesktopServerApi.registerNativePayload(type, ResourceIds.of("modularrouters", "main_channel"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !context.menu().stillValid(player)) return;
            var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            Consumer<Supplier<NetworkEvent.Context>> handler;
            try {
                handler = decode(context, buf);
                if (handler == null || buf.isReadable()) {
                    context.reject("Router control does not belong to this menu");
                    return;
                }
            } finally {
                buf.release();
            }
            var connection = LegacyContexts.play(player.connection.connection, NetworkDirection.PLAY_TO_SERVER);
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> handler.accept(() -> connection));
            context.broadcastChanges();
        });
    }

    private static Consumer<Supplier<NetworkEvent.Context>> decode(
            DesktopServerPayloadContext<AbstractContainerMenu> context, FriendlyByteBuf buf) {
        var menu = context.menu();
        // IDs are the order in PacketHandler.setupNetwork. Never pass a raw channel
        // buffer to the distributor, which also accepts unrelated world operations.
        switch (buf.readVarInt()) {
            case 0 -> {
                if (!(menu instanceof RouterMenu)) return null;
                var packet = settings(buf);
                if (!((RouterSettingsReader) packet).siu$position().equals(RouterMenus.position(menu))) return null;
                return packet::handle;
            }
            case 2 -> {
                var target = MFLocator.fromBuffer(buf);
                if (!(menu instanceof ModuleMenu) || !same(target, RouterMenus.locator(menu))) return null;
                return new ModuleSettingsMessage(target, Objects.requireNonNull(buf.readNbt()))::handle;
            }
            case 3 -> {
                var operation = buf.readEnum(FilterSettingsMessage.Operation.class);
                var target = MFLocator.fromBuffer(buf);
                if (!(menu instanceof AbstractSmartFilterMenu) || !same(target, RouterMenus.locator(menu))) return null;
                return new FilterSettingsMessage(operation, target, buf.readNbt())::handle;
            }
            case 4 -> {
                var link = buf.readEnum(Link.class);
                var target = MFLocator.fromBuffer(buf);
                if (!RouterLinks.allows(menu, context.player(), link.name(), target)) return null;
                OpenGuiMessage message = switch (link) {
                    case ROUTER -> OpenGuiMessage.openRouter(target);
                    case MODULE_HELD -> OpenGuiMessage.openModuleInHand(target);
                    case MODULE_INSTALLED -> OpenGuiMessage.openModuleInRouter(target);
                    case FILTER_HELD -> OpenGuiMessage.openFilterInHeldModule(target);
                    case FILTER_INSTALLED -> OpenGuiMessage.openFilterInInstalledModule(target);
                };
                return message::handle;
            }
            case 10 -> {
                int slot = buf.readVarInt();
                if (!RouterLinks.ghost(menu, slot)) return null;
                return new ModuleFilterMessage(slot, buf.readItem())::handle;
            }
            default -> { return null; }
        }
    }
}
