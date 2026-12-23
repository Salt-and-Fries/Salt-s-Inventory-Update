package org.siu.fixture;

import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Validate the original roller's selection against the mod's own sorted food list. */
public final class RollerFixture {
    private RollerFixture() {}

    public static boolean selected(AbstractContainerMenu menu, int index) {
        try {
            var machine = menu.getClass().getMethod("getProvider").invoke(menu);
            var selected = machine.getClass().getDeclaredField("selected");
            selected.setAccessible(true);
            var api = Class.forName("com.buuz135.sushigocrafting.api.impl.FoodAPI");
            var instance = api.getMethod("get").invoke(null);
            var foods = (List<?>) api.getMethod("getFoodTypes").invoke(instance);
            var type = Class.forName("com.buuz135.sushigocrafting.api.IFoodType");
            return type.getMethod("getName").invoke(foods.get(index)).equals(selected.get(machine));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the Sushi Go Crafting roller", e);
        }
    }
}
