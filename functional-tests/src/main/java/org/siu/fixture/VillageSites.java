package org.siu.fixture;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Inspect real placed structures. Placement is isolated from biome and terrain generation. */
public final class VillageSites {
    private VillageSites() {}

    /** The Formations editor activates in a development environment. Require actual
     * production loading with the observer packaged separately from the client. */
    public static void requireProduction(boolean fabric) {
        try {
            if (!fabric && "forge".equals(System.getenv("SIU_FUNCTIONAL_TEST_LOADER"))) {
                boolean production = Class.forName("net.minecraftforge.fml.loading.FMLEnvironment")
                        .getField("production").getBoolean(null);
                System.out.println("SIU_VILLAGES Forge production=" + production);
                if (!production) throw new IllegalStateException("Expected production Forge client");
                return;
            }
            if (!fabric) {
                boolean production = (boolean) Class.forName("net.neoforged.fml.loading.FMLEnvironment")
                        .getMethod("isProduction").invoke(null);
                System.out.println("SIU_VILLAGES NeoForge production=" + production);
                if (!production) throw new IllegalStateException("Expected production NeoForge client");
                return;
            }
            var type = Class.forName("net.fabricmc.loader.api.FabricLoader");
            var loader = type.getMethod("getInstance").invoke(null);
            boolean development = (boolean) type.getMethod("isDevelopmentEnvironment").invoke(loader);
            var game = Minecraft.class.getProtectionDomain().getCodeSource().getLocation();
            var observer = VillageSites.class.getProtectionDomain().getCodeSource().getLocation();
            System.out.println("SIU_VILLAGES production development=" + development
                    + " game=" + game + " observer=" + observer);
            if (development || !game.getPath().endsWith(".jar") || !observer.getPath().endsWith(".jar")
                    || game.equals(observer))
                throw new IllegalStateException("Expected a production Fabric client and a packaged observer");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify village launch environment", failure);
        }
    }

    static final int WITCH_HEIGHT = 74;

    private static boolean early(String version) {
        return version.equals("1.20.1") || version.equals("1.21.1") || version.equals("26.1.2");
    }

    public static List<Landmark> sites(String version, boolean fabric) {
        var sites = new java.util.ArrayList<>(List.of(Landmark.WITCH, Landmark.BASALT));
        if (early(version)) {
            sites.add(Landmark.OASIS);
            sites.add(Landmark.TRAP);
        }
        if (!fabric && (early(version) || version.equals("26.2"))) sites.add(Landmark.CRAWL);
        sites.add(Landmark.BEACH);
        return sites;
    }

    public static InheritedMenus.Sign sign(String version) {
        return new InheritedMenus.Sign("witch-sign", "minecraft:oak_wall_sign",
                net.minecraft.client.gui.screens.inventory.SignEditScreen.class.getName(), "Potion", false, version.equals("26.3"));
    }

    public static void sign(ServerPlayer player, ServerLevel level, BlockPos target, Consumer<String> command) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        // Rotate the east-facing sign from the same medium house towards the test player.
        var source = target.offset(-16, WITCH_HEIGHT, -16).offset(9, 2, 10);
        if (!level.getBlockState(source).is(Blocks.OAK_WALL_SIGN))
            throw new IllegalStateException("Missing witch house sign");
        level.setBlockAndUpdate(target.west(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(target.east(), Blocks.STONE.defaultBlockState());
        command.accept("clone " + Landmark.coord(source) + " " + Landmark.coord(source) + " "
                + Landmark.coord(target) + " replace");
        level.setBlockAndUpdate(target, level.getBlockState(target).setValue(WallSignBlock.FACING, Direction.WEST));
        level.setBlockAndUpdate(target.west(), Blocks.AIR.defaultBlockState());
    }

    /** Dungeon Crawl generates chests in code and stores the theme on their block entity. */
    static void dungeon(ServerLevel level, BlockPos pos, String channel) {
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        try {
            var theme = Class.forName("xiroc.dungeoncrawl.theme.Theme");
            var loot = Class.forName("xiroc.dungeoncrawl.dungeon.treasure.Loot");
            var random = RandomSource.create(1L);
            Object table = loot.getMethod("getLootTable", int.class, RandomSource.class).invoke(null, 0, random);
            if (!table.equals(loot.getField("CHEST_STAGE_1").get(null)) || !table.toString().contains(channel))
                throw new IllegalStateException("Unexpected dungeon table " + table);
            var set = Arrays.stream(loot.getMethods()).filter(m -> m.getName().equals("setLoot")
                    && m.getParameterCount() == 7).findFirst().orElseThrow();
            set.invoke(null, level, pos, level.getBlockEntity(pos), table, theme.getField("BUILTIN_DEFAULT_THEME").get(null),
                    theme.getField("BUILTIN_DEFAULT_SECONDARY_THEME").get(null), random);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot apply Dungeon Crawl's stage loot", failure);
        }
    }

    public static final class Journal {
        public final String label;
        public final int pages;
        private final String template;
        private final BlockPos offset;
        private int frameId;
        private ItemStack book = ItemStack.EMPTY;
        private Vec3 home;

        public static List<Journal> journals(String version) {
            var sites = new java.util.ArrayList<Journal>();
            sites.add(new Journal("beach-diary", 1, "", BlockPos.ZERO));
            sites.add(new Journal("mushroom-diary", 1, "formationsoverworld:mushroom_hut1", new BlockPos(1, 2, 1)));
            if (early(version)) sites.add(new Journal("trial-diary", 15, "hellish_trials:nether_trial/nether_trial_corridor_3",
                    new BlockPos(19, 2, 15)));
            return sites;
        }

        public static Journal castle() {
            return new Journal("castle-log", 6, "mostructures:castle/dungeon/b/b1", new BlockPos(1, 2, 3));
        }

        private Journal(String label, int pages, String template, BlockPos offset) {
            this.label = label;
            this.pages = pages;
            this.template = template;
            this.offset = offset;
        }

        public boolean framed() { return !template.isEmpty(); }

        public void prepare(ServerPlayer player, ServerLevel level, BlockPos target, Consumer<String> command) {
            if (!framed()) {
                // The chest probe just moved the beach-camp journal into the first player row.
                book = player.getInventory().removeItemNoUpdate(9);
                if (!book.is(Items.WRITABLE_BOOK)) throw new IllegalStateException("Missing recovered beach book");
                player.setItemInHand(InteractionHand.MAIN_HAND, book.copy());
                player.inventoryMenu.broadcastFullState();
                return;
            }
            player.getInventory().clearContent();
            player.inventoryMenu.broadcastFullState();
            home = player.position();
            var anchor = target.offset(-16, pages == 1 ? 218 : 250, -16);
            command.accept("place template " + template + " " + Landmark.coord(anchor));
            var pos = anchor.offset(offset);
            var frame = level.getEntitiesOfClass(ItemFrame.class, new AABB(pos).inflate(0.1),
                    f -> f.getItem().is(Items.WRITABLE_BOOK)).stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("No framed journal in " + template));
            book = frame.getItem().copy();
            frameId = frame.getId();
            // Stand next to the original hanging entity and leave its support in place.
            var stand = pos.relative(frame.getDirection());
            level.setBlockAndUpdate(stand.below(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(stand, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(stand.above(), Blocks.AIR.defaultBlockState());
            player.teleportTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.25);
        }

        public boolean reachable(Minecraft client) {
            return client.level.getEntity(frameId) instanceof ItemFrame frame && client.player.distanceTo(frame) < 3
                    && ItemStack.matches(book, frame.getItem());
        }

        public void attack(Minecraft client) {
            var frame = (ItemFrame) client.level.getEntity(frameId);
            HostedInput.aim(client, frame.getBoundingBox().getCenter());
            client.gameMode.attack(client.player, frame);
        }

        public boolean detached(Minecraft client) {
            return client.level.getEntity(frameId) instanceof ItemFrame frame && frame.getItem().isEmpty();
        }

        public void approachDrop(ServerPlayer player, ServerLevel level) {
            if (held(player)) return;
            var drop = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(5),
                    e -> ItemStack.matches(book, e.getItem())).stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("Missing " + label + " drop"));
            player.teleportTo(drop.getX(), drop.getY(), drop.getZ());
        }

        public boolean held(Player player) {
            return ItemStack.matches(player.getMainHandItem(), book) && player.getInventory().countItem(Items.WRITABLE_BOOK) == 1
                    && player.inventoryMenu.getCarried().isEmpty();
        }

        public boolean finish(ServerPlayer player) {
            if (home != null) player.teleportTo(home.x, home.y, home.z);
            return held(player) && player.containerMenu == player.inventoryMenu;
        }

        private static Object field(String name, Object editor) {
            try {
                var field = BookEditScreen.class.getDeclaredField(ObserverNames.field(BookEditScreen.class, name));
                field.setAccessible(true);
                return field.get(editor);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing book " + name, failure);
            }
        }

        public boolean page(Object screen, int index) {
            if (!(screen instanceof BookEditScreen) || (int) field("currentPage", screen) != index) return false;
            var text = (List<?>) field("pages", screen);
            return text.size() == pages && !text.get(index).toString().isBlank();
        }

        public static void next(Screen editor, String version) {
            var button = (Button) field("forwardButton", editor);
            HostedInput.click(editor, version, button.getX() + button.getWidth() / 2., button.getY() + button.getHeight() / 2.);
        }
    }
}
