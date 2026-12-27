package org.siu.fixture;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** A dedicated cooldown key leaves the actual Waystones price and timer untouched. */
public enum ShogiCooldown {
    SET("set"), ADD("add"), RESET("reset");

    private static final String ID = "siu:journey_probe";
    private static final int SECONDS = 120;
    private final String operation;

    ShogiCooldown(String operation) {
        this.operation = operation;
    }

    public PackChat chat(String version) {
        String command = "/shogi cooldown " + operation + " @s " + ID + (this == RESET ? "" : " " + SECONDS);
        String key = "commands.shogi.cooldown." + operation + ".success";
        var response = switch (this) {
            case SET -> Component.translatable(key, ID, SECONDS, 1);
            case ADD -> Component.translatable(key, SECONDS, ID, 1);
            case RESET -> Component.translatable(key, ID, 1);
        };
        return new PackChat(version, "shogi-" + operation, "shogi", command, response.getString());
    }

    public void verify(ServerPlayer player) {
        try {
            var type = Class.forName("net.blay09.mods.shogi.common.effect.server.cooldown.ShogiCooldowns");
            var identifier = Class.forName("net.minecraft.resources.Identifier");
            var id = identifier.getMethod("parse", String.class).invoke(null, ID);
            var state = type.getMethod("get", ServerPlayer.class).invoke(null, player);
            long ticks = (long) type.getMethod("getRemainingTicks", identifier).invoke(state, id);
            long limit = SECONDS * 20L;
            boolean valid = switch (this) {
                case SET -> ticks > 0 && ticks <= limit;
                case ADD -> ticks > limit && ticks <= limit * 2;
                case RESET -> ticks == 0;
            };
            if (!valid) throw new IllegalStateException(operation + " left " + ticks + " ticks");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Shogi on the server", failure);
        }
    }
}
