package org.siu.fixture;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;

/** Read the actual publisher template through Minecraft, including data fixing.
 * Clone just the block under study so the same player reach works for each building. */
public enum Landmark {
    HUT("mangrove-hut", "explorify:mangrove_hut/main/01", 3, 28, 9),
    MANOR("old-manor", "structory:harvest/old_manor/old_manor", 28, 12, 25),
    TREASURE("manor-treasure", "structory:harvest/old_manor/old_manor", 11, 3, 23),
    MANSION("old-mansion", "structory:harvest/old_mansion", 28, 11, 25),
    TOWER("nomad-barrel", "structory_towers:nomad_outpost", 1, 1, 1),
    WARSHIP("ship-lectern", "illagerwarship:illager-warship", 4, 8, 11),
    HALL("crimson-hall", "mns:crimson_manor/hall", 13, 15, 31),
    SHIP("bloody-mary", "mes:mega_ship/bloody_mary", 23, 15, 29),
    SPIRE("ender-spire", "mes:decoration/ender_spire", 3, 4, 3),
    WARPED("warped-tower", "mvs:houses/large_warped_tower", 13, 27, 14),
    ARENA("sky-arena", "mss:arena/arena_1", 24, 19, 44),
    BREWER("crashed-ship", "nullscape:crashed_ship/loot/brewing_stand_1", 0, 0, 0),
    BEACH("beach-cache", "kaisyn:outpost/camps/beach/base_plate", 11, 0, 25),
    WITCH("witch-house", "villagesandpillages:village_witch/house/medium/medium_house_01", 7, 2, 7),
    OASIS("desert-oasis", "yungsextras:desert/misc/chillzone", 0, 0, 2),
    BASALT("basalt-cache", "formationsnether:basalt_hut1", 2, 2, 4),
    TRAP("trial-trap", "hellish_trials:nether_trial/nether_trial_corridor_2_trap", 12, 6, 12),
    CRAWL("crawl-treasure", "dungeoncrawl:chests/stage_1", 0, 0, 0),
    WAGON("wagon", "ctov:village/mesa/deco/wagon", 1, 1, 2),
    WRECK("wreck", "minecraft:shipwreck/rightsideup_backhalf", 6, 4, 12),
    PUB("pub-book", "dungeons_arise:greenwood_pub/greenwood_pub_stairs_2", 4, 1, 2),
    PUZZLE("desert-puzzle", "betterdeserttemples:puzzle_big/puzzle_big_1_0", 7, 10, 3),
    DUNGEON("dungeon-cache", "betterdungeons:small_nether_dungeon/props/2x1/2x1_20", 1, 0, 0),
    JUNGLE("jungle-cache", "betterjungletemples:props/prop_campsite_2", 2, 0, 2),
    FORTRESS("fortress-cache", "betterfortresses:halls/prop/hall_prop_fireplace_4wide_0", 0, 0, 0),
    MONUMENT("monument-chest", "betteroceanmonuments:start", 87, 26, 102),
    LIBRARY("stronghold-library", "betterstrongholds:rooms/library_md", 9, 1, 6),
    WITCH_HUT("witch-cache", "betterwitchhuts:witch_hut_lg", 7, 3, 5),
    CART("mineshaft-cart", "", 0, 0, 0);

    public static final java.util.List<Landmark> ORIGINALS = java.util.List.of(HUT, MANOR, TREASURE, MANSION, TOWER, WARSHIP);

    public static java.util.List<Landmark> discoveries(String version) {
        return switch (version) {
            case "1.20.1" -> java.util.List.of(HALL, SPIRE, WARPED, ARENA);
            case "26.3" -> java.util.List.of(HALL, SHIP, WARPED, ARENA, BREWER);
            default -> java.util.List.of(HALL, SHIP, WARPED, ARENA);
        };
    }

    public final String label;
    private final String template;
    private final BlockPos offset;

    Landmark(String label, String template, int x, int y, int z) {
        this.label = label;
        this.template = template;
        offset = new BlockPos(x, y, z);
    }

    public boolean lectern() {
        return block().equals("minecraft:lectern");
    }

    public String block() {
        return switch (this) {
            case TREASURE, TOWER, SPIRE, ARENA, WITCH, BASALT, DUNGEON, JUNGLE, FORTRESS, WITCH_HUT -> "minecraft:barrel";
            case BREWER -> "minecraft:brewing_stand";
            case BEACH, OASIS, CRAWL, MONUMENT, WAGON, WRECK -> "minecraft:chest";
            case CART -> "minecraft:chest_minecart";
            case TRAP -> "minecraft:dispenser";
            default -> "minecraft:lectern";
        };
    }

    public String menu() {
        return switch (this) {
            case BREWER -> "minecraft:brewing_stand";
            case TRAP -> "minecraft:generic_3x3";
            case WAGON -> "minecraft:generic_9x6";
            default -> "minecraft:generic_9x3";
        };
    }

    private net.minecraft.world.item.Item book() {
        return this == HALL || this == SHIP || this == PUZZLE ? Items.WRITTEN_BOOK : Items.WRITABLE_BOOK;
    }

    // The release-specific template pool redirects to these subdirectories.
    private String template(String version, boolean legacyShip) {
        if (this == WARSHIP && !legacyShip) return "illagerwarship:warshipfix";
        if (this != HALL && this != WARPED && this != SHIP && this != SPIRE && this != ARENA) return template;
        String folder;
        if (version.equals("1.20.1")) folder = "1_20_0";
        else if (this == ARENA || version.equals("1.21.1")) folder = "1_21_0";
        else if (version.equals("26.3")) folder = "26_3_0";
        else folder = this == SHIP ? "1_21_6" : "1_21_9";
        return template.replace(":", ":" + folder + "/");
    }

    static String coord(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    public void prepare(ServerPlayer player, ServerLevel level, BlockPos target, String version, boolean fabric, Consumer<String> command) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        // The previous room was verified before this step. Discard its fixture contents
        // before removing the block, or the drops can enter the next room's inventory.
        if (level.getBlockEntity(target) instanceof net.minecraft.world.Container previous) previous.clearContent();
        if (this == WRECK) {
            // Both halves of the wagon were opened and checked together.
            if (level.getBlockEntity(target.south()) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity half)
                half.clearContent();
            level.setBlockAndUpdate(target.south(), Blocks.AIR.defaultBlockState());
        }
        level.setBlockAndUpdate(target, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(target.below(), Blocks.STONE.defaultBlockState());
        // MANOR and TREASURE come from the same building. Keep it intact between visits.
        int height = switch (this) {
            case HUT -> 20;
            case MANOR, TREASURE -> 58;
            case MANSION -> 82;
            case TOWER -> 112;
            case WARSHIP -> 146;
            case HALL -> 28;
            case SHIP, SPIRE -> 70;
            case WARPED -> 111;
            case ARENA -> 168;
            case BREWER -> 232;
            case BEACH -> 32;
            case WITCH -> VillageSites.WITCH_HEIGHT;
            case OASIS -> 112;
            case BASALT -> 142;
            case TRAP -> 170;
            case WAGON -> 30;
            case WRECK -> 60;
            case PUB -> 90;
            case PUZZLE -> 30;
            case DUNGEON -> 70;
            case JUNGLE -> 90;
            case FORTRESS -> 110;
            case LIBRARY -> 130;
            case WITCH_HUT -> 155;
            case CRAWL, CART, MONUMENT -> 0;
        };
        if (this == CART) {
            YungSites.tunnel(level, target, version);
            return;
        }
        if (this == MONUMENT) {
            YungSites.monument(level, target, template, offset);
            if (!matches(level, target)) throw new IllegalStateException("No ocean monument chest");
            return;
        }
        if (this == CRAWL) {
            VillageSites.dungeon(level, target, template);
            return;
        }
        var anchor = target.offset(-16, height, -16);
        // Only the 1.20.1 Fabric pool still generates illager-warship. Newer jars
        // can contain both templates but reference warshipfix in the actual pool.
        boolean legacyShip = fabric && version.equals("1.20.1");
        boolean fixedShip = this == WARSHIP && !legacyShip;
        String structure = template(version, legacyShip);
        var block = fixedShip ? new BlockPos(11, 8, 43) : offset;
        if (this != TREASURE) command.accept("place template " + structure + " " + coord(anchor));
        var source = anchor.offset(block);
        if (!matches(level, source)) throw new IllegalStateException("Unexpected template block in "
                + structure + " at " + block + ": " + level.getBlockState(source));
        if (this == WRECK) HamletSites.shipwreck(level, version, fabric, structure, anchor, source);
        var end = this == WAGON ? source.south() : source;
        command.accept("clone " + coord(source) + " " + coord(end) + " " + coord(target) + " replace");
        if (!matches(level, target)) throw new IllegalStateException("Clone lost " + label);
    }

    public boolean matches(Level level, BlockPos pos) {
        if (this == CART) return YungSites.cart(level, pos) != null;
        if (!lectern()) return block().equals(net.minecraft.core.registries.BuiltInRegistries.BLOCK
                .getKey(level.getBlockState(pos).getBlock()).toString());
        // The client receives HAS_BOOK. The actual stack is sent when the menu opens.
        return hasBook(level, pos, true) && (!(level instanceof ServerLevel)
                || level.getBlockEntity(pos) instanceof LecternBlockEntity stand && stand.getBook().is(book()));
    }

    private static boolean hasBook(Level level, BlockPos pos, boolean present) {
        var state = level.getBlockState(pos);
        return state.is(Blocks.LECTERN) && state.getValue(LecternBlock.HAS_BOOK) == present;
    }

    public static void use(Minecraft mc, BlockPos target) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, target));
    }

    public void open(Minecraft mc, BlockPos target, String version) {
        if (this == CART) HostedInput.interact(mc, YungSites.cart(mc.level, target).getId(), version);
        else use(mc, target);
    }

    public boolean restored(ServerLevel level, BlockPos target, int slot, net.minecraft.world.item.ItemStack original) {
        Object owner = this == CART ? YungSites.cart(level, target) : level.getBlockEntity(target);
        if (this == WAGON) {
            var state = level.getBlockState(target);
            owner = net.minecraft.world.level.block.ChestBlock.getContainer(
                    (net.minecraft.world.level.block.ChestBlock) state.getBlock(), state, level, target, false);
            if (!(owner instanceof net.minecraft.world.Container wagon) || wagon.getContainerSize() != 54) return false;
        }
        return owner instanceof net.minecraft.world.Container container
                && net.minecraft.world.item.ItemStack.matches(original, container.getItem(slot));
    }

    public static boolean reader(Object screen, AbstractContainerMenu menu) {
        return screen instanceof LecternScreen && menu instanceof LecternMenu;
    }

    public java.util.List<Turn> turns() {
        if (this != PUZZLE && this != PUB) return java.util.List.of();
        return java.util.List.of(new Turn(label + "-next", "forwardButton", 1),
                new Turn(label + "-back", "backButton", 0));
    }

    public record Turn(String label, String button, int page) {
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

    public static void take(Screen screen, String version) {
        for (var child : screen.children()) {
            if (child instanceof Button b && b.active && b.visible
                    && b.getMessage().getString().equals(Component.translatable("lectern.take_book").getString())) {
                HostedInput.click(screen, version, b.getX() + b.getWidth() / 2.0, b.getY() + b.getHeight() / 2.0);
                return;
            }
        }
        throw new IllegalStateException("Missing active Take Book control on the publisher lectern");
    }

    public boolean taken(Player player, Level level, BlockPos pos) {
        return player.containerMenu == player.inventoryMenu && player.getInventory().countItem(book()) == 1
                && hasBook(level, pos, false) && (!(level instanceof ServerLevel)
                || level.getBlockEntity(pos) instanceof LecternBlockEntity stand && stand.getBook().isEmpty());
    }

    public int lootSlot(AbstractContainerMenu menu) {
        if (this == BREWER) return menu.slots.size() == 41 && menu.getSlot(0).getItem().is(Items.POTION) ? 0 : -1;
        if (this == TRAP) return menu.slots.size() == 45 && menu.getSlot(0).getItem().is(Items.BUCKET) ? 0 : -1;
        if (this == WAGON) {
            if (menu.slots.size() != 90) return -1;
            // Require both loot rolls and exercise an actual slot in the second half.
            int first = 0;
            while (first < 27 && !menu.getSlot(first).hasItem()) first++;
            if (first == 27) return -1;
            for (int slot = 27; slot < 54; slot++) if (menu.getSlot(slot).hasItem()) return slot;
            return -1;
        }
        if (menu.slots.size() != 63) return -1;
        if (this == BEACH) return menu.getSlot(13).getItem().is(Items.WRITABLE_BOOK) ? 13 : -1;
        for (int slot = 0; slot < 27; slot++) if (menu.getSlot(slot).hasItem()) return slot;
        return -1;
    }
}
