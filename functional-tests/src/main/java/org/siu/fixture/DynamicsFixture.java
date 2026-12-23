package org.siu.fixture;

import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Original screen coordinates. Native controls, not packet injection, change the menu. */
public record DynamicsFixture(String label, int x, int y, boolean programmer) {
    public static List<DynamicsFixture> actions(String menu) {
        return switch (menu) {
            case "id-delay" -> List.of(new DynamicsFixture("id-interval", 105, 104, false),
                    new DynamicsFixture("id-capacity", 105, 128, false));
            case "id-logic_programmer", "id-portable_logic_programmer" ->
                    List.of(new DynamicsFixture(menu + "-item", -34, 26, true));
            default -> List.of();
        };
    }

    public boolean matches(AbstractContainerMenu menu) {
        try {
            var type = menu.getClass();
            if (programmer) {
                var selected = type.getMethod("getActiveElement").invoke(menu);
                return selected != null && selected.getClass().getSimpleName().equals("ValueTypeItemStackLPElement");
            }
            return Integer.valueOf(2).equals(type.getMethod("getLastUpdateValue").invoke(menu))
                    && Integer.valueOf(label.equals("id-capacity") ? 6 : 5)
                    .equals(type.getMethod("getLastCapacityValue").invoke(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Integrated Dynamics control " + label, failure);
        }
    }
}
