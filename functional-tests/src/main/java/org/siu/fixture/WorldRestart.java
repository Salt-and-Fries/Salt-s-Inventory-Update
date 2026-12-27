package org.siu.fixture;

import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelResource;

/** Reopen the existing integrated-server save without running world setup twice. */
public record WorldRestart(UUID owner, Path root) {
    public static WorldRestart remember(Minecraft mc) {
        var root = mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT);
        return new WorldRestart(mc.player.getUUID(), root.normalize());
    }

    public void disconnect(Minecraft mc, String version, String reason) {
        try {
            if (version.startsWith("1.")) {
                mc.level.getClass().getMethod("disconnect").invoke(mc.level);
                Minecraft.class.getMethod(version.equals("1.20.1") ? "clearLevel" : "disconnect").invoke(mc);
            } else {
                Minecraft.class.getMethod("disconnectFromWorld", Component.class).invoke(mc, Component.literal(reason));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot disconnect from integrated world", failure);
        }
    }

    public void reopen(Minecraft mc, String version) {
        try {
            String folder = root.getFileName().toString();
            var flows = Minecraft.class.getMethod("createWorldOpenFlows").invoke(mc);
            if (version.equals("1.20.1")) {
                flows.getClass().getMethod("loadLevel", Screen.class, String.class).invoke(flows, new TitleScreen(), folder);
            } else {
                flows.getClass().getMethod("openWorld", String.class, Runnable.class).invoke(flows, folder, (Runnable) () -> {
                    throw new IllegalStateException("Integrated world rejoin cancelled");
                });
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot reopen integrated world", failure);
        }
    }
}
