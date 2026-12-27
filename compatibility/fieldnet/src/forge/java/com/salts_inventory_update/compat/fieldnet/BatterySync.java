package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.ResourceIds;
import dev.su5ed.mffs.item.BatteryItem;
import dev.su5ed.mffs.menu.FortronMenu;
import dev.su5ed.mffs.util.CustomEnergyStorage;
import dev.su5ed.mffs.util.inventory.SlotInventoryFilter;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fml.ModList;

/** MFFS keeps the battery's charge in ForgeCaps, outside the shared item tag.
 * Send readings only for this authenticated menu, never an editable item. */
final class BatterySync implements DesktopServerWindowHandler<AbstractContainerMenu, int[]> {
    static final ResourceLocation CHANNEL = ResourceIds.of("salts_inventory_compat", "mffs/batteries");

    static boolean needed() {
        return ModList.get().getModContainerById("mffs").orElseThrow()
                .getModInfo().getVersion().toString().equals("5.1.29");
    }

    static CustomEnergyStorage battery(Slot slot) {
        if (slot instanceof SlotInventoryFilter) return null;
        var stack = slot.getItem();
        if (stack.getCount() != 1 || !(stack.getItem() instanceof BatteryItem)) return null;
        return stack.getCapability(ForgeCapabilities.ENERGY).resolve().orElse(null)
                instanceof CustomEnergyStorage storage ? storage : null;
    }

    static int[] empty(AbstractContainerMenu menu) {
        int[] values = new int[menu.slots.size()];
        Arrays.fill(values, -1);
        return values;
    }

    @Override public boolean usesNativeOpening() { return true; }

    @Override public int[] createState(DesktopServerSessionContext<AbstractContainerMenu, int[]> context) {
        return empty(context.menu());
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, int[]> context) {
        if (!context.visible() || !(context.menu() instanceof FortronMenu<?> menu) || !menu.stillValid(context.player())) return;
        int[] values = context.state();
        boolean changed = false;
        for (int i = 0; i < values.length; i++) {
            var storage = battery(menu.getSlot(i));
            int reading = storage == null ? -1 : storage.getEnergyStored();
            if (reading == values[i]) continue;
            values[i] = reading;
            changed = true;
        }
        if (changed) {
            var bytes = ByteBuffer.allocate(values.length * Integer.BYTES);
            bytes.asIntBuffer().put(values);
            context.sendToClient(CHANNEL, bytes.array());
        }
    }
}

