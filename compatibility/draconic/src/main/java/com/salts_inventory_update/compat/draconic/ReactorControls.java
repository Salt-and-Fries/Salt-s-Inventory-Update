package com.salts_inventory_update.compat.draconic;

import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorComponent;
import com.brandon3055.draconicevolution.blocks.reactor.tileentity.TileReactorCore.ReactorState;
import com.brandon3055.draconicevolution.inventory.ReactorMenu;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.nio.ByteBuffer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** An open reactor is owned by its core, but redstone belongs to the particular
 * stabilizer or injector the player used to open it. Never accept a position
 * from the desktop client. */
public final class ReactorControls {
    private ReactorControls() {}

    public interface Selection {
        @Nullable TileReactorComponent siu$component();
        void siu$component(TileReactorComponent component);
    }

    /** Reactor cells display calculated quantities, never an ingredient pool. */
    record DerivedSlots(DesktopMenuBindings.SlotAccess playerSlots) implements DesktopMenuBindings.SlotAccess {
        @Override public int size(AbstractContainerMenu menu) { return playerSlots.size(menu); }
        @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
            return playerSlots.isPlayerInventorySlot(menu, slot, inventory);
        }
        @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) { return slot.index >= 36; }
    }

    static void prepare(ReactorMenu menu) {
        for (var slot : menu.input.slots()) slot.setEnabled(() -> cold(menu));
        for (var slot : menu.output.slots()) slot.setEnabled(() -> cold(menu));
    }

    public static boolean cold(ReactorMenu menu) {
        return menu.tile.reactorState.get() == ReactorState.COLD;
    }

    public static void selected(ServerPlayer player, Object tile, TileReactorComponent component) {
        if (component == null || component.tryGetCore() != tile || component.getLevel() != player.level()) return;
        DesktopSessions.hasOpenSessionMatching(player, candidate -> {
            if (!(candidate instanceof ReactorMenu menu) || menu.tile != tile || menu.player != player
                    || !menu.stillValid(player)) return false;
            ((Selection) menu).siu$component(component);
            DesktopSessions.sendSessionPayload(player, menu.containerId, DraconicMachines.REACTOR_CONTROL,
                    ByteBuffer.allocate(Long.BYTES).putLong(component.getBlockPos().asLong()).array());
            return true;
        });
    }

    static void received(ReactorMenu menu, byte[] data) {
        if (data.length != Long.BYTES) return;
        var pos = BlockPos.of(ByteBuffer.wrap(data).getLong());
        var level = menu.player.level();
        if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof TileReactorComponent component)
            ((Selection) menu).siu$component(component);
    }

    public static boolean connected(ReactorMenu menu) {
        var component = ((Selection) menu).siu$component();
        return component != null && !component.isRemoved() && component.getLevel() == menu.player.level()
                && component.tryGetCore() == menu.tile && menu.stillValid(menu.player);
    }

    static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof ReactorMenu menu) || !DraconicMachines.active(context, menu) || !connected(menu)) return;
        var data = context.data();
        if (data.length != 1) return;
        var core = menu.tile;
        if (core.reactorState.get() == ReactorState.BEYOND_HOPE) return;
        int command = Byte.toUnsignedInt(data[0]);
        switch (command) {
            case 0 -> core.chargeReactor();
            case 1 -> core.activateReactor();
            case 2 -> core.shutdownReactor();
            case 3 -> { if (!cold(menu)) core.toggleFailSafe(); }
            default -> {
                var modes = TileReactorComponent.RSMode.values();
                if (cold(menu) || command - 4 >= modes.length) return;
                ((Selection) menu).siu$component().setRSMode(menu.player, modes[command - 4]);
            }
        }
        context.broadcastChanges();
    }
}
