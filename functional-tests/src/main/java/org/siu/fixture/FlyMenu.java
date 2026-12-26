package org.siu.fixture;

import net.minecraft.core.Registry;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Create Fly passes null to vanilla and stores its menu types in a separate registry. */
public final class FlyMenu {
    private FlyMenu() {}

    @SuppressWarnings("unchecked")
    public static String key(AbstractContainerMenu menu) {
        try {
            Object type = Class.forName("com.zurrtum.create.foundation.gui.menu.MenuBase")
                    .getMethod("getMenuType").invoke(menu);
            var registry = (Registry<Object>) Class.forName("com.zurrtum.create.api.registry.CreateRegistries")
                    .getField("MENU_TYPE").get(null);
            return java.util.Objects.requireNonNull(registry.getKey(type), "Unregistered Create Fly menu").toString();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read publisher menu registry", failure);
        }
    }
}
