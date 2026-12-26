package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Shared machine, equipment and Book of Lore samples for both Aether releases. */
public final class AetherFixture {
    public static final String RING = "aether:iron_ring";
    public static final String BOOK = "aether:book_of_lore";
    // The shipped English entry exceeds the first six lines in both releases.
    public static final String SAMPLE = "aether:zanite_shovel";

    private AetherFixture() {}

    /** Published recipes run on the server at normal tick speed. */
    public enum Cycle {
        ALTAR("altar", "enchanted_berry_enchanting", "aether:blue_berry", "aether:ambrosium_shard", "aether:enchanted_berry"),
        FREEZER("freezer", "packed_ice_freezing", "minecraft:ice", "aether:icestone", "minecraft:packed_ice"),
        INCUBATOR("incubator", "blue_moa_incubation", "aether:blue_moa_egg", "aether:ambrosium_torch", null);

        private final String block, recipe, input, fuel, output;

        Cycle(String machine, String recipe, String input, String fuel, String output) {
            this.block = "aether:" + machine;
            this.recipe = "aether:" + recipe;
            this.input = input;
            this.fuel = fuel;
            this.output = output;
        }

        public static Cycle machine(String id) {
            for (Cycle cycle : values()) if (cycle.block.equals(id)) return cycle;
            throw new IllegalArgumentException(id);
        }

        public int fuelCount() { return this == INCUBATOR ? 2 : 1; }
        public String grant() { return "recipe give @a " + recipe; }
        public int buttonX() { return this == INCUBATOR ? 37 : 20; }

        public void seed(ServerPlayer player, Function<String, Item> items) {
            player.getInventory().setItem(9, new ItemStack(items.apply(input)));
            player.getInventory().setItem(10, new ItemStack(items.apply(fuel), fuelCount()));
            player.inventoryMenu.broadcastFullState();
        }

        public boolean loaded(AbstractContainerMenu menu) {
            return one(menu.getSlot(0).getItem(), input);
        }

        public boolean placed(ServerPlayer player, AbstractContainerMenu menu) {
            return loaded(menu) && menu.getSlot(1).getItem().isEmpty() && menu.getCarried().isEmpty()
                && player.inventoryMenu.getCarried().isEmpty() && player.getInventory().getItem(9).isEmpty()
                && player.getInventory().getItem(10).getCount() == fuelCount();
        }

        // The same public accessors drive the native flame, arrow and incubation meter.
        // At one third the first torch is burning, at two thirds the second has taken over.
        public boolean progress(AbstractContainerMenu menu, int thirds) {
            if (!loaded(menu)) return false;
            try {
                boolean hatch = this == INCUBATOR;
                var type = menu.getClass();
                if (!(boolean)type.getMethod(hatch ? "isIncubating" : "isLit").invoke(menu)) return false;
                int value = (int)type.getMethod(hatch ? "getIncubationProgressScaled" : "getBurnProgress").invoke(menu);
                if (value < (hatch ? 18 : 8) * thirds) return false;
                ItemStack remaining = menu.getSlot(1).getItem();
                return hatch && thirds == 1 ? one(remaining, fuel) : remaining.isEmpty();
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException("Cannot read Aether machine progress at " + block, ex);
            }
        }

        public boolean finished(AbstractContainerMenu menu) {
            return menu.getSlot(0).getItem().isEmpty() && menu.getSlot(1).getItem().isEmpty()
                && (this == INCUBATOR || one(menu.getSlot(2).getItem(), output));
        }

        public boolean collected(ServerPlayer player, AbstractContainerMenu menu, BlockPos pos) {
            if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()
                    || !menu.getSlot(0).getItem().isEmpty() || !menu.getSlot(1).getItem().isEmpty()
                    || !player.getInventory().getItem(10).isEmpty()) return false;
            ItemStack result = player.getInventory().getItem(9);
            if (this != INCUBATOR) return one(result, output) && menu.getSlot(2).getItem().isEmpty()
                && player.getInventory().countItem(result.getItem()) == 1;
            var moas = player.level().getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(6),
                mob -> "aether:moa".equals(String.valueOf(BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()))));
            return result.isEmpty() && moas.size() == 1 && moas.get(0).isBaby();
        }

        private static boolean one(ItemStack stack, String id) {
            return stack.getCount() == 1 && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
        }
    }

    public static int page(Object screen) {
        try {
            var page = screen.getClass().getDeclaredField("currentPageNumber");
            page.setAccessible(true);
            return page.getInt(screen);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot inspect the open Book of Lore", ex);
        }
    }
}
