package org.siu.fixture;

import net.minecraft.core.Vec3i;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Compare the specific server setting after the same click in either presentation. */
public enum AstraAction {
    REDSTONE("ada-coal_generator", "ada-redstone", 140, -17),
    GRAVITY("ada-gravity_normalizer", "ada-gravity", 111, 57),
    LENGTH("gis-gravity_normalizer", "gis-length", 130, 23),
    INVERT("gis-rocket_sensor", "gis-invert", 12, 150);

    public final String owner, name;
    public final int x, y;

    AstraAction(String owner, String name, int x, int y) {
        this.owner = owner;
        this.name = name;
        this.x = x;
        this.y = y;
    }

    public boolean changed(AbstractContainerMenu menu) {
        try {
            var entity = menu.getClass().getMethod("getEntity").invoke(menu);
            var type = entity.getClass();
            return switch (this) {
                case REDSTONE -> ((Enum<?>) type.getMethod("getRedstoneControl").invoke(entity)).name()
                        .equals("ON_WHEN_POWERED");
                case GRAVITY -> {
                    var value = (float) type.getMethod("targetGravity").invoke(entity);
                    yield value > 1.62f && value < 1.72f;
                }
                case LENGTH -> ((Vec3i) type.getMethod("getLength").invoke(entity)).equals(new Vec3i(4, 3, 3));
                case INVERT -> (boolean) type.getMethod("isInverted").invoke(entity);
            };
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read " + name + " in " + menu, failure);
        }
    }
}
