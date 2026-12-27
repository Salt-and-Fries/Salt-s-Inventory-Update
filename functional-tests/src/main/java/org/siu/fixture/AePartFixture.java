package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;

/** Mount addon parts on the powered fixture in place of its wireless access point. */
public final class AePartFixture {
    public static final String FLOW_TERMINAL = "appliedflowanalytics:flow_terminal";

    private AePartFixture() {}

    public static Slot firstSlot(AbstractContainerMenu menu, String semantic) {
        try {
            var semantics = Class.forName("appeng.menu.SlotSemantics");
            var role = semantics.getField(semantic).get(null);
            var getter = menu.getClass().getMethod("getSlotSemantic", Slot.class);
            for (var slot : menu.slots) if (role.equals(getter.invoke(menu, slot))) return slot;
            throw new IllegalStateException(menu.getClass() + " has no " + semantic + " slot");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + semantic + " slots", failure);
        }
    }

    public static boolean receivedFlowSnapshot(Object screen) {
        try {
            var received = screen.getClass().getDeclaredField("initialSnapshotReceived");
            received.setAccessible(true);
            return received.getBoolean(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Applied Flow Analytics snapshot", failure);
        }
    }

    public static List<FlowEdit> flowEdits(String item) {
        return switch (item) {
            case "appliedflowanalytics:flow_level_emitter" -> List.of(new FlowEdit("amount", null, "Amount"));
            case "appliedflowanalytics:flow_monitor" -> List.of(new FlowEdit("interval", "GRANULARITY", "Granularity"),
                    new FlowEdit("curve", "LINE_STYLE", "LineStyle"));
            default -> List.of();
        };
    }

    /** Compare the client setting to the actual mounted part after the click. */
    public static final class FlowEdit {
        public final String label;
        private final String setting;
        private final String property;
        private Object before, after;

        private FlowEdit(String name, String setting, String property) {
            this.label = "ae2-flow-" + name;
            this.setting = setting;
            this.property = property;
        }

        public void press(AbstractContainerScreen<?> screen, BiConsumer<Integer, Integer> click) {
            before = value(screen.getMenu());
            if (setting == null) {
                try {
                    int x = (int) screen.getClass().getMethod("getGuiLeft").invoke(screen);
                    int y = (int) screen.getClass().getMethod("getGuiTop").invoke(screen);
                    click.accept(x + 58, y + 26);
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot locate Flow Level Emitter", failure);
                }
                return;
            }
            var widget = screen.children().stream().filter(AbstractWidget.class::isInstance)
                    .map(AbstractWidget.class::cast).filter(w -> w.visible && w.active
                            && w.getClass().getSimpleName().equals(property + "SideButtonWidget")).findFirst().orElseThrow();
            click.accept(widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
        }

        private Object value(Object menu) {
            try {
                if (setting == null) return menu.getClass().getMethod("getAmount").invoke(menu);
                var config = menu.getClass().getMethod("getConfigManager").invoke(menu);
                var field = Class.forName("com.ultramega.appliedflowanalytics.support.FlowSettings").getField(setting);
                return Class.forName("appeng.api.util.IConfigManager")
                        .getMethod("getSetting", Class.forName("appeng.api.config.Setting")).invoke(config, field.get(null));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read " + label, failure);
            }
        }

        public boolean changed(Object menu) {
            after = value(menu);
            return !after.equals(before);
        }

        public boolean stored(Object menu) {
            try {
                var part = menu.getClass().getMethod("getHost").invoke(menu);
                return after.equals(part.getClass().getMethod("get" + property).invoke(part));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read mounted part for " + label, failure);
            }
        }
    }

    private static Object key(Item item) throws ReflectiveOperationException {
        return Class.forName("appeng.api.stacks.AEItemKey").getMethod("of", ItemStack.class)
                .invoke(null, new ItemStack(item));
    }

    /** The flow history starts recording once a part is active. Using the live
     * grid here exercises the addon's storage hooks and asynchronous updates. */
    public static void insertFlow(MinecraftServer server, BlockPos pos, Item item) {
        try {
            var part = mountedPart(server.overworld(), pos);
            var node = Class.forName("appeng.api.parts.IPart").getMethod("getGridNode").invoke(part);
            var grid = Class.forName("appeng.api.networking.IGridNode").getMethod("getGrid").invoke(node);
            transfer(grid, item, 37, true);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot insert into the mounted flow terminal's grid", failure);
        }
    }

    static void transfer(Object grid, Item item, long amount, boolean insert) throws ReflectiveOperationException {
        var service = Class.forName("appeng.api.networking.IGrid").getMethod("getStorageService").invoke(grid);
        var storage = Class.forName("appeng.api.networking.storage.IStorageService").getMethod("getInventory").invoke(service);
        var source = Class.forName("appeng.api.networking.security.IActionSource");
        var mode = Class.forName("appeng.api.config.Actionable");
        var method = Class.forName("appeng.api.storage.MEStorage")
                .getMethod(insert ? "insert" : "extract", Class.forName("appeng.api.stacks.AEKey"), long.class, mode, source);
        if ((long) method.invoke(storage, key(item), amount, mode.getField("MODULATE").get(null),
                source.getMethod("empty").invoke(null)) != amount)
            throw new IllegalStateException("ME grid rejected " + method.getName() + " of " + amount + " " + item);
    }

    private static Object read(Object owner, String field) throws ReflectiveOperationException {
        var member = owner.getClass().getDeclaredField(field);
        member.setAccessible(true);
        return member.get(owner);
    }

    public static boolean flowListVisible(Object screen) {
        try {
            return !(boolean) read(screen, "showingDetails") && ((AbstractWidget) read(screen, "searchField")).visible;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect flow search visibility", failure);
        }
    }

    public static boolean flowListed(Object screen, Item item) {
        try {
            if (!flowListVisible(screen)) return false;
            var buttons = (List<?>) read(screen, "itemButtons");
            for (var button : buttons) {
                var content = read(button, "resourceContent");
                if (content != null && key(item).equals(read(content, "resourceKey"))) return true;
            }
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify flow for " + item, failure);
        }
    }

    public static FlowEdit historyInterval() {
        return new FlowEdit("longer", "GRANULARITY", "Granularity");
    }

    public static boolean flowDetailed(Object screen) {
        return flowDetailed(screen, 37L);
    }

    public static boolean flowDetailed(Object screen, long total) {
        try {
            if (!(boolean) read(screen, "showingDetails")) return false;
            var graph = read(screen, "graph");
            if ((boolean) graph.getClass().getMethod("isLoading").invoke(graph)) return false;
            var amounts = (long[]) graph.getClass().getMethod("getProductionData").invoke(graph);
            return key(Items.COPPER_INGOT).equals(graph.getClass().getMethod("getItemKey").invoke(graph))
                    && java.util.Arrays.stream(amounts).sum() == total;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the detailed flow samples", failure);
        }
    }

    public static List<String> items(String version, boolean fabric) {
        var items = new ArrayList<String>();
        boolean legacy = version.equals("1.20.1");
        boolean forge = legacy && !fabric;
        for (String part : List.of("mod_export_bus", "mod_storage_bus", "precise_export_bus", "precise_storage_bus",
                "tag_export_bus", "tag_storage_bus", "threshold_export_bus", "threshold_level_emitter",
                "ex_export_bus_part", "ex_import_bus_part", "active_formation_plane",
                "smart_annihilation_plane", "ex_pattern_access_part")) {
            if (legacy && part.equals("smart_annihilation_plane")) continue;
            items.add((forge ? "expatternprovider:" : "extendedae:") + part);
        }
        if (fabric) {
            items.add("megacells:cell_dock");
            return items;
        }
        if (forge) items.add("expatternprovider:ex_crafting_terminal");
        for (String part : List.of("stock_export_bus_part", "advanced_io_bus_part", "import_export_bus_part")) {
            items.add("advanced_ae:" + part);
        }
        if (forge || version.equals("1.21.1")) {
            items.add("advanced_ae:quantum_crafter_terminal");
            items.add("megacells:cell_dock");
            if (!forge) items.add("expandedae:exp_encoding_terminal");
        } else {
            items.add("advanced_ae:quantum_crafter_terminal_part");
        }
        if (!legacy) {
            items.add("appliedflowanalytics:flow_level_emitter");
            items.add("appliedflowanalytics:flow_monitor");
            items.add(FLOW_TERMINAL);
        }
        return items;
    }

    public static String menu(String item, String version) {
        String owner = item.substring(0, item.indexOf(':') + 1);
        String name = item.substring(owner.length());
        if (version.equals("1.20.1") && !owner.equals("advanced_ae:")) owner = "ae2:";
        if (item.equals("ae2:storage_bus")) return "ae2:storagebus";
        if (name.equals("ex_pattern_access_part")) name = "ex_pattern_access_terminal";
        return owner + (name.endsWith("_part") ? name.substring(0, name.length() - "_part".length()) : name);
    }

    public static void mount(MinecraftServer server, ServerPlayer player, BlockPos pos, String id,
                             Function<String, Item> lookup) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (id.equals(AeArcaneFixture.TERMINAL)) AeArcaneFixture.prepare(player);
        player.inventoryMenu.broadcastFullState();
        try {
            var level = server.overworld();
            // A standalone Flow part has no earlier wireless-terminal step to
            // build the drive and power supply behind its mounting position.
            if (id.equals(FLOW_TERMINAL) && level.isEmptyBlock(pos.south()))
                WirelessTerminalFixture.createGrid(server, pos, lookup);
            var put = Class.forName("appeng.api.parts.PartHelper").getMethod("setPart",
                    ServerLevel.class, BlockPos.class, Direction.class, Player.class, Class.forName("appeng.api.parts.IPartItem"));
            var cable = lookup.apply("ae2:fluix_glass_cable");
            if (!contains(level, pos, null, cable)) {
                level.removeBlock(pos, false);
                if (put.invoke(null, level, pos, null, player, cable) == null)
                    throw new IllegalStateException("Cannot place ME cable");
            }
            var essentia = AeEssentiaTransfer.route(id);
            var part = put.invoke(null, level, pos, essentia == null ? Direction.WEST : Direction.DOWN, player, lookup.apply(id));
            if (part == null) throw new IllegalStateException("Cannot mount " + id);
            if (essentia != null) essentia.attach(server, pos, lookup, part);
            if (AeFluxFixture.BUSES.contains(id)) AeFluxFixture.bind(part);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare ME part " + id, failure);
        }
    }

    static Object mountedPart(BlockGetter level, BlockPos pos) throws ReflectiveOperationException {
        return Class.forName("appeng.api.parts.PartHelper").getMethod("getPart", BlockGetter.class,
                BlockPos.class, Direction.class).invoke(null, level, pos, Direction.WEST);
    }

    private static boolean contains(BlockGetter level, BlockPos pos, Direction side, Item expected)
            throws ReflectiveOperationException {
        var part = Class.forName("appeng.api.parts.PartHelper").getMethod("getPart", BlockGetter.class,
                BlockPos.class, Direction.class).invoke(null, level, pos, side);
        return part != null && Class.forName("appeng.api.parts.IPart").getMethod("getPartItem").invoke(part) == expected;
    }

    public static boolean ready(Minecraft mc, BlockPos pos, Item expected) {
        try {
            var id = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(expected));
            var side = AeEssentiaTransfer.route(id) == null ? Direction.WEST : Direction.DOWN;
            return mc.player.getMainHandItem().isEmpty() && contains(mc.level, pos, side, expected);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify mounted ME part", failure);
        }
    }

    public static void use(Minecraft mc, BlockPos pos) {
        use(mc, pos, "");
    }

    public static void use(Minecraft mc, BlockPos pos, String item) {
        // Warded jars expose storage at the top. Click the bus's accessible
        // front edge directly above the jar instead of reaching through it.
        boolean down = AeEssentiaTransfer.route(item) != null;
        var center = Vec3.atCenterOf(pos);
        if (down) center = center.add(0, -7.0 / 16, 0);
        var shape = mc.level.getBlockState(pos).getShape(mc.level, pos);
        var hit = shape.clip(down ? center.add(0, 0, -1) : center.add(-1, 0, 0), center, pos);
        if (hit == null || hit.getDirection() != (down ? Direction.NORTH : Direction.WEST))
            throw new IllegalStateException("No mounted part on the near side of the cable");
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }
}
