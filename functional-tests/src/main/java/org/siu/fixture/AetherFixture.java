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
        ALTAR("aether:altar", "aether:enchanted_berry_enchanting", "aether:blue_berry", "aether:ambrosium_shard",
                "aether:enchanted_berry", 2, 20, 34),
        FREEZER("aether:freezer", "aether:packed_ice_freezing", "minecraft:ice", "aether:icestone",
                "minecraft:packed_ice", 2, 20, 34),
        INCUBATOR("aether:incubator", "aether:blue_moa_incubation", "aether:blue_moa_egg", "aether:ambrosium_torch",
                null, -1, 37, 34),
        SMOKER("aether_ii:holystone_smoker", "minecraft:cooked_beef_from_smoking", "minecraft:beef", "minecraft:coal",
                "minecraft:cooked_beef", 2, 20, 34),
        HOURGLASS("aether_ii:amber_hourglass", "aether_ii:uncraft_zanite_shears", "aether_ii:zanite_shears",
                "aether_ii:golden_amber", "aether_ii:zanite_gemstone", 3, 9, 61),
        ALTAR_II("aether_ii:altar", "aether_ii:enchanted_orange", "aether_ii:orange", "aether_ii:ambrosium_shard",
                "aether_ii:enchanted_orange", 9, 138, 90),
        PURIFIER("aether_ii:alkahest_purifier", "aether_ii:purify_irradiated_holystone", "aether_ii:irradiated_holystone",
                "aether_ii:arkenium_alkahest_canister", "aether_ii:holystone", 5, 142, 18);

        private final String block, recipe, input, fuel, output;
        public final int resultSlot, buttonX, buttonY;

        Cycle(String machine, String recipe, String input, String fuel, String output,
              int resultSlot, int buttonX, int buttonY) {
            this.block = machine;
            this.recipe = recipe;
            this.input = input;
            this.fuel = fuel;
            this.output = output;
            this.resultSlot = resultSlot;
            this.buttonX = buttonX;
            this.buttonY = buttonY;
        }

        public static Cycle find(String scenario, String id) {
            if (!scenario.equals("aether") && !scenario.equals("aetherii")) return null;
            for (Cycle cycle : values()) if (cycle.block.equals(id)) return cycle;
            return null;
        }

        public int fuelCount() { return this == INCUBATOR ? 2 : 1; }
        public String grant() { return "recipe give @a " + recipe; }

        public net.minecraft.client.gui.components.AbstractWidget recipeButton(Object book) {
            // Wearing gloves unlocks another recipe for the same gemstone. The hourglass
            // displays it first even though only the shears conversion can currently run.
            return HostRecipeBook.recipe(book, this == HOURGLASS);
        }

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
                var type = menu.getClass();
                if (block.startsWith("aether_ii:")) {
                    var method = this == SMOKER ? "getBurnProgress" : "getProcessingProgress";
                    float fraction = (float) type.getMethod(method).invoke(menu);
                    return fraction >= thirds / 3f && fraction < 1;
                }
                boolean hatch = this == INCUBATOR;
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
            return spent(menu) && (this == INCUBATOR || one(menu.getSlot(resultSlot).getItem(), output));
        }

        private boolean spent(AbstractContainerMenu menu) {
            if (!menu.getSlot(0).getItem().isEmpty()) return false;
            if (this == PURIFIER) {
                try {
                    return one(menu.getSlot(1).getItem(), "aether_ii:arkenium_canister")
                            && one(menu.getSlot(6).getItem(), "aether_ii:irradiated_dust")
                            && (int) menu.getClass().getMethod("getAlkahestLevels").invoke(menu) == 2;
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Missing purifier gauge", failure);
                }
            }
            return !menu.getSlot(1).hasItem() && (this != HOURGLASS
                    || !menu.getSlot(2).hasItem() && !menu.getSlot(4).hasItem());
        }

        public boolean collected(ServerPlayer player, AbstractContainerMenu menu, BlockPos pos) {
            if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()
                    || !spent(menu)
                    || !player.getInventory().getItem(10).isEmpty()) return false;
            ItemStack result = player.getInventory().getItem(9);
            if (this != INCUBATOR) return one(result, output) && menu.getSlot(resultSlot).getItem().isEmpty()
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
