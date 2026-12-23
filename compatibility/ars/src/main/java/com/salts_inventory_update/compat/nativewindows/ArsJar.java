package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The entity inside a containment jar is a tile-local copy, never a level entity. */
public final class ArsJar {
    private static final String CLASSIC = "com.mystchonky.arsocultas.common.mob_jar.SpiritMenuWrapper$";
    private static final String CURRENT = "com.mystchonky.arsocultas.content.spirit_jar.SpiritMenuWrapper$";

    private ArsJar() {}

    static boolean isTransporter(AbstractContainerMenu menu) {
        var name = menu.getClass().getName();
        return name.equals(CLASSIC + "2") || name.equals(CURRENT + "2");
    }

    public static boolean valid(ServerPlayer player, AbstractContainerMenu menu) {
        var name = menu.getClass().getName();
        if (!isTransporter(menu) && !name.equals(CLASSIC + "1") && !name.equals(CURRENT + "1")) return true;
        if (!DesktopSessions.hasOpenSessionMatching(player, active -> active == menu)) return true;
        return owns(player, LegacySpiritFilters.spirit(menu));
    }

    static boolean owns(ServerPlayer player, Entity spirit) {
        if (spirit == null || spirit.level() != player.level() || !spirit.isAlive()
                || player.distanceToSqr(spirit) >= 64.0D) return false;
        var tile = player.level().getBlockEntity(spirit.blockPosition());
        return tile != null && !tile.isRemoved()
                && tile.getClass().getName().equals(ArsLectern.ROOT + "common.block.tile.MobJarTile")
                && ForeignMenuAccess.invoke(tile, "getEntity") == spirit;
    }

    public static void mirrorText(AbstractContainerMenu menu, String text) {
        if (isTransporter(menu))
            ForeignMenuAccess.invoke(LegacySpiritFilters.spirit(menu), "setTagFilter", new Class<?>[]{String.class}, text);
    }

    public static void mirrorMode(AbstractContainerMenu menu, boolean blacklist) {
        ForeignMenuAccess.invoke(LegacySpiritFilters.spirit(menu), "setFilterBlacklist", new Class<?>[]{boolean.class}, blacklist);
    }
}
