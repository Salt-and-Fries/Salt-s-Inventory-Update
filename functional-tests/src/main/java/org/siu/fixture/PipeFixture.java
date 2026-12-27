package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A connected, upgraded extractor. The opening click targets the arm, not the junction. */
public final class PipeFixture {
    public static final String UPGRADES = "dev.technici4n.moderndynamics.client.compat.jei.UpgradeCategory";
    private static final Direction SIDE = Direction.SOUTH;

    private PipeFixture() {}

    public static void place(Level level, BlockPos pos, Block pipe, Item upgrade) {
        try {
            // The previous case owns an upgrade. Breaking the pipe first would
            // drop that upgrade into the next case's otherwise empty hotbar.
            var old = level.getBlockEntity(pos);
            if (old != null && old.getClass().getName().startsWith("de.maxhenkel.pipez.")) {
                old.getClass().getMethod("setUpgradeItem", Direction.class, ItemStack.class)
                        .invoke(old, SIDE, ItemStack.EMPTY);
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(pos.south(), Blocks.BARREL.defaultBlockState(), 3);
            connect(level, pos, pipe, SIDE);
            var tile = level.getBlockEntity(pos);
            tile.getClass().getMethod("setUpgradeItem", Direction.class, ItemStack.class)
                    .invoke(tile, SIDE, new ItemStack(upgrade));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot prepare the extracting arm", e);
        }
    }

    static void connect(Level level, BlockPos pos, Block pipe, Direction input, Direction... outputs)
            throws ReflectiveOperationException {
        var property = pipe.getClass().getMethod("getProperty", Direction.class);
        var state = pipe.defaultBlockState().setValue((BooleanProperty) property.invoke(pipe, input), true);
        for (var output : outputs) state = state.setValue((BooleanProperty) property.invoke(pipe, output), true);
        level.setBlock(pos, state, 3);
        pipe.getClass().getMethod("setExtracting", Level.class, BlockPos.class, Direction.class, boolean.class)
                .invoke(pipe, level, pos, input, true);
    }

    public static String attachment(String label) {
        return "moderndynamics:" + label.substring(label.lastIndexOf('-') + 1);
    }

    public static void prepareIo(net.minecraft.server.level.ServerPlayer player, Level level,
                                 BlockPos pos, Block pipe, Item attachment, String name) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.south(), Blocks.BARREL.defaultBlockState(), 3);
        level.setBlock(pos, pipe.defaultBlockState(), 3);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(attachment));
        if (name.equals(EXTRACTOR) || name.equals(FLUID)) {
            player.getInventory().setItem(9, new ItemStack(Items.HOPPER));
            player.getInventory().setItem(10, name.equals(FLUID)
                    ? new ItemStack(Items.WATER_BUCKET) : new ItemStack(Items.DIAMOND, 13));
            if (name.equals(EXTRACTOR)) player.getInventory().setItem(11, new ItemStack(Items.COMPARATOR));
        }
        player.inventoryMenu.broadcastFullState();
    }

    public static final String EXTRACTOR = "pipe-md-item-extractor";
    public static final String FLUID = "pipe-md-fluid-extractor";

    public static boolean extractor(String name) {
        return EXTRACTOR.equals(name) || FLUID.equals(name) || "pipe-universal".equals(name);
    }

    public record Modes(List<Enum<?>> choices, int limit) { }

    public static Modes modes(String name, AbstractContainerMenu menu) {
        if (name.equals("pipe-universal")) return new Modes(List.of(Control.SIGNAL.value(menu),
                Control.DISTRIBUTION.value(menu), Control.FILTER.value(menu)), 0);
        var inversion = (Enum<?>) setting(menu, "getFilterMode");
        return name.equals(FLUID) ? new Modes(List.of(inversion), 0) : new Modes(List.of(inversion,
                (Enum<?>) setting(menu, "getFilterNbt"), (Enum<?>) setting(menu, "getRoutingMode")),
                (int) setting(menu, "getMaxItemsExtracted"));
    }

    private static Object setting(AbstractContainerMenu menu, String name) {
        try {
            return menu.getClass().getMethod(name).invoke(menu);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read attachment setting " + name, e);
        }
    }

    public static boolean advanced(AbstractContainerMenu menu) {
        return menu.getSlot(37).getItem().is(Items.COMPARATOR) && (boolean) setting(menu, "isAdvancedBehaviorAllowed");
    }

    public enum FlowButton {
        LESS("getMaxItemsExtracted", 144, 64, -1),
        MORE("getMaxItemsExtracted", 160, 64, 1),
        LIMIT("getMaxItemsExtracted", 144, 64, -1),
        MATCH("getFilterMode", 62, 92, 0),
        NBT("getFilterNbt", 88, 92, 0),
        ROUTE("getRoutingMode", 114, 92, 0),
        FLUID_MATCH("getFilterMode", 88, 92, 0);

        private final String getter;
        public final int x, y;
        private final int delta;

        FlowButton(String getter, int x, int y, int delta) {
            this.getter = getter;
            this.x = x;
            this.y = y;
            this.delta = delta;
        }

        public String label() { return "pipe-md-button-" + name().toLowerCase(java.util.Locale.ROOT); }
        public Object value(AbstractContainerMenu menu) { return setting(menu, getter); }
        public boolean changed(AbstractContainerMenu menu, Object before) {
            var now = value(menu);
            return delta == 0 ? !now.equals(before) : (int) now == (int) before + delta;
        }
    }

    public static boolean restored(String name, String version, net.minecraft.world.entity.player.Player player,
                                   AbstractContainerMenu menu, Modes expected) {
        if (!expected.equals(modes(name, menu))) return false;
        if (name.equals("pipe-universal")) {
            return routed(player, menu)
                    && (classic(version) ? catalogSaved(menu) : finalStock(player, menu));
        }
        if (EXTRACTOR.equals(name) && (!advanced(menu) || player.getInventory().countItem(Items.COMPARATOR) != 0)) return false;
        if (FLUID.equals(name) || version.equals("1.20.1")) return extracted(player, menu, FLUID.equals(name), true);
        return sampledCatalog(menu) && high(menu) && upgraded(menu) && menu.getCarried().isEmpty()
                && player.getInventory().countItem(Items.DIAMOND) == 13
                && player.getInventory().countItem(Items.CRAFTING_TABLE) == 0;
    }

    private static boolean sampledCatalog(AbstractContainerMenu menu) {
        var sample = menu.getSlot(40).getItem();
        return sample.is(Items.CRAFTING_TABLE) && sample.getCount() == 1;
    }

    public static void use(net.minecraft.client.Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit(pos));
    }

    public static boolean upgraded(AbstractContainerMenu menu) {
        return menu.getSlot(36).getItem().is(Items.HOPPER)
                && menu.getSlot(44).isActive() && !menu.getSlot(45).isActive();
    }

    public static boolean sampled(AbstractContainerMenu menu, boolean fluid, boolean filled) {
        var slot = menu.getSlot(40);
        if (!fluid) return filled ? slot.getItem().is(Items.DIAMOND) : !slot.hasItem();
        // A fluid sample lives on the attachment. Its slot stack stays empty.
        try {
            var filter = slot.getClass().getMethod("getFilter");
            var value = filter.getReturnType().getMethod("getFluid").invoke(filter.invoke(slot));
            return !slot.hasItem() && value == (filled ? net.minecraft.world.level.material.Fluids.WATER
                    : net.minecraft.world.level.material.Fluids.EMPTY);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read fluid sample", e);
        }
    }

    public static boolean high(AbstractContainerMenu menu) {
        try {
            var mode = (Enum<?>) menu.getClass().getMethod("getRedstoneMode").invoke(menu);
            return mode.name().equals("REQUIRES_HIGH");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing extractor redstone mode", e);
        }
    }

    public static boolean extracted(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu,
                                    boolean fluid, boolean filled) {
        var stock = fluid ? Items.WATER_BUCKET : Items.DIAMOND;
        int count = fluid ? 1 : 13;
        var stack = player.getInventory().getItem(10);
        return sampled(menu, fluid, filled) && high(menu) && upgraded(menu)
                && menu.getCarried().isEmpty() && player.getInventory().getItem(9).isEmpty()
                && stack.is(stock) && stack.getCount() == count && player.getInventory().countItem(stock) == count;
    }

    public static void mount(net.minecraft.client.Minecraft mc, BlockPos pos) {
        // Ordinary right-click on the pipe core, then aim for the installed arm.
        mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, 0.18), SIDE, pos, false));
    }

    public static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, 0.40), Direction.UP, pos, false);
    }

    public static final String ITEM = "minecraft:stone";

    public static boolean classic(String version) {
        return version.equals("1.20.1") || version.equals("1.21.1");
    }

    public static net.minecraft.client.gui.components.EditBox itemField(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField("item");
            field.setAccessible(true);
            return (net.minecraft.client.gui.components.EditBox) field.get(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing item field", e);
        }
    }

    public static final String TOOL = "pipez:filter_destination_tool";

    private static Object destination(AbstractContainerMenu menu) throws ReflectiveOperationException {
        var pipe = (net.minecraft.world.level.block.entity.BlockEntity) menu.getClass().getMethod("getPipe").invoke(menu);
        // The barrel attached to the tested arm, from its north face.
        return Class.forName("de.maxhenkel.pipez.DirectionalPosition").getConstructor(BlockPos.class, Direction.class)
                .newInstance(pipe.getBlockPos().south(), Direction.NORTH);
    }

    private static Class<?> tool() throws ClassNotFoundException {
        return Class.forName("de.maxhenkel.pipez.items.FilterDestinationToolItem");
    }

    public static void quickStock(net.minecraft.server.level.ServerPlayer player, AbstractContainerMenu menu, Item item) {
        try {
            var stack = new ItemStack(item);
            var target = destination(menu);
            tool().getMethod("setDestination", ItemStack.class, target.getClass()).invoke(null, stack, target);
            player.getInventory().setItem(13, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot mark the connected barrel", failure);
        }
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
        player.getInventory().setItem(11, new ItemStack(Items.EMERALD, 4));
        player.getInventory().setItem(12, new ItemStack(Items.GOLD_INGOT, 5));
        player.containerMenu.broadcastFullState();
    }

    private static Object destinationOf(Object filter) throws ReflectiveOperationException {
        return Class.forName("de.maxhenkel.pipez.Filter").getMethod("getDestination").invoke(filter);
    }

    public static boolean routeEdit(AbstractContainerMenu menu, boolean set) {
        try {
            var filter = menu.getClass().getMethod("getFilter").invoke(menu);
            var actual = destinationOf(filter);
            return set ? destination(menu).equals(actual) : actual == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the destination well", failure);
        }
    }

    public static boolean routed(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu) {
        try {
            var expected = destination(menu);
            var stack = player.getInventory().getItem(13);
            var rows = (List<?>) read(menu, "getFilters");
            if (stack.getCount() != 1 || !tool().isInstance(stack.getItem()) || player.getInventory().countItem(stack.getItem()) != 1
                    || !expected.equals(tool().getMethod("getDestination", ItemStack.class).invoke(null, stack))
                    || rows.isEmpty() || !expected.equals(destinationOf(rows.get(0)))) return false;
            for (int i = 1; i < rows.size(); i++) if (destinationOf(rows.get(i)) != null) return false;
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot check the stored route", failure);
        }
    }

    public static boolean quickSaved(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu) {
        var stack = player.getInventory().getItem(9);
        return stack.is(Items.DIAMOND) && stack.getCount() == 3 && player.getInventory().countItem(Items.DIAMOND) == 3
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && saved(menu, ITEM, "minecraft:diamond");
    }

    public static int tab(Object screen) {
        try {
            var index = screen.getClass().getDeclaredField("currentindex");
            index.setAccessible(true);
            return index.getInt(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the pipe tab", failure);
        }
    }

    public static boolean listState(Object screen, String getter, int expected) {
        try {
            var field = screen.getClass().getDeclaredField("filterList");
            field.setAccessible(true);
            var list = field.get(screen);
            return (int) list.getClass().getMethod(getter).invoke(list) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the current filter list", failure);
        }
    }

    public static boolean originalFilter(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu) {
        return menu.getCarried().isEmpty() && player.getInventory().getItem(11).getCount() == 4
                && player.getInventory().getItem(11).is(Items.EMERALD)
                && player.getInventory().getItem(12).getCount() == 5 && player.getInventory().getItem(12).is(Items.GOLD_INGOT)
                && saved(menu, ITEM, "minecraft:diamond", "minecraft:emerald", "minecraft:gold_ingot");
    }

    public static boolean finalStock(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu) {
        var inventory = player.getInventory();
        return inventory.countItem(Items.DIAMOND) == 3 && inventory.countItem(Items.EMERALD) == 4
                && inventory.countItem(Items.GOLD_INGOT) == 5 && player.inventoryMenu.getCarried().isEmpty()
                && saved(menu, "minecraft:diamond", "minecraft:emerald", "minecraft:gold_ingot");
    }

    public static boolean catalogSaved(AbstractContainerMenu menu) {
        return saved(menu, "minecraft:diamond", "minecraft:emerald", "minecraft:gold_ingot", "minecraft:crafting_table");
    }

    public enum Control {
        SIGNAL("getRedstoneMode", 17), DISTRIBUTION("getDistribution", 41), FILTER("getFilterMode", 65);

        private final String getter;
        public final int y;
        Control(String getter, int y) { this.getter = getter; this.y = y; }

        public Enum<?> value(AbstractContainerMenu menu) { return (Enum<?>) read(menu, getter); }
    }

    private static Object read(AbstractContainerMenu menu, String getter) {
        try {
            var pipe = menu.getClass().getMethod("getPipe").invoke(menu);
            var types = (Object[]) pipe.getClass().getMethod("getPipeTypes").invoke(pipe);
            var method = pipe.getClass().getMethod(getter, Direction.class, types.getClass().getComponentType());
            return method.invoke(pipe, SIDE, types[0]);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Pipez " + getter, failure);
        }
    }

    public static boolean saved(AbstractContainerMenu menu, String... expected) {
        try {
            var filters = (List<?>) read(menu, "getFilters");
            if (filters.size() != expected.length) return false;
            var name = Class.forName("de.maxhenkel.pipez.corelib.tag.Tag").getMethod("getName");
            for (int i = 0; i < filters.size(); i++) {
                var row = filters.get(i);
                var tag = row.getClass().getMethod("getTag").invoke(row);
                if (!expected[i].equals(name.invoke(tag).toString())) return false;
            }
            return menu.getCarried().isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the server-side item pipe filter", failure);
        }
    }

    public static Button button(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            var button = (Button) field.get(screen);
            if (button == null || !button.active || !button.visible) throw new IllegalStateException("Unavailable " + name);
            return button;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing " + name, e);
        }
    }
}
