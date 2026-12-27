package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Shared Ender IO interactions for the unmodified and desktop clients. */
public final class EnderIoFixture {
    public static final String SELECTOR = "enderio:coordinate_selector";
    public static final String PRINTOUT = "enderio:location_printout";
    public static final int BUTTON_X = 162;
    public static final int IO_Y = 33;
    public static final String SMELTER = "eio-alloy_smelter";
    public static final String PANEL = "eio-control-io";

    public static final String TOTEMIC = "enderio_endergy:totemic_capacitor";

    private EnderIoFixture() {}

    public static net.minecraft.world.inventory.Slot capacitor(AbstractContainerMenu menu) {
        return menu.slots.stream().filter(slot -> slot.x == 8 && slot.y == 89).findFirst().orElseThrow();
    }

    public static boolean installed(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player player,
                                    net.minecraft.world.item.Item item, boolean expected) {
        var held = player.getInventory().getItem(9);
        var socket = capacitor(menu).getItem();
        return menu.getCarried().isEmpty() && (boolean) read(menu, "isCapacitorInstalled") == expected
                && (expected ? held.isEmpty() && socket.is(item) && socket.getCount() == 1
                             : socket.isEmpty() && held.is(item) && held.getCount() == 1);
    }

    public static void prepareSelector(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.Item item) {
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(item));
        player.getInventory().setItem(9, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PAPER, 2));
        player.inventoryMenu.broadcastFullState();
    }

    public static void useSelector(net.minecraft.client.Minecraft minecraft, net.minecraft.core.BlockPos origin) {
        var pos = origin.below();
        minecraft.gameMode.useItemOn(minecraft.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0),
                        net.minecraft.core.Direction.UP, pos, false));
    }

    public static void holdPrintout(net.minecraft.world.entity.player.Player player,
                                    net.minecraft.world.item.Item printout, boolean secondSheet) {
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (!stack.is(printout)) continue;
            player.getInventory().setItem(i, player.getMainHandItem());
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
            if (secondSheet) player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, stack.copy());
            player.inventoryMenu.broadcastFullState();
            return;
        }
        throw new IllegalStateException("Printed sheet missing");
    }

    public static boolean renamed(net.minecraft.world.entity.player.Player player, boolean secondSheet) {
        var paper = player.getInventory().getItem(9);
        return paper.is(net.minecraft.world.item.Items.PAPER) && paper.getCount() == 1
                && "Home2".equals(player.getMainHandItem().getHoverName().getString())
                && (!secondSheet || "Home".equals(player.getOffhandItem().getHoverName().getString()));
    }

    public static void typeName(net.minecraft.client.gui.screens.Screen screen, String text) {
        try {
            var base = net.minecraft.client.gui.screens.Screen.class;
            try {
                var key = base.getMethod("charTyped", char.class, int.class);
                for (char c : text.toCharArray()) key.invoke(screen, c, 0);
            } catch (NoSuchMethodException modern) {
                var event = Class.forName("net.minecraft.client.input.CharacterEvent");
                var key = base.getMethod("charTyped", event);
                var constructor = event.getConstructor(int.class);
                for (char c : text.toCharArray()) key.invoke(screen, constructor.newInstance((int) c));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Coordinate selector keyboard input failed", failure);
        }
    }

    public static boolean named(AbstractContainerMenu menu, net.minecraft.core.BlockPos origin) {
        return "Home".equals(read(menu, "getName")) && origin.below().equals(read(read(menu, "getSelection"), "pos"));
    }

    /** 6.2.18-beta serializes a location only when its sheet already has one.
     * Assert the actual output, even on the original where a fresh sheet is blank. */
    public static boolean forgeLocation(net.minecraft.world.entity.player.Player player,
                                        net.minecraft.world.item.Item printout, net.minecraft.core.BlockPos origin,
                                        boolean original) {
        try {
            var type = Class.forName("com.enderio.base.common.item.misc.LocationPrintoutItem");
            var selection = type.getMethod("getSelection", net.minecraft.world.item.ItemStack.class);
            for (int i = 0; i < 36; i++) {
                var stack = player.getInventory().getItem(i);
                if (!stack.is(printout)) continue;
                var location = (java.util.Optional<?>) selection.invoke(null, stack);
                if (original) return location.isEmpty();
                return location.isPresent() && origin.below().equals(read(location.get(), "pos"))
                        && "minecraft:overworld".equals(read(location.get(), "level").toString());
            }
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Ender IO 6 printout", failure);
        }
    }

    /** Separate input for the original rename path. A blank printout cannot open it. */
    public static void existingForgeSheet(net.minecraft.world.entity.player.Player player,
                                           net.minecraft.world.item.Item printout, net.minecraft.core.BlockPos origin) {
        try {
            var sheet = new net.minecraft.world.item.ItemStack(printout);
            var tag = (net.minecraft.nbt.CompoundTag) sheet.getClass()
                    .getMethod("getOrCreateTagElement", String.class).invoke(sheet, "CoordinateSelection");
            tag.putString("Level", "minecraft:overworld");
            tag.put("BlockPos", (net.minecraft.nbt.CompoundTag) net.minecraft.nbt.NbtUtils.class
                    .getMethod("writeBlockPos", net.minecraft.core.BlockPos.class).invoke(null, origin.below()));
            sheet.getClass().getMethod("setHoverName", net.minecraft.network.chat.Component.class)
                    .invoke(sheet, net.minecraft.network.chat.Component.literal("Home"));
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sheet);
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare the existing Ender IO 6 sheet", failure);
        }
    }

    public static boolean printed(net.minecraft.world.entity.player.Player player, net.minecraft.world.item.Item printout) {
        int sheets = 0;
        int printed = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(net.minecraft.world.item.Items.PAPER)) sheets += stack.getCount();
            if (stack.is(printout)) {
                if (!stack.getHoverName().getString().equals("Home")) return false;
                printed += stack.getCount();
            }
        }
        return sheets == 1 && printed == 1;
    }

    public static String filterMenu(String item, String version) {
        if (version.equals("1.20.1")) {
            if (item.equals("enderio:basic_item_filter") || item.equals("enderio:advanced_item_filter"))
                return "enderio:item_filter";
            if (item.equals("enderio:basic_fluid_filter")) return "enderio:fluid_filter";
        }
        if (item.equals("enderio:basic_chemical_filter")) return "enderio:chemical_filter";
        if (item.equals("enderio:redstone_counting_filter")) return "enderio:redstone_count_filter";
        if (item.startsWith("enderio:redstone_") && !item.equals("enderio:redstone_timer_filter"))
            return "enderio:redstone_and_filter";
        return item;
    }

    public static Edit edit(String id, String version) {
        boolean legacy = version.equals("1.20.1");
        return switch (id) {
            case "enderio:advanced_item_filter" -> new Edit(Items.DIAMOND, 2, legacy);
            case "enderio:basic_fluid_filter" -> new Edit(Items.WATER_BUCKET, 1, legacy);
            case "enderio:entity_filter" -> new Edit(Items.PIG_SPAWN_EGG, 1, true);
            default -> null;
        };
    }

    public record Edit(Item item, int rows, boolean legacy) {
        // A filled soul vial has animated enchantment foil. Keep the foil enabled but
        // give both clients the same animation phase while comparing the reopened slot.
        @SuppressWarnings("unchecked")
        public Runnable alignFoil(net.minecraft.client.Minecraft mc) {
            if (item != Items.PIG_SPAWN_EGG) return () -> {};
            var speed = (net.minecraft.client.OptionInstance<Double>) read(mc.options, "glintSpeed");
            double previous = speed.get();
            speed.set(0.0);
            return () -> speed.set(previous);
        }

        public int sampleSlot() { return legacy ? rows * 5 + 9 : rows * 9; }
        public int toggleX() { return legacy ? 118 : item == Items.WATER_BUCKET ? 148 : 130; }
        public int toggleY() { return legacy ? 64 : 35 + 18 * rows; }

        public net.minecraft.world.item.ItemStack sample() {
            return new net.minecraft.world.item.ItemStack(item, item == Items.DIAMOND ? 7 : 1);
        }

        public boolean matches(AbstractContainerMenu menu) {
            var slot = menu.getSlot(0);
            if (item == Items.PIG_SPAWN_EGG) {
                var entry = ((List<?>) read(read(menu, "getFilter"), "getEntries")).get(0);
                return ((java.util.Optional<?>) read(entry, "getEntityType"))
                        .map(Object::toString).filter("minecraft:pig"::equals).isPresent();
            }
            if (item == Items.WATER_BUCKET) {
                Object resource = legacy ? ((List<?>) read(read(menu, "getFilter"), "getEntries")).get(0)
                        : read(slot, "getResource");
                return read(resource, "getFluid") == net.minecraft.world.level.material.Fluids.WATER;
            }
            return slot.getItem().is(net.minecraft.world.item.Items.DIAMOND) && slot.getItem().getCount() == 1;
        }

        public boolean inverted(AbstractContainerMenu menu) {
            return Boolean.TRUE.equals(legacy ? read(read(menu, "getFilter"), "isInvert") : read(menu, "isInverted"));
        }

        public boolean saved(AbstractContainerMenu menu) {
            var inventory = menu.getSlot(sampleSlot()).getItem();
            return matches(menu) && inverted(menu) && inventory.is(sample().getItem())
                    && inventory.getCount() == sample().getCount() && menu.getCarried().isEmpty();
        }
    }

    public static List<Setting> settings() {
        return List.of(new Setting("mode", "getMode", 69), new Setting("redstone", "getRedstoneControl", 51));
    }

    /** Build a real bundle beside a powered inventory. Resolve its datapack keys
     * through the running level, as the publisher's GameTests do. */
    public static final class Bundle {
        public static final String NAME = "eio-conduit";
        public static final String FILTER = "enderio:basic_item_filter";
        private static final net.minecraft.core.Direction SIDE = net.minecraft.core.Direction.SOUTH;
        public enum Extension {
            CHEMICAL("Chemical", "mekanism:basic_chemical_tank"), HEAT("Heat", "mekanism:resistive_heater");

            public final String kind;
            public final String machine;
            public final String label;

            Extension(String kind, String machine) {
                this.kind = kind;
                this.machine = machine;
                label = "eio-conduit-" + name().toLowerCase(java.util.Locale.ROOT);
            }
        }

        private final Extension extension;
        private boolean initial;
        private net.minecraft.world.phys.BlockHitResult hit;

        public Bundle() { this(null); }
        public Bundle(Extension extension) { this.extension = extension; }

        public void place(net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer player,
                          net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.Block conduit,
                          net.minecraft.world.level.block.Block machine, net.minecraft.world.item.Item filter) {
            try {
                player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                player.inventoryMenu.broadcastFullState();
                level.removeBlock(pos, false);
                level.setBlock(pos.south(), machine.defaultBlockState(), 3);
                if (extension == Extension.CHEMICAL) {
                    // Bare setBlock leaves every Mekanism tank face at NONE. Apply the same
                    // default side configuration the BlockItem supplies on player placement.
                    var tank = level.getBlockEntity(pos.south());
                    tank.getClass().getMethod("applyComponentsFromItemStack", net.minecraft.world.item.ItemStack.class)
                            .invoke(tank, new net.minecraft.world.item.ItemStack(machine));
                }
                level.setBlock(pos, conduit.defaultBlockState(), 3);
                var bundle = level.getBlockEntity(pos);
                if (bundle.getClass().getName().startsWith("com.enderio.conduits.")) {
                    placeForge(bundle, player, pos, filter);
                    level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 3);
                    return;
                }
                var key = net.minecraft.resources.ResourceKey.class;
                var conduitKeys = Class.forName(extension == null ? "com.enderio.enderio.init.EIOConduits"
                        : "com.enderio.modded_conduits.common.modules.mekanism.MekanismModule");
                var registryKey = Class.forName("com.enderio.enderio.api.EnderIORegistries$Keys").getField("CONDUIT").get(null);
                var registry = net.minecraft.core.RegistryAccess.class;
                java.lang.reflect.Method lookup, holder;
                try {
                    lookup = registry.getMethod("registryOrThrow", key);
                    holder = net.minecraft.core.Registry.class.getMethod("getHolderOrThrow", key);
                } catch (NoSuchMethodException modern) {
                    lookup = registry.getMethod("lookupOrThrow", key);
                    holder = net.minecraft.core.Registry.class.getMethod("getOrThrow", key);
                }
                var types = lookup.invoke(level.registryAccess(), registryKey);
                String keyName = extension == null ? "ITEM" : extension.name();
                var selected = holder.invoke(types, conduitKeys.getField(keyName).get(null));
                var add = bundle.getClass().getMethod("addConduit", net.minecraft.core.Holder.class,
                        net.minecraft.core.Direction.class, net.minecraft.world.entity.player.Player.class);
                add.invoke(bundle, selected, SIDE, player);
                if (extension == null) {
                    var energy = holder.invoke(types, conduitKeys.getField("ENERGY").get(null));
                    add.invoke(bundle, energy, SIDE, player);
                }
                if (extension != Extension.HEAT) {
                    var inventory = bundle.getClass().getMethod("getConnectionInventory", net.minecraft.core.Holder.class,
                            net.minecraft.core.Direction.class).invoke(bundle, selected, SIDE);
                    Class.forName("net.neoforged.neoforge.items.IItemHandlerModifiable")
                            .getMethod("setStackInSlot", int.class, net.minecraft.world.item.ItemStack.class)
                            .invoke(inventory, 1, new net.minecraft.world.item.ItemStack(filter));
                }
                var shape = read(bundle, "getShape");
                var find = shape.getClass().getMethod("getConnectionFromHit", net.minecraft.core.BlockPos.class,
                        net.minecraft.world.phys.HitResult.class);
                // Use the actual offset of the selected pipe, independent of the bundle's axis.
                var voxels = (net.minecraft.world.phys.shapes.VoxelShape) shape.getClass()
                        .getMethod("getShapeFor", net.minecraft.core.Holder.class).invoke(shape, selected);
                for (var box : voxels.toAabbs()) {
                    var test = new net.minecraft.world.phys.BlockHitResult(box.getCenter().add(
                            net.minecraft.world.phys.Vec3.atLowerCornerOf(pos)), SIDE.getOpposite(), pos, false);
                    var connection = find.invoke(shape, pos, test);
                    if (connection != null && read(connection, "getSecond") == selected && read(connection, "getFirst") == SIDE) {
                        hit = test;
                        return;
                    }
                }
                throw new IllegalStateException("No " + keyName + " connection to " + machine + " in " + voxels.toAabbs());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Could not prepare Ender IO bundle", failure);
            }
        }

        private void placeForge(Object entity, net.minecraft.server.level.ServerPlayer player,
                                net.minecraft.core.BlockPos pos, net.minecraft.world.item.Item filter)
                throws ReflectiveOperationException {
            var types = Class.forName("com.enderio.conduits.common.init.EIOConduitTypes");
            var add = entity.getClass().getMethod("addType", Class.forName("com.enderio.api.conduit.ConduitType"),
                    net.minecraft.world.entity.player.Player.class);
            var item = read(types.getField("ITEM").get(null), "get");
            add.invoke(entity, item, player);
            add.invoke(entity, read(types.getField("ENERGY").get(null), "get"), player);
            player.getInventory().setItem(9, filter.getDefaultInstance());
            player.inventoryMenu.broadcastFullState();

            // Locate the exposed item pipe, avoiding the shared face plate at the block boundary.
            var shape = read(entity, "getShape");
            var conduit = shape.getClass().getMethod("getConduit", net.minecraft.core.BlockPos.class,
                    net.minecraft.world.phys.HitResult.class);
            var face = shape.getClass().getMethod("getDirection", net.minecraft.core.BlockPos.class,
                    net.minecraft.world.phys.HitResult.class);
            for (int x = 1; x < 16; x++) for (int y = 1; y < 16; y++) {
                var point = net.minecraft.world.phys.Vec3.atLowerCornerOf(pos).add(x / 16d, y / 16d, 12 / 16d);
                var test = new net.minecraft.world.phys.BlockHitResult(point, SIDE.getOpposite(), pos, false);
                if (conduit.invoke(shape, pos, test) == item && face.invoke(shape, pos, test) == SIDE) {
                    hit = test;
                    return;
                }
            }
            throw new IllegalStateException("No accessible Forge item conduit on the smelter face");
        }

        public void open(net.minecraft.client.Minecraft mc) {
            mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        }

        public static boolean is(AbstractContainerMenu menu, String kind) {
            if (!menu.getClass().getSimpleName().equals("ConduitMenu")) return false;
            if (legacy(menu))
                return read(menu, "getConduitType").getClass().getSimpleName().equals(kind + "ConduitType")
                        && read(menu, "getDirection") == SIDE && connected(menu).size() == 2;
            var conduit = (net.minecraft.core.Holder<?>) read(menu, "getConduit");
            return conduit.value().getClass().getSimpleName().equals(kind + "Conduit")
                    && read(menu, "getSide") == SIDE
                    && connected(menu).size() == (kind.equals("Chemical") || kind.equals("Heat") ? 1 : 2);
        }

        private static boolean legacy(AbstractContainerMenu menu) {
            return menu.getClass().getName().startsWith("com.enderio.conduits.");
        }

        private static List<?> connected(AbstractContainerMenu menu) {
            if (legacy(menu)) return (List<?>) read(read(read(menu, "getBlockEntity"), "getBundle"), "getTypes");
            return (List<?>) read(menu, "getConnectedConduits");
        }

        public static int otherTab(AbstractContainerMenu menu) {
            return 1 - connected(menu).indexOf(read(menu, legacy(menu) ? "getConduitType" : "getConduit"));
        }

        public static boolean inserting(AbstractContainerMenu menu) {
            if (legacy(menu)) {
                var bundle = read(read(menu, "getBlockEntity"), "getBundle");
                try {
                    var state = bundle.getClass().getMethod("getConnectionState", net.minecraft.core.Direction.class,
                            Class.forName("com.enderio.api.conduit.ConduitType")).invoke(bundle, SIDE, read(menu, "getConduitType"));
                    return (boolean) read(state, "isInsert");
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Missing Forge channel", failure);
                }
            }
            return (boolean) read(read(menu, "connectionConfig"), "isInsert");
        }

        public static boolean installed(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player player,
                                        net.minecraft.world.item.Item filter) {
            if (!is(menu, "Item") || !player.getInventory().getItem(9).isEmpty() || !menu.getCarried().isEmpty()) return false;
            int amount = 0;
            for (var slot : menu.slots) {
                if (slot.container == player.getInventory() || !slot.getItem().is(filter)) continue;
                if (!slot.mayPickup(player)) return false;
                amount += slot.getItem().getCount();
            }
            return amount == 1;
        }

        public void remember(AbstractContainerMenu menu) { initial = inserting(menu); }
        public boolean changed(AbstractContainerMenu menu) { return inserting(menu) != initial; }
    }

    private static Object read(Object owner, String getter) {
        try {
            return owner.getClass().getMethod(getter).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(getter, failure);
        }
    }

    public static List<Signal> signals(String label) {
        return switch (label) {
            case "eio-redstone_timer_filter" -> List.of(new Signal("ticks", "getMaxTicks", 81, 0));
            case "eio-redstone_counting_filter" -> List.of(
                    new Signal("count", "getMaxCount", 103, 0),
                    new Signal("color", "getChannel", 36, 23));
            case "eio-redstone_and_filter" -> List.of(
                    new Signal("first", "getFirstChannel", 51, 23),
                    new Signal("second", "getSecondChannel", 111, 83));
            default -> List.of();
        };
    }

    public static final class Signal {
        public final String label;
        public final int x;
        public final int y;
        private final String getter;
        private final int nativeDyeX;
        private Object before;
        private Object after;

        private Signal(String name, String getter, int x, int nativeDyeX) {
            this.label = "eio-signal-" + name;
            this.getter = getter;
            this.x = x;
            this.y = nativeDyeX == 0 ? 10 : name.equals("color") ? 18 : 8;
            this.nativeDyeX = nativeDyeX;
        }

        public boolean number() { return nativeDyeX == 0; }

        private Object value(AbstractContainerMenu menu) {
            return read(read(menu, getter.equals("getFirstChannel") || getter.equals("getSecondChannel") ? "getChannels" : "getFilter"), getter);
        }

        public void start(AbstractContainerMenu menu) { before = value(menu); }

        public void adjust(AbstractContainerScreen<?> screen, java.util.function.BiConsumer<Integer, Integer> click,
                           String version) {
            start(screen.getMenu());
            if (number()) {
                boolean timer = version.equals("1.20.1") && getter.equals("getMaxTicks");
                click.accept(timer ? 120 : 115, timer ? 50 : 30);
                typeName(screen, "7");
                click.accept(timer ? 95 : 90, timer ? 72 : 51);
            } else if (!version.equals("1.21.1")) {
                click.accept(nativeDyeX, 38);
            } else {
                scrollPicker(screen, nativeDyeX, 38);
            }
        }

        public boolean changed(AbstractContainerMenu menu) {
            after = value(menu);
            return number() ? after.equals((int) before * 10 + 7) : !after.equals(before);
        }

        public boolean stored(AbstractContainerMenu menu) {
            return after != null && !after.equals(before) && after.equals(value(menu));
        }
    }

    private static void scrollPicker(AbstractContainerScreen<?> screen, int x, int y) {
        try {
            screen.getClass().getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                    .invoke(screen, (double) ((int) read(screen, "getGuiLeft") + x),
                            (double) ((int) read(screen, "getGuiTop") + y), 0.0, -1.0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot scroll Ender IO picker", failure);
        }
    }

    /** Range changes travel through menu buttons and sync back through the block entity. */
    public enum Range {
        SHOW("show", 162, 42, 5, true),
        SMALLER("smaller", 148, 46, 4, true),
        LARGER("larger", 148, 38, 5, true),
        HIDE("hide", 162, 42, 5, false);

        public final String label;
        public final int x;
        public final int y;
        private final int radius;
        private final boolean visible;

        Range(String action, int x, int y, int radius, boolean visible) {
            label = "eio-niard-" + action;
            this.x = x;
            this.y = y;
            this.radius = radius;
            this.visible = visible;
        }

        public boolean matches(AbstractContainerMenu menu) {
            return matches(menu, radius);
        }

        public boolean originalClientMatches(AbstractContainerMenu menu, String minecraft) {
            // 8.2.15-beta's native client falls back to the maximum after hiding the default range.
            // The original server and both sides of SIU must still report the selected radius.
            return matches(menu, this == HIDE && minecraft.equals("1.21.1") ? 7 : radius);
        }

        private boolean matches(AbstractContainerMenu menu, int expectedRadius) {
            return (int) read(read(menu, "getBlockEntity"), "getRange") == expectedRadius
                    && (boolean) read(menu, "isRangeVisible") == visible;
        }
    }

    public static final class Setting {
        public final String name;
        public final int y;
        private final String getter;
        private Object original;
        private Object selected;

        private Setting(String name, String getter, int y) {
            this.name = "eio-control-" + name;
            this.getter = getter;
            this.y = y;
        }

        public void start(AbstractContainerMenu menu) {
            original = read(menu, getter);
        }

        public int optionOffset() {
            return ((Enum<?>) original).ordinal() == 0 ? 23 : -21;
        }

        public void pick(AbstractContainerScreen<?> screen,
                         java.util.function.BiConsumer<Integer, Integer> click) {
            start(screen.getMenu());
            click.accept((int) read(screen, "getGuiLeft") + BUTTON_X + optionOffset(),
                    (int) read(screen, "getGuiTop") + y + 29);
        }

        public void wheel(AbstractContainerScreen<?> screen) {
            start(screen.getMenu());
            scrollPicker(screen, BUTTON_X, y);
        }

        public boolean changed(AbstractContainerMenu menu) {
            selected = read(menu, getter);
            return selected != null && selected != original;
        }

        public boolean stored(AbstractContainerMenu menu) {
            return selected != null && selected != original && read(read(menu, "getBlockEntity"), getter) == selected;
        }
    }
}
