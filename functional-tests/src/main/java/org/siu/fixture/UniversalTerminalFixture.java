package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** One linked WUT with all three standard cards, plus ExtendedAE in the shared-hotkey scenario. */
public final class UniversalTerminalFixture {
    public static final String ITEM = "ae2wtlib:wireless_universal_terminal";
    private static final String WT = "de.mari_023.ae2wtlib.";
    private static final String DEFINITION = WT + "api.registration.WTDefinition";

    private UniversalTerminalFixture() {}

    public static final CurioGear GEAR = new CurioGear("curio", 1);

    public static void equip(net.minecraft.server.MinecraftServer server, ServerPlayer player,
                             net.minecraft.core.BlockPos origin, String version,
                             java.util.function.Function<String, net.minecraft.world.item.Item> lookup) {
        WirelessTerminalFixture.createGrid(server, origin, lookup);
        WirelessTerminalFixture.prepare(server, player, origin, ITEM, "ae2-worn", version, false, lookup);
        exchange(player);
    }

    // The Fabric profile assigns just one real Trinkets slot, the belt accepted by WTLib.
    public static Slot belt(Player player) {
        for (var slot : player.inventoryMenu.slots)
            if (slot.getClass().getName().equals("dev.emi.trinkets.SurvivalTrinketSlot")) return slot;
        return null;
    }

    public static ItemStack equipped(Player player) {
        var slot = belt(player);
        return slot == null ? GEAR.equipped(player) : slot.getItem();
    }

    public static void exchange(ServerPlayer player) {
        var slot = belt(player);
        if (slot == null) {
            GEAR.exchange(player);
            return;
        }
        var held = player.getMainHandItem();
        var previous = slot.getItem();
        if (held.isEmpty() == previous.isEmpty() || (held.isEmpty() ? !slot.mayPickup(player) : !slot.mayPlace(held)))
            throw new IllegalStateException("Trinkets refused the wireless terminal exchange");
        slot.set(held);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, previous);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean replaceWithCopy(ServerPlayer player) {
        var slot = belt(player);
        if (slot == null) return GEAR.replaceWithCopy(player);
        var previous = slot.getItem();
        if (previous.isEmpty()) throw new IllegalStateException("Missing worn terminal");
        slot.set(previous.copy());
        return slot.getItem() != previous && ItemStack.matches(slot.getItem(), previous);
    }

    public static ItemStack source(Player player, boolean worn) {
        return worn ? equipped(player) : player.getMainHandItem();
    }

    public static boolean worn(Player owner) {
        return owner.getMainHandItem().isEmpty() && Switch.CRAFT.selected(equipped(owner));
    }

    public static void hotkey(String version) {
        try {
            Object name = "wireless_terminal";
            if (!version.equals("1.20.1")) {
                var type = Class.forName(DEFINITION);
                var mode = type.getMethod("of", String.class).invoke(null, "crafting");
                name = type.getMethod("hotkeyName").invoke(mode);
            }
            var keys = Class.forName("appeng.client.Hotkeys");
            var key = keys.getMethod("getHotkeyMapping", String.class).invoke(null, name);
            if (key == null) throw new IllegalStateException("Missing AE2 hotkey " + name);
            var mapping = (net.minecraft.client.KeyMapping) key.getClass().getMethod("mapping").invoke(key);
            HostedInput.click(mapping, () -> key.getClass().getMethod("check").invoke(key));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot dispatch the WTLib crafting hotkey", failure);
        }
    }

    private static boolean legacy(ItemStack stack) {
        return stack.getItem().getClass().getName().equals(WT + "wut.ItemWUT");
    }

    public static boolean panelVisible(Screen source) {
        var selector = button(source, "TerminalSelectionButton");
        if (selector == null) return false;
        try {
            var visible = selector.getClass().getDeclaredMethod("alwaysVisible");
            visible.setAccessible(true);
            return (boolean) visible.invoke(selector) || (boolean) field(selector, "menuOpen");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the terminal selector", failure);
        }
    }

    public static void openPanel(Screen source, BiConsumer<Integer, Integer> click) {
        if (!panelVisible(source)) press(button(source, "TerminalSelectionButton"), click);
    }

    /** The WTLib 26 selector is attached to a shortened window. Every
     * visible card must fit beside the body without covering a toolbar action. */
    public static boolean panelFits(Screen view) {
        try {
            var panel = ((Map<?, ?>) field(field(view, "widgets"), "compositeWidgets")).get("terminalSelection");
            var buttons = (List<?>) field(panel, "buttons");
            var body = (net.minecraft.client.renderer.Rect2i) view.getClass().getMethod("desktopContentBounds").invoke(view);
            if (buttons.size() < 3) return false;
            for (Object item : buttons) {
                var button = (AbstractWidget) item;
                int x = button.getX(), y = button.getY();
                int right = x + button.getWidth(), bottom = y + button.getHeight();
                if (!button.visible || x < 0 || y < body.getY() || right > body.getX()
                        || bottom > body.getY() + body.getHeight()) return false;
                for (var child : view.children()) {
                    if (!(child instanceof AbstractWidget other) || !other.visible || other == button) continue;
                    if (x < other.getX() + other.getWidth() && right > other.getX()
                            && y < other.getY() + other.getHeight() && bottom > other.getY()) return false;
                }
            }
            return true;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect WTLib panel bounds", failure);
        }
    }

    public static void install(ItemStack stack, boolean extended) throws ReflectiveOperationException {
        if (legacy(stack)) {
            var tag = ObserverNames.method(ItemStack.class, "getOrCreateTag").invoke(stack);
            var flag = ObserverNames.method(tag.getClass(), "putBoolean", String.class, boolean.class);
            for (var type : Switch.installed(extended)) flag.invoke(tag, type.name, true);
            ObserverNames.method(tag.getClass(), "putString", String.class, String.class).invoke(tag, "currentTerminal", "crafting");
            return;
        }
        var definition = Class.forName(DEFINITION);
        var lookup = definition.getMethod("of", String.class);
        var component = definition.getMethod("componentType");
        var unit = Class.forName("net.minecraft.util.Unit").getField("INSTANCE").get(null);
        var set = ItemStack.class.getMethod("set", Class.forName("net.minecraft.core.component.DataComponentType"), Object.class);
        for (var type : Switch.installed(extended)) set.invoke(stack, component.invoke(lookup.invoke(null, type.name)), unit);
        var current = Class.forName(WT + "api.AE2wtlibComponents").getField("CURRENT_TERMINAL").get(null);
        set.invoke(stack, current, lookup.invoke(null, "crafting"));
    }

    public enum Switch {
        ENCODE("ae2-wut-encoding", "pattern_encoding", "WETScreen"),
        ACCESS("ae2-wut-access", "pattern_access", "WATScreen"),
        EXTENDED_ACCESS("ae2-wut-extended-access", "ex_pattern_access", "GuiWirelessExPAT"),
        CRAFT("ae2-wut-crafting", "crafting", "WCTScreen");

        public final String label;
        private final String name, screen;

        public static List<Switch> installed(boolean extended) {
            return extended ? List.of(ENCODE, ACCESS, EXTENDED_ACCESS, CRAFT) : List.of(ENCODE, ACCESS, CRAFT);
        }

        Switch(String label, String name, String screen) {
            this.label = label;
            this.name = name;
            this.screen = screen;
        }

        public boolean selected(ItemStack stack) {
            if (stack.isEmpty()) return false;
            try {
                if (legacy(stack))
                    return name.equals(Class.forName(WT + "wut.WUTHandler").getMethod("getCurrentTerminal", ItemStack.class)
                            .invoke(null, stack));
                var definition = Class.forName(DEFINITION);
                var current = definition.getMethod("of", ItemStack.class).invoke(null, stack);
                return name.equals(definition.getMethod("terminalName").invoke(current));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot inspect the selected terminal", failure);
            }
        }

        public boolean ready(Screen view, ItemStack stack) {
            return view.getClass().getSimpleName().equals(screen) && selected(stack);
        }

        public void select(Screen source, BiConsumer<Integer, Integer> click) {
            try {
                var cycle = button(source, "CycleTerminalButton");
                if (cycle != null) {
                    press(cycle, click);
                    return;
                }
                var selector = button(source, "TerminalSelectionButton");
                if (selector != null) {
                    // WTLib 19 has one composite button for the entire panel.
                    if (!panelVisible(source)) throw new IllegalStateException("Terminal panel closed before selection");
                    int index = index(selector);
                    click.accept(buttonOrigin(selector, "buttonX", index) + 9,
                            buttonOrigin(selector, "buttonY", index) + 9);
                    return;
                }
                // WTLib 26 registers each terminal as a separate native widget.
                Object panel = ((Map<?, ?>) field(field(source, "widgets"), "compositeWidgets")).get("terminalSelection");
                if (panel == null) throw new IllegalStateException("Missing terminal selection panel");
                var buttons = (List<?>) field(panel, "buttons");
                press((AbstractWidget) buttons.get(index(panel)), click);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot switch to " + name, failure);
            }
        }

        private int index(Object selector) throws ReflectiveOperationException {
            var terminals = (List<?>) field(selector, "terminals");
            var target = Class.forName(DEFINITION).getMethod("of", String.class).invoke(null, name);
            int index = terminals.indexOf(target);
            if (index < 0) throw new IllegalStateException("Missing " + name + " selector");
            return index;
        }
    }

    private static int buttonOrigin(AbstractWidget button, String name, int index) throws ReflectiveOperationException {
        var method = button.getClass().getDeclaredMethod(name, int.class);
        method.setAccessible(true);
        return (int) method.invoke(button, index);
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        Class<?> type = owner.getClass();
        while (type != null) {
            try {
                var field = type.getDeclaredField(name);
                field.setAccessible(true);
                return field.get(owner);
            } catch (NoSuchFieldException missing) {
                type = type.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    private static AbstractWidget button(Screen view, String name) {
        return view.children().stream().filter(w -> w.getClass().getSimpleName().equals(name))
                .map(AbstractWidget.class::cast).findFirst().orElse(null);
    }

    private static void press(AbstractWidget button, BiConsumer<Integer, Integer> click) {
        if (!button.active || !button.visible) throw new IllegalStateException("Terminal selector is unavailable");
        click.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }
}
