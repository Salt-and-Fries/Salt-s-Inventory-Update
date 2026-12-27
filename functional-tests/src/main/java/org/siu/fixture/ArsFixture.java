package org.siu.fixture;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Item use casts the selected spell. Open the binder through its actual Ars book-key callback. */
public final class ArsFixture {
    public static final String INDEX = "ars_additions:stabilized_warp_index";
    public static final CurioGear BELT = new CurioGear("belt", 0);
    public static final BlockPos REMOTE = new BlockPos(8, 142, 8);
    public static final String JAR = "ars_nouveau:mob_jar";
    public static final String NEXUS = "ars_additions:warp_nexus";
    public static final String DESTINATIONS = "com.github.jarva.arsadditions.client.gui.WarpNexusScreen";
    public static final String SCROLL = "ars_nouveau:warp_scroll";
    private static final String BINDER = "not_enough_glyphs:spell_binder";
    private static final String CURIO = "ars_elemental:curio_bag";
    private static final String CASTER = "ars_elemental:caster_bag";

    private ArsFixture() {}

    /** Book and wheel share the held caster. The table's packet opens a glyph
     * screen and the worn notebook uses the release's native document reader. */
    public enum Page {
        BOOK("book", "book.GuiSpellBook"),
        RADIAL("radial", "radial_menu.GuiRadialMenu"),
        GLYPHS("glyphs", "book.GlyphUnlockMenu"),
        GUIDE("guide", "documentation.IndexScreen");

        public static final String TABLE = "ars_nouveau:scribes_table";
        public final String label;
        private final String screen;

        Page(String label, String screen) {
            this.label = "ars-" + label;
            this.screen = "com.hollingsworth.arsnouveau.client.gui." + screen;
        }

        public String type(String version) {
            return this == GUIDE && version.equals("1.20.1")
                    ? "vazkii.patchouli.client.book.gui.GuiBookLanding" : screen;
        }

        public String item() {
            return this == GUIDE ? "ars_nouveau:worn_notebook" : "ars_nouveau:novice_spell_book";
        }

        public void seed(ServerPlayer player, ServerLevel level, BlockPos pos, Item item, Block table) {
            if (this == GLYPHS) {
                // Keep both halves away from later fixtures. Replacing one half
                // with the nexus drops the table into the player's empty hand.
                pos = pos.north(2);
                level.setBlock(pos, table.defaultBlockState(), 3);
                table.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(table));
            }
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            player.inventoryMenu.broadcastFullState();
        }

        public void open(Minecraft mc, BlockPos pos) {
            if (this == GLYPHS) pos = pos.north(2);
            switch (this) {
                case BOOK -> press("OPEN_BOOK");
                case RADIAL -> press("OPEN_RADIAL_HUD");
                case GLYPHS -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
                case GUIDE -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
        }

        public void close(net.minecraft.client.gui.screens.Screen screen) {
            if (this == RADIAL) press("OPEN_RADIAL_HUD");
            else screen.onClose();
        }

        private static void press(String name) {
            try {
                var bindings = Class.forName("com.hollingsworth.arsnouveau.client.registry.ModKeyBindings");
                HostedInput.press((net.minecraft.client.KeyMapping) bindings.getField(name).get(null));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot press " + name, error);
            }
        }
    }

    public static String menu(String item) {
        return switch (item) {
            case BINDER -> "not_enough_glyphs:spell_holder";
            case CASTER -> "ars_elemental:caster_holder";
            case CURIO -> "ars_elemental:curio_holder";
            default -> throw new IllegalArgumentException(item);
        };
    }

    public static String insert(String item) {
        return switch (item) {
            case BINDER -> "ars_nouveau:spell_parchment";
            case CASTER -> "ars_nouveau:enchanters_shield";
            case CURIO -> "ars_nouveau:dominion_wand";
            default -> throw new IllegalArgumentException(item);
        };
    }

    public static SpiritFixture jar(String name) {
        return switch (name) {
            case "ars-jar" -> SpiritFixture.FOLIOT;
            case "ars-carrier" -> SpiritFixture.TRANSPORTER;
            default -> throw new IllegalArgumentException(name);
        };
    }

    /** Record the player's actual location using the publisher's blank scroll. */
    public static void seedNexus(ServerPlayer player, ServerLevel level, Item scroll) {
        var hand = InteractionHand.MAIN_HAND;
        boolean shifted = player.isShiftKeyDown();
        player.getInventory().clearContent();
        try {
            player.setShiftKeyDown(true);
            player.setItemInHand(hand, new ItemStack(scroll));
            player.gameMode.useItem(player, level, player.getMainHandItem(), hand);
            var bound = player.getMainHandItem();
            if (!bound.is(scroll) || bound.getCount() != 1) throw new IllegalStateException("Missing bound scroll");
            player.setItemInHand(hand, ItemStack.EMPTY);
            player.getInventory().setItem(9, bound);
            player.getInventory().setItem(10, new ItemStack(scroll));
            player.inventoryMenu.broadcastFullState();
        } finally {
            player.setShiftKeyDown(shifted);
        }
    }

    public static boolean nexusLoaded(ServerPlayer player, AbstractContainerMenu menu, Item scroll) {
        return menu.getClass().getName().endsWith(".WarpNexusMenu")
                && menu.slots.size() == 45 && menu.getSlot(0).getItem().is(scroll)
                && menu.getSlot(0).getItem().getCount() == 1 && menu.getSlot(1).getItem().isEmpty()
                && player.getInventory().getItem(9).isEmpty() && player.getInventory().getItem(10).is(scroll)
                && !menu.getSlot(1).mayPlace(player.getInventory().getItem(10))
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static ServerLevel remote(ServerLevel home) {
        return home.getServer().getLevel(Level.NETHER);
    }

    public static boolean prepareRemote(ServerLevel home) {
        var target = remote(home);
        target.setChunkForced(REMOTE.getX() >> 4, REMOTE.getZ() >> 4, true);
        // Forge's lectern drops unresolved Bookwyrm UUIDs immediately. A loaded
        // chunk may not yet have started tracking entities in a fresh dimension.
        return target.isPositionEntityTicking(REMOTE);
    }

    // The target world differs from the player's. Forge 1.20.1 also gives the
    // protected constructor duplicate parameter names in an anonymous subclass.
    private static final class RemoteUse extends UseOnContext {
        RemoteUse(ServerLevel target, ServerPlayer player, ItemStack stack, BlockHitResult hit) {
            super(target, player, InteractionHand.MAIN_HAND, stack, hit);
        }
    }

    /** Bind using the publisher's actual secondary-use callback in a loaded Nether chunk.
     * The player stays in the Overworld and opens the remote block with ordinary item use. */
    public static void bind(ServerPlayer player, ServerLevel home, Block lectern, Item index) {
        var target = remote(home);
        target.setBlock(REMOTE, lectern.defaultBlockState(), 3);
        lectern.setPlacedBy(target, REMOTE, target.getBlockState(REMOTE), player, new ItemStack(lectern.asItem()));
        connect(player, target, REMOTE);
        var stack = new ItemStack(index);
        var hit = new BlockHitResult(Vec3.atCenterOf(REMOTE), Direction.UP, REMOTE, false);
        boolean shift = player.isShiftKeyDown();
        player.getInventory().clearContent();
        try {
            player.setShiftKeyDown(true);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            stack.getItem().useOn(new RemoteUse(target, player, stack, hit));
            player.getInventory().setItem(12, stack.copy());
            player.inventoryMenu.broadcastFullState();
        } finally {
            player.setShiftKeyDown(shift);
        }
    }

    public static void wear(ServerPlayer player) {
        player.getInventory().setItem(12, ItemStack.EMPTY);
        BELT.exchange(player);
    }

    public static void openWorn() {
        try {
            var keys = Class.forName("com.github.jarva.arsadditions.ArsAdditionsClient");
            HostedInput.click((net.minecraft.client.KeyMapping) keys.getField("openTerm").get(null), () -> {});
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot activate the equipped Warp Index", ex);
        }
    }

    public static BlockPos satellite(BlockPos base) { return base.south(2); }
    public static BlockPos hub(BlockPos base) { return satellite(base).east(10); }

    /** Ordinary storage belongs to the actual tile, including after the window closes. */
    public enum Storage {
        REPOSITORY("ars-repository", 54), ALTAR("ars-altar", 27);

        public final String name;
        public final int slot;

        Storage(String name, int cells) {
            this.name = name;
            this.slot = cells - 1;
        }

        public static Storage find(String name) {
            return REPOSITORY.name.equals(name) ? REPOSITORY : ALTAR.name.equals(name) ? ALTAR : null;
        }

        // An altar cell accepts only one ingredient. The other six stay on the cursor.
        public int remainder() { return this == ALTAR ? 6 : 0; }

        public void seed(ServerPlayer player, Level level, BlockPos pos) {
            ((Container) level.getBlockEntity(pos)).clearContent();
            player.getInventory().clearContent();
            player.getInventory().setItem(9, new ItemStack(Items.DIRT, 7));
            player.inventoryMenu.broadcastFullState();
        }

        public boolean loaded(AbstractContainerMenu menu) {
            return menu.slots.size() == slot + 37 && menu.getSlot(slot).getItem().is(Items.DIRT)
                    && menu.getSlot(slot).getItem().getCount() == 7 - remainder();
        }

        public boolean saved(ServerPlayer player, Level level, BlockPos pos, boolean stored, boolean legacyCounter) {
            if (!(level.getBlockEntity(pos) instanceof Container tile) || tile.getContainerSize() != slot + 1) return false;
            int inside = stored ? 7 - remainder() : 0;
            return tile.countItem(Items.DIRT) == inside && tile.getItem(slot).getCount() == inside
                    && player.getInventory().countItem(Items.DIRT) == 7 - inside
                    && player.inventoryMenu.getCarried().isEmpty() && player.containerMenu.getCarried().isEmpty()
                    && (this != REPOSITORY || !legacyCounter || StorageOpeners.count(level, pos) == (stored ? 0 : 1));
        }
    }

    /** Use the publisher's Dominion Wand entry point. The main lectern is
     * intentionally farther from the player than a direct container may be. */
    public static void link(ServerPlayer player, ServerLevel level, BlockPos base, Block lectern) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        var target = hub(base);
        level.setBlock(target, lectern.defaultBlockState(), 3);
        connect(player, level, target);
        var source = satellite(base);
        level.setBlock(source, lectern.defaultBlockState(), 3);
        var tile = level.getBlockEntity(source);
        try {
            tile.getClass().getMethod("onFinishedConnectionFirst", BlockPos.class, Direction.class,
                    LivingEntity.class, Player.class).invoke(tile, target, Direction.UP, null, player);
            if (tile.getClass().getMethod("getMainLectern").invoke(tile) != level.getBlockEntity(target))
                throw new IllegalStateException("Lectern link was not accepted");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot link the remote lectern", error);
        }
    }

    public static void openLink(Minecraft mc, BlockPos base) {
        var source = satellite(base);
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(source), Direction.UP, source, false));
    }

    public static void release(ServerLevel home) {
        var target = remote(home);
        target.removeBlock(REMOTE, false);
        target.removeBlock(REMOTE.below(), false);
        target.setChunkForced(REMOTE.getX() >> 4, REMOTE.getZ() >> 4, false);
    }

    /** A real Bookwyrm, connected using the same endpoint as a Dominion Wand. */
    public static void connect(ServerPlayer player, Level level, BlockPos pos) {
        var barrel = pos.below();
        level.setBlock(barrel, Blocks.BARREL.defaultBlockState(), 3);
        var storage = (Container) level.getBlockEntity(barrel);
        storage.setItem(0, new ItemStack(Items.AMETHYST_SHARD, 7));
        storage.setItem(1, new ItemStack(Items.IRON_INGOT, 3));
        storage.setChanged();
        attach(player, level, pos, barrel, true);
    }

    private static void attach(ServerPlayer player, Level level, BlockPos pos, BlockPos barrel, boolean first) {
        var tile = level.getBlockEntity(pos);
        try {
            if (first) tile.getClass().getMethod("addBookwyrm").invoke(tile);
            tile.getClass().getMethod("onFinishedConnectionLast", BlockPos.class, Direction.class,
                    LivingEntity.class, Player.class).invoke(tile, barrel, Direction.UP, null, player);
            tile.getClass().getMethod("updateItems").invoke(tile);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot connect storage to the lectern", error);
        }
    }

    public static boolean listed(Object screen, AbstractContainerMenu menu) {
        return catalog(menu, 2) && displayed(screen, menu, "", 2);
    }

    /** Amethyst is first even without a filter. Check the text and the visible list. */
    public static boolean filtered(Object screen, AbstractContainerMenu menu) {
        return displayed(screen, menu, "amethyst", 1);
    }

    private static Object field(Object target, String name) {
        for (Class<?> type = target.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(target);
            } catch (NoSuchFieldException inherited) {
                // Forge keeps the storage list and hover on the base classes.
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException(name, failure);
            }
        }
        throw new IllegalStateException("Missing lectern field " + name);
    }

    private static List<?> sorted(Object screen, AbstractContainerMenu menu) {
        try {
            return (List<?>) menu.getClass().getField("itemListClientSorted").get(menu);
        } catch (NoSuchFieldException modern) {
            return (List<?>) field(screen, "itemsSorted");
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot inspect the lectern list", failure);
        }
    }

    private static boolean displayed(Object screen, AbstractContainerMenu menu, String query, int size) {
        return screen != null && sorted(screen, menu).size() == size &&
                ((EditBox) field(screen, "searchField")).getValue().equals(query);
    }

    /** Reopen the satellite after adding 72 entries to the two already present.
     * Nine rows overflow both the three-row and expanded seven-row view. */
    public static final class Shelf {
        public static final int SIZE = 74;
        private final Map<Item, Integer> initial = new HashMap<>();
        private Item target;

        // 5.14.0 negates wheel input before calling the Nuggets slider with
        // invertLecternScrolling off. 4.12.7 subtracts it from currentScroll.
        public static int wheel(String version) { return version.equals("1.20.1") ? -1 : 1; }

        public void fill(ServerPlayer player, Level level, BlockPos base, Function<String, Item> items) {
            var hub = hub(base);
            initial.put(Items.AMETHYST_SHARD, 7);
            initial.put(Items.IRON_INGOT, 3);
            String[] kinds = {"wool", "concrete", "carpet", "terracotta", "dye"};
            var colors = net.minecraft.world.item.DyeColor.values();
            for (int n = 0; n < 3; n++) {
                var barrel = hub.below(n + 2);
                level.setBlock(barrel, Blocks.BARREL.defaultBlockState(), 3);
                var storage = (Container) level.getBlockEntity(barrel);
                for (int slot = 0; slot < 24; slot++) {
                    int index = n * 24 + slot;
                    var item = items.apply("minecraft:" + colors[index % 16].getSerializedName() + "_" + kinds[index / 16]);
                    if (item == Items.AIR || initial.put(item, 4) != null) throw new IllegalStateException("Invalid stock " + index);
                    storage.setItem(slot, new ItemStack(item, 4));
                }
                storage.setChanged();
                attach(player, level, hub, barrel, false);
            }
        }

        private Object entry(AbstractContainerMenu menu, int index) {
            return field(((List<?>) field(menu, "storageSlotList")).get(index), "stack");
        }

        public boolean page(Object screen, AbstractContainerMenu menu, boolean expanded, boolean end) {
            if (!catalog(menu, SIZE) || !displayed(screen, menu, "", SIZE) || menu.getSlot(0).isActive() == expanded)
                return false;
            var list = sorted(screen, menu);
            int size = expanded ? 63 : 27;
            int start = end ? (SIZE + 8) / 9 * 9 - size : 0;
            for (int index = 0; index < size; index++) {
                var item = start + index < SIZE ? list.get(start + index) : null;
                if (entry(menu, index) != item) return false;
            }
            if (end) target = ((ItemStack) field(list.get(SIZE - 1), "stack")).getItem();
            return true;
        }

        public boolean pointed(Object screen, int slot) {
            return (int) field(screen, "slotIDUnderMouse") == slot;
        }

        public boolean held(ItemStack stack) {
            return target != null && stack.is(target) && stack.getCount() == initial.get(target);
        }

        public boolean balanced(Level level, BlockPos base, ItemStack cursor, boolean taken) {
            if (taken ? !held(cursor) : !cursor.isEmpty()) return false;
            var totals = new HashMap<Item, Integer>();
            if (taken) totals.put(cursor.getItem(), cursor.getCount());
            for (int n = 1; n <= 4; n++) {
                var storage = (Container) level.getBlockEntity(hub(base).below(n));
                for (int slot = 0; slot < storage.getContainerSize(); slot++) {
                    var stack = storage.getItem(slot);
                    if (!stack.isEmpty()) totals.merge(stack.getItem(), stack.getCount(), Integer::sum);
                }
            }
            return totals.equals(initial);
        }

        public boolean filteredHead(Object screen, AbstractContainerMenu menu) {
            if (!catalog(menu, SIZE) || !filtered(screen, menu) || entry(menu, 0) != sorted(screen, menu).get(0)
                    || !((ItemStack) field(entry(menu, 0), "stack")).is(Items.AMETHYST_SHARD)
                    || entry(menu, 1) != null) return false;
            target = Items.AMETHYST_SHARD;
            return true;
        }

        public boolean fourRows(Object screen, AbstractContainerMenu menu, boolean end) {
            // "te" selects all concrete and terracotta plus the three remaining white items.
            if (!displayed(screen, menu, "te", 35) || !menu.getSlot(0).isActive()) return false;
            var list = sorted(screen, menu);
            for (int slot = 0; slot < 27; slot++) {
                int index = slot + (end ? 9 : 0);
                if (entry(menu, slot) != (index < list.size() ? list.get(index) : null)) return false;
            }
            return true;
        }
    }

    public static boolean catalog(AbstractContainerMenu menu, int expected) {
        try {
            return ((List<?>) menu.getClass().getField("itemList").get(menu)).size() == expected;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing terminal listing", error);
        }
    }

    public static boolean filled(AbstractContainerMenu menu) {
        if (!menu.getSlot(0).getItem().is(Items.AMETHYST_BLOCK)) return false;
        int inputs = 0;
        for (int index = 1; index <= 9; index++) {
            var stack = menu.getSlot(index).getItem();
            if (stack.isEmpty()) continue;
            if (!stack.is(Items.AMETHYST_SHARD) || stack.getCount() != 1) return false;
            inputs++;
        }
        return inputs == 4;
    }

    public static boolean conserved(ServerPlayer player, Level level, BlockPos pos, AbstractContainerMenu menu, boolean crafted) {
        var barrel = (Container) level.getBlockEntity(pos.below());
        int shards = barrel.countItem(Items.AMETHYST_SHARD) + player.getInventory().countItem(Items.AMETHYST_SHARD);
        for (int index = 1; index <= 9; index++) {
            var stack = menu.getSlot(index).getItem();
            if (!stack.isEmpty() && !stack.is(Items.AMETHYST_SHARD)) return false;
            shards += stack.getCount();
        }
        return shards == (crafted ? 3 : 7) && barrel.countItem(Items.IRON_INGOT) == 3
                && player.getInventory().countItem(Items.AMETHYST_BLOCK) == (crafted ? 1 : 0)
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    public static boolean stored(Level level, BlockPos pos, int count, boolean expanded) {
        var storage = (Container) level.getBlockEntity(pos.below());
        if (storage.countItem(Items.AMETHYST_SHARD) != count || storage.countItem(Items.IRON_INGOT) != 3) return false;
        var tile = level.getBlockEntity(pos);
        try {
            var settings = tile.getClass().getField("sortSettings").get(tile);
            if (settings.getClass().isRecord())
                return (boolean) settings.getClass().getMethod("expanded").invoke(settings) == expanded;
            return settings.getClass().getField("expanded").getBoolean(settings) == expanded;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing terminal sort settings", error);
        }
    }

    public static void open(Minecraft mc, String item) {
        if (!BINDER.equals(item)) {
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            return;
        }
        ItemStack stack = mc.player.getMainHandItem();
        try {
            stack.getItem().getClass().getMethod("onOpenBookMenuKeyPressed", ItemStack.class, Player.class)
                .invoke(stack.getItem(), stack, mc.player);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot open the spell binder", failure);
        }
    }
}
