package org.siu.fixture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** One portable inventory, later accessed through its dock. Only setup writes inventory. */
public final class DankFixture {
    public static final String ITEM = "dankstorage:dank_1";
    public static final String DOCK = "dankstorage:dock";
    private static final int LOCK_KEY = 341; // Publisher's default Left Control binding.

    private DankFixture() {}

    public static void seed(ServerPlayer player) {
        player.getInventory().setItem(9, new ItemStack(Items.STONE, 64));
        player.getInventory().setItem(10, new ItemStack(Items.STONE, 33));
    }

    public static void shift(Runnable press) {
        HostedInput.modified("SHIFT", press::run);
    }

    public static void lock(Screen screen, String version) {
        try {
            CreativeInput.key(screen, LOCK_KEY, version.startsWith("1."));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot invoke Dank Storage lock binding", failure);
        }
    }

    public static boolean contains(AbstractContainerMenu menu, int amount) {
        var stack = menu.getSlot(0).getItem();
        return (amount == 0 ? stack.isEmpty() : stack.is(Items.STONE) && stack.getCount() == amount)
                && menu.getCarried().isEmpty();
    }

    public static void useDock(Minecraft mc, BlockPos pos) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
    }

    public static boolean locked(AbstractContainerMenu menu) {
        return ((ItemStack) read(menu, "getGhostItem", 0)).is(Items.STONE);
    }

    public static Object sorting(AbstractContainerMenu menu) {
        return read(menu, "getSortingType");
    }

    public static boolean auto(AbstractContainerMenu menu) {
        return (boolean) read(menu, "autoSort");
    }

    private static Object read(AbstractContainerMenu menu, String getter, int... slot) {
        try {
            var field = menu.getClass().getField("dankInventory");
            var inventory = field.get(menu);
            return slot.length == 0 ? field.getType().getMethod(getter).invoke(inventory)
                    : field.getType().getMethod(getter, int.class).invoke(inventory, slot[0]);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect Dank Storage property " + getter, failure);
        }
    }

    public static boolean persisted(ServerPlayer player, AbstractContainerMenu menu) {
        return contains(menu, 97) && locked(menu)
                && player.getInventory().getItem(9).isEmpty() && player.getInventory().getItem(10).isEmpty();
    }
}
