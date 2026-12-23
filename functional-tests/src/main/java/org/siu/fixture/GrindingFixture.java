package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Matching original and hosted clicks on real Mob Grinding Utils block entities. */
public final class GrindingFixture {
    public static final String SAW = "mgu-saw";
    public static final String BLADE = "mob_grinding_utils:saw_upgrade_sharpness";

    private GrindingFixture() {}

    public static void prepare(ServerPlayer player, String block, Function<String, Item> items) {
        player.getInventory().clearContent();
        if (block.equals("mob_grinding_utils:saw"))
            player.getInventory().setItem(9, new ItemStack(items.apply(BLADE)));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean upgraded(AbstractContainerMenu menu, Item upgrade) {
        var stack = menu.getSlot(0).getItem();
        return stack.is(upgrade) && stack.getCount() == 1;
    }

    public static List<Control> controls(String label) {
        return switch (label) {
            case "mgu-fan" -> List.of(new Control("area", 88, 50, "fan", "showRenderBox", "true"));
            case "mgu-absorption_hopper" -> List.of(
                    new Control("down", 23, 25, "hopper", "status", "STATUS_OUTPUT_ITEM"),
                    new Control("up", 233, 33, "hopper", "offsetY", "1"),
                    new Control("area", 207, 121, "hopper", "showRenderBox", "true"));
            case "mgu-entity_spawner" -> List.of(
                    new Control("up", 161, 33, "tile", "offsetY", "1"),
                    new Control("area", 135, 121, "tile", "showRenderBox", "true"));
            case "mgu-xpsolidifier" -> List.of(
                    new Control("push", 79, 80, "tile", "outputDirection", "NORTH"),
                    new Control("power", 158, 16, "tile", "isOn", "true"));
            default -> List.of();
        };
    }

    public record Control(String name, int x, int y, String field, String property, String expected) {
        public boolean changed(AbstractContainerMenu menu) {
            try {
                var machine = menu.getClass().getField(field).get(menu);
                Object value = machine.getClass().getField(property).get(machine);
                if (value instanceof Object[] values) value = values[0];
                return expected.equals(value instanceof Enum<?> state ? state.name() : String.valueOf(value));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing machine control " + property, failure);
            }
        }
    }
}
