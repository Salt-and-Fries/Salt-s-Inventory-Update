package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.support.AbstractBaseScreen;
import com.ultramega.stepcrafter.common.packet.c2s.PatternResourceSlotChangePacket;
import com.ultramega.stepcrafter.common.support.AbstractAdvancedBaseScreen;
import com.ultramega.stepcrafter.common.support.patternresource.PatternResourceSlot;
import net.minecraft.client.Minecraft;

/** Only loaded for Step screens. Crafter patterns are real items, requester filters are ghosts. */
public final class RefinedStepInput {
    private RefinedStepInput() {}

    public static boolean press(AbstractBaseScreen<?> screen, int index, int button) {
        var menu = screen.getMenu();
        if (!(menu.getSlot(index) instanceof PatternResourceSlot slot) || !slot.isActive()) return false;
        var mc = Minecraft.getInstance();
        // Requester and requester manager show the batch field and open on a plain
        // click. Crafters use Shift to edit thresholds, leaving plain item clicks to SIU.
        boolean filter = slot.isFilter();
        if (AbstractAdvancedBaseScreen.tryOpenResourceAmountScreen(
                mc, menu, mc.player.getInventory(), screen, slot, filter, !filter)) return true;
        if (!filter) return false;
        Platform.INSTANCE.sendPacketToServer(new PatternResourceSlotChangePacket(index, button == 1));
        return true;
    }
}
