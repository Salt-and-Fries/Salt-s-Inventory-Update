package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;

/** Seed the last tick of the owner's funded startup. The mod creates its
 * energy account, services the real right-click and writes opening data. */
public final class TempadFixture {
    private TempadFixture() {}

    public static void power(ServerPlayer player, Object tile) {
        try {
            var config = Class.forName("earth.terrarium.tempad.common.config.CommonConfig$Metronome");
            Class<?> type = tile.getClass();
            type.getMethod("setOwner", com.mojang.authlib.GameProfile.class).invoke(tile, player.getGameProfile());
            type.getMethod("setBootChronons", int.class).invoke(tile, config.getField("jumpStartAmount").getInt(null));
            type.getMethod("setInitialChronons", int.class).invoke(tile, 500);
            type.getMethod("setBootTime", int.class).invoke(tile, 1);
            type.getMethod("tick").invoke(tile);
            if (!Integer.valueOf(0).equals(type.getMethod("getBootTime").invoke(tile)))
                throw new IllegalStateException("Metronome did not start");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing TemPad startup contract", error);
        }
    }
}
