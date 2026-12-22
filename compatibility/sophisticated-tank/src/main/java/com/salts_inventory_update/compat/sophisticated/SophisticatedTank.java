package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageContainerMenu;

/** Resolve optional routes by registered menu ID. Older Storage releases predate tanks. */
public enum SophisticatedTank {
    BLOCK("sophisticatedstorage:tank",
        "net.p3pp3rf1y.sophisticatedstorage.common.gui.TankContainerMenu",
        "net.p3pp3rf1y.sophisticatedstorage.client.gui.TankScreen"),
    MOVING("sophisticatedstorageinmotion:moving_tank",
        "net.p3pp3rf1y.sophisticatedstorageinmotion.common.gui.MovingTankEntityContainerMenu",
        "net.p3pp3rf1y.sophisticatedstorageinmotion.client.gui.MovingTankScreen"),
    MOUNTED("sophisticatedstoragecreateintegration:mounted_tank",
        "net.p3pp3rf1y.sophisticatedstoragecreateintegration.common.MountedTankContainerMenu",
        "net.p3pp3rf1y.sophisticatedstoragecreateintegration.client.MountedTankScreen");

    static final String CHANNEL = "tank_container";
    private final String id;
    private final String menuClass;
    public final String screenClass;

    SophisticatedTank(String id, String menuClass, String screenClass) {
        this.id = id;
        this.menuClass = menuClass;
        this.screenClass = screenClass;
    }

    MenuType<AbstractContainerMenu> type() {
        return NativeMenuSupport.type(id);
    }

    private boolean matches(AbstractContainerMenu menu) {
        return menuClass.equals(menu.getClass().getName());
    }

    static String entitySource(StorageContainerMenuBase<?> menu, byte[] openingData) {
        if (!MOVING.matches(menu) && !MOUNTED.matches(menu)) {
            throw new IllegalArgumentException("Unsupported mobile tank " + menu.getClass().getName());
        }
        var entity = menu.getEntity().orElseThrow(() -> new IllegalArgumentException("Tank has no entity"));
        return TankSource.key(entity.getUUID(), entity.getId(), MOUNTED.matches(menu), openingData);
    }

    AbstractContainerMenu open(int id, Inventory inventory, FriendlyByteBuf buffer) {
        try {
            return (AbstractContainerMenu) Class.forName(menuClass)
                .getMethod("fromBuffer", int.class, Inventory.class, FriendlyByteBuf.class)
                .invoke(null, id, inventory, buffer);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot reconstruct Sophisticated Storage tank", e);
        }
    }

    /** Use the same native handler as TankContainerMenu, with SIU owning the returned cursor. */
    void interact(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        if (context.data().length != 0 || !matches(menu) || !menu.stillValid(context.player())) {
            context.reject("Invalid Sophisticated Storage tank action");
            return;
        }
        ItemStack cursor = context.carriedStack();
        if (cursor.getCount() > 1) {
            context.reject("Tank interaction requires a single fluid container");
            return;
        }
        try {
            var storage = this == BLOCK ? ((StorageContainerMenu) menu).getStorageBlockEntity().getStorageWrapper()
                : ((StorageContainerMenuBase<?>) menu).getStorageWrapper();
            var handler = Class.forName("net.p3pp3rf1y.sophisticatedstorage.block.TankStorageWrapper")
                .getMethod("getContainerHandler").invoke(storage);
            Class.forName("net.p3pp3rf1y.sophisticatedcore.upgrades.tank.TankContainerHandler")
                .getMethod("interactWithCursorStack", ItemStack.class, Consumer.class)
                .invoke(handler, cursor, (Consumer<ItemStack>) context::setCarriedStack);
            context.broadcastChanges();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot interact with Sophisticated Storage tank", e);
        }
    }

    public static void applyUpdate(AbstractContainerMenu menu, byte[] bytes) {
        if (!BLOCK.matches(menu) && !MOVING.matches(menu) && !MOUNTED.matches(menu)) return;
        var update = TankUpdate.decode(bytes);
        if (menu.containerId != update.containerId()) return;
        try {
            menu.getClass().getMethod("setFluidData", int.class, int.class)
                .invoke(menu, update.amount(), update.capacity());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot update Sophisticated Storage tank", e);
        }
    }
}
