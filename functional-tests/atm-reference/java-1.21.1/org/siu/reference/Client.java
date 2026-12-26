package org.siu.reference;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class Client extends ClassicGame {
    static void createWorld(Minecraft mc) {
        mc.resizeDisplay();
        var settings = new LevelSettings("SIU disposable QA", GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                true, new GameRules(), "compactrooms".equals(System.getenv("ATM_REFERENCE_SCENARIO"))
                        ? org.siu.fixture.CompactRoom.upgradesWorld() : WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("native-reference", settings, new WorldOptions(424242L, false, false),
                access -> access.registryOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                        .createWorldDimensions(), null);
    }
}
