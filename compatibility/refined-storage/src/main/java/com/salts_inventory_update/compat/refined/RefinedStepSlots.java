package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.support.AbstractBaseScreen;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.ultramega.stepcrafter.common.packet.c2s.PatternResourceSlotChangePacket;
import com.ultramega.stepcrafter.common.packet.c2s.RequestMaintainableResourcesPacket;
import com.ultramega.stepcrafter.common.support.AbstractAdvancedBaseScreen;
import com.ultramega.stepcrafter.common.support.patternresource.PatternResourceSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** Only loaded for Step screens. Crafter patterns are real items, requester filters are ghosts. */
public final class RefinedStepSlots {
    private RefinedStepSlots() {}

    // Upstream asks from the client menu constructor, before there is an
    // authenticated window. Request this grid's outputs once it has an owner.
    static void requestOutputs(DesktopInputContext<?, ?> input) {
        var channel = RequestMaintainableResourcesPacket.PACKET_TYPE.id();
        if (input.model() instanceof AbstractContainerMenu menu
                && DesktopServerApi.findPayloadHandler(menu.getType(), channel) != null) {
            input.sendPayload(channel, new RequestMaintainableResourcesPacket(), RequestMaintainableResourcesPacket.STREAM_CODEC);
        }
    }

    public static void overlay(DesktopRenderContext<?, ?> context, Slot slot, int x, int y) {
        if (slot instanceof PatternResourceSlot pattern) {
            AbstractAdvancedBaseScreen.drawSlotMinMax(context.nativeGraphics(), context.minecraft().font,
                    pattern, x - slot.x, y - slot.y, pattern.isFilter());
        }
    }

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
