package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Exercise the publisher's actual decoration inputs and compare both menu implementations. */
public final class DecorationFixture {
    public static final String BARREL = "sophisticatedstorage:barrel";
    public static final String PLACED = "sophisticated-placed";
    public static final String LIMITED = "sophisticated-limited";
    public static final String LIMITED_BLOCK = "sophisticatedstorage:limited_barrel_2";
    public static final int MATERIAL_COUNT = 16;
    private DecorationFixture() {}

    // The front of a limited barrel deposits items. Use its top to open the menu.
    public static BlockHitResult top(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
    }

    public static void seed(ServerPlayer player, Item barrel) {
        player.getInventory().setItem(9, new ItemStack(barrel));
        player.getInventory().setItem(10, new ItemStack(Items.COBBLESTONE, MATERIAL_COUNT));
        player.inventoryMenu.broadcastChanges();
    }

    private static Slot slot(AbstractContainerMenu menu, String name) {
        try {
            return (Slot) menu.getClass().getMethod(name).invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Decoration menu missing " + name, e);
        }
    }

    public static Slot storage(AbstractContainerMenu menu) { return slot(menu, "getStorageSlot"); }
    public static Slot result(AbstractContainerMenu menu) { return slot(menu, "getResultSlot"); }

    public static boolean pickerOpen(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField("colorPicker");
            field.setAccessible(true);
            return field.get(screen) != null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Decoration screen missing color picker", e);
        }
    }

    public static int color(AbstractContainerMenu menu) {
        try {
            return (int) menu.getClass().getMethod("getMainColor").invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Decoration menu missing tint state", e);
        }
    }

    public static boolean inherited(AbstractContainerMenu menu) {
        try {
            return (boolean) menu.getClass().getMethod("isSlotMaterialInherited", int.class).invoke(menu, 1);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read first vertical inheritance control", e);
        }
    }

    public static boolean consumed(AbstractContainerMenu menu) {
        var material = menu.getSlot(0).getItem();
        return !storage(menu).hasItem() && !result(menu).hasItem() && material.is(Items.COBBLESTONE)
                && material.getCount() > 0 && material.getCount() < MATERIAL_COUNT;
    }
}
