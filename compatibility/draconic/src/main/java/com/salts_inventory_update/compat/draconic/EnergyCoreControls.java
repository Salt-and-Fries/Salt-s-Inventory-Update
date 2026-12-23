package com.salts_inventory_update.compat.draconic;

import com.brandon3055.brandonscore.lib.datamanager.IManagedData;
import com.brandon3055.brandonscore.lib.datamanager.ManagedBool;
import com.brandon3055.brandonscore.lib.datamanager.ManagedInt;
import com.brandon3055.draconicevolution.blocks.tileentity.TileEnergyCore;
import com.brandon3055.draconicevolution.inventory.EnergyCoreMenu;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/** Only the Energy Core's actual controls, subject to the same enablement and
 * text limits as its provider. Dedicated servers never load the GUI class. */
final class EnergyCoreControls {
    private static final BigDecimal MAX_TARGET = new BigDecimal("9999e9999");

    private EnergyCoreControls() {}

    static boolean allowed(EnergyCoreMenu menu, IManagedData field) {
        var core = menu.tile;
        if (field == core.tier || field == core.buildGuide) return !core.active.get();
        if (field == core.legacyRender) return true;
        if (field == core.energyTarget) return core.energy.isUnlimited();
        if (field == core.customColour) return !core.legacyRender.get();
        return !core.legacyRender.get() && core.customColour.get()
                && (field == core.frameColour || field == core.innerColour || field == core.effectColour);
    }

    static boolean apply(EnergyCoreMenu menu, IManagedData field, byte[] data) {
        if (field == menu.tile.energyTarget) {
            String text = new String(data, 1, data.length - 1, StandardCharsets.UTF_8);
            if (!validTarget(text)) return false;
            menu.tile.energyTarget.set(text);
        } else if (field instanceof ManagedInt colour && data.length == 5) {
            colour.set(ByteBuffer.wrap(data).getInt(1));
        } else if (field == menu.tile.tier && data.length == 2) {
            int tier = data[1];
            if (tier < 1 || tier > TileEnergyCore.MAX_TIER || Math.abs(tier - menu.tile.tier.get()) != 1)
                return false;
            menu.tile.tier.set(tier);
        } else if (field instanceof ManagedBool toggle && data.length == 2 && (data[1] == 0 || data[1] == 1)) {
            toggle.set(data[1] != 0);
        } else return false;
        return true;
    }

    static boolean validTarget(String text) {
        if (text.length() > 64) return false;
        // The original field permits empty and trailing-exponent editing states.
        String numeric = text.isEmpty() || text.endsWith("E") || text.endsWith("e") ? text + "0" : text;
        try {
            var target = new BigDecimal(numeric);
            return target.signum() >= 0 && target.compareTo(MAX_TARGET) <= 0;
        } catch (NumberFormatException invalid) {
            return false;
        }
    }
}
