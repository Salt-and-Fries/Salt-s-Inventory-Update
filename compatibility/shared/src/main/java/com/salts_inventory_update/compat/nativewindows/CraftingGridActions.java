package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Resolve the grid on the server from the authorized menu, never from a client-provided ID. */
public final class CraftingGridActions implements DesktopServerPayloadHandler<CraftingMenu> {
    static final String ROOT = "net.blay09.mods.craftingtweaks.";
    static final String STATIONS = "justenoughcraftingtables";
    enum Action {
        ROTATE("Rotate", "rotate", 16), BALANCE("Balance", "balance", 48), CLEAR("Clear", "clear", 32),
        REVERSE("RotateCounterClockwise", "rotate", 64), SPREAD("Spread", "spread", 96),
        FORCE_CLEAR("ForceClear", "forceClear", 80),
        REFILL("RefillLast"), REFILL_STACK("RefillLastStack"), CRAFT_STACK("CraftStack"),
        COMPRESS_ONE("CompressOne"), COMPRESS_STACK("CompressStack"), COMPRESS_ALL("CompressAll"),
        DECOMPRESS_ONE("DecompressOne"), DECOMPRESS_STACK("DecompressStack"), DECOMPRESS_ALL("DecompressAll"),
        TRANSFER("TransferStack"), TRANSFER_ALL("TransferStack");

        final String name, tooltip;
        final int u;
        Action(String name, String tooltip, int u) {
            this.name = name;
            this.tooltip = "tooltip.craftingtweaks." + tooltip;
            this.u = u;
        }

        Action(String name) { this(name, "", -1); }
        boolean button() { return u >= 0; }
        boolean refill() { return this == REFILL || this == REFILL_STACK; }
        boolean transfer() { return this == TRANSFER || this == TRANSFER_ALL; }
        boolean compression() {
            return switch (this) {
                case COMPRESS_ONE, COMPRESS_STACK, COMPRESS_ALL, DECOMPRESS_ONE, DECOMPRESS_STACK, DECOMPRESS_ALL -> true;
                default -> false;
            };
        }

        static final Action[] ALL = values();
        static Action decode(byte[] data) {
            if (data.length == 0 || data[0] < 0 || data[0] >= ALL.length) return null;
            var action = ALL[data[0]];
            if (action.transfer() || action.compression())
                return data.length == 2 && data[1] >= 0 && data[1] < 36 ? action : null;
            return data.length == 1 ? action : null;
        }
    }

    private final Method lookup, first, size, active, rotation, balance, clear, rotateGrid, balanceGrid, spreadGrid, clearGrid;
    private final Method refill, refillGrid;
    private final Object[] tweaks = new Object[Action.ALL.length];
    private final CraftingInventoryActions inventory;

    private CraftingGridActions(Class<? extends Player> refillPlayer) throws ReflectiveOperationException {
        Class<?> grid = Class.forName(ROOT + "api.CraftingGrid");
        inventory = new CraftingInventoryActions(grid);
        Class<?> type = Class.forName(ROOT + "api.TweakType");
        for (var action : Action.ALL) if (action.button()) tweaks[action.ordinal()] = type.getField(action.name).get(null);
        // 18.x performs refill on its original screen, later releases offer a server handler.
        refill = refillPlayer == null ? null : grid.getMethod("refillHandler");
        refillGrid = refill == null ? null : refill.getReturnType().getMethod("refillLastCrafted",
                grid, refillPlayer, AbstractContainerMenu.class, boolean.class);
        lookup = Class.forName(ROOT + "CraftingTweaksProviderManager").getMethod("getDefaultCraftingGrid", AbstractContainerMenu.class);
        first = grid.getMethod("getGridStartSlot", Player.class, AbstractContainerMenu.class);
        size = grid.getMethod("getGridSize", Player.class, AbstractContainerMenu.class);
        active = grid.getMethod("isTweakActive", type);
        rotation = grid.getMethod("rotateHandler");
        balance = grid.getMethod("balanceHandler");
        clear = grid.getMethod("clearHandler");
        rotateGrid = rotation.getReturnType().getMethod("rotateGrid", grid, Player.class, AbstractContainerMenu.class, boolean.class);
        balanceGrid = balance.getReturnType().getMethod("balanceGrid", grid, Player.class, AbstractContainerMenu.class);
        spreadGrid = balance.getReturnType().getMethod("spreadGrid", grid, Player.class, AbstractContainerMenu.class);
        clearGrid = clear.getReturnType().getMethod("clearGrid", grid, Player.class, AbstractContainerMenu.class, boolean.class);
    }

    static CraftingGridActions bind(Class<? extends Player> refillPlayer) {
        try {
            return new CraftingGridActions(refillPlayer);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Unsupported Crafting Tweaks grid API", error);
        }
    }

    @Override public void handle(DesktopServerPayloadContext<CraftingMenu> c) {
        handleTable(c);
    }

    private static int terminalStart(MenuType<?> type) {
        var id = BuiltInRegistries.MENU.getKey(type);
        if (id == null || !id.getNamespace().equals("ae2")) return -1;
        return switch (id.getPath()) {
            case "craftingterm" -> 41;
            case "wirelesscraftingterm" -> 2;
            default -> -1;
        };
    }

    static int terminalStart(AbstractContainerMenu menu) {
        int start = switch (menu.getClass().getName()) {
            case "appeng.menu.me.items.CraftingTermMenu" -> 41;
            case "appeng.menu.me.items.WirelessCraftingTermMenu" -> 2;
            default -> -1;
        };
        if (start < 0 || start != terminalStart(menu.getType()) || menu.slots.size() < start + 9) return -1;
        for (int i = 0; i < 9; i++) {
            var slot = menu.getSlot(start + i);
            if (slot.getContainerSlot() != i || !slot.getClass().getName().equals("appeng.menu.slot.CraftingMatrixSlot")) return -1;
        }
        return start;
    }

    /** Match only an installed, explicitly enabled provider on a compatible menu.
     * In particular, the standalone Wireless Terminals add-on has its own menus. */
    static Object terminalGrid(AbstractContainerMenu menu, Player player) {
        int start = terminalStart(menu);
        if (start < 0 || player == null) return null;
        DesktopServerPayloadHandler<?> handler = DesktopServerApi.findPayloadHandler(
                MenuType.CRAFTING, ReviewedNativeWindows.CRAFTING_TWEAKS);
        if (!(handler instanceof CraftingGridActions grids)) return null;
        try {
            var grid = ((Optional<?>) grids.lookup.invoke(null, menu)).orElse(null);
            return grid != null && (int) grids.first.invoke(grid, player, menu) == start
                    && (int) grids.size.invoke(grid, player, menu) == 9 ? grid : null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read terminal crafting grid", error);
        }
    }

    /** CT 18/21 read Slot.container, which is an empty placeholder on AE2 slots.
     * Only expose the real inventory during this menu's authenticated command. */
    private static final class Matrix {
        final AbstractContainerMenu menu;
        final Container inventory;
        final ItemStack[] stacks = new ItemStack[9];
        final int[] counts = new int[9];

        Matrix(AbstractContainerMenu menu, Container inventory) {
            this.menu = menu;
            this.inventory = inventory;
            for (int i = 0; i < stacks.length; i++) {
                stacks[i] = inventory.getItem(i);
                counts[i] = stacks[i].getCount();
            }
        }

        void changed() {
            // Legacy balance and stack merges mutate the returned stack in place.
            // AE2 only persists wireless contents after an inventory write.
            for (int i = 0; i < stacks.length; i++) {
                var current = inventory.getItem(i);
                if (current == stacks[i] && current.getCount() != counts[i])
                    inventory.setItem(i, current.copy());
            }
            menu.slotsChanged(inventory);
        }
    }
    private static final ThreadLocal<Matrix> MATRIX = new ThreadLocal<>();

    public static Container activeMatrix(AbstractContainerMenu menu) {
        var matrix = MATRIX.get();
        return matrix != null && matrix.menu == menu ? matrix.inventory : null;
    }

    public static <T extends AbstractContainerMenu> void registerTerminal(
            MenuType<T> type, BiFunction<T, Integer, Container> legacyMatrix) {
        if (terminalStart(type) < 0) return;
        DesktopServerPayloadHandler<?> handler = DesktopServerApi.findPayloadHandler(
                MenuType.CRAFTING, ReviewedNativeWindows.CRAFTING_TWEAKS);
        if (!(handler instanceof CraftingGridActions grids)) return;
        DesktopServerApi.registerNativePayload(type, ReviewedNativeWindows.CRAFTING_TWEAKS, request -> {
            if (legacyMatrix == null) {
                grids.handleTable(request);
                return;
            }
            var menu = request.menu();
            int first = terminalStart(menu);
            Container inventory = first < 0 ? null : legacyMatrix.apply(menu, first);
            if (inventory == null || inventory.getContainerSize() != 9 || MATRIX.get() != null) {
                request.reject("Unavailable crafting terminal matrix");
                return;
            }
            MATRIX.set(new Matrix(menu, inventory));
            try {
                grids.handleTable(request);
            } finally {
                MATRIX.remove();
            }
        });
    }

    void handleTable(DesktopServerPayloadContext<? extends AbstractContainerMenu> c) {
        if (!c.visible() || !c.menu().stillValid(c.player()) || !apply(c.player(), c.menu(), c.data(), c)) {
            c.reject("Invalid crafting grid command or unavailable grid");
            return;
        }
        var matrix = MATRIX.get();
        if (matrix != null && matrix.menu == c.menu()) matrix.changed();
        c.broadcastChanges();
    }

    static int nativeTableSize(AbstractContainerMenu menu) {
        if (menu.getClass().getName().equals("com.breakinblocks.justenoughcraftingtables.menu.StationMenu")) {
            var id = BuiltInRegistries.MENU.getKey(menu.getType());
            if (id == null || !id.getNamespace().equals(STATIONS) || !id.getPath().equals("crafting_station")
                    || menu.slots.size() != 100) return 0;
            // The first nine inputs belong to the station. Never treat the
            // adjacent inventory or the player's cells as crafting inputs.
            var grid = menu.getSlot(1).container;
            if (!(grid instanceof net.minecraft.world.inventory.CraftingContainer) || grid.getContainerSize() != 9) return 0;
            for (int i = 0; i < 9; i++) {
                var slot = menu.getSlot(1 + i);
                if (slot.container != grid || slot.getContainerSlot() != i) return 0;
            }
            return 9;
        }
        if (!menu.getClass().getName().startsWith("com.blakebr0.extendedcrafting.container.")) return 0;
        var id = BuiltInRegistries.MENU.getKey(menu.getType());
        if (id == null || !id.getNamespace().equals("extendedcrafting")) return 0;
        int grid = switch (id.getPath()) {
            case "basic_table", "basic_auto_table" -> 9;
            case "advanced_table", "advanced_auto_table" -> 25;
            case "elite_table", "elite_auto_table" -> 49;
            case "ultimate_table", "ultimate_auto_table" -> 81;
            default -> 0;
        };
        int outputs = id.getPath().contains("_auto_") ? 2 : 1;
        return menu.slots.size() == grid + outputs + 36 ? grid : 0;
    }

    void player(ServerPlayer player, byte[] data) {
        if (player.containerMenu == player.inventoryMenu && apply(player, player.inventoryMenu, data, null))
            player.inventoryMenu.broadcastChanges();
    }

    private boolean apply(ServerPlayer player, AbstractContainerMenu menu, byte[] data,
                          DesktopServerPayloadContext<? extends AbstractContainerMenu> table) {
        var action = Action.decode(data);
        if (action == null || player.isSpectator() || !player.isAlive()
                || (action != Action.CRAFT_STACK && !player.inventoryMenu.getCarried().isEmpty())) return false;
        try {
            return execute(player, menu, action, data, table);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot perform " + action.name, error);
        }
    }

    private boolean execute(ServerPlayer player, AbstractContainerMenu menu, Action action, byte[] data,
                            DesktopServerPayloadContext<? extends AbstractContainerMenu> table) throws ReflectiveOperationException {
        int terminal = terminalStart(menu);
        if (terminal >= 0 && action == Action.CRAFT_STACK) return false;
        int expected = table == null ? 4 : terminal >= 0 || menu instanceof CraftingMenu ? 9 : nativeTableSize(menu);
        var grid = ((Optional<?>) lookup.invoke(null, menu)).orElse(null);
        if (grid == null || expected == 0 || (int) first.invoke(grid, player, menu) != (terminal >= 0 ? terminal : 1)
                || (int) size.invoke(grid, player, menu) != expected
                || (action.button() && !(boolean) active.invoke(grid, tweaks[action.ordinal()]))) return false;
        if (action.transfer() || action.compression())
            return inventory.apply(player, menu, grid, action, data[1]);
        switch (action) {
            case CRAFT_STACK -> {
                if (table == null) return inventory.craftStack(player);
                // Match the upstream craft limit, stopping on a full cursor or a refused pickup.
                for (int i = 0; i < 64; i++) if (!table.pickupCraftingResult(0)) break;
            }
            case REFILL, REFILL_STACK -> {
                if (refillGrid == null) {
                    return menu instanceof CraftingMenu workbench && menu.getSlot(0) instanceof LegacyCraftingRefill memory
                            && memory.siu$refill(player, workbench, action == Action.REFILL_STACK);
                }
                // The publisher scans the whole inventory and may consume any matching ingredient.
                if (DesktopItemSources.hasLockedSourceInRange(player, 0, player.getInventory().getContainerSize())) return false;
                refillGrid.invoke(refill.invoke(grid), grid, player, menu, action == Action.REFILL_STACK);
            }
            case ROTATE, REVERSE -> rotateGrid.invoke(rotation.invoke(grid), grid, player, menu, action == Action.REVERSE);
            case BALANCE -> balanceGrid.invoke(balance.invoke(grid), grid, player, menu);
            case SPREAD -> spreadGrid.invoke(balance.invoke(grid), grid, player, menu);
            case CLEAR, FORCE_CLEAR -> clearGrid.invoke(clear.invoke(grid), grid, player, menu, action == Action.FORCE_CLEAR);
            default -> throw new IllegalStateException("Unknown crafting grid action " + action);
        }
        return true;
    }
}
