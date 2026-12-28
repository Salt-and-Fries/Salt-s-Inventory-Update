package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Block;

/** One real research entry is enough to distinguish a learned paper from ordinary storage. */
public final class AstralFixture {
    private static final String MOD = "hellfirepvp.astralsorcery.";
    public static final String TOME = "astralsorcery:tome";
    public static final String PAPER = "astralsorcery:constellation_paper";
    public static final String PAGES = "astralsorcery:tome_papers";
    public static final List<String> TIERS = List.of("illumination", "resonance", "luminance", "radiance");
    public static final int FIRST = 36;
    public static final int FOCUS = 69;
    public static final String CRYSTAL = "astralsorcery:attuned_rock_crystal";
    public static final String RESONANCE = "astralsorcery:altar_resonance";

    private AstralFixture() {}

    public static void learn(ServerPlayer player, Item tome) {
        try {
            var holder = Class.forName(MOD + "common.lib.ConstellationsAS").getField("AEVITAS").get(null);
            Class.forName(MOD + "common.research.ResearchHelper")
                .getMethod("memorizeConstellation", ServerPlayer.class,
                        Class.forName(MOD + "common.constellation.BaseConstellation"))
                .invoke(null, player, ((Supplier<?>) holder).get());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot teach the Aevitas paper", error);
        }
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tome));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean reader(Object screen, boolean paper) {
        if (screen == null) return false;
        String root = MOD + "client.screen.";
        String name = screen.getClass().getName();
        return paper ? name.equals(root + "ScreenConstellationPaper") : name.startsWith(root + "tome.Tome");
    }

    public static boolean learned(AbstractContainerMenu menu, Item paper) {
        return menu.slots.size() == FIRST + 1 && menu.getSlot(FIRST).getItem().is(paper)
                && menu.getSlot(FIRST).getClass().getName().equals(MOD + "common.container.slot.ConstellationPaperSlot");
    }

    public static void holdPaper(ServerPlayer player, Item paper) {
        var inventory = player.getInventory();
        var sample = inventory.getItem(9);
        if (!sample.is(paper) || sample.getCount() != 1) throw new IllegalStateException("Missing learned paper");
        inventory.setItem(9, player.getMainHandItem());
        player.setItemInHand(InteractionHand.MAIN_HAND, sample);
        player.inventoryMenu.broadcastFullState();
    }

    public static void materials(ServerPlayer player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static int slots(String name) {
        return switch (name) {
            case "astral-illumination" -> 45;
            case "astral-resonance" -> 53;
            case "astral-luminance", "astral-radiance" -> 70;
            default -> throw new IllegalArgumentException(name);
        };
    }

    public static boolean three(ItemStack stack) {
        return stack.is(Items.IRON_INGOT) && stack.getCount() == 3;
    }

    public static boolean state(ServerPlayer player, AbstractContainerMenu menu, boolean inserted) {
        var inventory = player.getInventory().getItem(9);
        var grid = menu.getSlot(FIRST).getItem();
        return (inserted ? three(grid) && inventory.isEmpty() : three(inventory) && grid.isEmpty())
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static final class Focus {
        private ItemStack unbound;
        private ItemStack expected;

        public void seed(ServerPlayer player, Item crystal) {
            try {
                var component = Class.forName(MOD + "common.component.AttunedConstellationComponent")
                        .getConstructor(Class.forName(MOD + "common.constellation.BaseConstellation"))
                        .newInstance(((Supplier<?>) Class.forName(MOD + "common.lib.ConstellationsAS")
                                .getField("AEVITAS").get(null)).get());
                var key = (Supplier<?>) Class.forName(MOD + "common.lib.DataComponentsAS")
                        .getField("ATTUNED_CONSTELLATION").get(null);
                // RockCrystalItem assigns random crystal attributes on its first
                // server tick. Compare the exact stacks after that initialization.
                unbound = initialized(player, crystal, 10);
                expected = initialized(player, crystal, 11);
                ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class)
                        .invoke(expected, key.get(), component);
                player.getInventory().setItem(10, unbound.copy());
                player.getInventory().setItem(11, expected.copy());
                player.inventoryMenu.broadcastFullState();
            } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
        }

        private static ItemStack initialized(ServerPlayer player, Item crystal, int slot) throws ReflectiveOperationException {
            var stack = new ItemStack(crystal);
            crystal.getClass().getMethod("inventoryTick", ItemStack.class, net.minecraft.world.level.Level.class,
                    net.minecraft.world.entity.Entity.class, int.class, boolean.class)
                    .invoke(crystal, stack, player.level(), player, slot, false);
            return stack;
        }

        public boolean empty(Player player, AbstractContainerMenu menu) {
            return menu.getSlot(FOCUS).getItem().isEmpty() && menu.getSlot(FOCUS).mayPlace(expected)
                    && !menu.getSlot(FOCUS).mayPlace(player.getInventory().getItem(10))
                    && valid(player, menu, false);
        }

        public boolean valid(Player player, AbstractContainerMenu menu, boolean inAltar) {
            var inventory = player.getInventory();
            for (int i = FIRST; i < FOCUS; i++) if (menu.getSlot(i).hasItem()) return false;
            var focus = menu.getSlot(FOCUS).getItem();
            return three(inventory.getItem(9)) && ItemStack.matches(inventory.getItem(10), unbound)
                    && ItemStack.matches(inAltar ? focus : inventory.getItem(11), expected)
                    && (inAltar ? inventory.getItem(11) : focus).isEmpty()
                    && inventory.countItem(expected.getItem()) == (inAltar ? 1 : 2)
                    && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
        }
    }

    public static final String WAND = "astralsorcery:wand";

    public static void wand(ServerPlayer player, Item wand) {
        if (player.isCreative()) throw new IllegalStateException("Creative wand use auto-builds the pattern");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(wand));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean preview(net.minecraft.client.Minecraft mc, boolean visible) {
        var bars = HudEvidence.events(mc.gui).values().stream()
                .filter(event -> event.getClass().getName().equals("hellfirepvp.observerlib.client.util.SimpleBossInfo"))
                .toList();
        if (!visible) return bars.isEmpty();
        return bars.size() == 1 && bars.get(0) instanceof net.minecraft.world.BossEvent bar
                && !bar.getName().getString().isBlank() && bar.getProgress() >= 0 && bar.getProgress() < 1;
    }

    /** Install the publisher's real pattern. Its structure observer decides which menu opens. */
    public static void expand(ServerPlayer player, BlockPos origin, Block resonance) {
        var level = (ServerLevel) player.level();
        player.teleportTo(origin.getX() - 0.5, origin.getY(), origin.getZ() + 0.5);
        try {
            var pattern = Class.forName(MOD + "common.structure.PatternAltarT2Expanded").getConstructor().newInstance();
            var place = pattern.getClass().getMethod("place", LevelWriter.class, BlockPos.class, Predicate.class);
            // Lay the supports first and put the actual altar down last.
            for (int y = -1; y <= 1; y++) {
                int row = origin.getY() + y;
                Predicate<BlockPos> layer = p -> p.getY() == row && !p.equals(origin);
                place.invoke(pattern, level, origin, layer);
            }
            level.setBlock(origin, resonance.defaultBlockState(), 3);
            resonance.setPlacedBy(level, origin, level.getBlockState(origin), player, new ItemStack(resonance.asItem()));
            var offsets = (Map<?, ?>) Class.forName(MOD + "common.tile.TileAltar").getMethod("getRelayGridOffsets").invoke(null);
            relay(level, origin.offset((BlockPos) offsets.get(6)), Items.EMERALD);
            relay(level, origin.offset((BlockPos) offsets.get(24)), Items.DIAMOND);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    private static void relay(ServerLevel level, BlockPos pos, Item item) throws ReflectiveOperationException {
        var tile = level.getBlockEntity(pos);
        if (tile == null) throw new IllegalStateException("Missing Focus Relay at " + pos);
        var data = tile.getClass().getMethod("getTileData").invoke(tile);
        var contents = data.getClass().getMethod("getInventory").invoke(data);
        var remainder = (ItemStack) contents.getClass().getMethod("insertItem", int.class, ItemStack.class, boolean.class)
                .invoke(contents, 0, new ItemStack(item), false);
        if (!remainder.isEmpty()) throw new IllegalStateException("Relay refused " + item);
        tile.getClass().getMethod("markForUpdate").invoke(tile);
    }

    public static boolean expanded(Player player, AbstractContainerMenu menu) {
        if (menu.slots.size() != 69) return false;
        for (int slot = 45; slot <= 68; slot++) {
            var cell = menu.getSlot(slot);
            var item = cell.getItem();
            if (cell.mayPickup(player) || cell.mayPlace(new ItemStack(Items.IRON_INGOT))) return false;
            if (slot == 45 || slot == 68) {
                if (item.getCount() != 1 || !item.is(slot == 45 ? Items.EMERALD : Items.DIAMOND)) return false;
            } else if (!item.isEmpty()) return false;
        }
        return player.getInventory().countItem(Items.DIAMOND) == 0 && player.getInventory().countItem(Items.EMERALD) == 0
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }
}
