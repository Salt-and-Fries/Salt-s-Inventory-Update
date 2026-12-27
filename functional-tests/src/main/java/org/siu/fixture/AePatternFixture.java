package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Use the publisher's crystallizing recipe to test a non-item key in an ordinary ME encoder. */
public final class AePatternFixture {
    public static final String TERMINAL = "ae2:pattern_encoding_terminal";
    public static final String MENU = "ae2:patternterm";
    public static final String CRYSTAL = "mekanism:crystal_osmium";

    private AePatternFixture() {}

    public static void prepare(MinecraftServer server, ServerPlayer player, BlockPos pos, Function<String, Item> items) {
        var power = pos.south();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "setblock " + power.getX() + " " + power.getY() + " " + power.getZ() + " ae2:creative_energy_cell");
        player.getInventory().setItem(9, new ItemStack(items.apply(CRYSTAL)));
        AePartFixture.mount(server, player, pos, TERMINAL, items);
    }

    private static boolean matches(AbstractContainerMenu menu, String side, String id, long amount)
            throws ReflectiveOperationException {
        var slots = (Slot[]) menu.getClass().getMethod("getProcessing" + side + "Slots").invoke(menu);
        var type = Class.forName("appeng.api.stacks.GenericStack");
        Object first = type.getMethod("fromItemStack", ItemStack.class).invoke(null, slots[0].getItem());
        if (first == null || (long) type.getMethod("amount").invoke(first) != amount) return false;
        var key = type.getMethod("what").invoke(first);
        if (!id.equals(key.getClass().getMethod("getId").invoke(key).toString())) return false;
        for (int i = 1; i < slots.length; i++) if (slots[i].hasItem()) return false;
        return true;
    }

    public static boolean encoded(AbstractContainerMenu menu) {
        try {
            return ((Enum<?>) menu.getClass().getMethod("getMode").invoke(menu)).name().equals("PROCESSING")
                    && matches(menu, "Input", "mekanism:clean_osmium", 200)
                    && matches(menu, "Output", CRYSTAL, 1);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect processing keys on " + menu, error);
        }
    }

    public static boolean intact(ServerPlayer player, AbstractContainerMenu menu, Item crystal) {
        return encoded(menu) && player.getInventory().getItem(9).is(crystal)
                && player.getInventory().countItem(crystal) == 1 && menu.getCarried().isEmpty()
                && player.inventoryMenu.getCarried().isEmpty();
    }

    private static Object read(Object owner, String name) throws ReflectiveOperationException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException inherited) {
                // JEI 15 stores the actual button on the toggle superclass.
            }
        }
        throw new NoSuchFieldException(name);
    }

    /** JEI 15 and 19 use different controllers around the visible plus button. */
    public static int[] transferPoint(Object viewer) {
        try {
            var cards = (List<?>) read(read(viewer, "layouts"), "recipeLayoutsWithButtons");
            if (cards.size() != 1) throw new IllegalStateException("Expected one crystal recipe, got " + cards.size());
            var button = read(read(cards.get(0), "transferButton"), "button");
            var method = button.getClass().getMethod("getArea");
            method.setAccessible(true);
            Object bounds = method.invoke(button);
            int x = (int) bounds.getClass().getMethod("getX").invoke(bounds);
            int y = (int) bounds.getClass().getMethod("getY").invoke(bounds);
            return new int[] {x + 5, y + 5};
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot locate JEI transfer button", error);
        }
    }
}
