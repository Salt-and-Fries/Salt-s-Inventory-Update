package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.nio.ByteBuffer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageInventorySlot;

/** The same Create block owns the backpack, its child and either settings menu. */
public enum MountedBackpack {
    MAIN("mounted_backpack", "MountedBackpack"),
    SETTINGS("mounted_backpack_settings", "MountedBackpackSettings");

    private static final String MOD = "sophisticatedbackpackscreateintegration";
    private static final String ROOT = "net.p3pp3rf1y." + MOD + ".";
    private final String path;
    private final String stem;

    MountedBackpack(String path, String stem) {
        this.path = path;
        this.stem = stem;
    }

    MenuType<AbstractContainerMenu> type() { return NativeMenuSupport.type(MOD + ":" + path); }
    private String menuClass() { return ROOT + "common." + stem + "ContainerMenu"; }
    public String screenClass() { return ROOT + "client." + stem + "Screen"; }
    public boolean matches(AbstractContainerMenu menu) { return menuClass().equals(menu.getClass().getName()); }

    public static boolean isReturn(Object message) {
        String type = message.getClass().getName();
        return type.equals(ROOT + "backpack.OpenMountedBackpackInventoryPayload")
                || type.equals(ROOT + "backpack.OpenMountedBackpackInventoryMessage");
    }

    static void register() {
        for (var route : values()) {
            var type = route.type();
            if (type == null) continue;
            if (route == SETTINGS) {
                SophisticatedCoreCompat.registerSettingsMenu(type);
                DesktopMenuBindings.register(type, menu -> ((SettingsContainerMenu<?>) menu).getNumberOfSlots(),
                        true, route::source, null, SophisticatedCoreCompat.settingsMenuGesturePolicy());
            } else {
                SophisticatedCoreCompat.registerMainMenu(type);
                DesktopMenuBindings.register(type, menu -> ((StorageContainerMenuBase<?>) menu).getTotalSlotsNumber(),
                        true, route::source, SophisticatedCoreCompat::prepareMainMenuSnapshot,
                        SophisticatedCoreCompat.mainMenuGesturePolicy());
            }
            DesktopServerApi.registerPayload(type, SophisticatedBackpacksCompat.MOUNTED_ACTION, route::navigate);
        }
    }

    AbstractContainerMenu open(int id, Inventory inventory, FriendlyByteBuf data) {
        try {
            return (AbstractContainerMenu) Class.forName(menuClass())
                    .getMethod("fromBuffer", int.class, Inventory.class, FriendlyByteBuf.class).invoke(null, id, inventory, data);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot reconstruct " + path, failure);
        }
    }

    private Object context(AbstractContainerMenu menu) throws ReflectiveOperationException {
        if (!matches(menu)) throw new IllegalArgumentException("Unexpected mounted backpack menu");
        return menu.getClass().getMethod("getContext").invoke(menu);
    }

    private String source(ServerPlayer player, AbstractContainerMenu menu, byte[] openingData) {
        try {
            Object context = context(menu);
            int id = (int) context.getClass().getMethod("getContraptionEntityId").invoke(context);
            var pos = (BlockPos) context.getClass().getMethod("getLocalPos").invoke(context);
            var entity = player.level().getEntity(id);
            if (entity == null) throw new IllegalArgumentException("Missing Create backpack contraption");
            // Native opening data includes a mutable linked snapshot and optional child slot.
            return MOD + ":" + entity.level().dimension().location() + ":" + entity.getUUID() + ":" + pos.asLong();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve " + path, failure);
        }
    }

    public static boolean canOpenChild(AbstractContainerMenu menu, Slot slot) {
        return menu instanceof StorageContainerMenuBase<?> storage && storage.isFirstLevelStorage()
                && slot instanceof StorageInventorySlot && slot.getItem().getCount() == 1
                && slot.getItem().getItem() instanceof BackpackItem;
    }

    private void navigate(DesktopServerPayloadContext<AbstractContainerMenu> action) {
        var menu = action.menu();
        var bytes = action.data();
        if (!matches(menu) || !menu.stillValid(action.player())) {
            action.reject("Unavailable mounted backpack");
            return;
        }
        // Only a slot index may travel from the client. The server already owns the
        // real contraption context, including the parent of an inception backpack.
        boolean child = bytes.length == Integer.BYTES;
        int index = child ? ByteBuffer.wrap(bytes).getInt() : -1;
        boolean allowed = child
                ? this == MAIN && index >= 0 && index < ((StorageContainerMenuBase<?>) menu).getNumberOfStorageInventorySlots()
                    && canOpenChild(menu, menu.getSlot(index))
                : bytes.length == 0 && (this == SETTINGS || !((StorageContainerMenuBase<?>) menu).isFirstLevelStorage());
        if (!allowed) {
            action.reject("Invalid mounted backpack transition");
            return;
        }
        DesktopSessions.withSessionTransition(action.player(), action.sessionId(), () -> {
            try {
                var type = Class.forName(ROOT + "common.MountedBackpackContext");
                Object target = context(menu);
                if (this == MAIN) {
                    target = child ? type.getMethod("getSubBackpackContext", int.class).invoke(target, index)
                                   : type.getMethod("getParentBackpackContext").invoke(target);
                }
                Class.forName(ROOT + "backpack.MountedSophisticatedBackpack")
                        .getMethod("openMenu", ServerPlayer.class, type).invoke(null, action.player(), target);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot navigate " + path, failure);
            }
        });
        action.broadcastChanges();
    }
}
