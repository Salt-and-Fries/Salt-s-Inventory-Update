package org.siu.fixture;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Use the same publisher paths for the placed machines and held items in both packs. */
public final class DireFixture {
    public static final String MOD = "justdirethings:";
    public static final String TOOL = MOD + "ferricore_pickaxe";
    public static final List<String> BLOCKS = List.of("blockbreakert1", "blockbreakert2", "blockplacert1", "blockplacert2",
            "blockswappert1", "blockswappert2", "clickert1", "clickert2", "droppert1", "droppert2", "energytransmitter",
            "experienceholder", "fluidcollectort1", "fluidcollectort2", "fluidplacert1", "fluidplacert2", "generatort1",
            "generatorfluidt1", "inventory_holder", "itemcollector", "paradoxmachine", "playeraccessor", "sensort1", "sensort2");

    public static final String SENSOR = "dire-sensort2";
    public static final String HOLDER = "dire-inventoryholder";
    public static final String BREAKER = "dire-blockbreakert2";

    private DireFixture() {}

    public static boolean needsStack(String name) {
        return SENSOR.equals(name) || HOLDER.equals(name);
    }

    public static void seed(Player player) {
        player.getInventory().setItem(9, new ItemStack(Items.OAK_STAIRS, 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean stairs(ItemStack stack, int count) {
        return stack.is(Items.OAK_STAIRS) && stack.getCount() == count;
    }

    public static boolean sent(AbstractContainerMenu menu, Player player, boolean sent) {
        var first = menu.getSlot(0).getItem();
        var original = player.getInventory().getItem(9);
        return sent ? stairs(first, 3) && original.isEmpty() : stairs(original, 3) && first.isEmpty();
    }

    public static boolean sensor(AbstractContainerMenu menu, Player player) {
        return stairs(menu.getSlot(0).getItem(), 1) && stairs(player.getInventory().getItem(9), 3);
    }

    public static boolean state(Object screen, String name, Object value) {
        for (var type = (Class<?>) screen.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return value.equals(field.get(screen));
            } catch (NoSuchFieldException inherited) {
                // The direction toggle is declared on BaseMachineScreen.
            } catch (IllegalAccessException inaccessible) {
                throw new IllegalStateException("Cannot inspect " + name, inaccessible);
            }
        }
        throw new IllegalStateException("Missing Just Dire Things control " + name);
    }

    public static boolean breaker(AbstractContainerMenu menu) {
        try {
            var machine = menu.getClass().getField("baseMachineBE").get(menu);
            return machine.getClass().getField("sneaking").getBoolean(machine)
                    && ((Number) machine.getClass().getMethod("getDirection").invoke(machine)).intValue() == 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Just Dire Things breaker control", failure);
        }
    }

    public static String menu(String label) {
        var key = label.substring("dire-".length());
        return MOD + switch (key) {
            case "itemcollector" -> "item_collector_container";
            case "fuelcanister", "pocketgenerator" -> key;
            case "toolsetting" -> "tool_settings";
            default -> key + "_container";
        };
    }
}
