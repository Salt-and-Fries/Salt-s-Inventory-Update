package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Place the actual forge pattern and combustion chamber. The subsequent
 * player clicks go through the mod's own pattern and POI checks. */
public final class ForbiddenFixture {
    public static final String ROOT = "forbidden_arcanus:";
    public static final String SMELTER = ROOT + "clibano_center";
    public static final String RESEARCH = ROOT + "research_desk";
    public static final String WAND = ROOT + "wand_desk";
    public static final String RELIC = ROOT + "artisan_relic";
    private static final String[] BASE = {
            "***PPP***", "*PPPAPPP*", "*PAPPPAP*", "PPPPCPPPP", "PAPCACPAP",
            "PPPPCPPPP", "*PAPPPAP*", "*PPPAPPP*", "***PPP***"
    };

    private ForbiddenFixture() {}

    public static String forge(String mc) {
        return ROOT + "hephaestus_forge" + (mc.equals("1.21.1") ? "_tier_1" : "");
    }

    public static void place(ServerPlayer player, ServerLevel world, BlockPos origin, String id, String mc,
                             Function<String, Block> registry) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.inventoryMenu.broadcastFullState();
        if (id.equals(SMELTER)) {
            clibano(world, origin.north(), registry, mc.equals("26.3"));
            return;
        }
        if (id.equals(forge(mc))) {
            Block a = part(registry, (mc.equals("1.20.1") ? "arcane" : "gilded") + "_chiseled_polished_darkstone");
            Block c = part(registry, "chiseled_arcane_polished_darkstone");
            Block p = part(registry, "polished_darkstone");
            for (int row = 0; row < BASE.length; row++) {
                for (int col = 0; col < BASE[row].length(); col++) {
                    char value = BASE[row].charAt(col);
                    if (value == '*') continue;
                    Block stone = value == 'P' ? p : value == 'A' ? a : c;
                    world.setBlock(origin.offset(col - 4, -1, row - 4), stone.defaultBlockState(), 2);
                }
            }
        }
        Block block = registry.apply(id);
        world.setBlock(origin, block.defaultBlockState(), 3);
        block.setPlacedBy(world, origin, world.getBlockState(origin), player, new ItemStack(block.asItem()));
    }

    public static String tierFiveBlock(String mc) {
        return mc.equals("1.21.1") ? ROOT + "hephaestus_forge_tier_5" : forge(mc);
    }

    /** Retain the assembled base. The 1.21.1 forge has a distinct block per
     * tier. Other releases represent the same upgrade on the block state. */
    public static void upgrade(ServerPlayer player, ServerLevel world, BlockPos origin, String mc, Block block, Item relic) {
        var state = world.getBlockState(origin);
        if (block == Blocks.AIR || relic == Items.AIR || player.containerMenu != player.inventoryMenu
                || !player.getInventory().getItem(10).isEmpty())
            throw new IllegalStateException("Cannot prepare the final forge tier");
        if (mc.equals("1.21.1")) {
            world.setBlock(origin, block.defaultBlockState(), 3);
            block.setPlacedBy(world, origin, world.getBlockState(origin), player, new ItemStack(block.asItem()));
        } else {
            if (!state.is(block)) throw new IllegalStateException("Lost the assembled forge");
            String key = mc.equals("1.20.1") ? "tier" : "forge_tier";
            world.setBlock(origin, highest(state, block.getStateDefinition().getProperty(key)), 3);
        }
        player.getInventory().setItem(10, new ItemStack(relic));
        player.inventoryMenu.broadcastFullState();
    }

    private static <T extends Comparable<T>> BlockState highest(BlockState state, Property<T> tier) {
        return state.setValue(tier, tier.getValue("5").orElseThrow());
    }

    public static boolean fifth(AbstractContainerMenu menu, String mc) {
        try {
            var accessor = menu.getClass().getMethod(mc.startsWith("26.") ? "getTier" : "getLevel");
            return ((Enum<?>) accessor.invoke(menu)).name().equals("FIVE") && menu.getSlot(3).isActive();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the forge tier", failure);
        }
    }

    public static boolean relic(ServerPlayer player, AbstractContainerMenu menu, String mc, Item relic, boolean installed) {
        var socket = menu.getSlot(3).getItem();
        var supply = player.getInventory().getItem(10);
        var item = installed ? socket : supply;
        return fifth(menu, mc) && conserved(player, menu, 4, 0) && item.is(relic) && item.getCount() == 1
                && (installed ? supply : socket).isEmpty() && player.getInventory().countItem(relic) == (installed ? 0 : 1);
    }

    public static void click(Minecraft mc, BlockPos origin) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(origin), Direction.UP, origin, false));
    }

    /** The 1.21.1 desk is disabled outright. Preview enables the modern blocks
     * but only the Wand Desk provides a menu on these releases. */
    public static boolean gated(String label, boolean preview) {
        return label.equals("fa-research") || !preview && label.equals("fa-wand");
    }

    /** Equivalent to the publisher's feature-only preview pack. This applies to
     * the disposable fapreview world exclusively, never the ordinary fixtures. */
    public static WorldDataConfiguration preview(Block desk) {
        var baseline = WorldDataConfiguration.DEFAULT;
        if (desk == Blocks.AIR || desk.isEnabled(baseline.enabledFeatures()))
            throw new IllegalStateException("Missing or unexpectedly enabled Wand Desk");
        return new WorldDataConfiguration(baseline.dataPacks(), baseline.enabledFeatures().join(desk.requiredFeatures()));
    }

    public static boolean denied(ServerPlayer player, ServerLevel level, BlockPos origin, Block block, boolean preview) {
        if (player.containerMenu != player.inventoryMenu || !level.getBlockState(origin).is(block)
                || block.isEnabled(level.enabledFeatures()) != preview) return false;
        return !preview || level.getBlockEntity(origin) instanceof MenuProvider provider
                && provider.createMenu(0, player.getInventory(), player) == null;
    }

    public static boolean activated(Minecraft mc, BlockPos origin) {
        var state = mc.level.getBlockState(origin);
        var property = state.getBlock().getStateDefinition().getProperty("activated");
        return property instanceof net.minecraft.world.level.block.state.properties.BooleanProperty flag
                && state.getValue(flag);
    }

    /** Seed the actual publisher storage, not its client mirror. */
    public static void insert(ServerLevel world, BlockPos origin, String mc, int amount) {
        insert(world, origin, mc, amount, "IRON");
    }

    /** A new entry may be fully consumed between two visible snapshots.
     * The publisher keeps that zero balance in the material list. */
    public static void deplete(ServerLevel world, BlockPos origin, String mc) {
        insert(world, origin, mc, 1, "ARCANE_CRYSTAL");
        insert(world, origin, mc, -1, "ARCANE_CRYSTAL");
    }

    public static boolean depleted(AbstractContainerMenu menu) {
        try {
            var data = menu.getClass().getMethod("getStoredMaterials").invoke(menu);
            var rows = (List<?>) data.getClass().getMethod("getAll").invoke(data);
            if (rows.size() != 2) return false;
            var amount = rows.get(0).getClass().getMethod("amount");
            return (int) amount.invoke(rows.get(0)) == 4 && (int) amount.invoke(rows.get(1)) == 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the depleted material", failure);
        }
    }

    /** The original eleven materials and three alloys need four rows. Keep
     * the amounts below every crafting threshold while exercising selection. */
    public static void fillBrowser(ServerLevel world, BlockPos origin, String mc) {
        insert(world, origin, mc, 1, "ARCANE_CRYSTAL", "RUNE", "COAL", "GOLD", "COPPER",
                "LAPIS_LAZULI", "DIAMOND", "EMERALD", "NETHERITE", "ASTERITE");
    }

    private static void insert(ServerLevel world, BlockPos origin, String mc, int amount, String... names) {
        boolean legacy = mc.equals("1.21.1");
        String base = "com.stal111.forbidden_arcanus.";
        try {
            var key = net.minecraft.resources.ResourceKey.class;
            var type = Class.forName(base + "core.registry.FARegistries")
                    .getField(legacy ? "RESIDUE_TYPE" : "MOLTEN_MATERIAL_TYPE").get(null);
            var types = Class.forName(base + (legacy ? "data.residue.ModResidueTypes"
                    : "common.block.entity.clibano.material.BuiltinMoltenMaterialTypes"));
            var registry = net.minecraft.core.RegistryAccess.class.getMethod(legacy ? "registryOrThrow" : "lookupOrThrow", key)
                    .invoke(world.registryAccess(), type);
            var resolve = net.minecraft.core.Registry.class.getMethod(legacy ? "getHolderOrThrow" : "getOrThrow", key);
            var tile = world.getBlockEntity(origin.north());
            var data = tile.getClass().getMethod(legacy ? "getResiduesStorage" : "getStoredMaterials").invoke(tile);
            var add = data.getClass().getMethod(legacy ? "increaseType" : "insert", net.minecraft.core.Holder.class, int.class);
            for (String name : names) add.invoke(data, resolve.invoke(registry, types.getField(name).get(null)), amount);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot insert into the real Clibano storage", failure);
        }
    }

    /** Original slot coordinates in the material browser include its live
     * scroll offset. Compare the publisher's actual recipe key on both sides. */
    public record Alloy(int x, int y, Object choice) {
        private static Object read(Object owner, String name) throws ReflectiveOperationException {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        }

        public static Alloy last(Object screen) {
            try {
                var browser = screen.getClass().getMethod("getMaterialList").invoke(screen);
                var slots = (List<?>) read(browser, "slots");
                int max = (int) read(browser, "maxScroll");
                if (max <= 0 || slots.size() != 14 || (int) read(browser, "scrollAmount") != max)
                    throw new IllegalStateException("Expected the bottom of 14 material and alloy rows, found "
                            + slots.size() + " slots at " + read(browser, "scrollAmount") + "/" + max);
                var last = (AbstractWidget) slots.get(slots.size() - 1);
                if (!last.getClass().getSimpleName().equals("AlloySlot"))
                    throw new IllegalStateException("Last cell is not an alloy");
                var content = last.getClass().getDeclaredMethod("getSlotContent");
                content.setAccessible(true);
                return new Alloy(last.getX() - (int) read(browser, "xOrigin") - 135 + last.getWidth() / 2,
                        last.getY() - (int) read(browser, "yOrigin") + last.getHeight() / 2, content.invoke(last));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect material browser", failure);
            }
        }

        /** Move the 37-pixel thumb to the end of its 118-pixel track.
         * Confirm a real held gesture and release in the original component. */
        public boolean drag(Screen host, Object screen, String mc, double x, double y) {
            int left = InputConstants.MOUSE_BUTTON_LEFT;
            double endY = y + 82;
            try {
                var browser = screen.getClass().getMethod("getMaterialList").invoke(screen);
                if ((int) read(browser, "scrollAmount") != 0 || (boolean) read(browser, "scrolling"))
                    throw new IllegalStateException("Expected an idle scrollbar at the top after reopening");
                host.mouseMoved(x, y);
                HostedInput.transition(host, mc, x, y, left, 0, true);
                try {
                    if (!(boolean) read(browser, "scrolling") || (int) read(browser, "scrollAmount") != 0)
                        throw new IllegalStateException("Did not grab the top of the Clibano scrollbar");
                    var info = Class.forName("net.minecraft.client.input.MouseButtonInfo");
                    var button = info.getConstructor(int.class, int.class).newInstance(left, 0);
                    var event = Class.forName("net.minecraft.client.input.MouseButtonEvent");
                    var move = event.getConstructor(double.class, double.class, info).newInstance(x, endY, button);
                    host.mouseMoved(x, endY);
                    Screen.class.getMethod("mouseDragged", event, double.class, double.class)
                            .invoke(host, move, 0D, endY - y);
                    if (!last(screen).equals(this)) throw new IllegalStateException("Drag did not reach the selected alloy");
                } finally {
                    HostedInput.transition(host, mc, x, endY, left, 0, false);
                }
                boolean released = !(boolean) read(browser, "scrolling");
                host.mouseMoved(x, y);
                if (!last(screen).equals(this)) throw new IllegalStateException("Scrollbar followed motion after release");
                return released && !(boolean) read(browser, "scrolling");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot drag the Clibano scrollbar", failure);
            }
        }

        public boolean hovered(Object screen) {
            try {
                var browser = screen.getClass().getMethod("getMaterialList").invoke(screen);
                var slots = (List<?>) read(browser, "slots");
                return ((AbstractWidget) slots.get(slots.size() - 1)).isHovered() && last(screen).equals(this);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the alloy tooltip target", failure);
            }
        }

        public boolean selected(AbstractContainerMenu menu) {
            try {
                var state = menu.getClass().getMethod("getSelectedMaterialState").invoke(menu);
                var storage = menu.getClass().getMethod("getStoredMaterials").invoke(menu);
                return Optional.of(choice).equals(state.getClass().getMethod("getSelected").invoke(state))
                        && ((List<?>) storage.getClass().getMethod("getAll").invoke(storage)).size() == 11;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read the selected output", failure);
            }
        }
    }

    public static void wand(ServerLevel world, BlockPos pos, ServerPlayer player, Function<String, Item> item) {
        try {
            var tile = world.getBlockEntity(pos);
            tile.getClass().getMethod("setItem", ItemStack.class)
                    .invoke(tile, new ItemStack(item.apply(ROOT + "oak_wand")));
            var materials = new WandParts(item);
            player.getInventory().setItem(9, new ItemStack(materials.spruce()));
            player.getInventory().setItem(10, new ItemStack(materials.crystal()));
            player.getInventory().setItem(11, new ItemStack(materials.deorum()));
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot place wand on original desk", failure);
        }
    }

    public static boolean tab(AbstractContainerMenu menu, String expected) {
        try {
            var tab = menu.getClass().getMethod("getActiveTab").invoke(menu);
            return expected.equals(tab.getClass().getMethod("name").invoke(tab));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the active Wand Desk tab", failure);
        }
    }

    /** All three choices must survive in the output. The shared fixture also
     * compiles for versions without data components or the Wand Desk. */
    public record WandParts(Item spruce, Item crystal, Item deorum) {
        public WandParts(Function<String, Item> item) {
            this(item.apply(ROOT + "spruce_wand"), item.apply(ROOT + "arcane_crystal"), item.apply(ROOT + "deorum_ingot"));
        }

        public boolean ready(AbstractContainerMenu menu) {
            return menu.getCarried().isEmpty() && menu.getSlot(1).getItem().is(crystal)
                    && menu.getSlot(2).getItem().is(deorum) && menu.getSlot(3).getItem().is(spruce);
        }

        public boolean crafted(AbstractContainerMenu menu) {
            var wand = menu.getSlot(0).getItem();
            if (!wand.is(spruce) || wand.getCount() != 1 || !menu.getCarried().isEmpty()
                    || menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem() || menu.getSlot(3).hasItem()) return false;
            try {
                var components = Class.forName("com.stal111.forbidden_arcanus.core.init.ModDataComponents");
                var get = ItemStack.class.getMethod("get", java.util.function.Supplier.class);
                var provides = components.getField("PROVIDES_WAND_MATERIAL").get(null);
                var pommel = get.invoke(new ItemStack(crystal), provides);
                var transition = get.invoke(new ItemStack(deorum), provides);
                return pommel != null && pommel.equals(get.invoke(wand, components.getField("POMMEL_MATERIAL").get(null)))
                        && transition != null && transition.equals(get.invoke(wand, components.getField("TRANSITION_MATERIAL").get(null)));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the crafted wand", failure);
            }
        }

        public boolean spent(ServerPlayer player) {
            var stock = player.getInventory();
            return player.inventoryMenu.getCarried().isEmpty() && stock.countItem(crystal) == 0
                    && stock.countItem(deorum) == 0 && stock.countItem(spruce) == 0;
        }
    }

    public static boolean conserved(ServerPlayer player, AbstractContainerMenu menu, int slot, int deposited) {
        var stack = menu.getSlot(slot).getItem();
        var inventory = player.getInventory().getItem(9);
        return stack.getCount() == deposited && (deposited == 0 || stack.is(Items.COAL))
                && inventory.is(Items.COAL) && inventory.getCount() == 3 - deposited
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    private static Block part(Function<String, Block> registry, String id) {
        Block block = registry.apply(ROOT + id);
        if (block == null || block == Blocks.AIR) throw new IllegalStateException("Missing part " + id);
        return block;
    }

    // 26.3 records the replaced block and center on each frame during formation.
    // Native clicks now resolve the main part through this link.
    private static void linkFrame(ServerLevel level, BlockPos pos, BlockPos center,
                                  net.minecraft.world.level.block.state.BlockState previous) {
        var frame = level.getBlockEntity(pos);
        if (frame == null) throw new IllegalStateException("Missing Clibano frame at " + pos);
        try {
            var type = Class.forName("com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoFrameBlockEntity$FrameData");
            var link = type.getConstructor(net.minecraft.world.level.block.state.BlockState.class, BlockPos.class)
                    .newInstance(previous, center);
            frame.getClass().getMethod("setFrameData", type).invoke(frame, link);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot link Clibano frame at " + pos, failure);
        }
    }

    private static void clibano(ServerLevel level, BlockPos center, Function<String, Block> registry, boolean linkFrames) {
        for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            String kind = switch (Math.abs(x) + Math.abs(y) + Math.abs(z)) {
                case 3 -> "corner";
                case 2 -> y == 0 ? "side_horizontal" : "side_vertical";
                case 1 -> "center";
                default -> "main_part";
            };
            Block block = part(registry, "clibano_" + kind);
            BlockPos pos = center.offset(x, y, z);
            var previous = level.getBlockState(pos);
            level.setBlock(pos, block.defaultBlockState(), 2);
            if (linkFrames && !pos.equals(center)) linkFrame(level, pos, center, previous);
        }
        var tile = level.getBlockEntity(center);
        if (tile == null) throw new IllegalStateException("Missing Clibano main part");
        try {
            tile.getClass().getMethod("setFrontDirection", Direction.class).invoke(tile, Direction.SOUTH);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot set Clibano front", failure);
        }
    }
}
