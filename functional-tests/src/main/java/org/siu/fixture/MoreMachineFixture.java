package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Input coordinates from the native More Machine controls, relative to the menu. */
public final class MoreMachineFixture {
    private MoreMachineFixture() {}

    public static final String STATION = "mekmm:wireless_transmission_station";
    public static final String CONFIG = STATION + "_config";

    public static List<Edit> edits(String label) {
        return switch (label) {
            case "mek-mm-wireless_charging_station" -> List.of(
                    new Edit("equipment-on", 50, "getChargeEquipment", true),
                    new Edit("inventory-on", 75, "getChargeInventory", true),
                    new Edit("curios-on", 100, "getChargeCurios", true),
                    new Edit("equipment-off", 50, "getChargeEquipment", false),
                    new Edit("inventory-off", 75, "getChargeInventory", false),
                    new Edit("curios-off", 100, "getChargeCurios", false));
            case "mek-mm-wireless_transmission_station" -> List.of(
                    new Edit("energy", 39, "getEnergyRate", 53L),
                    new Edit("fluids", 66, "getFluidsRate", 23),
                    new Edit("chemicals", 93, "getChemicalsRate", 31L),
                    new Edit("items", 120, "getItemsRate", 7),
                    new Edit("heat", 147, "getHeatRate", 2.5));
            default -> List.of();
        };
    }

    public record Edit(String name, int y, String getter, Object expected) {
        public String label() { return "mek-mm-" + name; }
        public boolean capture() { return name.startsWith("curios-") || name.equals("heat"); }

        public void apply(Object screen, BiConsumer<Integer, Integer> click) {
            if (expected instanceof Boolean) {
                click.accept(188, y);
                return;
            }
            click.accept(24, y);
            // Only the 1.21.1 add-on has this page. Route typing and Enter through the real active screen.
            try {
                var type = screen.getClass().getMethod("charTyped", char.class, int.class);
                for (char c : expected.toString().toCharArray()) type.invoke(screen, c, 0);
                screen.getClass().getMethod("keyPressed", int.class, int.class, int.class).invoke(screen, 257, 0, 0);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot edit " + name, failure);
            }
        }

        public boolean matches(Level level, BlockPos pos) {
            var tile = level.getBlockEntity(pos);
            if (tile == null) return false;
            try {
                return expected.equals(tile.getClass().getMethod(getter).invoke(tile));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read " + getter + " at " + pos, failure);
            }
        }
    }
}
