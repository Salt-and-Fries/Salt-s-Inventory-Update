package com.salts_inventory_update.compat.nativewindows;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.CraftingGridActions.Action;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultSlot;

/** A left-hand column of Crafting Tweaks controls beside a built-in 3x3 grid. */
public abstract class CraftingButtons implements DesktopBuiltinAttachment {
    static final class Bindings {
        private final Method config, mode, key, mouse, down;
        private final Field client, rightClickCraftsStack, hideVanillaGuide;
        private final Field transfer;
        private final Field[] mappings = new Field[Action.ALL.length];

        static Bindings bind() {
            try {
                var bindings = new Bindings();
                // The publisher hides the standard image button on container
                // screens. The desktop draws its own table, character and furnace toggles.
                DesktopRecipeBookButtons.suppressWhile(() -> bindings.option(bindings.hideVanillaGuide));
                return bindings;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Unsupported Crafting Tweaks bindings", error);
            }
        }

        private Bindings() throws ReflectiveOperationException {
            var options = Class.forName(CraftingGridActions.ROOT + "config.CraftingTweaksConfig");
            config = options.getMethod("getActive");
            mode = config.getReturnType().getMethod("getCraftingTweaksMode", String.class);
            client = config.getReturnType().getField("client");
            rightClickCraftsStack = client.getType().getField("rightClickCraftsStack");
            hideVanillaGuide = client.getType().getField("hideVanillaCraftingGuide");
            var keys = Class.forName(CraftingGridActions.ROOT + "client.ModKeyMappings");
            for (var action : Action.ALL) {
                if (action.button() || action.compression() || action.refill())
                    mappings[action.ordinal()] = keys.getField("key" + action.name);
            }
            transfer = keys.getField("keyTransferStack");
            var mapping = mappings[0].getType();
            down = mapping.getMethod("isActiveAndDown");
            key = mapping.getMethod("isActiveAndMatchesKey", int.class, int.class, int.class);
            mouse = mapping.getMethod("isActiveAndMatchesMouse", int.class);
        }

        private boolean option(Field setting) {
            try {
                return setting.getBoolean(client.get(config.invoke(null)));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read Crafting Tweaks option " + setting.getName(), error);
            }
        }

        String mode(String mod) {
            try {
                return ((Enum<?>) mode.invoke(config.invoke(null), mod)).name();
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read crafting controls mode", error);
            }
        }

        Action match(boolean source, boolean button, int code, int scan, int modifiers) {
            try {
                if (source && button) {
                    var mapping = transfer.get(null);
                    if ((boolean) down.invoke(mapping) || (boolean) mouse.invoke(mapping, code)) return Action.TRANSFER;
                }
                for (var action : Action.ALL) {
                    if (mappings[action.ordinal()] == null || !source && action.compression()) continue;
                    var mapping = mappings[action.ordinal()].get(null);
                    if (button ? (boolean) mouse.invoke(mapping, code)
                            : (boolean) key.invoke(mapping, code, scan, modifiers)) return action;
                }
                return null;
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Cannot read crafting shortcut", error);
            }
        }
    }

    private final Bindings bindings;
    private boolean buttons, shortcuts, player;
    private int terminal = -1;
    private int gridX = Integer.MIN_VALUE, gridY;
    private List<TerminalButton> terminalButtons = List.of();
    private List<DesktopWindowRegion> controls = List.of();

    CraftingButtons(Bindings bindings) { this.bindings = bindings; }

    static boolean hasAdditionalTables() {
        return DesktopEnvironment.isModLoaded("extendedcrafting") || DesktopEnvironment.isModLoaded("ae2")
                || DesktopEnvironment.isModLoaded(CraftingGridActions.STATIONS);
    }

    private static boolean nativeTable(AbstractContainerMenu menu) { return CraftingGridActions.nativeTableSize(menu) > 0; }

    static boolean additionalTable(AbstractContainerMenu menu) {
        return nativeTable(menu) || CraftingGridActions.terminalGrid(menu, net.minecraft.client.Minecraft.getInstance().player) != null;
    }

    protected final boolean acceptsTable(AbstractContainerMenu menu) {
        if (menu instanceof CraftingMenu) return true;
        if (!additionalTable(menu)) return false;
        // A key pressed over the detached bag originates from the Minecraft
        // attachment. Its mode cannot override the focused add-on's opt-out.
        var mode = bindings.mode(BuiltInRegistries.MENU.getKey(menu.getType()).getNamespace());
        return mode.equals("DEFAULT") || mode.equals("HOTKEYS");
    }

    /** Keep the publisher's own widgets on native tables. Only their network destination changes. */
    public static boolean nativeButton(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen,
                                       Object tweak) {
        if (screen == null || !nativeTable(screen.getMenu())) return false;
        for (var action : Action.ALL) {
            if (action.button() && action.name.equals(((Enum<?>) tweak).name()))
                return DesktopClientApi.routeNativePayload(screen, ReviewedNativeWindows.CRAFTING_TWEAKS,
                        new byte[]{(byte) action.ordinal()}) != DesktopNativePayload.UNHOSTED;
        }
        return false;
    }

    @Override public void opened(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        player = c.model() instanceof InventoryMenu;
        boolean table = c.model() instanceof CraftingMenu;
        terminal = CraftingGridActions.terminalStart(c.model());
        String mode = bindings.mode(player || table ? "minecraft" : BuiltInRegistries.MENU.getKey(c.model().getType()).getNamespace());
        // The publisher hides every button on the player's 2x2 grid and
        // creates the actual controls itself on hosted native table screens.
        buttons = (table || terminal >= 0) && (mode.equals("DEFAULT") || mode.equals("BUTTONS"));
        if (buttons && terminal >= 0)
            terminalButtons = TerminalButton.read(CraftingGridActions.terminalGrid(c.model(), c.minecraft().player));
        shortcuts = mode.equals("DEFAULT") || mode.equals("HOTKEYS");
    }

    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!buttons) return List.of();
        if (terminal >= 0) {
            var first = c.menuSlot(terminal);
            if (first == null || terminalButtons.isEmpty()) return List.of();
            int dx = c.contentX() - c.windowX(), dy = c.contentY() - c.windowY();
            int x = dx + first.x, y = dy + first.y;
            if (gridX != x || gridY != y) {
                gridX = x;
                gridY = y;
                controls = terminalButtons.stream().map(button -> DesktopWindowRegion.visualAndInteractive(
                        (button.relative() ? x : dx) + button.x(), (button.relative() ? y : dy) + button.y(),
                        button.width(), button.height()).withRole(DesktopHitRole.CONTROL)).toList();
            }
            return controls;
        }
        int x = c.recipeBookVisible() ? c.windowWidth() + 2 : -18;
        int y = c.windowHeight() - 59;
        if (controls.isEmpty() || controls.get(0).x() != x || controls.get(0).y() != y)
            controls = List.of(button(x, y), button(x, y + 18), button(x, y + 36));
        return controls;
    }

    private static DesktopWindowRegion button(int x, int y) {
        return DesktopWindowRegion.visualAndInteractive(x, y, 16, 16).withRole(DesktopHitRole.CONTROL);
    }

    private int hit(DesktopWindowContext<AbstractContainerMenu, Void> c, double x, double y) {
        var rows = regions(c);
        for (int i = 0; i < rows.size(); i++) if (rows.get(i).contains(c.windowX(), c.windowY(), x, y))
            return terminal >= 0 ? terminalButtons.get(i).row() : i;
        return -1;
    }

    protected abstract void draw(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y, int u, int v, int w, int h);
    protected abstract boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data);
    protected abstract boolean sendToGrid(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data);
    protected abstract boolean shifted();

    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        var rows = regions(c);
        int variant = shifted() ? 3 : 0;
        for (int i = 0; i < rows.size(); i++) {
            var row = rows.get(i);
            boolean hover = row.contains(c.windowX(), c.windowY(), c.mouseX(), c.mouseY());
            if (terminal >= 0) {
                var button = terminalButtons.get(i);
                var icon = (variant == 0 ? button.normal() : button.shifted()).at(c.carriedStack().isEmpty(), hover);
                draw(c, c.windowX() + row.x(), c.windowY() + row.y(), icon.u(), icon.v(), button.width(), button.height());
            } else {
                draw(c, c.windowX() + row.x(), c.windowY() + row.y(), Action.ALL[variant + i].u,
                        !c.carriedStack().isEmpty() ? 32 : hover ? 16 : 0, 16, 16);
            }
        }
    }

    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        int i = hit(c, x, y);
        if (i < 0) return false;
        Action action = Action.ALL[i + (shifted() ? 3 : 0)];
        var text = Component.translatable(action.tooltip);
        if (action == Action.FORCE_CLEAR)
            c.tooltip(List.of(text, Component.translatable("tooltip.craftingtweaks.forceClearInfo")), x, y);
        else c.tooltip(text, x, y);
        return true;
    }

    protected final boolean click(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y, int button) {
        int i = hit(c, x, y);
        if (i < 0 || button != InputConstants.MOUSE_BUTTON_LEFT) return false;
        if (perform(c, Action.ALL[i + (c.shiftDown() ? 3 : 0)]))
            c.minecraft().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
        return true;
    }

    protected final boolean mouseShortcut(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, int button) {
        if (slot == 0 && button == InputConstants.MOUSE_BUTTON_RIGHT && c.inventoryAvailable()
                && (player || c.model() instanceof CraftingMenu || c.menuSlot(0) instanceof ResultSlot)
                && bindings.option(bindings.rightClickCraftsStack))
            return send(c, new byte[]{(byte) Action.CRAFT_STACK.ordinal()});
        return shortcut(c, slot, true, button, 0, 0);
    }

    protected final boolean shortcut(DesktopInputContext<AbstractContainerMenu, Void> c, int slot,
                                     boolean mouse, int code, int scan, int modifiers) {
        // Core also offers inventory attachments keys while a different
        // window owns the hovered slot. Never steal that window's command.
        if (!shortcuts || player && slot < 0 || !c.inventoryAvailable() || !c.carriedStack().isEmpty()) return false;
        boolean fromPlayer = player && slot > 4;
        var action = bindings.match(fromPlayer, mouse, code, scan, modifiers);
        if (action == null) return false;
        if (action.transfer() || action.compression()) {
            var source = c.menuSlot(slot);
            if (source == null || !source.hasItem() || c.minecraft().player == null
                    || source.container != c.minecraft().player.getInventory()
                    || source.getContainerSlot() < 0 || source.getContainerSlot() >= 36) return false;
            if (action.transfer() && c.shiftDown()) action = Action.TRANSFER_ALL;
            return sendToGrid(c, new byte[]{(byte) action.ordinal(), (byte) source.getContainerSlot()});
        }
        // Player crafting slots belong exclusively to Character. Bag and
        // hotbar slots instead follow the selected table.
        return fromPlayer ? sendToGrid(c, new byte[]{(byte) action.ordinal()}) : perform(c, action);
    }

    private boolean perform(DesktopInputContext<AbstractContainerMenu, Void> c, Action action) {
        return action != null && c.inventoryAvailable() && c.carriedStack().isEmpty()
                && send(c, new byte[]{(byte) action.ordinal()});
    }
}
