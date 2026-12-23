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

    public static void shift(Screen screen, String version, double x, double y) {
        HostedInput.modified("SHIFT", () -> {
            screen.mouseMoved(x, y);
            if (version.startsWith("1.")) {
                for (String action : new String[]{"mouseClicked", "mouseReleased"})
                    Screen.class.getMethod(action, double.class, double.class, int.class).invoke(screen, x, y, 0);
                return;
            }
            // Modern vanilla checks modifiers carried by the mouse event, while
            // native mod controls can still query the physical Shift key.
            var info = Class.forName("net.minecraft.client.input.MouseButtonInfo");
            var type = Class.forName("net.minecraft.client.input.MouseButtonEvent");
            var button = info.getConstructor(int.class, int.class).newInstance(0, 1);
            var event = type.getConstructor(double.class, double.class, info).newInstance(x, y, button);
            Screen.class.getMethod("mouseClicked", type, boolean.class).invoke(screen, event, false);
            Screen.class.getMethod("mouseReleased", type).invoke(screen, event);
        });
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

    public static boolean persisted(ServerPlayer player, AbstractContainerMenu menu) {
        return contains(menu, 97) && locked(menu)
                && player.getInventory().getItem(9).isEmpty() && player.getInventory().getItem(10).isEmpty();
    }

    public static boolean returned(ItemStack stack, int destination) {
        return stack.is(Items.STONE) && stack.getCount() == (destination == 9 ? 64 : 33);
    }

    public static boolean cleared(ServerPlayer player, AbstractContainerMenu menu) {
        return contains(menu, 0) && ((ItemStack) read(menu, "getGhostItem", 0)).isEmpty()
                && returned(player.getInventory().getItem(9), 9) && returned(player.getInventory().getItem(10), 10);
    }
}
