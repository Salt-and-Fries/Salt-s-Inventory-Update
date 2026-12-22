package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/** Neither add-on is required to load Sophisticated Storage itself. */
final class SophisticatedMobileStorage {
    private SophisticatedMobileStorage() { }

    static void forEach(BiConsumer<MobileStorageRoute, MenuType<AbstractContainerMenu>> register) {
        for (var route : MobileStorageRoute.ALL) {
            var type = NativeMenuSupport.type(route.menuId());
            if (type != null) register.accept(route, type);
        }
    }

    static AbstractContainerMenu open(MobileStorageRoute route, int id, Inventory inventory, FriendlyByteBuf buffer) {
        try {
            return (AbstractContainerMenu) Class.forName(route.menuClass())
                .getMethod("fromBuffer", int.class, Inventory.class, FriendlyByteBuf.class)
                .invoke(null, id, inventory, buffer);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot reconstruct " + route.menuId(), e);
        }
    }

    static String source(ServerPlayer player, AbstractContainerMenu menu, byte[] openingData) {
        for (var route : MobileStorageRoute.ALL) {
            if (!route.menuClass().equals(menu.getClass().getName())) continue;
            int id = route.settings() ? settingsEntityId(route, menu)
                : ((StorageContainerMenuBase<?>) menu).getEntity().orElseThrow().getId();
            var entity = player.level().getEntity(id);
            if (entity == null) throw new IllegalArgumentException("Missing mobile storage entity");
            return MobileStorageRoute.key(SophisticatedStorageCompat.dimension(entity), entity.getUUID(),
                    id, route.mounted(), false, openingData);
        }
        throw new IllegalArgumentException("Unsupported mobile storage menu " + menu.getClass().getName());
    }

    private static int settingsEntityId(MobileStorageRoute route, AbstractContainerMenu menu) {
        try {
            return (int) menu.getClass().getMethod(route.mounted() ? "getContraptionEntityId" : "getEntityId").invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot identify " + route.menuId(), e);
        }
    }

    /** Reconstruct the native back action from the live server menu. Never accept a client entity or position. */
    static void returnFromSettings(MobileStorageRoute route, DesktopServerPayloadContext<AbstractContainerMenu> context,
            Class<?> payloadContext, Object officialContext) {
        var menu = context.menu();
        if (!route.settings() || !route.menuClass().equals(menu.getClass().getName())
                || context.data().length != 0 || !menu.stillValid(context.player())) {
            context.reject("Invalid mobile storage settings action");
            return;
        }
        int id = settingsEntityId(route, menu);
        DesktopSessions.withSessionTransition(context.player(), context.sessionId(), () -> {
            try {
                boolean legacy = payloadContext == ServerPlayer.class;
                Class<?> type = Class.forName(route.openAction(legacy));
                Object action = route.mounted() ? type.getConstructor(int.class, BlockPos.class)
                    .newInstance(id, menu.getClass().getMethod("getLocalPos").invoke(menu))
                    : type.getConstructor(int.class).newInstance(id);
                if (legacy) {
                    type.getMethod("handleMessage", ServerPlayer.class, type).invoke(null, context.player(), action);
                } else {
                    type.getMethod("handlePayload", type, payloadContext).invoke(null, action, officialContext);
                }
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot return from " + route.menuId(), e);
            }
        });
        context.broadcastChanges();
    }
}
