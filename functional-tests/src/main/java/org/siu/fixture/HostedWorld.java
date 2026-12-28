package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;

/** Both hosted clients must request the same world features before opening the test level. */
public final class HostedWorld {
    private HostedWorld() {}

    public static int renderDistance(String scenario) {
        // Dyson's half-built sun is a quad 310 blocks away. At two chunks
        // the projection clips it even when the normal sun is in view.
        return "dyson".equals(scenario) ? 8 : 2;
    }

    // A normal-world spawn can put elevated structure probes above the build limit.
    public static WorldDimensions flat(HolderLookup.Provider access) {
        return access.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT)
                .value().createWorldDimensions();
    }

    public static WorldOptions options(String scenario) {
        // Explorer's Compass stops its village worker immediately when structures are disabled.
        return new WorldOptions(424242L, scenario.equals("compasses"), false);
    }

    public static WorldDataConfiguration configuration(String scenario, String minecraft, Function<String, Block> block) {
        return switch (scenario) {
            case "compactrooms" -> minecraft.equals("1.21.1") ? CompactRoom.upgradesWorld() : WorldDataConfiguration.DEFAULT;
            case "fapreview" -> preview(block.apply(ForbiddenFixture.WAND));
            case "niard" -> preview(block.apply("enderio:niard"));
            case "xyexperimental", "xyore" -> preview(block.apply("xycraft_machines:engineering_table"));
            default -> WorldDataConfiguration.DEFAULT;
        };
    }

    private static WorldDataConfiguration preview(Block machine) {
        var base = WorldDataConfiguration.DEFAULT;
        if (machine == null || machine == Blocks.AIR || machine.isEnabled(base.enabledFeatures()))
            throw new IllegalStateException("Missing or unexpectedly enabled preview machine " + machine);
        return new WorldDataConfiguration(base.dataPacks(), base.enabledFeatures().join(machine.requiredFeatures()));
    }
}
