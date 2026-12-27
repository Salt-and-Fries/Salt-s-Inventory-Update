package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Use the publisher's full-screen research viewer, sidebar exclusion and in-world focus picker. */
public record ThaumCodex(String version, ThaumControls.Steps steps, Supplier<Screen> screen,
        Consumer<Consumer<ServerPlayer>> submit, BooleanSupplier done, Function<String, Item> item,
        Runnable inventory, BooleanSupplier sidebar, Runnable close, Consumer<String> capture) {
    private static final String ROOT = "com.leclowndu93150.thaumaturge.";
    private static final String BOOK = "thaumaturge:thaumonomicon";
    private static final String WAND = "thaumaturge:wand";
    private static final String FOCUS = "thaumaturge:focus_1";
    private static final String KEY = "CHANGE_FOCUS";
    private static final String OPEN = "OPEN_THAUMONOMICON";

    public void schedule(Supplier<BlockPos> location, Consumer<ServerPlayer> prepare) {
        var mc = Minecraft.getInstance();
        steps.add("codex-unlock", () -> submit.accept(p -> {
            prepare.accept(p);
            ThaumFixture.unlock(p);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.apply(BOOK)));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(item.apply(BOOK)), () -> {}, 13);
        steps.add("codex-book", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND), this::browser,
                () -> capture.accept("codex-book"), 13);
        steps.add("codex-find", () -> {
            var book = screen.get();
            HostedInput.click(book, version, 8, book.height - 9);
        }, () -> search().isFocused(), () -> {}, 5);
        steps.add("codex-search", this::query, () -> search().getValue().equals("alumentum"),
                () -> capture.accept("codex-search"), 9);
        steps.add("codex-entry", () -> HostedInput.click(screen.get(), version, 38, 36),
                () -> page("EntryDetailScreen"), () -> capture.accept("codex-entry"), 12);
        // EntryDetailScreen returns to the browser on right click. Escape dismisses the entire book.
        steps.add("codex-back", () -> HostedInput.click(screen.get(), version, 38, 36, 1), this::browser, () -> {}, 7);
        steps.add("codex-dismiss", () -> screen.get().onClose(), this::world, () -> {}, 8);
        steps.add("codex-shortcut", () -> hold(OPEN, true), this::browser, () -> {
            hold(OPEN, false);
            capture.accept("codex-shortcut");
        }, 11);
        steps.add("codex-finish", () -> screen.get().onClose(), this::world, () -> {}, 8);
        steps.add("codex-equip", () -> submit.accept(this::equip), () -> done.getAsBoolean()
                && state(mc.player, false), () -> {}, 8);
        steps.add("codex-inventory", inventory, sidebar, () -> capture.accept("codex-inventory"), 9);
        steps.add("codex-blocked", () -> hold(KEY, true), () -> sidebar.getAsBoolean()
                && !active() && state(mc.player, false), () -> hold(KEY, false), 8);
        steps.add("codex-close", close, this::world, () -> {}, 8);
        steps.add("codex-open", () -> hold(KEY, true), () -> active() && !mc.mouseHandler.isMouseGrabbed(),
                () -> {}, 16);
        steps.add("codex-radial", () -> HostedInput.moveWindow(mc, version,
                mc.getWindow().getGuiScaledWidth() / 2., mc.getWindow().getGuiScaledHeight() / 2. - 19),
                () -> active() && screen.get() == null, () -> capture.accept("codex-radial"), 9);
        focus("codex-selected", true, () -> hold(KEY, false));
        steps.add("codex-crouch", () -> key(mc.options.keyShift, true), () -> mc.player.isShiftKeyDown(),
                () -> {}, 5);
        focus("codex-removed", false, () -> hold(KEY, true));
        steps.add("codex-editor", () -> ThaumFixture.use(mc, location.get()),
                () -> ThaumFixture.focal(screen.get(), false) && !buttonsVisible(), () -> capture.accept("codex-editor"), 10);
        steps.add("codex-editor-close", () -> ThaumFixture.escape(screen.get(), version), this::world, () -> {}, 7);
        steps.add("codex-return", inventory, sidebar, () -> capture.accept("codex-return"), 9);
        steps.add("codex-end", close, this::world, () -> {}, 7);
    }

    private void focus(String label, boolean selected, Runnable input) {
        var mc = Minecraft.getInstance();
        steps.add(label, input, () -> world() && !active() && state(mc.player, selected), () -> {
            if (!selected) {
                hold(KEY, false);
                key(mc.options.keyShift, false);
            }
            capture.accept(label);
        }, 12);
        steps.add(label + "-server", () -> submit.accept(player -> {
            if (!state(player, selected)) throw new IllegalStateException("Unbalanced Focus " + label);
        }), done, () -> {}, 6);
    }

    private boolean world() {
        var mc = Minecraft.getInstance();
        return screen.get() == null && mc.mouseHandler.isMouseGrabbed() && mc.player.containerMenu == mc.player.inventoryMenu;
    }

    private boolean browser() { return page("ThaumonomiconBrowserScreen"); }

    private boolean page(String name) {
        var view = screen.get();
        return view != null && view.getClass().getName().equals(ROOT + "client.screen.research." + name);
    }

    private EditBox search() {
        try {
            var view = screen.get();
            var field = view.getClass().getDeclaredField(CreativeInput.classic(version) ? "searchField" : "searchBox");
            field.setAccessible(true);
            return (EditBox) field.get(view);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("No Thaumonomicon search box", failure); }
    }

    private void query() {
        try {
            CreativeInput.replace(screen.get(), search(), "alumentum", CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot type in Thaumonomicon", failure); }
    }

    private boolean buttonsVisible() {
        try {
            String root = "dev.ftb.mods.ftblibrary." + (CreativeInput.classic(version) ? "" : "client.");
            return (boolean) Class.forName(root + "FTBLibraryClient")
                    .getMethod("areButtonsVisible", Screen.class).invoke(null, screen.get());
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot check FTB exclusions", failure); }
    }

    private static boolean active() {
        try {
            return (boolean) Class.forName(ROOT + "client.casters.CasterKeyHandler").getMethod("isRadialActive").invoke(null);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Missing Focus picker", failure); }
    }

    private static void hold(String binding, boolean held) {
        try {
            key((KeyMapping) Class.forName(ROOT + "client.input.TTKeybinds").getField(binding).get(null), held);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Missing " + binding, failure); }
    }

    private static void key(KeyMapping mapping, boolean held) {
        try {
            HostedInput.hold(mapping, held);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot use " + mapping, failure); }
    }

    private void equip(ServerPlayer owner) {
        try {
            var parts = Class.forName(ROOT + "api.spell.TTSpellParts");
            var node = Class.forName(ROOT + "api.spell.SpellNode");
            var create = node.getMethod("of", ResourceKey.class);
            var touch = create.invoke(null, parts.getField("TOUCH").get(null));
            var fire = create.invoke(null, parts.getField("FIRE").get(null));
            var then = node.getMethod("then", node);
            var spell = Class.forName(ROOT + "api.spell.Spell");
            var empty = spell.getMethod("empty").invoke(null);
            var root = spell.getMethod("root").invoke(empty);
            var tree = then.invoke(root, then.invoke(touch, fire));
            var focus = new ItemStack(item.apply(FOCUS));
            Class.forName(ROOT + "api.spell.Spells").getMethod("setSpell", ItemStack.class, spell)
                    .invoke(null, focus, spell.getMethod("withRoot", node).invoke(empty, tree));
            owner.getInventory().clearContent();
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item.apply(WAND)));
            owner.getInventory().setItem(9, focus);
            owner.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot encode a Focus", failure); }
    }

    private boolean state(Player player, boolean selected) {
        var wand = player.getMainHandItem();
        if (!wand.is(item.apply(WAND)) || !player.getOffhandItem().isEmpty()
                || !player.inventoryMenu.getCarried().isEmpty()) return false;
        try {
            var method = CreativeInput.classic(version) ? "socketedFocus" : "getFocusStack";
            var type = wand.getItem();
            var socket = (ItemStack) type.getClass().getMethod(method, ItemStack.class).invoke(type, wand);
            var focus = item.apply(FOCUS);
            return (selected ? socket.is(focus) && socket.getCount() == 1 : socket.isEmpty())
                    && player.getInventory().countItem(focus) == (selected ? 0 : 1);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot inspect the wand", failure); }
    }
}
