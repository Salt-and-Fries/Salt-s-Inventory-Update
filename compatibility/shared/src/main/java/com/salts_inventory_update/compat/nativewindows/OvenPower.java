package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import java.nio.ByteBuffer;
import net.blay09.mods.cookingforblockheads.menu.OvenMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Native oven data slots carry burn and cook times. Energy otherwise arrives only
 * with a block update, which may not happen between loading food and taking it out. */
final class OvenPower implements DesktopServerWindowHandler<AbstractContainerMenu, OvenPower.State> {
    static final String CHANNEL = "salts_inventory_compat:kitchen/energy";
    static final class State {
        int last = -1;
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof OvenMenu;
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public State createState(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        return new State();
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        if (!context.visible() || context.player().tickCount % 4 != 0) return;
        var oven = ((OvenMenu) context.menu()).getOven();
        if (!oven.hasPowerUpgrade()) return;
        int stored = oven.getEnergyStorage().getEnergy();
        if (context.state().last == stored) return;
        context.sendToClient(KitchenCodecs.ENERGY, ByteBuffer.allocate(Integer.BYTES).putInt(stored).array());
        context.state().last = stored;
    }

    static void receive(AbstractContainerMenu menu, int session, byte[] bytes) {
        if (!(menu instanceof OvenMenu oven) || session != menu.containerId || oven.getOven().isRemoved()) return;
        if (bytes.length != Integer.BYTES) throw new IllegalArgumentException("Malformed oven charge");
        int stored = ByteBuffer.wrap(bytes).getInt();
        var storage = oven.getOven().getEnergyStorage();
        if (stored < 0 || stored > storage.getCapacity()) throw new IllegalArgumentException("Invalid oven charge");
        storage.setEnergy(stored);
    }
}
