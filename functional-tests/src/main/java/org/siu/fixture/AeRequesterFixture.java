package org.siu.fixture;

import java.util.List;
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

/** Three views edit one actual requester. Read the backing block after each menu interaction. */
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

    private static Row firstRequest(Object screen) throws ReflectiveOperationException {
        var row = screen.getClass().getMethod("getTargetRequest", int.class);
        for (Object widget : (List<?>) member(screen, "requestWidgets")) {
            var request = row.invoke(screen, member(widget, "index"));
            var state = (AbstractWidget) member(widget, "stateBox");
            if (request == null || !state.visible || (int) request.getClass().getMethod("getIndex").invoke(request) != 0)
                continue;
            return new Row(request, widget);
        }
        return null;
    }

    public static void toggle(Object screen, BiConsumer<Integer, Integer> click) {
        try {
            var row = firstRequest(screen);
            if (row == null) throw new IllegalStateException("No visible ME Requester state box");
            row.press("stateBox", click);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click ME Requester state box", failure);
        }
    }

    private static void key(Screen screen, int key, boolean classic) throws ReflectiveOperationException {
        if (classic) screen.getClass().getMethod("keyPressed", int.class, int.class, int.class).invoke(screen, key, 0, 0);
        else {
            var type = Class.forName("net.minecraft.client.input.KeyEvent");
            var event = type.getConstructor(int.class, int.class, int.class).newInstance(key, 0, 0);
            screen.getClass().getMethod("keyPressed", type).invoke(screen, event);
        }
    }

    private static void replace(Screen screen, EditBox field, String number, boolean classic) throws ReflectiveOperationException {
        int length = field.getValue().length();
        key(screen, 269, classic); // End
        for (int i = 0; i < length; ++i) key(screen, 259, classic); // Backspace
        CreativeInput.type(screen, number, classic);
        if (!field.getValue().equals(number)) throw new IllegalStateException("Requester retained " + field.getValue());
    }

    /** Focus real fields through their live hit targets. Only the outer screen receives keyboard input. */
    public static void edit(Object content, Screen screen, BiConsumer<Integer, Integer> click, String version, boolean terminal) {
        try {
            var row = firstRequest(content);
            if (row == null) throw new IllegalStateException("No visible requester controls");
            boolean classic = version.startsWith("1.");
            var amount = (EditBox) row.press("amountField", click);
            replace(screen, amount, terminal ? "41" : "37", classic);
            if (terminal) key(screen, 257, classic); // Enter
            else {
                replace(screen, (EditBox) row.press("batchField", click), "8", classic);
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
            try {
                var first = firstRequest(screen);
                return first != null && matches(first.request());
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the first displayed request", failure);
            }
        }

        public boolean stored(MinecraftServer server, ServerPlayer player, BlockPos pos, String version) {
            var stack = player.getInventory().getItem(SOURCE);
            if (!stack.is(Items.OAK_LOG) || stack.getCount() != 3 || !player.inventoryMenu.getCarried().isEmpty()
                    || !player.containerMenu.getCarried().isEmpty()) return false;
            try {
                var block = server.overworld().getBlockEntity(pos);
                var getter = version.equals("1.20.1") ? "getRequests" : "getRequestManager";
                var requests = block.getClass().getMethod(getter).invoke(block);
                return matches(requests.getClass().getMethod("get", int.class).invoke(requests, 0));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect requester state in the world", failure);
            }
        }
    }
}
