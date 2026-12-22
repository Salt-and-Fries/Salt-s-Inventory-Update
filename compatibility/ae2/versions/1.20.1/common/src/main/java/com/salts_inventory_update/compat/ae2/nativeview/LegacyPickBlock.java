package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.api.stacks.GenericStack;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.me.common.RepoSlot;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.Slot;

/** Adapts desktop pick-block dispatch to AE2 15's native mouse-only handlers. */
public final class LegacyPickBlock {
    private LegacyPickBlock() { }

    /** ExpandedAE 1.4 uses optional injections in both pick handlers. A hosted
     * mouse pick can reach AE2's amount editor without either taking ownership.
     * Give the addon's own name editor first refusal on this exact gesture.
     * Its helper checks the slot, stack type and amount eligibility, and keeps
     * the native SET_FILTER callback and return navigation intact. */
    static boolean namePattern(Object screen, double x, double y, int button) {
        if (!(screen instanceof PatternEncodingTermScreen<?> encoder)
                || !Minecraft.getInstance().options.keyPickItem.matchesMouse(button)
                || !DesktopEnvironment.isModLoaded("expandedae")) return false;
        try {
            var keys = Class.forName("lu.kolja.expandedae.api.misc.KeybindUtil");
            if (!(boolean) keys.getMethod("isCtrlDown").invoke(null)) return false;
            var slot = encoder.desktopSlotAt(x, y);
            if (slot == null) return false;
            var open = PatternEncodingTermScreen.class.getDeclaredMethod("eae$tryOpenNameScreen", Slot.class);
            open.setAccessible(true);
            return (boolean) open.invoke(encoder, slot);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open ExpandedAE's pattern name editor", failure);
        }
    }

    public static boolean storage(MEStorageScreen<?> screen, Slot slot) {
        return slot instanceof RepoSlot repo && repo.isCraftable()
                && LegacyPickScope.invoke(screen, slot, screen.getGuiLeft() + slot.x + 8, screen.getGuiTop() + slot.y + 8);
    }

    public static boolean pattern(PatternEncodingTermScreen<?> screen, Slot slot) {
        if (slot != null && screen.getMenu().canModifyAmountForSlot(slot)
                && GenericStack.fromItemStack(slot.getItem()) != null)
            return LegacyPickScope.invoke(screen, slot, screen.getGuiLeft() + slot.x + 8, screen.getGuiTop() + slot.y + 8);
        return storage(screen, slot);
    }
}
