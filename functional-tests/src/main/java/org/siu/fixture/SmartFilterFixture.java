package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Standalone editor, native nested picker, and the handler actually returned
 * by JEI for this screen. No fake menu or direct setter for the saved filter. */
public final class SmartFilterFixture {
    public static final String ITEM = "ftbfiltersystem:smart_filter";
    public static final String ADD = "ftbfiltersystem.gui.add";
    public static final String MATCH = "filter.ftbfiltersystem.item.name";
    public static final String DONE = "gui.done";
    public static final String CANCEL = "gui.cancel";
    private static final String ROOT = "dev.ftb.mods.ftbfiltersystem.";
    private static final String JEI = "mezz.jei.api.";

    private SmartFilterFixture() {}

    public static void seed(ServerPlayer player, Item filter) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(filter));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(filter));
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 7));
        player.inventoryMenu.broadcastFullState();
    }

    public static void open(Minecraft mc) {
        mc.gameMode.useItem(mc.player, InteractionHand.OFF_HAND);
    }

    public static boolean shown(Object page, boolean picker) {
        if (!(page instanceof Screen screen) || !page.getClass().getName().equals(ROOT + "client.gui."
                + (picker ? "ItemConfigScreen" : "FilterScreen"))) return false;
        if (picker) return true;
        var box = (EditBox) field(screen, "titleEditBox");
        if (box.visible) return true;
        // FilterScreen positions the pencil after rendering its children. Its first frame
        // can still show the initial button at leftPos, on top of the title. Wait for the
        // published title origin (leftPos + 8, three pixels inside the edit field).
        var pencil = (AbstractWidget) field(screen, "titleEditBtn");
        var title = field(screen, "newTitle") instanceof Component edited ? edited : screen.getTitle();
        return pencil.visible && pencil.getX() == box.getX() + 3 + Minecraft.getInstance().font.width(title);
    }

    private static Optional<AbstractWidget> button(Screen screen, String key) {
        String text = Component.translatable(key).getString();
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(widget -> widget.visible && widget.active && widget.getMessage().getString().equals(text))
                .findFirst();
    }

    public static boolean choices(Screen screen) {
        if (!shown(screen, false)) return false;
        var item = button(screen, MATCH).orElse(null);
        if (item == null) return false;
        // FTB makes the buttons visible on Add, then positions the panel during rendering.
        // Until its own hit test accepts the button center, the same click dismisses it.
        var panel = field(screen, "selectionPanel");
        try {
            return (boolean) panel.getClass().getMethod("isMouseOver", double.class, double.class)
                    .invoke(panel, (double) (item.getX() + item.getWidth() / 2),
                            (double) (item.getY() + item.getHeight() / 2));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the FTB filter picker bounds", failure);
        }
    }

    public static void click(Screen screen, String key, BiConsumer<Integer, Integer> click) {
        var target = button(screen, key).orElseThrow(() -> new IllegalStateException("Missing enabled button " + key));
        click.accept(target.getX() + target.getWidth() / 2, target.getY() + target.getHeight() / 2);
    }

    public static void ghost(Screen screen, Item item) {
        try {
            var runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            var api = Class.forName(JEI + "runtime.IJeiRuntime");
            var helper = api.getMethod("getScreenHelper").invoke(runtime);
            var handlers = (List<?>) Class.forName(JEI + "runtime.IScreenHelper")
                    .getMethod("getGhostIngredientHandlers", Screen.class).invoke(helper, screen);
            var handler = handlers.stream().filter(h -> h.getClass().getName().equals(ROOT + "integration.jei.FFSGhostHandler"))
                    .findFirst().orElseThrow(() -> new IllegalStateException("Missing registered FTB ghost handler"));
            var manager = api.getMethod("getIngredientManager").invoke(runtime);
            var sample = new ItemStack(item);
            Object ingredient = ((Optional<?>) Class.forName(JEI + "runtime.IIngredientManager")
                    .getMethod("createTypedIngredient", Object.class).invoke(manager, sample)).orElseThrow();
            var ghost = Class.forName(JEI + "gui.handlers.IGhostIngredientHandler");
            var targets = (List<?>) ghost.getMethod("getTargetsTyped", Screen.class,
                    Class.forName(JEI + "ingredients.ITypedIngredient"), boolean.class).invoke(handler, screen, ingredient, true);
            if (targets.size() != 1) throw new IllegalStateException("Unexpected FTB choice count " + targets.size());
            var target = Class.forName(JEI + "gui.handlers.IGhostIngredientHandler$Target");
            if (target.getMethod("getArea").invoke(targets.get(0)) == null)
                throw new IllegalStateException("Missing ghost target bounds");
            target.getMethod("accept", Object.class).invoke(targets.get(0), sample);
            ghost.getMethod("onComplete").invoke(handler);
            if (sample.getCount() != 1) throw new IllegalStateException("Ghost consumed a stack");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("FTB/JEI item selection failed", failure);
        }
    }

    private static Object field(Screen screen, String id) {
        try {
            var member = screen.getClass().getDeclaredField(id);
            member.setAccessible(true);
            return member.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing FTB control " + id, failure);
        }
    }

    private static void click(Screen page, String version, AbstractWidget widget) {
        if (widget == null || !widget.active || !widget.visible) throw new IllegalStateException("FTB control unavailable");
        HostedInput.click(page, version, widget.getX() + widget.getWidth() / 2, widget.getY() + widget.getHeight() / 2);
    }

    private static void type(Screen screen, String version, String name, String text) {
        var box = (EditBox) field(screen, name);
        click(screen, version, box);
        try {
            CreativeInput.replace(screen, box, text, CreativeInput.classic(version));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot type into " + name, failure);
        }
    }

    private static AbstractWidget diamond(Screen screen) {
        try {
            var stack = field(screen, "selectedWidget").getClass().getMethod("getStack");
            for (var candidate : (List<?>) field(screen, "itemWidgets")) {
                var widget = (AbstractWidget) candidate;
                if (widget.visible && widget.active && ((ItemStack) stack.invoke(candidate)).is(Items.DIAMOND)) return widget;
            }
            return null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect FTB search results", failure);
        }
    }

    private static final String NAME = "Gems";

    /** Rename and select through FTB's own controls while the other hand keeps its JEI rule. */
    public enum Main {
        OPEN("fts-open-primary"), EDIT("fts-edit-name"), NAME_ENTRY("fts-name"), ENTER("fts-enter"),
        ADD_RULE("fts-add-rule"), MATCH_ITEM("fts-match-item"), QUERY("fts-search"), SELECT("fts-select"),
        PREVIEW("fts-primary-preview"), SAVE("fts-primary-save"), REOPEN("fts-primary-reopened"), CLOSE("fts-close-primary");

        public final String label;
        Main(String label) { this.label = label; }
        public boolean capture() { return this == NAME_ENTRY || this == QUERY || this == REOPEN; }

        public void run(Minecraft mc, Screen page, String version) {
            switch (this) {
                case OPEN, REOPEN -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                case EDIT -> click(page, version, (AbstractWidget) field(page, "titleEditBtn"));
                case NAME_ENTRY -> type(page, version, "titleEditBox", NAME);
                case ENTER -> CreativeInput.tap(page, InputConstants.KEY_RETURN, CreativeInput.classic(version));
                case QUERY -> type(page, version, "searchField", "diamond");
                case SELECT -> click(page, version, diamond(page));
                case ADD_RULE, MATCH_ITEM, PREVIEW, SAVE, CLOSE -> {
                    String key = this == ADD_RULE ? ADD : this == MATCH_ITEM ? MATCH : this == CLOSE ? CANCEL : DONE;
                    click(page, key, (x, y) -> HostedInput.click(page, version, x, y));
                }
            }
        }

        public boolean ready(Screen page, Player player, Item filter) {
            return switch (this) {
                case OPEN, PREVIEW -> shown(page, false);
                case EDIT, NAME_ENTRY -> shown(page, false) && ((EditBox) field(page, "titleEditBox")).visible;
                case ENTER -> shown(page, false) && !((EditBox) field(page, "titleEditBox")).visible
                        && field(page, "newTitle") instanceof Component title && NAME.equals(title.getString());
                case ADD_RULE -> choices(page);
                case MATCH_ITEM -> shown(page, true);
                case QUERY -> shown(page, true) && diamond(page) != null;
                case SELECT -> selected(page, Items.DIAMOND);
                case SAVE, CLOSE -> page == null && saved(player, filter, true);
                case REOPEN -> shown(page, false) && NAME.equals(page.getTitle().getString());
            };
        }
    }

    public static boolean emptyDraft(Screen screen) {
        var root = field(screen, "filter");
        try {
            return ((List<?>) root.getClass().getMethod("getChildren").invoke(root)).isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect a newly opened filter", failure);
        }
    }

    public static boolean selected(Screen screen, Item item) {
        if (!shown(screen, true)) return false;
        try {
            var widget = field(screen, "selectedWidget");
            return ((ItemStack) widget.getClass().getMethod("getStack").invoke(widget)).is(item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("FTB has no selected item", failure);
        }
    }

    public static boolean saved(Player player, Item filter) {
        return saved(player, filter, false);
    }

    public static boolean saved(Player player, Item filter, boolean both) {
        var off = player.getOffhandItem();
        var main = player.getMainHandItem();
        var source = player.getInventory().getItem(9);
        if (!main.is(filter) || !off.is(filter) || !source.is(Items.EMERALD) || source.getCount() != 7
                || !player.inventoryMenu.getCarried().isEmpty() || player.containerMenu != player.inventoryMenu) return false;
        try {
            var getter = filter.getClass().getMethod("getFilterString", ItemStack.class);
            String stored = (String) getter.invoke(null, off);
            if (!stored.contains("emerald") || stored.contains("diamond") || NAME.equals(off.getHoverName().getString())) return false;
            if (!both) return ItemStack.matches(main, new ItemStack(filter));
            String primary = (String) getter.invoke(null, main);
            return primary != null && primary.contains("diamond") && !primary.contains("emerald")
                    && NAME.equals(main.getHoverName().getString());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read saved Smart Filter", failure);
        }
    }
}
