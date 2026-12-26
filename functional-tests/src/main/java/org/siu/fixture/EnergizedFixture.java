package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Both hosted clients click the same native controls and read the resulting menu state. */
public final class EnergizedFixture {
    private EnergizedFixture() {}

    public static final String TELEPORTER = "energizedpower:inventory_teleporter";
    public static final String BOOK = "energizedpower:energized_power_book";
    public static final String READER = "me.jddev0.ep.screen.EnergizedPowerBookScreen";

    public static boolean page(Object screen, int index) {
        if (screen == null || !screen.getClass().getName().equals(READER)) return false;
        try {
            return field(screen, "currentPage").equals(index);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read EP guide page", error);
        }
    }

    public static void turn(Object screen, boolean forward, java.util.function.BiConsumer<Integer, Integer> click) {
        try {
            var button = (net.minecraft.client.gui.components.AbstractWidget) field(screen,
                    forward ? "forwardButton" : "backButton");
            click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot find EP guide page control", error);
        }
    }

    public static boolean lectern(Level level, BlockPos pos, boolean loaded) {
        var state = level.getBlockState(pos);
        return state.is(net.minecraft.world.level.block.Blocks.LECTERN)
                && state.getValue(net.minecraft.world.level.block.LecternBlock.HAS_BOOK) == loaded;
    }

    public static void takeBook(net.minecraft.client.gui.screens.Screen screen, String version) {
        var label = net.minecraft.network.chat.Component.translatable("lectern.take_book").getString();
        var button = screen.children().stream().filter(net.minecraft.client.gui.components.AbstractWidget.class::isInstance)
                .map(net.minecraft.client.gui.components.AbstractWidget.class::cast)
                .filter(widget -> widget.active && widget.visible && label.equals(widget.getMessage().getString()))
                .findFirst().orElseThrow();
        HostedInput.click(screen, version, button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    public static boolean taken(ServerPlayer player, ServerLevel level, BlockPos pos, Item book) {
        return lectern(level, pos, false)
                && level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.LecternBlockEntity stand
                && stand.getBook().isEmpty() && player.getInventory().countItem(book) == 1
                && player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
    }

    /** Charge a real empty machine. All item changes go through the regular screen. */
    public static void charge(ServerPlayer player, AbstractContainerMenu menu) {
        try {
            var block = menu.getClass().getMethod("getBlockEntity").invoke(menu);
            var capacity = block.getClass().getMethod("getCapacity");
            // EP exposes long Energy on Fabric, int FE on Forge/NeoForge.
            block.getClass().getMethod("setEnergy", capacity.getReturnType()).invoke(block, capacity.invoke(block));
            player.getInventory().setItem(9, new ItemStack(Items.COBBLESTONE, 2));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot supply a charged furnace", failure);
        }
    }

    public static boolean smelting(AbstractContainerMenu menu) {
        try {
            return (boolean) menu.getClass().getMethod("isCrafting").invoke(menu)
                    && (int) menu.getClass().getMethod("getScaledProgressArrowSize").invoke(menu) > 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read furnace progress", failure);
        }
    }

    public static boolean smelted(AbstractContainerMenu menu) {
        return !menu.getSlot(36).hasItem() && menu.getSlot(37).getItem().is(Items.STONE)
                && menu.getSlot(37).getItem().getCount() == 2;
    }

    public static boolean consumed(ServerPlayer player, AbstractContainerMenu menu) {
        try {
            var block = menu.getClass().getMethod("getBlockEntity").invoke(menu);
            long now = ((Number) block.getClass().getMethod("getEnergy").invoke(block)).longValue();
            long full = ((Number) block.getClass().getMethod("getCapacity").invoke(block)).longValue();
            return now >= 0 && now < full && smelted(menu) && player.getInventory().getItem(9).isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read furnace energy", failure);
        }
    }

    public static boolean collected(ServerPlayer player, AbstractContainerMenu menu) {
        var stack = player.getInventory().getItem(9);
        return !menu.getSlot(36).hasItem() && !menu.getSlot(37).hasItem()
                && stack.is(Items.STONE) && stack.getCount() == 2;
    }

    // The publisher's 1.21.1 line is newer than its 1.21.11 port.
    public static boolean version3(String minecraft) {
        return !minecraft.equals("1.20.1") && !minecraft.equals("1.21.11");
    }

    public static String insert(String device) {
        return switch (device) {
            case TELEPORTER -> "energizedpower:teleporter_matrix";
            case "energizedpower:inventory_charger" -> "energizedpower:battery_1";
            default -> throw new IllegalArgumentException(device);
        };
    }

    public enum Cart {
        BASIC("minecart_battery_box", "MinecartBatteryBox"),
        ADVANCED("minecart_advanced_battery_box", "MinecartAdvancedBatteryBox"),
        ELITE("minecart_elite_battery_box", "MinecartEliteBatteryBox");

        public static List<Cart> routes(String minecraft) {
            return version3(minecraft) ? List.of(values()) : List.of(BASIC, ADVANCED);
        }

        public final String menu, label;
        private final String type;
        Cart(String key, String type) {
            this.menu = "energizedpower:" + key;
            this.label = "energy-" + key;
            this.type = type;
        }

        public int place(ServerLevel level, ServerPlayer player, BlockPos origin) {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.inventoryMenu.broadcastFullState();
            try {
                var point = origin.north();
                var cart = (Entity) Class.forName("me.jddev0.ep.entity." + type)
                        .getConstructor(Level.class, double.class, double.class, double.class)
                        .newInstance(level, point.getX() + 0.5, point.getY() + 0.05, point.getZ() + 0.5);
                if (!level.addFreshEntity(cart)) throw new IllegalStateException("Cannot place " + menu);
                return cart.getId();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot create " + menu, error);
            }
        }
    }

    /** The energized fixture adds one competing recipe. Native selection order
     * can vary, so prove that both different four-plank outputs are reachable. */
    public static final class Crafter {
        private Item initial;

        public static Slot input(AbstractContainerMenu menu) { return slot(menu, "PatternSlot"); }

        private static Slot slot(AbstractContainerMenu menu, String parent) {
            return menu.slots.stream().filter(s -> s.isActive()
                    && s.getClass().getSuperclass().getSimpleName().equals(parent)).findFirst().orElseThrow();
        }

        public static boolean log(ItemStack stack) {
            return stack.is(Items.OAK_LOG) && stack.getCount() == 1;
        }

        public static int patterns(String machine) {
            return switch (machine) {
                case "energy-advanced_auto_crafter" -> 3;
                case "energy-elite_auto_crafter" -> 7;
                case "energy-auto_crafter" -> 1;
                default -> throw new IllegalArgumentException(machine);
            };
        }

        public static boolean selected(AbstractContainerMenu menu, int index) {
            try {
                if (!menu.getClass().getMethod("getRecipeIndex").invoke(menu).equals(index)) return false;
                var result = slot(menu, "PatternResultSlot").getItem();
                if (index != 0) return input(menu).getItem().isEmpty() && result.isEmpty();
                return log(input(menu).getItem()) && planks(result);
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read active EP pattern", error);
            }
        }

        // Server screen getters keep their initial value. Read the selected
        // worker on the actual block, and both sets of backing containers.
        public static boolean transferred(AbstractContainerMenu menu, int patterns) {
            if (patterns == 1) return emeraldPattern(menu);
            try {
                var block = menu.getClass().getMethod("getBlockEntity").invoke(menu);
                if (!block.getClass().getMethod("getCurrentRecipeIndex").invoke(block).equals(1)) return false;
                var grids = (Container[]) field(menu, "patternSlots");
                var results = (Container[]) field(menu, "patternResultSlots");
                if (grids.length != patterns || results.length != patterns || !log(grids[0].getItem(0))
                        || !planks(results[0].getItem(0)) || !results[1].getItem(0).is(Items.EMERALD_BLOCK)
                        || results[1].getItem(0).getCount() != 1) return false;
                for (int i = 0; i < 9; i++) {
                    if (i != 0 && !grids[0].getItem(i).isEmpty()) return false;
                    var ghost = grids[1].getItem(i);
                    if (!ghost.is(Items.EMERALD) || ghost.getCount() != 1) return false;
                }
                return true;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read EP server patterns", error);
            }
        }

        public static boolean emeraldPattern(AbstractContainerMenu menu) {
            var result = slot(menu, "PatternResultSlot").getItem();
            if (!result.is(Items.EMERALD_BLOCK) || result.getCount() != 1) return false;
            int cells = 0;
            for (var slot : menu.slots) {
                if (!slot.isActive() || !slot.getClass().getSuperclass().getSimpleName().equals("PatternSlot")) continue;
                if (!slot.getItem().is(Items.EMERALD) || slot.getItem().getCount() != 1) return false;
                cells++;
            }
            return cells == 9;
        }

        private static boolean planks(ItemStack stack) {
            return stack.getCount() == 4 && (stack.is(Items.OAK_PLANKS) || stack.is(Items.SPRUCE_PLANKS));
        }

        public boolean matches(AbstractContainerMenu menu, boolean cycled) {
            if (!log(input(menu).getItem())) return false;
            var result = slot(menu, "PatternResultSlot").getItem();
            if (!planks(result)) return false;
            if (initial == null && !cycled) initial = result.getItem();
            return (result.getItem() != initial) == cycled;
        }
    }

    public enum Reservoir {
        CREATIVE("energy-creative_fluid_tank", "energy-creative", Items.WATER_BUCKET, new Meter(0, 1)),
        TANK("energy-fluid_tank_small", "energy", Items.WATER_BUCKET, new Meter(0, 1)),
        PUMP("energy-advanced_fluid_pump", "energy-pump", Items.WATER_BUCKET,
                new Meter(0, 4), new Meter(1, 4), new Meter(2, 4), new Meter(3, 4)),
        WATER("energy-stone_solidifier", "energy-solidifier-water", Items.WATER_BUCKET, new Meter(0, 2)),
        LAVA("energy-stone_solidifier", "energy-solidifier-lava", Items.LAVA_BUCKET, new Meter(1, 2));

        public final String machine, prefix;
        public final Item bucket;
        public final List<Meter> meters;

        Reservoir(String machine, String prefix, Item bucket, Meter... meters) {
            this.machine = machine;
            this.prefix = prefix;
            this.bucket = bucket;
            this.meters = List.of(meters);
        }

        public boolean active(String label, String minecraft) {
            return machine.equals(label) && (this == CREATIVE || version3(minecraft));
        }

        public boolean fullBucket(ItemStack stack) {
            return stack.getCount() == 1 && stack.is(bucket);
        }

        public boolean initiallyEmpty(AbstractContainerMenu menu) {
            // Fabric's infinite store keeps Long.MAX_VALUE droplets even for a blank variant.
            var first = meters.get(0);
            return this == CREATIVE ? matches(menu, first, false, menu.getCarried()) : first.matches(menu, 0);
        }

        public String label(Meter meter, boolean fill) {
            if (this == CREATIVE) return fill ? "energy-control-select-water" : "energy-control-clear-water";
            return meter.label(fill);
        }

        public boolean matches(AbstractContainerMenu menu, Meter meter, boolean fill, ItemStack cursor) {
            if (this != CREATIVE) {
                return (fill ? cursor.getCount() == 1 && cursor.is(Items.BUCKET) : fullBucket(cursor))
                        && meter.matches(menu, fill ? 1000 : 0);
            }
            // The creative gauge copies the fluid type. An empty hand clears it.
            if (!(fill ? fullBucket(cursor) : cursor.isEmpty())) return false;
            try {
                var fluid = menu.getClass().getMethod("getFluid", int.class).invoke(menu, 0);
                boolean empty = (boolean) fluid.getClass().getMethod("isEmpty").invoke(fluid);
                return fill ? !empty && fluid.getClass().getMethod("getFluid").invoke(fluid)
                        == net.minecraft.world.level.material.Fluids.WATER : empty;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read EP creative fluid selection", error);
            }
        }
    }

    public record Meter(int tank, int tanks) {

        public String label(boolean fill) {
            String machine = tanks == 1 ? "" : (tanks == 2 ? "solidifier-" : "pump-") + tank + "-";
            return "energy-control-" + machine + (fill ? "fill" : "drain");
        }

        public int originalX() { return tanks == 1 ? 88 : tanks == 2 ? 52 + 108 * tank : 214 + 18 * (tank % 2); }
        public int originalY() { return 43 + 54 * (tank / 2); }

        /** Only the selected tank may change, even when several contain the same fluid. */
        public boolean matches(AbstractContainerMenu menu, int millibuckets) {
            try {
                var getter = menu.getClass().getMethod("getFluid", int.class);
                // EP wraps Fabric droplets and exposes the same mB value as NeoForge.
                var stackType = getter.getReturnType();
                var amountGetter = stackType.getMethod(stackType.getName().equals("me.jddev0.ep.fluid.FluidStack")
                        ? "getMilliBucketsAmount" : "getAmount");
                for (int i = 0; i < tanks; i++) {
                    var fluid = getter.invoke(menu, i);
                    var amount = (Number) amountGetter.invoke(fluid);
                    if (amount.intValue() != (i == tank ? millibuckets : 0)) return false;
                }
                return true;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read Energized Power tank", error);
            }
        }
    }

    public static List<Control> controls(String name, String minecraft) {
        return switch (name) {
            case "energy-powered_furnace" -> List.of(
                    new Control("redstone", -12, 36, "getRedstoneMode"),
                    new Control("comparator", -12, 60, "getComparatorMode"),
                    new Control("upgrade", -12, 12, "isInUpgradeModuleView"),
                    new Control("io", -12, 84, "isInIOConfigurationView"),
                    new Control("top", 88, 100, "getIOConfiguration"),
                    new Control("restore", -12, 84, "isInIOConfigurationView"))
                    .subList(0, version3(minecraft) ? 6 : 3);
            case "energy-auto_crafter" -> List.of(
                    new Control("match", 163, 21, "isIgnoreNBT"),
                    new Control("extract", 163, 43, "isSecondaryExtractMode"),
                    new Control("overflow", 163, 64, "isAllowOutputOverflow"));
            default -> List.of();
        };
    }

    public static final class Control {
        public final String label;
        public final int x, y;
        private final String getter;
        private Object before, after;

        private Control(String name, int x, int y, String getter) {
            this.label = "energy-control-" + name;
            this.x = x;
            this.y = y;
            this.getter = getter;
        }

        private Object value(AbstractContainerMenu menu) {
            try {
                var result = menu.getClass().getMethod(getter).invoke(menu);
                if (!getter.equals("getIOConfiguration")) return result;
                var side = Class.forName("me.jddev0.ep.machine.configuration.RelativeDirection");
                return result.getClass().getMethod("getSlotGroupId", side).invoke(result, side.getField("TOP").get(null));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException(label, error);
            }
        }

        public void start(AbstractContainerMenu menu) {
            before = value(menu);
        }

        public boolean changed(AbstractContainerMenu menu) {
            after = value(menu);
            if (after.equals(before)) return false;
            if (getter.equals("isInIOConfigurationView")) {
                try {
                    if ((boolean) menu.getClass().getMethod("isInUpgradeModuleView").invoke(menu)) return false;
                    return menu.getSlot(0).isActive() != (boolean) after;
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException(label, error);
                }
            }
            return true;
        }

        public boolean matches(AbstractContainerMenu menu) {
            // EP passes real data slots to its server-side constructor. The simple
            // values read by screen getters are only populated on the client.
            try {
                Object block = menu.getClass().getMethod("getBlockEntity").invoke(menu);
                Object actual = switch (getter) {
                    case "getRedstoneMode" -> field(block, "redstoneMode");
                    case "getComparatorMode" -> field(block, "comparatorMode");
                    case "isIgnoreNBT" -> {
                        Object value = field(block, "ignoreNBT");
                        yield value instanceof boolean[] byPattern ? byPattern[0] : value;
                    }
                    case "isSecondaryExtractMode" -> field(block, "secondaryExtractMode");
                    case "isAllowOutputOverflow" -> field(block, "allowOutputOverflow");
                    default -> value(menu);
                };
                if (!after.equals(actual)) throw new IllegalStateException(label + " expected " + after + ", server has " + actual);
                return true;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException(label, error);
            }
        }

    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException inherited) {
                // Fields live on each machine's nearest common tier.
            }
        }
        throw new NoSuchFieldException(name);
    }
}
