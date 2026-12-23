package org.siu.fixture;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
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
        return page != null && page.getClass().getName().equals(ROOT + "client.gui."
                + (picker ? "ItemConfigScreen" : "FilterScreen"));
    }

    private static Optional<AbstractWidget> button(Screen screen, String key) {
        String text = Component.translatable(key).getString();
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(widget -> widget.visible && widget.active && widget.getMessage().getString().equals(text))
                .findFirst();
    }

    public static boolean choices(Screen screen) {
        return shown(screen, false) && button(screen, MATCH).isPresent();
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

    public static boolean selected(Screen screen, Item item) {
        if (!shown(screen, true)) return false;
        try {
            var selected = screen.getClass().getDeclaredField("selectedWidget");
            selected.setAccessible(true);
            var widget = selected.get(screen);
            return ((ItemStack) widget.getClass().getMethod("getStack").invoke(widget)).is(item);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("FTB has no selected item", failure);
        }
    }

    public static boolean saved(Player player, Item filter) {
        var off = player.getOffhandItem();
        var main = player.getMainHandItem();
        var source = player.getInventory().getItem(9);
        if (!main.is(filter) || !off.is(filter) || !source.is(Items.EMERALD) || source.getCount() != 7
                || !player.inventoryMenu.getCarried().isEmpty() || player.containerMenu != player.inventoryMenu) return false;
        try {
            var getter = filter.getClass().getMethod("getFilterString", ItemStack.class);
            String stored = (String) getter.invoke(null, off);
            return stored.contains("emerald") && !stored.contains("diamond")
                    && ItemStack.matches(main, new ItemStack(filter));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read saved Smart Filter", failure);
        }
    }
}
