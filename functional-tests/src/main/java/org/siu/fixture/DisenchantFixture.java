package org.siu.fixture;

import net.minecraft.world.level.block.Block;

public final class DisenchantFixture {
    private DisenchantFixture() {}

    /** Version 5 publishes two different menus selected by this server option.
     * Change the isolated world setting only across the automatic test case. */
    public static void automatic(Block table, boolean enable) {
        try {
            String root = table.getClass().getName().split("\\.disenchanting_table\\.", 2)[0];
            var setting = Class.forName(root + ".disenchanting_table.core.ServerConfig")
                    .getField("automatic_disenchanting");
            if (setting.getBoolean(null) == enable) throw new IllegalStateException("Unexpected automatic mode");
            setting.setBoolean(null, enable);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No version 5 automatic setting", failure);
        }
    }
}
