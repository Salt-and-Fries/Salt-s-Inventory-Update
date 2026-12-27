package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;

/** The publisher registers menus even when the world feature set forbids their blocks. */
public final class XyFixture {
    private XyFixture() {}

    public static boolean experimental(String label) {
        return label.equals("xy-engineering_table") || label.equals("xy-proto")
                || label.equals("xy-charger");
    }

    /** Both menus use slot 36 as their first input. The Charger moves a
     * full cell to its orange bank without any external power source. */
    public static final class Device {
        public final String label;
        public final int output;
        private final Item sample, invalid;
        private final boolean durable;
        private volatile ItemStack full;

        public Device(String label, String version, Function<String, Item> items) {
            this.label = label;
            boolean charger = label.equals("xy-charger");
            output = charger ? 45 : 36;
            // In 0.9.2 the basic GauntletItemNewNew lacks the module-container
            // capability. The Improved and Perfected variants still provide it.
            boolean improved = !charger && version.equals("26.1.2");
            durable = charger && version.equals("26.1.2");
            String cell = durable ? "durable_cell" : "creative_cell";
            sample = items.apply("xycraft_machines:" + (charger ? cell : improved ? "gauntlet_improved" : "gauntlet"));
            invalid = improved ? items.apply("xycraft_machines:gauntlet") : Items.DIRT;
        }

        public void stock(AbstractContainerMenu menu, Player player) {
            if (sample == null || invalid == null || sample == Items.AIR || invalid == Items.AIR
                    || !sample.isEnabled(player.level().enabledFeatures()) || !invalid.isEnabled(player.level().enabledFeatures()))
                throw new IllegalStateException("No available sample for " + label);
            var stack = new ItemStack(sample);
            if (durable) {
                // Follow DurableCellItem.addToCreativeTabs. The Creative Cell itself
                // has both the ordinary battery and infinite capability providers.
                fill(stack);
                if (!menu.getSlot(36).mayPlace(stack) || !menu.getSlot(45).mayPlace(stack))
                    throw new IllegalStateException("Charger did not recognize its own full Durable Cell");
                full = stack.copy();
            }
            player.getInventory().setItem(9, stack);
            player.getInventory().setItem(10, new ItemStack(invalid));
            menu.broadcastChanges();
            player.inventoryMenu.broadcastChanges();
        }

        private static void fill(ItemStack stack) {
            try {
                var lookup = Class.forName("tv.soaryn.xycraft.core.utils.handlers.HandlerUtil")
                        .getMethod("getEnergyHandlerFromStack", ItemStack.class);
                var handler = lookup.invoke(null, stack);
                if (handler == null) throw new IllegalStateException("Durable Cell has no energy handler");
                int capacity = (int) lookup.getReturnType().getMethod("getCapacityAsInt").invoke(handler);
                if (capacity <= 0) throw new IllegalStateException("Durable Cell has no energy capacity");
                var energy = Class.forName("tv.soaryn.xycraft.core.content.registries.CoreItemDataComponents")
                        .getField("EnergyStored").get(null);
                ItemStack.class.getMethod("set", java.util.function.Supplier.class, Object.class)
                        .invoke(stack, energy, capacity);
                int stored = (int) lookup.getReturnType().getMethod("getAmountAsInt").invoke(lookup.invoke(null, stack));
                if (stored != capacity) throw new IllegalStateException("Unexpected charge " + stored + "/" + capacity);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot create XyCraft's charged Durable Cell", error);
            }
        }

        public boolean stocked(Player player) {
            var stack = player.getInventory().getItem(9);
            return stack.is(sample) && (!durable || ItemStack.matches(full, stack)) && player.getInventory().getItem(10).is(invalid);
        }

        public enum Action {
            INVALID("invalid", 10), REJECT("reject", 36), RETURN("return", 10), TAKE("take", 9),
            LOADED("loaded", 36), SHIFT("shift", -1);

            public final String suffix;
            public final int slot;

            Action(String suffix, int slot) {
                this.suffix = suffix;
                this.slot = slot;
            }

            public boolean verify() { return this == RETURN || this == LOADED || this == SHIFT; }
        }

        public boolean matches(Action action, AbstractContainerMenu menu, Player player, int carried) {
            if (menu.slots.size() != (output == 45 ? 54 : 43)) return false;
            var inventory = player.getInventory();
            boolean rejecting = action == Action.INVALID || action == Action.REJECT;
            boolean missing = action == Action.TAKE || action == Action.LOADED;
            if (carried != (rejecting || action == Action.TAKE ? 1 : 0)
                    || inventory.countItem(sample) != (missing ? 0 : 1)
                    || inventory.countItem(invalid) != (rejecting ? 0 : 1)) return false;
            if (durable && action == Action.SHIFT) {
                boolean found = false;
                for (int i = 0; i < 36 && !found; ++i) found = ItemStack.matches(full, inventory.getItem(i));
                if (!found) return false;
            }
            for (int index = 36; index < menu.slots.size(); index++) {
                var stack = menu.getSlot(index).getItem();
                if (index == output && action == Action.LOADED) {
                    if (!stack.is(sample) || stack.getCount() != 1 || (durable && !ItemStack.matches(full, stack))) return false;
                } else if (!stack.isEmpty()) return false;
            }
            return true;
        }
    }

    /** 0.7.53 displays a standalone list with a live hover preview. */
    public enum Preview {
        ALUMINUM("xy-aluminum", 24, 0),
        COPPER("xy-copper", 96, 0),
        DOWN("xy-scrolled", 96, -8),
        UP("xy-returned", 96, 12);

        public final String label;
        public final int y, delta;

        Preview(String label, int y, int delta) {
            this.label = label;
            this.y = y;
            this.delta = delta;
        }

        public boolean matches(Object page) {
            try {
                var field = page.getClass().getDeclaredField("_context");
                field.setAccessible(true);
                var context = field.get(page);
                var recipe = context.getClass().getField("Recipe");
                recipe.setAccessible(true);
                var value = recipe.get(context);
                if (value == null) return false;
                String id = value.getClass().getMethod("id").invoke(value).toString();
                return switch (this) {
                    case ALUMINUM -> id.equals("xycraft:refinery/ore_slurry/aluminum");
                    case COPPER, UP -> id.equals("xycraft:refinery/ore_slurry/copper");
                    case DOWN -> id.startsWith("xycraft:refinery/") && !id.equals("xycraft:refinery/ore_slurry/copper");
                };
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot inspect XyCraft Proto recipe preview", error);
            }
        }
    }

    public static int mode(AbstractContainerMenu menu) {
        try {
            return ((ContainerData) menu.getClass().getField("menuData").get(menu)).get(1);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing XyCraft fabricator data", failure);
        }
    }

    public static Slot recipe(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(s -> s.x == 13 && s.y == 16
                && s.getClass().getSimpleName().equals("GhostSlot")).findFirst().orElseThrow();
    }

    public static boolean copied(AbstractContainerMenu menu) {
        var item = recipe(menu).getItem();
        return item.is(Items.IRON_INGOT) && item.getCount() == 1;
    }

    public static int modeX(String version) { return version.equals("1.20.1") ? -22 : -19; }

    public static int modeY(String version, int mode) {
        return 42 + (mode - 1) * (version.equals("1.20.1") ? 28 : 24);
    }

    public static boolean disabled(Minecraft mc, Block block) {
        return block != null && !block.defaultBlockState().isAir() && !block.isEnabled(mc.player.connection.enabledFeatures());
    }

    public static void use(Minecraft mc, BlockHitResult hit, boolean experimental) {
        var state = mc.level.getBlockState(hit.getBlockPos());
        if (disabled(mc, state.getBlock()) != experimental)
            throw new IllegalStateException("Unexpected feature set for " + state);
        var action = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        if (action.consumesAction() == experimental)
            throw new IllegalStateException("Unexpected click on " + state + " returned " + action);
    }
}
