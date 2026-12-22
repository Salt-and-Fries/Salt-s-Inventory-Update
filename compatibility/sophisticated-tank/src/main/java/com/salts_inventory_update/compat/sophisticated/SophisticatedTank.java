package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.StorageContainerMenu;

/** The supported Storage range also includes releases that predate the tank block. */
public final class SophisticatedTank {
    private static final String MENU = "net.p3pp3rf1y.sophisticatedstorage.common.gui.TankContainerMenu";
    static final String CHANNEL = "tank_container";

    private SophisticatedTank() { }

    static MenuType<AbstractContainerMenu> type() {
        return NativeMenuSupport.type("sophisticatedstorage:tank");
    }

    static AbstractContainerMenu open(int id, Inventory inventory, FriendlyByteBuf buffer) {
        try {
            return (AbstractContainerMenu) Class.forName(MENU)
                .getMethod("fromBuffer", int.class, Inventory.class, FriendlyByteBuf.class)
                .invoke(null, id, inventory, buffer);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot reconstruct Sophisticated Storage tank", e);
        }
    }

    /** Use the same native handler as TankContainerMenu, with SIU owning the returned cursor. */
    static void interact(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        if (context.data().length != 0 || !MENU.equals(menu.getClass().getName()) || !menu.stillValid(context.player())) {
            context.reject("Invalid Sophisticated Storage tank action");
            return;
        }
        ItemStack cursor = context.carriedStack();
        if (cursor.getCount() > 1) {
            context.reject("Tank interaction requires a single fluid container");
            return;
        }
        try {
            var storage = ((StorageContainerMenu) menu).getStorageBlockEntity().getStorageWrapper();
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
        if (!MENU.equals(menu.getClass().getName())) return;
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
