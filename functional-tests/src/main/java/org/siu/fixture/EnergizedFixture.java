package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Both hosted clients click the same native controls and read the resulting menu state. */
public final class EnergizedFixture {
    private EnergizedFixture() {}

    public static final String TELEPORTER = "energizedpower:inventory_teleporter";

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

    public static boolean amount(AbstractContainerMenu menu, int millibuckets) {
        try {
            Object fluid = menu.getClass().getMethod("getFluid", int.class).invoke(menu, 0);
            return ((Number) fluid.getClass().getMethod("getAmount").invoke(fluid)).intValue() == millibuckets;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Energized Power tank", error);
        }
    }

    public static List<Control> controls(String name) {
        return switch (name) {
            case "energy-powered_furnace" -> List.of(
                    new Control("redstone", -12, 36, "getRedstoneMode"),
                    new Control("comparator", -12, 60, "getComparatorMode"),
                    new Control("upgrade", -12, 12, "isInUpgradeModuleView"),
                    new Control("io", -12, 84, "isInIOConfigurationView"),
                    new Control("top", 88, 100, "getIOConfiguration"),
                    new Control("restore", -12, 84, "isInIOConfigurationView"));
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
                    case "isIgnoreNBT" -> ((boolean[]) field(block, "ignoreNBT"))[0];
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
}
