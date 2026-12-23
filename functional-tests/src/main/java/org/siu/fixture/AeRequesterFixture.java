package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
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

    private static Object firstRequest(Object screen, BiConsumer<Integer, Integer> click) throws ReflectiveOperationException {
        var row = screen.getClass().getMethod("getTargetRequest", int.class);
        for (Object widget : (List<?>) member(screen, "requestWidgets")) {
            var request = row.invoke(screen, member(widget, "index"));
            var state = (AbstractWidget) member(widget, "stateBox");
            if (request == null || !state.visible || (int) request.getClass().getMethod("getIndex").invoke(request) != 0)
                continue;
            if (click != null) click.accept(state.getX() + state.getWidth() / 2, state.getY() + state.getHeight() / 2);
            return request;
        }
        return null;
    }

    public static void toggle(Object screen, BiConsumer<Integer, Integer> click) {
        try {
            if (firstRequest(screen, click) == null) throw new IllegalStateException("No visible ME Requester state box");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot click ME Requester state box", failure);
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
        EMPTY(true, false), DISABLED(false, false), TEMPLATE(false, true), ACTIVE(true, true);

        private final boolean enabled, template;

        RequestState(boolean enabled, boolean template) {
            this.enabled = enabled;
            this.template = template;
        }

        private boolean matches(Object request) throws ReflectiveOperationException {
            if (request == null) return false;
            var type = request.getClass();
            Object key = type.getMethod("getKey").invoke(request);
            return enabled == (boolean) type.getMethod("getState").invoke(request)
                    && (template ? key != null && ((ItemStack) key.getClass().getMethod("toStack").invoke(key)).is(Items.OAK_LOG)
                                 : key == null)
                    && ((Number) type.getMethod("getAmount").invoke(request)).longValue() == (template ? 3 : 0)
                    && ((Number) type.getMethod("getBatch").invoke(request)).longValue() == 1;
        }

        public boolean shown(Object screen) {
            try {
                return matches(firstRequest(screen, null));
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
