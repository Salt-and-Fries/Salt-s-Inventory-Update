package org.siu.fixture;

import net.minecraft.world.inventory.AbstractContainerMenu;

public final class LanternFixture {
    private LanternFixture() {}

    public static boolean lineOfSight(AbstractContainerMenu menu) {
        try {
            return (boolean) menu.getClass().getMethod("isUsingLineOfSight").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Torchmaster line of sight flag", failure);
        }
    }
}
