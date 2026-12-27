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
    public static final String SOLIDIFIER = "mgu-xpsolidifier";
    public static final String XP_BUCKET = "mob_grinding_utils:fluid_xp_bucket";
    private static final String MOULD = "mob_grinding_utils:solid_xp_mould_baby";
    private static final String JELLY = "mob_grinding_utils:solid_xp_baby";
    public static final String BLADE = "mob_grinding_utils:saw_upgrade_sharpness";

    private GrindingFixture() {}

    public static void prepare(ServerPlayer player, String block, Function<String, Item> items) {
        player.getInventory().clearContent();
        if (block.equals("mob_grinding_utils:saw"))
            player.getInventory().setItem(9, new ItemStack(items.apply(BLADE)));
        if (block.equals("mob_grinding_utils:xpsolidifier")) {
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(items.apply(XP_BUCKET)));
            player.getInventory().setItem(9, new ItemStack(items.apply(MOULD)));
        }
        player.inventoryMenu.broadcastFullState();
    }

    private static boolean single(ItemStack stack, String item) {
        return stack.getCount() == 1 && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem())
                .toString().equals(item);
    }

    private static int fluid(AbstractContainerMenu menu) {
        try {
            var tile = menu.getClass().getField("tile").get(menu);
            var tank = tile.getClass().getField("tank");
            return (int) tank.getType().getMethod("getFluidAmount").invoke(tank.get(tile));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Fluid XP", failure);
        }
    }

    /** One full bucket, the publisher's Jelly Baby recipe and a reusable mould. */
    public static void solidify(HostedSteps steps, java.util.function.Supplier<AbstractContainerMenu> active,
                                java.util.function.IntSupplier carried, Runnable hover, Runnable playerSlot,
                                java.util.function.IntConsumer machine, java.util.function.Consumer<String> capture) {
        var game = net.minecraft.client.Minecraft.getInstance();
        steps.add("mgu-xp-gauge", hover, () -> fluid(active.get()) == 1000
                && single(game.player.getInventory().getItem(10), "minecraft:bucket"),
                () -> capture.accept("mgu-xp-gauge"), 8);
        steps.add("mgu-mould-pick", playerSlot, () -> carried.getAsInt() == 1
                && game.player.getInventory().getItem(9).isEmpty(), () -> {}, 6);
        steps.add("mgu-output-reject", () -> machine.accept(2), () -> carried.getAsInt() == 1
                && !active.get().getSlot(2).hasItem(), () -> {}, 6);
        steps.add("mgu-mould-set", () -> machine.accept(0), () -> carried.getAsInt() == 0
                && single(active.get().getSlot(0).getItem(), MOULD), () -> {}, 6);
        steps.add("mgu-jelly", () -> {}, () -> single(active.get().getSlot(2).getItem(), JELLY)
                && fluid(active.get()) == 0, () -> capture.accept("mgu-jelly"), 7);
        steps.add("mgu-jelly-pick", () -> machine.accept(2), () -> carried.getAsInt() == 1
                && !active.get().getSlot(2).hasItem(), () -> {}, 5);
        steps.add("mgu-jelly-store", playerSlot, () -> carried.getAsInt() == 0
                && converted(active.get(), game.player), () -> {}, 6);
    }

    public static boolean converted(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player player) {
        var inventory = player.getInventory();
        if (fluid(menu) != 0 || !single(menu.getSlot(0).getItem(), MOULD)
                || menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem()
                || !single(inventory.getItem(9), JELLY) || !single(inventory.getItem(10), "minecraft:bucket")) return false;
        for (int i = 0; i < 36; i++)
            if (i != 9 && i != 10 && !inventory.getItem(i).isEmpty()) return false;
        return true;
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
