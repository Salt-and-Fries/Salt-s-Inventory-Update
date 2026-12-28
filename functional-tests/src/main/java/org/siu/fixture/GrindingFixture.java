package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Matching original and hosted clicks on real Mob Grinding Utils block entities. */
public final class GrindingFixture {
    private static final String JELLY = "mob_grinding_utils:solid_xp_baby";
    public static final String HOPPER = "mgu-absorption_hopper";
    public static final String SPAWNER = "mgu-entity_spawner";
    private static final List<String> SPAWNER_INPUTS = List.of("minecraft:cow_spawn_egg", JELLY,
            "mob_grinding_utils:spawner_upgrade_width", "mob_grinding_utils:spawner_upgrade_height",
            "mob_grinding_utils:xp_solidifier_upgrade");
    public static final String SAW = "mgu-saw";
    public static final String SOLIDIFIER = "mgu-xpsolidifier";
    public static final String XP_BUCKET = "mob_grinding_utils:fluid_xp_bucket";
    private static final String MOULD = "mob_grinding_utils:solid_xp_mould_baby";
    public static final String BLADE = "mob_grinding_utils:saw_upgrade_sharpness";

    private GrindingFixture() {}

    public static void prepare(ServerPlayer player, String block, Function<String, Item> items) {
        player.getInventory().clearContent();
        if (block.equals("mob_grinding_utils:entity_spawner"))
            for (int i = 0; i < SPAWNER_INPUTS.size(); i++)
                player.getInventory().setItem(9 + i, new ItemStack(items.apply(SPAWNER_INPUTS.get(i))));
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

    public static void stock(HostedSteps steps, java.util.function.Supplier<AbstractContainerMenu> menu,
                             java.util.function.IntSupplier carried, java.util.function.IntConsumer inventory,
                             java.util.function.IntConsumer machine) {
        for (int i = 0; i < SPAWNER_INPUTS.size(); i++) {
            int slot = i;
            steps.add("mgu-stock-pick-" + i, () -> inventory.accept(9 + slot), () -> carried.getAsInt() == 1,
                    () -> {}, 5);
            if (slot == 1) {
                steps.add("mgu-reject-baby", () -> machine.accept(2), () -> carried.getAsInt() == 1
                        && !menu.get().getSlot(2).hasItem(), () -> {}, 5);
            }
            steps.add("mgu-stock-place-" + i, () -> machine.accept(slot), () -> carried.getAsInt() == 0
                    && single(menu.get().getSlot(slot).getItem(), SPAWNER_INPUTS.get(slot)), () -> {}, 5);
        }
    }

    public static boolean stocked(AbstractContainerMenu menu, Player player) {
        for (int i = 0; i < SPAWNER_INPUTS.size(); i++) {
            if (!single(menu.getSlot(i).getItem(), SPAWNER_INPUTS.get(i))
                    || !player.getInventory().getItem(9 + i).isEmpty()) return false;
        }
        return menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    /** Observe actual absorption while the outlet is disabled, then export through the Down control. */
    public static final class Hopper {
        private BlockState previous;
        private ItemEntity sample;

        private static BlockEntity hopper(AbstractContainerMenu menu) {
            try {
                return (BlockEntity) menu.getClass().getField("hopper").get(menu);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot locate absorption hopper", failure);
            }
        }

        public void drop(AbstractContainerMenu menu) {
            var tile = hopper(menu);
            var level = tile.getLevel();
            var pos = tile.getBlockPos();
            if (level.getBlockEntity(pos.below()) != null)
                throw new IllegalStateException("Occupied test outlet");
            previous = level.getBlockState(pos.below());
            level.setBlockAndUpdate(pos.below(), Blocks.BARREL.defaultBlockState());
            sample = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 1.25, pos.getZ() + 0.5,
                    new ItemStack(Items.DIRT, 3));
            sample.setDeltaMovement(Vec3.ZERO);
            sample.setNoGravity(true);
            sample.setPickUpDelay(2000);
            if (!level.addFreshEntity(sample)) throw new IllegalStateException("Cannot place absorption sample");
        }

        public boolean contains(AbstractContainerMenu menu, int expected) {
            int count = 0;
            for (int i = 0; i <= 16; i++) {
                var stack = menu.getSlot(i).getItem();
                if (stack.isEmpty()) continue;
                if (i == 0 || !stack.is(Items.DIRT)) return false;
                count += stack.getCount();
            }
            return count == expected;
        }

        public boolean exported(AbstractContainerMenu menu, Player player) {
            var tile = hopper(menu);
            var level = tile.getLevel();
            var outlet = tile.getBlockPos().below();
            if (!(level.getBlockEntity(outlet) instanceof Container barrel) || !sample.isRemoved()
                    || !contains(menu, 0) || barrel.countItem(Items.DIRT) != 3
                    || player.getInventory().countItem(Items.DIRT) != 0) return false;
            barrel.clearContent();
            level.setBlockAndUpdate(outlet, previous);
            return true;
        }
    }

    /** Recover the blade before breaking the masher so the next hopper only sees its own sample. */
    public static void removeBlade(HostedSteps steps, Runnable take, Runnable store,
                                   java.util.function.Supplier<ItemStack> cursor,
                                   java.util.function.BooleanSupplier restored, Runnable verify) {
        steps.add("mgu-blade-take", take, () -> cursor.get().getCount() == 1, () -> {}, 5);
        steps.add("mgu-blade-store", store, () -> cursor.get().isEmpty() && restored.getAsBoolean(), verify, 6);
    }

    public static boolean bladeRestored(AbstractContainerMenu menu, Player player, Item upgrade) {
        var inventory = player.getInventory();
        return !menu.getSlot(0).hasItem() && inventory.getItem(9).is(upgrade) && inventory.countItem(upgrade) == 1;
    }

    public static boolean upgraded(AbstractContainerMenu menu, Item upgrade) {
        var stack = menu.getSlot(0).getItem();
        return stack.is(upgrade) && stack.getCount() == 1;
    }

    public static List<Control> controls(String label) {
        return switch (label) {
            case "mgu-fan" -> List.of(new Control("area", 88, 50, "fan", "showRenderBox", "true"));
            case HOPPER -> List.of(
                    new Control("down", 23, 25, "hopper", "status", "STATUS_OUTPUT_ITEM"),
                    new Control("up", 233, 33, "hopper", "offsetY", "1"),
                    new Control("area", 207, 121, "hopper", "showRenderBox", "true"));
            case SPAWNER -> List.of(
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
