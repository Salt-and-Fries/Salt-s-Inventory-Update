package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Deeper and Darker 1.4.1 registers a native loading screen in both directions. */
public final class OthersideTrip {
    public static final String LOADING = "com.kyanite.deeperdarker.client.OthersideReceivingLevelScreen";
    private final Minecraft client;
    private final Supplier<Object> screen;
    private final Consumer<Boolean> travel;
    private final BooleanSupplier ready;
    private final Consumer<String> loading;
    private final Consumer<String> world;

    public OthersideTrip(Minecraft client, Supplier<Object> screen, Consumer<Boolean> travel, BooleanSupplier ready,
                         Consumer<String> loading, Consumer<String> world) {
        this.client = client;
        this.screen = screen;
        this.travel = travel;
        this.ready = ready;
        this.loading = loading;
        this.world = world;
    }

    public void schedule(HostedSteps steps, Consumer<String> inventory) {
        cross(steps, true);
        inventory.accept("otherside-inventory");
        cross(steps, false);
        inventory.accept("otherside-return-inventory");
    }

    private void cross(HostedSteps steps, boolean entering) {
        String label = entering ? "otherside-enter" : "otherside-leave";
        class Transition implements BooleanSupplier {
            boolean observed, saved;

            @Override public boolean getAsBoolean() {
                // Captures read the last rendered frame, one tick behind the live screen.
                if (observed && !saved) {
                    loading.accept(label + "-loading");
                    saved = true;
                } else if (screen.get() != null && screen.get().getClass().getName().equals(LOADING)) {
                    observed = true;
                }
                if (!ready.getAsBoolean() || client.level == null || client.player == null || screen.get() != null)
                    return false;
                var dimension = client.level.dimension();
                return entering ? dimension.toString().contains("deeperdarker:otherside") : Level.OVERWORLD.equals(dimension);
            }
        }
        var transition = new Transition();
        steps.add(label, () -> travel.accept(entering), transition, () -> {
            if (!transition.saved) throw new IllegalStateException("Missing Otherside loading screen for " + label);
            if (client.player.containerMenu != client.player.inventoryMenu || !client.player.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Container retained across " + label);
            world.accept(label + "-arrival");
        }, 12);
    }

    public static void crossPortal(ServerPlayer player, ServerLevel level, boolean entering) {
        if (Level.OVERWORLD.equals(level.dimension()) != entering)
            throw new IllegalStateException("Unexpected portal source " + level.dimension());
        var origin = player.blockPosition().east(3);
        var registry = BuiltInRegistries.BLOCK;
        var portal = registry.stream().filter(block -> "deeperdarker:otherside_portal".equals(
                String.valueOf(registry.getKey(block)))).findFirst().orElseThrow();
        for (int x = -1; x <= 2; x++) for (int y = -1; y <= 3; y++) {
            boolean edge = x == -1 || x == 2 || y == -1 || y == 3;
            var pos = origin.offset(x, y, 0);
            level.setBlockAndUpdate(pos, (edge ? Blocks.REINFORCED_DEEPSLATE : Blocks.AIR).defaultBlockState());
        }
        try {
            var type = Class.forName("net.minecraft.world.level.LevelAccessor");
            portal.getClass().getMethod("spawnPortal", type, net.minecraft.core.BlockPos.class)
                    .invoke(portal, level, origin);
            // Skip only the return cooldown. Both actual transitions use block collision,
            // the mod's exit search, the server's destination and the native respawn packet.
            if (!entering) player.getClass().getMethod("setPortalCooldown", int.class).invoke(player, 0);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot create Otherside portal", error);
        }
        if (!level.getBlockState(origin).is(portal)) throw new IllegalStateException("Rejected reinforced frame");
        player.teleportTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
    }
}
