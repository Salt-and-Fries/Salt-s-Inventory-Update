package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.phys.AABB;

/** The selected rooms, loot and configuration providers come from the loaded YUNG releases. */
public final class YungSites {
    private YungSites() {}

    public static final List<Landmark> ROOMS = List.of(Landmark.PUZZLE, Landmark.DUNGEON, Landmark.JUNGLE,
            Landmark.FORTRESS, Landmark.MONUMENT, Landmark.LIBRARY, Landmark.WITCH_HUT, Landmark.CART);
    public static final List<String> TREES = List.of("betterdeserttemples", "betterdungeons", "fortress", "stronghold");

    /** Observe the actual first summon. No artificial boss event, entity or accelerated ticks. */
    public static final class Dragon {
        private String home;
        private UUID eventId;
        private String title;
        private long entered;
        private long approached;

        public void enter(ServerPlayer player, ServerLevel level, Consumer<String> command) {
            if (!level.dimension().equals(Level.OVERWORLD) || !player.getActiveEffects().isEmpty())
                throw new IllegalStateException("Expected the clean survival fixture before End travel");
            home = player.getX() + " " + player.getY() + " " + player.getZ() + " "
                    + player.getYRot() + " " + player.getXRot();
            command.accept("effect give @a minecraft:resistance 180 4 true");
            command.accept("effect give @a minecraft:slow_falling 180 0 true");
            // The first summon starts within 25 horizontal blocks of the origin.
            command.accept("execute in minecraft:the_end run tp @a 72.5 108 0.5 90 30");
            entered = level.getGameTime();
        }

        private static ServerBossEvent event(ServerLevel level) {
            var fight = level.getDragonFight();
            if (fight == null) throw new IllegalStateException("No End fight");
            try {
                var field = fight.getClass().getDeclaredField("dragonEvent");
                field.setAccessible(true);
                return (ServerBossEvent) field.get(fight);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the dragon event", failure);
            }
        }

        private static Map<?, ?> events(Minecraft mc) {
            try {
                Object hud = mc.gui;
                var overlay = hud.getClass().getMethod("getBossOverlay").invoke(hud);
                var field = BossHealthOverlay.class.getDeclaredField("events");
                field.setAccessible(true);
                return (Map<?, ?>) field.get(overlay);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the active boss overlay", failure);
            }
        }

        private static boolean inEnd(Minecraft mc) {
            return mc.player != null && mc.level != null && mc.level.dimension().equals(Level.END);
        }

        public boolean outside(Minecraft mc) {
            return inEnd(mc) && mc.level.getGameTime() >= entered + 40 && mc.player.getX() > 25 && events(mc).isEmpty();
        }

        public void approach(ServerPlayer player, ServerLevel level, Consumer<String> command) {
            var event = event(level);
            if (event.isVisible() || !event.getPlayers().contains(player) || !level.getDragons().isEmpty())
                throw new IllegalStateException("Expected a hidden dragon bar before reaching the tower");
            eventId = event.getId();
            approached = level.getGameTime();
            command.accept("execute in minecraft:the_end run tp @a 12.5 116 0.5 90 25");
        }

        public boolean summoning(Minecraft mc) {
            // The opening sequence lasts around 600 game ticks. Observe it in
            // progress before waiting for its normal completion.
            return inEnd(mc) && mc.level.getGameTime() >= approached + 200
                    && Math.abs(mc.player.getX()) < 25 && !events(mc).containsKey(eventId);
        }

        public boolean visible(Minecraft mc) {
            return inEnd(mc) && events(mc).get(eventId) instanceof BossEvent bar && bar.getProgress() > 0
                    && (title == null || title.equals(bar.getName().getString()));
        }

        public void verify(ServerPlayer player, ServerLevel level) {
            var event = event(level);
            if (!event.isVisible() || !event.getId().equals(eventId) || !event.getPlayers().contains(player)
                    || event.getProgress() <= 0 || level.getDragons().stream().noneMatch(dragon -> dragon.isAlive()))
                throw new IllegalStateException("Missing live server dragon or matching bar");
            title = event.getName().getString();
        }

        public void leave(Consumer<String> command) {
            command.accept("execute in minecraft:overworld run tp @a " + home);
            command.accept("effect clear @a minecraft:slow_falling");
            command.accept("effect clear @a minecraft:resistance");
        }

        public boolean returned(Minecraft mc) {
            return mc.player != null && mc.level != null && mc.level.dimension().equals(Level.OVERWORLD)
                    && mc.player.getActiveEffects().isEmpty() && !events(mc).containsKey(eventId);
        }
    }

    /** The 115 by 64 by 126 monument crosses unloaded chunks in a normal hosted world.
     * Restrict placement to the real treasure block, preserving the template's loot NBT. */
    static void monument(ServerLevel level, BlockPos pos, String path, BlockPos offset) {
        try {
            var identifier = BuiltInRegistries.BLOCK.getKey(net.minecraft.world.level.block.Blocks.CHEST).getClass();
            Object id = identifier.getMethod("tryParse", String.class).invoke(null, path);
            var manager = ServerLevel.class.getMethod("getStructureManager").invoke(level);
            var loaded = (Optional<?>) StructureTemplateManager.class.getMethod("get", identifier).invoke(manager, id);
            var template = (StructureTemplate) loaded.orElseThrow();
            var settings = new StructurePlaceSettings().setIgnoreEntities(true)
                    .setBoundingBox(BoundingBox.fromCorners(pos, pos));
            var start = pos.subtract(offset);
            if (!template.placeInWorld(level, start, start, settings, RandomSource.create(1L), 2))
                throw new IllegalStateException("No monument at " + path);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot place monument chest", failure);
        }
    }

    /** BigTunnel generates its carts in code. One clipped position avoids other cars and TNT. */
    static void tunnel(ServerLevel level, BlockPos target, String version) {
        String world = "com.yungnickyoung.minecraft.bettermineshafts.world.";
        try {
            var registry = (Registry<?>) RegistryAccess.class.getMethod(
                    version.startsWith("26.") ? "lookupOrThrow" : "registryOrThrow", ResourceKey.class)
                    .invoke(level.registryAccess(), Registries.STRUCTURE);
            var type = Class.forName(world + "BetterMineshaftStructure");
            var shaft = registry.stream().filter(type::isInstance).findFirst().orElseThrow();
            var config = type.getDeclaredField("config");
            config.setAccessible(true);
            var tunnel = Class.forName(world + "generator.pieces.BigTunnel");
            // With a southward orientation BigTunnel's first cart is four east and one up.
            var box = BoundingBox.fromCorners(target.offset(-4, -1, 0), target.offset(4, 5, 23));
            var piece = tunnel.getConstructor(int.class, BoundingBox.class, Direction.class, config.getType())
                    .newInstance(0, box, Direction.SOUTH, config.get(shaft));
            var carts = tunnel.getDeclaredMethod("generateChestCarts", WorldGenLevel.class, BoundingBox.class, RandomSource.class);
            carts.setAccessible(true);
            // The legacy random source uses this multiplier as its seed xor. The first roll
            // is zero, leaving the mod's normal spawn threshold and loot assignment intact.
            carts.invoke(piece, level, BoundingBox.fromCorners(target, target), RandomSource.create(0x5deece66dL));
            if (cart(level, target) == null) throw new IllegalStateException("No mineshaft chest cart");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot generate YUNG's mineshaft cart", failure);
        }
    }

    public static Entity cart(Level level, BlockPos pos) {
        return level.getEntitiesOfClass(Entity.class, new AABB(pos), e -> BuiltInRegistries.ENTITY_TYPE
                .getKey(e.getType()).toString().equals("minecraft:chest_minecart")).stream().findFirst().orElse(null);
    }

    public enum Settings {
        BDT("betterdeserttemples"), BD("betterdungeons"), BEI("betterendisland"), BJT("betterjungletemples"),
        BM("bettermineshafts"), BNF("betterfortresses"), BOM("betteroceanmonuments"),
        BS("betterstrongholds"), BWH("betterwitchhuts");

        public final String mod;
        Settings(String mod) { this.mod = mod; }

        /** Invoke the same AutoConfig supplier as the Fabric Mod Menu entry point. */
        public Screen open(Screen parent, String version) {
            try {
                var type = Class.forName("com.yungnickyoung.minecraft." + mod + ".config." + name() + "ConfigFabric");
                var cloth = Class.forName("me.shedaniel.autoconfig.AutoConfig" + (version.startsWith("26.") ? "Client" : ""));
                var factory = (Supplier<?>) cloth.getMethod("getConfigScreen", Class.class, Screen.class)
                        .invoke(null, type, parent);
                return (Screen) factory.get();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot open " + mod + " configuration", failure);
            }
        }
    }
}
