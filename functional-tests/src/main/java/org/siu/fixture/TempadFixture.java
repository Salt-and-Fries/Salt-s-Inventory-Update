package org.siu.fixture;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class TempadFixture {
    public static final String CARD = "tempad:location_card";

    private TempadFixture() {}

    /** A blank card is not a valid insert. Program a real DirectLocation so
     * both the transfer and wallet serialization exercise TemPad's codecs. */
    public static ItemStack program(ServerPlayer owner, ItemStack card) {
        return program(card, "Base", owner.position());
    }

    static ItemStack program(ItemStack card, String name, Vec3 position) {
        try {
            var color = Class.forName("com.teamresourceful.resourcefullib.common.color.Color");
            String locations = "earth.terrarium.tempad.api.locations.";
            var point = Class.forName(locations + "NamedGlobalVec3");
            var direct = Class.forName(locations + "DirectLocation");
            var origin = point.getConstructor(Component.class, Vec3.class, ResourceKey.class, float.class, color)
                    .newInstance(Component.literal(name), position, Level.OVERWORLD, 0F,
                            color.getField("DEFAULT").get(null));
            Class.forName("earth.terrarium.tempad.common.registries.ModComponentsKt")
                    .getMethod("setPortalTarget", Class.forName("net.neoforged.neoforge.common.MutableDataComponentHolder"),
                            Class.forName(locations + "LocationGetter"))
                    .invoke(null, card, direct.getConstructor(point).newInstance(origin));
            return card;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing TemPad card component", error);
        }
    }

    /** Seed the last tick of the owner's funded startup. The mod creates its
     * energy account, services the real right-click and writes opening data. */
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
