package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;

/** Resolve the provider again on the server, using the actual window's menu.
 * Crafting Tweaks' own network receiver would instead find the player's 2x2 grid. */
final class CraftingGridActions {
    static final String ROOT = "net.blay09.mods.craftingtweaks.";
    enum Action {
        ROTATE("Rotate", "rotate", 16), BALANCE("Balance", "balance", 48), CLEAR("Clear", "clear", 32),
        REVERSE("RotateCounterClockwise", "rotate", 64), SPREAD("Spread", "spread", 96),
        FORCE_CLEAR("ForceClear", "forceClear", 80);

        final String name, tooltip;
        final int u;
        Action(String name, String tooltip, int u) {
            this.name = name;
            this.tooltip = "tooltip.craftingtweaks." + tooltip;
            this.u = u;
        }

        static final Action[] ALL = values();
        static Action decode(byte[] data) {
            return data.length == 1 && data[0] >= 0 && data[0] < ALL.length ? ALL[data[0]] : null;
        }
    }

    private final Method lookup, first, size, active, rotation, balance, clear, rotateGrid, balanceGrid, spreadGrid, clearGrid;
    private final Object[] tweaks = new Object[Action.ALL.length];

    private CraftingGridActions() throws ReflectiveOperationException {
        Class<?> grid = Class.forName(ROOT + "api.CraftingGrid");
        Class<?> type = Class.forName(ROOT + "api.TweakType");
        for (var action : Action.ALL) tweaks[action.ordinal()] = type.getField(action.name).get(null);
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

    static DesktopServerPayloadHandler<CraftingMenu> bind() {
        final CraftingGridActions bindings;
        try {
            bindings = new CraftingGridActions();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Unsupported Crafting Tweaks grid API", error);
        }
        return c -> {
            var action = Action.decode(c.data());
            if (action == null || !c.carriedStack().isEmpty() || !c.menu().stillValid(c.player())) {
                c.reject("Invalid crafting grid command");
                return;
            }
            try {
                if (!bindings.apply(c.menu(), c.player(), action)) {
                    c.reject("No active Crafting Tweaks table grid");
                    return;
                }
                c.broadcastChanges();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot perform " + action.name, error);
            }
        };
    }

    private boolean apply(CraftingMenu menu, Player player, Action action) throws ReflectiveOperationException {
        var grid = ((Optional<?>) lookup.invoke(null, menu)).orElse(null);
        if (grid == null || (int) first.invoke(grid, player, menu) != 1 || (int) size.invoke(grid, player, menu) != 9
                || !(boolean) active.invoke(grid, tweaks[action.ordinal()])) return false;
        switch (action) {
            case ROTATE, REVERSE -> rotateGrid.invoke(rotation.invoke(grid), grid, player, menu, action == Action.REVERSE);
            case BALANCE -> balanceGrid.invoke(balance.invoke(grid), grid, player, menu);
            case SPREAD -> spreadGrid.invoke(balance.invoke(grid), grid, player, menu);
            case CLEAR, FORCE_CLEAR -> clearGrid.invoke(clear.invoke(grid), grid, player, menu, action == Action.FORCE_CLEAR);
        }
        return true;
    }
}
