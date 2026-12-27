package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Check the backing requesters, including hidden rows, after each terminal edit. */
public final class AeRequesterFixture {
    public static final String BLOCK = "merequester:requester";
    public static final String TERMINAL = "merequester:requester_terminal";
    public static final String WIRELESS = "merequester:wireless_requester_terminal";
    public static final int SOURCE = 14;

    private AeRequesterFixture() {}

    private static void place(MinecraftServer server, BlockPos pos, String block) {
        String command = "setblock " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + block;
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    public static void prepare(MinecraftServer server, ServerPlayer player, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.getInventory().setItem(SOURCE, new ItemStack(Items.OAK_LOG, 3));
        player.inventoryMenu.broadcastFullState();
        place(server, pos.south(), "ae2:creative_energy_cell");
        place(server, pos, BLOCK);
        // Distinct terminal headers give both renderers the same order, regardless of grid node ids.
        int number = 0;
        for (BlockPos extra : neighbors(pos)) {
            place(server, extra, BLOCK);
            rename(server, extra, "Warehouse " + ++number);
        }
    }

    private static void rename(MinecraftServer server, BlockPos pos, String name) {
        var block = server.overworld().getBlockEntity(pos);
        try {
            block.getClass().getMethod("setName", String.class).invoke(block, name);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot name neighboring requester", failure);
        }
    }

    public enum Change {
        RENAME, FILTER, REMOVE, CLEAR, REPLACE, DISCONNECT, RECONNECT;

        public final String label = "ae2-request-" + name().toLowerCase(java.util.Locale.ROOT);

        public boolean typing() {
            return this == FILTER || this == CLEAR;
        }

        public void change(MinecraftServer server, BlockPos pos) {
            var last = neighbors(pos).get(2);
            switch (this) {
                case RENAME -> rename(server, last, "Annex");
                case REMOVE -> server.overworld().removeBlock(last, false);
                case REPLACE -> {
                    place(server, last, BLOCK);
                    rename(server, last, "Warehouse 3");
                }
                case DISCONNECT -> server.overworld().removeBlock(pos.south(), false);
                case RECONNECT -> place(server, pos.south(), "ae2:creative_energy_cell");
                default -> throw new IllegalStateException("Expected server network change");
            }
        }

        public void search(Object content, Screen screen, BiConsumer<Integer, Integer> click, String version) {
            try {
                var box = (EditBox) member(content, "searchField");
                click.accept(box.getX() + box.getWidth() / 2, box.getY() + box.getHeight() / 2);
                if (!box.isFocused()) throw new IllegalStateException("Requester search did not take focus");
                CreativeInput.replace(screen, box, this == FILTER ? "annex" : "", version.startsWith("1."));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot type a terminal query", failure);
            }
        }

        public boolean shown(Object content) {
            try {
                var owners = (Map<?, ?>) member(content, "byId");
                var lines = (List<?>) member(content, "lines");
                boolean annex = false;
                for (var reference : owners.values()) {
                    if ("Annex".equals(reference.getClass().getMethod("getDisplayName").invoke(reference))) annex = true;
                }
                return switch (this) {
                    case RENAME -> owners.size() == 4 && annex;
                    case FILTER -> owners.size() == 4 && annex && !lines.isEmpty() && lines.contains("Annex")
                            && !lines.contains("Warehouse 1");
                    case REMOVE -> owners.size() == 3 && !annex && lines.isEmpty();
                    case CLEAR -> owners.size() == 3 && RequestState.ACTIVE.shown(content);
                    case REPLACE, RECONNECT -> owners.size() == 4 && !annex && RequestState.ACTIVE.shown(content);
                    case DISCONNECT -> owners.isEmpty() && lines.isEmpty();
                };
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read requester network", failure);
            }
        }
    }

    private static List<BlockPos> neighbors(BlockPos pos) {
        return List.of(pos.east(), pos.south().east(), pos.south().west());
    }

    public static BlockPos part(BlockPos origin, String item) {
        return item.equals(TERMINAL) ? origin.west() : origin;
    }

    public static BlockPos radio(MinecraftServer server, BlockPos origin) {
        BlockPos access = origin.west();
        place(server, access, "ae2:wireless_access_point[facing=west]");
        return access;
    }

    public static void remove(MinecraftServer server, BlockPos origin) {
        for (var pos : neighbors(origin)) server.overworld().removeBlock(pos, false);
        for (var pos : List.of(origin.west(), origin, origin.south())) server.overworld().removeBlock(pos, false);
    }

    private static Object member(Object object, String name) throws ReflectiveOperationException {
        for (Class<?> type = object.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(object);
            } catch (NoSuchFieldException inherited) {
                // Terminal and wireless variants inherit the row controls.
            }
        }
        throw new NoSuchFieldException(name);
    }

    private record Row(Object request, Object widget) {
        AbstractWidget press(String control, BiConsumer<Integer, Integer> click) throws ReflectiveOperationException {
            var button = (AbstractWidget) member(widget, control);
            if (!button.visible || !button.active) throw new IllegalStateException("Unavailable requester " + control);
            click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
            return button;
        }
    }

    private static Row visibleRequest(Object screen, boolean last) throws ReflectiveOperationException {
        var lines = (List<?>) member(screen, "lines");
        if (lines.isEmpty()) return null;
        var row = screen.getClass().getMethod("getTargetRequest", int.class);
        for (Object widget : (List<?>) member(screen, "requestWidgets")) {
            var request = row.invoke(screen, member(widget, "index"));
            var state = (AbstractWidget) member(widget, "stateBox");
            if (request == null || !state.visible) continue;
            if (last ? request == lines.get(lines.size() - 1)
                    : (int) request.getClass().getMethod("getIndex").invoke(request) == 0)
                return new Row(request, widget);
        }
        return null;
    }

    public static void scroll(Object content, Screen screen, String version, boolean down) {
        try {
            var lines = (List<?>) member(content, "lines");
            int range = lines.size() - (int) member(content, "rowAmount");
            var bar = member(content, "scrollbar");
            var position = bar.getClass().getMethod("getCurrentScroll");
            if (range <= 0 || (int) position.invoke(bar) != (down ? 0 : range))
                throw new IllegalStateException("Unexpected initial requester scroll position or range " + range);
            // Wheel over the request list, through the outer screen, until AE2 reaches its own limit.
            int x = (int) content.getClass().getMethod("getGuiLeft").invoke(content) + 88;
            int y = (int) content.getClass().getMethod("getGuiTop").invoke(content) + 46;
            for (int i = 0; i < range && (int) position.invoke(bar) != (down ? range : 0); i++)
                HostedInput.scroll(screen, version, x, y, down ? -1 : 1);
            if ((int) position.invoke(bar) != (down ? range : 0))
                throw new IllegalStateException("ME Requester wheel stopped at " + position.invoke(bar) + " of " + range);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot scroll ME Requester", failure);
        }
    }

    public static void toggle(Object screen, BiConsumer<Integer, Integer> click, boolean last) {
        try {
            var row = visibleRequest(screen, last);
            if (row == null) throw new IllegalStateException("No visible ME Requester state box");
            row.press("stateBox", click);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click ME Requester state box", failure);
        }
    }


    /** Focus real fields through their live hit targets. Only the outer screen receives keyboard input. */
    public static void edit(Object content, Screen screen, BiConsumer<Integer, Integer> click, String version, boolean terminal) {
        try {
            var row = visibleRequest(content, false);
            if (row == null) throw new IllegalStateException("No visible requester controls");
            boolean classic = version.startsWith("1.");
            var amount = (EditBox) row.press("amountField", click);
            CreativeInput.replace(screen, amount, terminal ? "41" : "37", classic);
            if (terminal) CreativeInput.key(screen, 257, classic); // Enter
            else {
                CreativeInput.replace(screen, (EditBox) row.press("batchField", click), "8", classic);
                row.press("submitButton", click);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot edit ME Requester numbers", failure);
        }
    }

    public static Slot ghost(AbstractContainerScreen<?> screen, boolean desktop) {
        try {
            var slots = desktop ? (Iterable<?>) screen.getClass().getMethod("desktopSlots").invoke(screen) : screen.getMenu().slots;
            for (var candidate : slots) {
                if (candidate.getClass().getName().equals("com.almostreliable.merequester.client.RequestSlot")
                        && (int) member(candidate, "slot") == 0) return (Slot) candidate;
            }
            throw new IllegalStateException("Missing first ME Requester ghost slot");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate requester slots", failure);
        }
    }

    public enum RequestState {
        EMPTY(true, 0, 1), DISABLED(false, 0, 1), TEMPLATE(false, 3, 1),
        SUBMITTED(false, 37, 8), EDITED(false, 41, 8), ACTIVE(true, 41, 8);

        private final boolean enabled;
        private final long amount, batch;

        RequestState(boolean enabled, long amount, long batch) {
            this.enabled = enabled;
            this.amount = amount;
            this.batch = batch;
        }

        private boolean matches(Object request) throws ReflectiveOperationException {
            if (request == null) return false;
            var type = request.getClass();
            Object key = type.getMethod("getKey").invoke(request);
            return enabled == (boolean) type.getMethod("getState").invoke(request)
                    && (amount > 0 ? key != null && ((ItemStack) key.getClass().getMethod("toStack").invoke(key)).is(Items.OAK_LOG)
                                 : key == null)
                    && ((Number) type.getMethod("getAmount").invoke(request)).longValue() == amount
                    && ((Number) type.getMethod("getBatch").invoke(request)).longValue() == batch;
        }

        public boolean shown(Object screen) {
            return shown(screen, false);
        }

        public boolean shown(Object screen, boolean last) {
            try {
                var row = visibleRequest(screen, last);
                return row != null && matches(row.request());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the displayed request", failure);
            }
        }

        public boolean stored(MinecraftServer server, ServerPlayer player, BlockPos pos, String version) {
            return stored(server, player, pos, version, false);
        }

        public boolean stored(MinecraftServer server, ServerPlayer player, BlockPos pos, String version, boolean lastDisabled) {
            var stack = player.getInventory().getItem(SOURCE);
            if (!stack.is(Items.OAK_LOG) || stack.getCount() != 3 || !player.inventoryMenu.getCarried().isEmpty()
                    || !player.containerMenu.getCarried().isEmpty()) return false;
            try {
                var getter = version.equals("1.20.1") ? "getRequests" : "getRequestManager";
                var positions = neighbors(pos);
                for (int i = -1; i < positions.size(); i++) {
                    var block = server.overworld().getBlockEntity(i < 0 ? pos : positions.get(i));
                    var requests = block.getClass().getMethod(getter).invoke(block);
                    int count = (int) requests.getClass().getMethod("size").invoke(requests);
                    if (count == 0) return false;
                    var get = requests.getClass().getMethod("get", int.class);
                    for (int slot = 0; slot < count; slot++) {
                        RequestState expected = i < 0 && slot == 0 ? this : EMPTY;
                        if (lastDisabled && i == positions.size() - 1 && slot == count - 1) expected = DISABLED;
                        if (!expected.matches(get.invoke(requests, slot))) return false;
                    }
                }
                return true;
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect requester state in the world", failure);
            }
        }
    }
}
