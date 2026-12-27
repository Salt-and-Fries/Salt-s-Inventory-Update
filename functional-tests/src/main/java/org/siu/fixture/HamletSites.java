package org.siu.fixture;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/** Routes supplied by ChoiceTheorem, Lithostitched, Mo' Structures and When Dungeons Arise. */
public final class HamletSites {
    private final String version;
    private final boolean fabric;
    private volatile boolean greenwoodDisplay;

    public HamletSites(String version, boolean fabric) {
        this.version = version;
        this.fabric = fabric;
    }

    public String version() { return version; }

    public boolean pub() {
        return CreativeInput.classic(version) || version.equals("26.1.2") && !fabric;
    }

    public boolean castle() {
        return version.equals("1.21.1") || version.equals("26.3") || version.equals("1.20.1") && fabric;
    }

    public List<String> trees() {
        if (version.equals("1.20.1") && fabric) return List.of("dungeons_arise", "mostructures");
        return pub() ? List.of("dungeons_arise") : List.of();
    }

    /** Some releases use the old "item" field for the Greenwood icon. Keep
     * the real tab and lighthouse discovery mandatory on every version and
     * assert server progress even if only the display failed to load. */
    public void grantGreenwood(ServerLevel level, java.util.function.Consumer<String> command) {
        if (!pub()) return;
        try {
            var id = BuiltInRegistries.BLOCK.getKey(Blocks.CHEST).getClass();
            var lookup = id.getMethod("tryParse", String.class).invoke(null, DiscoveryTabs.id("greenwood"));
            var registry = level.getServer().getAdvancements();
            var legacy = version.equals("1.20.1");
            var get = registry.getClass().getMethod(legacy ? "getAdvancement" : "get", id);
            var node = get.invoke(registry, lookup);
            if (node == null) {
                if (legacy) throw new IllegalStateException("Missing 1.20.1 Greenwood advancement");
                System.out.println("SIU_HAMLETS find_greenwood_pub registered=false");
                return;
            }
            DiscoveryTabs.grant(List.of("greenwood"), command);
            var player = level.getServer().getPlayerList().getPlayers().get(0).getAdvancements();
            var progress = player.getClass().getMethod("getOrStartProgress", node.getClass()).invoke(player, node);
            if (!(boolean) progress.getClass().getMethod("isDone").invoke(progress))
                throw new IllegalStateException("Greenwood advancement unearned");
            if (legacy) greenwoodDisplay = true;
            else {
                var entry = node.getClass().getMethod("value").invoke(node);
                greenwoodDisplay = ((Optional<?>) entry.getClass().getMethod("display").invoke(entry)).isPresent();
            }
            System.out.println("SIU_HAMLETS find_greenwood_pub registered=true granted=true displayed=" + greenwoodDisplay);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Greenwood advancement", failure);
        }
    }

    public boolean selected(Object screen, String mod) {
        return !greenwoodDisplay || !mod.equals("dungeons_arise") || DiscoveryTabs.selected(screen, "greenwood");
    }

    public List<DebugEntry> options() {
        if (CreativeInput.classic(version)) return List.of();
        // NeoForge 7980815 omits the region registration present on Fabric 7980814.
        if (version.equals("1.21.11") && !fabric) return List.of(new DebugEntry("fps"));
        var region = new DebugEntry("region");
        return version.equals("26.3") ? List.of(region, new DebugEntry("structure")) : List.of(region);
    }

    /** The twelve Lithostitched releases supply this same compressed resource. Check
     * the winning bytes to distinguish its overlay from Minecraft's own shipwreck. */
    private static final String WRECK_SHA256 = "54d7c3c496c48f613e9e09d2aea559512e2146cbf635c84cd31f90bf261261fc";
    private static final String VANILLA_26_2_SHA256 = "7ba7c48bb5c2e28768630ceb5e4aebfac5bca788b453bc22b563793efb106fe6";

    static void shipwreck(ServerLevel level, String version, boolean fabric, String path, BlockPos anchor, BlockPos chest) {
        var marker = chest.above();
        if (!(level.getBlockEntity(marker) instanceof StructureBlockEntity data)
                || !data.getMetaData().equals("treasure_chest")) throw new IllegalStateException("Missing wreck marker");
        try {
            var id = BuiltInRegistries.BLOCK.getKey(Blocks.CHEST).getClass();
            var parse = id.getMethod("tryParse", String.class);
            var folder = version.equals("1.20.1") ? "structures/" : "structure/";
            var resource = ResourceProvider.class.getMethod("getResource", id).invoke(level.getServer().getResourceManager(),
                    parse.invoke(null, path.replace(":", ":" + folder) + ".nbt"));
            var selected = (Resource) ((Optional<?>) resource).orElseThrow();
            try (var input = selected.open()) {
                var hash = java.security.MessageDigest.getInstance("SHA-256").digest(input.readAllBytes());
                var digest = java.util.HexFormat.of().formatHex(hash);
                // File 8944657 limits the NeoForge overlay to format 99. Minecraft 26.2 uses 107.1.
                boolean vanilla = version.equals("26.2") && !fabric;
                System.out.println("SIU_HAMLETS wreck=" + selected.sourcePackId() + " sha256=" + digest);
                if (vanilla ? !digest.equals(VANILLA_26_2_SHA256) || !selected.sourcePackId().equals("vanilla")
                        : !digest.equals(WRECK_SHA256))
                    throw new IllegalStateException("Expected " + (vanilla ? "vanilla" : "Lithostitched") + " shipwreck");
            }
            // /place template leaves DATA markers alone. Use the real shipwreck
            // processor to assign the treasure loot table before opening the chest.
            var manager = ServerLevel.class.getMethod(version.equals("26.3")
                    ? "getStructureTemplateManager" : "getStructureManager").invoke(level);
            var piece = Class.forName("net.minecraft.world.level.levelgen.structure.structures.ShipwreckPieces$ShipwreckPiece");
            var constructor = piece.getDeclaredConstructor(StructureTemplateManager.class, id, BlockPos.class,
                    Rotation.class, boolean.class);
            constructor.setAccessible(true);
            var ship = constructor.newInstance(manager, parse.invoke(null, path), anchor, Rotation.NONE, false);
            var process = piece.getDeclaredMethod("handleDataMarker", String.class, BlockPos.class,
                    ServerLevelAccessor.class, RandomSource.class, BoundingBox.class);
            process.setAccessible(true);
            process.invoke(ship, data.getMetaData(), marker, level, RandomSource.create(1L), BoundingBox.infinite());
        } catch (ReflectiveOperationException | java.io.IOException | java.security.NoSuchAlgorithmException failure) {
            throw new IllegalStateException("Cannot process Lithostitched shipwreck", failure);
        }
    }

    /** Filter Minecraft's debug-options list, toggle the selected entry, then restore its prior mode. */
    public static final class DebugEntry {
        private final String path;
        public final String label;
        private String before;
        private Object id;
        private Object row;

        private DebugEntry(String path) {
            this.path = path;
            label = "litho-" + path;
        }

        public Screen open() {
            try {
                return (Screen) Class.forName("net.minecraft.client.gui.screens.debug.DebugOptionsScreen")
                        .getConstructor().newInstance();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing debug controls", failure);
            }
        }

        private static Object field(Object owner, String name) throws ReflectiveOperationException {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        }

        public void search(Minecraft client, Screen screen) {
            try {
                var search = (EditBox) field(screen, "searchBox");
                var options = screen.getClass().getMethod("getOptionList");
                boolean vanilla = path.equals("fps");
                if (vanilla) {
                    if (!search.getValue().isEmpty()) throw new IllegalStateException("Debug list is already filtered");
                    for (Object entry : ((ContainerEventHandler) options.invoke(screen)).children()) {
                        if (entry.getClass().getSimpleName().equals("OptionEntry")
                                && field(entry, "location").toString().equals("lithostitched:region"))
                            throw new IllegalStateException("Region entry available, exercise it directly");
                    }
                    System.out.println("SIU_HAMLETS absent=lithostitched:region control=minecraft:fps");
                }
                String expected = (vanilla ? "minecraft:" : "lithostitched:") + path;
                screen.setFocused(search);
                CreativeInput.type(screen, path, false);
                if (!path.equals(search.getValue())) throw new IllegalStateException("No debug filter " + path);
                var list = (ContainerEventHandler) options.invoke(screen);
                for (Object entry : list.children()) {
                    if (!entry.getClass().getSimpleName().equals("OptionEntry")) continue;
                    Object location = field(entry, "location");
                    if (!location.toString().equals(expected)) continue;
                    id = location;
                    row = entry;
                    before = status(client);
                    return;
                }
                throw new IllegalStateException("Missing debug entry " + expected);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect debug entries", failure);
            }
        }

        private String status(Minecraft client) {
            try {
                var options = Minecraft.class.getField("debugEntries").get(client);
                return ((Enum<?>) options.getClass().getMethod("getStatus", id.getClass()).invoke(options, id)).name();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing debug entry status", failure);
            }
        }

        private String target(boolean restore) {
            return restore ? before : before.equals("IN_OVERLAY") ? "NEVER" : "IN_OVERLAY";
        }

        public void click(Screen screen, String version, boolean restore) {
            String choice = switch (target(restore)) {
                case "ALWAYS_ON" -> "always";
                case "IN_OVERLAY" -> "overlay";
                case "NEVER" -> "never";
                default -> throw new IllegalStateException("Unexpected debug mode " + before);
            };
            try {
                var button = (AbstractWidget) field(row, choice);
                HostedInput.click(screen, version, button.getX() + button.getWidth() / 2.,
                        button.getY() + button.getHeight() / 2.);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot select " + choice, failure);
            }
        }

        public boolean selected(Minecraft client, boolean restore) {
            return status(client).equals(target(restore));
        }
    }
}
