package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import java.nio.ByteBuffer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The publisher's bar and tooltip read the capability on the client stack.
 * Leave the item tag alone so that recipes still see exactly the original NBT. */
public final class BatteryWindow extends CompactNativeTemplate<int[]> {
    private BatteryWindow() { super(view -> FieldWindows.PLATE); }

    public static void initializeClient() {
        if (!BatterySync.needed()) {
            FieldWindows.initializeClient();
            return;
        }
        for (String id : FieldMenus.IDS) NativeWindowPolish.installTemplate("mffs", id, BatteryWindow::new);
    }

    @Override public boolean supportsGhostIngredients() { return true; }

    @Override public int[] createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        return BatterySync.empty(context.model());
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, int[]> context,
                                        ResourceLocation channel, byte[] data) {
        if (!BatterySync.CHANNEL.equals(channel)) return;
        int[] values = context.state();
        if (data.length != values.length * Integer.BYTES) throw new IllegalArgumentException("Invalid MFFS slot count");
        ByteBuffer.wrap(data).asIntBuffer().get(values);
        tick(context);
    }

    // A later slot packet can replace the client stack even when the reading
    // has not changed. Keep the last snapshot bound to this one window.
    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, int[]> context) {
        if (!context.visible()) return;
        int[] values = context.state();
        for (int i = 0; i < values.length; i++) {
            int reading = values[i];
            if (reading < 0) continue;
            var storage = BatterySync.battery(context.model().getSlot(i));
            if (storage != null && reading <= storage.getMaxEnergyStored() && reading != storage.getEnergyStored()) {
                storage.setEnergy(reading);
            }
        }
    }
}

