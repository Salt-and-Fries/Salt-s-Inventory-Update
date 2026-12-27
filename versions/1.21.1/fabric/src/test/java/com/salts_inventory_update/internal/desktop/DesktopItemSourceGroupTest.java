package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopItemSources.Source;
import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class DesktopItemSourceGroupTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static Source source(int slot, Item item) {
        return new Source(slot, "held/" + slot, new ItemStack(item), stack -> stack.is(item));
    }

    @Test void onlyTheDesignatedAccessoryIsExcludedFromMenuAndProviderInference() {
        record Machine(ItemStack stack) implements DesktopNativeBlockSource {
            public BlockPos desktopSourcePosition() { return BlockPos.ZERO; }
        }
        record WithAttachment(ItemStack attached) implements DesktopNativeBlockSource {
            public BlockPos desktopSourcePosition() { return BlockPos.ZERO; }
            public boolean desktopIsAuxiliaryItem(ItemStack candidate) { return candidate == attached; }
        }
        var inventory = new Inventory(null);
        var holder = new ItemStack(Items.CLOCK);
        var other = holder.copy();
        inventory.setItem(1, holder);
        inventory.setItem(7, other);
        var machine = new Machine(holder);
        var provider = new Machine(other);
        var attached = new WithAttachment(holder);
        assertEquals(1, AutomaticContainerSources.sourceSlot(inventory, machine, provider, ItemStack.EMPTY));
        assertEquals(7, AutomaticContainerSources.sourceSlot(inventory, machine, provider, other));
        assertEquals(-1, AutomaticContainerSources.sourceSlot(inventory, attached, machine, ItemStack.EMPTY));
        assertEquals(7, AutomaticContainerSources.sourceSlot(inventory, attached, provider, ItemStack.EMPTY));
        assertEquals(1, AutomaticContainerSources.sourceSlot(inventory, attached, provider, holder));
        assertEquals(-1, AutomaticContainerSources.sourceSlot(inventory, machine, provider, holder.copy()));
    }

    @Test void bothHandsRemainProtectedForEveryLeaseAndCloseTogether() {
        var inventory = new Inventory(null);
        var slots = List.of(source(3, Items.CLOCK), source(Inventory.SLOT_OFFHAND, Items.COMPASS));
        inventory.setItem(3, new ItemStack(Items.CLOCK));
        inventory.setItem(Inventory.SLOT_OFFHAND, new ItemStack(Items.COMPASS));
        var first = DesktopItemSourceLocks.acquireSources(inventory, slots);
        var second = DesktopItemSourceLocks.acquireSources(inventory, slots);
        assertTrue(first.isValid());
        first.close();
        first.close();
        assertFalse(first.isValid());
        assertTrue(second.isValid());
        inventory.setItem(Inventory.SLOT_OFFHAND, ItemStack.EMPTY);
        assertFalse(second.isValid());
        second.close();

        // Reusing slot identities with new matchers exposes any lingering lease.
        inventory.setItem(3, new ItemStack(Items.BRICK));
        inventory.setItem(Inventory.SLOT_OFFHAND, new ItemStack(Items.COAL));
        var reopened = DesktopItemSourceLocks.acquireSources(inventory,
                List.of(source(3, Items.BRICK), source(Inventory.SLOT_OFFHAND, Items.COAL)));
        assertTrue(reopened.isValid());
        inventory.setItem(3, ItemStack.EMPTY);
        assertFalse(reopened.isValid());
        reopened.close();
    }

    @Test void invalidSecondSourceLeavesNoPartialAcquisition() {
        var inventory = new Inventory(null);
        for (int slot : List.of(0, inventory.getContainerSize())) {
            assertThrows(IllegalArgumentException.class, () -> DesktopItemSourceLocks.acquireSources(inventory,
                    List.of(source(0, Items.CLOCK), source(slot, Items.COMPASS))));
        }
        inventory.setItem(0, new ItemStack(Items.DIAMOND));
        inventory.setItem(1, new ItemStack(Items.BOOK));
        var lease = DesktopItemSourceLocks.acquireSources(inventory,
                List.of(source(0, Items.DIAMOND), source(1, Items.BOOK)));
        assertTrue(lease.isValid());
        lease.close();
    }
}
