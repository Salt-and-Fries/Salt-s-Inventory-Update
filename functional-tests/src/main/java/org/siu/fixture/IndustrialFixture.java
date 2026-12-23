package org.siu.fixture;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Observe real Titanium controls through the tile, independently of the host screen. */
public final class IndustrialFixture {
    public static final String CHAMBER = "industrial-dissolution_chamber";

    private IndustrialFixture() {}

    public static boolean help(String name, String version) {
        return !version.equals("1.20.1") && (name.equals("industrial-enchantment_applicator")
                || name.equals("industrial-enchantment_factory"));
    }

    public static boolean sneak(String item) {
        return item.startsWith("industrialforegoing:infinity_") && !item.equals("industrialforegoing:infinity_backpack");
    }

    public static String upgrade(String version) {
        return "industrialforegoing:speed_addon_" + (version.equals("1.20.1") ? "1" : "tier_1");
    }

    public static void seed(ServerPlayer player, Item speed) {
        player.getInventory().setItem(9, new ItemStack(speed));
        player.inventoryMenu.broadcastFullState();
    }

    public static Slot augment(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.x >= 176 && slot.y < 24).findFirst().orElseThrow();
    }

    public static boolean sides(AbstractContainerMenu menu) {
        return (boolean) read(menu, "isDisabled");
    }

    public static boolean redstone(Level level, BlockPos pos, String action) {
        var manager = read(level.getBlockEntity(pos), "getRedstoneManager");
        return ((Enum<?>) read(manager, "getAction")).name().equals(action);
    }

    public static boolean topInput(Level level, BlockPos pos, String mode) {
        var tile = level.getBlockEntity(pos);
        try {
            var input = tile.getClass().getMethod("getHandlerFromName", String.class).invoke(tile, "input");
            var modes = (Map<?, ?>) read(input, "getFacingModes");
            if (modes.size() != 6) return false;
            for (var side : modes.entrySet()) {
                String expected = ((Enum<?>) side.getKey()).name().equals("TOP") ? mode : "ENABLED";
                if (!((Enum<?>) side.getValue()).name().equals(expected)) return false;
            }
            return true;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Dissolution Chamber input settings", error);
        }
    }

    private static Object read(Object object, String method) {
        try {
            return object.getClass().getMethod(method).invoke(object);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect machine " + method, error);
        }
    }
}
