package org.siu.fixture;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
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

    public enum Turn {
        NEXT("desert-puzzle-next", "forwardButton", 1), BACK("desert-puzzle-back", "backButton", 0);

        public final String label;
        private final String button;
        private final int page;

        Turn(String label, String button, int page) {
            this.label = label;
            this.button = button;
            this.page = page;
        }

        private Object field(Object screen, String name) {
            try {
                var field = BookViewScreen.class.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(screen);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing lectern " + name, failure);
            }
        }

        public void click(Screen screen, String version) {
            var arrow = (Button) field(screen, button);
            if (!arrow.active || !arrow.visible) throw new IllegalStateException("Inactive " + label);
            HostedInput.click(screen, version, arrow.getX() + arrow.getWidth() / 2., arrow.getY() + arrow.getHeight() / 2.);
        }

        public boolean visible(Object screen, Player player) {
            return screen instanceof LecternScreen && (int) field(screen, "currentPage") == page
                    && player.containerMenu instanceof LecternMenu menu && menu.getPage() == page;
        }

        public boolean saved(ServerLevel level, BlockPos target, Player player) {
            return level.getBlockEntity(target) instanceof LecternBlockEntity stand && stand.getPage() == page
                    && player.containerMenu instanceof LecternMenu menu && menu.getPage() == page;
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
