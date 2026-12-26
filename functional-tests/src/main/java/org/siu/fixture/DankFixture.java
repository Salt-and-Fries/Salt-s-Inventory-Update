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

    public static int frequencyButtonX(String version) {
        return version.equals("1.20.1") ? 115 : 99;
    }

    public static boolean privateFrequency(AbstractContainerMenu menu, String version) {
        return (boolean) (version.startsWith("1.") ? read(menu, "frequencyLocked") : property(menu, "getFreqLock"));
    }

    public static boolean unavailableFrequency(AbstractContainerMenu menu, String version) {
        // TxtColor.TOO_HIGH is ChatFormatting.GOLD. 26.x includes alpha.
        int color = (int) (version.startsWith("1.")
                ? read(menu, version.equals("1.20.1") ? "textColor" : "getTextColor") : property(menu, "getTextColor"));
        return (color & 0xffffff) == 0xffaa00;
    }

    private static Object property(AbstractContainerMenu menu, String getter) {
        try {
            return menu.getClass().getMethod(getter).invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to inspect Dank Storage menu " + getter, failure);
        }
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

    /** In release 16, the live inventory and the last value handed to SavedData can differ. */
    public record Snapshot(int frequency, Object contents) {
        public static Snapshot of(AbstractContainerMenu menu) {
            return new Snapshot((int) read(menu, "frequency"), read(menu, "save"));
        }

        public void verify(net.minecraft.server.MinecraftServer server) {
            try {
                var data = Class.forName("tfar.dankstorage.DankStorage")
                        .getMethod("getData", int.class, net.minecraft.server.MinecraftServer.class)
                        .invoke(null, frequency, server);
                var storage = data.getClass().getDeclaredField("storage");
                storage.setAccessible(true);
                Object saved = storage.get(data);
                if (!contents.equals(saved)) {
                    throw new IllegalStateException("Dank " + frequency + " expected " + contents + " but saved " + saved);
                }
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Unable to inspect release 16 Dank SavedData", failure);
            }
        }
    }

    public static boolean persisted(ServerPlayer player, AbstractContainerMenu menu) {
        return contains(menu, 97) && locked(menu)
                && player.getInventory().getItem(9).isEmpty() && player.getInventory().getItem(10).isEmpty();
    }

    public static boolean returned(ItemStack stack, int destination) {
        return stack.is(Items.STONE) && stack.getCount() == (destination == 9 ? 64 : 33);
    }

    // Fabric 16 uses Slot.tryRemove directly, so all 97 stones enter the
    // cursor. The other releases extract at most one vanilla stack per click.
    public static boolean extracted(AbstractContainerMenu menu, ItemStack carried, int destination, boolean bulk) {
        var stored = menu.getSlot(0).getItem();
        if (bulk && destination == 9) {
            return stored.isEmpty() && carried.is(Items.STONE) && carried.getCount() == 97;
        }
        return returned(carried, destination) && (destination == 9 ? returned(stored, 10) : stored.isEmpty());
    }

    public static boolean deposited(AbstractContainerMenu menu, ItemStack carried, int destination, boolean bulk) {
        if (bulk && destination == 9) return menu.getSlot(0).getItem().isEmpty() && returned(carried, 10);
        return carried.isEmpty() && contains(menu, destination == 9 ? 33 : 0);
    }

    public static boolean cleared(ServerPlayer player, AbstractContainerMenu menu) {
        return contains(menu, 0) && ((ItemStack) read(menu, "getGhostItem", 0)).isEmpty()
                && returned(player.getInventory().getItem(9), 9) && returned(player.getInventory().getItem(10), 10);
    }
}
