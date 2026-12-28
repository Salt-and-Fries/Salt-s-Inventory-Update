package org.siu.fixture;

import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Exercise the two nested libraries through their parent client, before and after world join. */
public final class AetherLibraries {
    private static final String LIST = "gui.cumulus_menus.button.menu_list";
    private static final String LAUNCH = "gui.cumulus_menus.button.menu_launch";
    private static final String PACK = "aether_tooltips";
    private final HostedSteps steps;
    private final Consumer<String> capture;
    private CompletableFuture<Void> reload;
    private boolean added;
    private Screen parent;

    public AetherLibraries(HostedSteps steps, Consumer<String> capture) {
        this.steps = steps;
        this.capture = capture;
    }

    public void menus(String version, Supplier<Screen> current, BooleanSupplier title) {
        steps.add("cumulus-title", () -> {}, title, () -> {
            parent = current.get();
            button(parent, LIST);
            capture.accept("cumulus-title");
        }, 12);
        steps.add("cumulus-list", () -> click(version, parent, LIST),
                () -> current.get() != null && current.get().getClass().getSimpleName().equals("MenuSelectionScreen"),
                () -> capture.accept("cumulus-list"), 10);
        steps.add("cumulus-select", () -> {
            var screen = current.get();
            var list = screen.children().stream().filter(AbstractSelectionList.class::isInstance)
                    .map(c -> (AbstractSelectionList<?>) c).findFirst().orElseThrow();
            if (list.children().size() < 2) throw new IllegalStateException("Missing publisher or vanilla menu");
            try {
                var top = AbstractSelectionList.class.getDeclaredMethod("getRowTop", int.class);
                top.setAccessible(true);
                HostedInput.click(screen, version, list.getRowLeft() + 16, (int) top.invoke(list, 0) + 9);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot locate Cumulus entry", failure);
            }
        }, () -> button(current.get(), LAUNCH).active, () -> capture.accept("cumulus-select"), 6);
        steps.add("cumulus-return", () -> current.get().onClose(), () -> title.getAsBoolean() && current.get() == parent,
                () -> {
                    button(parent, LIST);
                    capture.accept("cumulus-return");
                    parent = null;
                }, 12);
    }

    private static AbstractWidget button(Screen screen, String key) {
        String label = Component.translatable(key).getString();
        return screen.children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(b -> b.visible && b.getMessage().getString().equals(label)).findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing " + key + " in " + screen));
    }

    private static void click(String version, Screen screen, String key) {
        var control = button(screen, key);
        HostedInput.click(screen, version, control.getX() + control.getWidth() / 2., control.getY() + control.getHeight() / 2.);
    }

    public void ability(boolean sequel, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                        Runnable open, BooleanSupplier ready, Runnable hover, Runnable close, BooleanSupplier closed) {
        var mc = Minecraft.getInstance();
        String id = sequel ? "aether_ii:ambrosium_shard" : "aether:skyroot_axe";
        String translation = "item." + id.replace(':', '.') + ".nitrogen_internals.ability.tooltip.1";
        if (!sequel) pack(mc, true);
        steps.add("nitrogen-sample", () -> server.accept(p -> {
            var items = BuiltInRegistries.ITEM;
            var item = items.stream().filter(i -> id.equals(String.valueOf(items.getKey(i)))).findFirst().orElseThrow();
            if (!p.getInventory().getItem(9).isEmpty()) throw new IllegalStateException("Occupied sample slot");
            p.getInventory().setItem(9, new ItemStack(item));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(
                mc.player.getInventory().getItem(9).getItem()))), () -> {}, 5);
        steps.add("nitrogen-open", open, ready, () -> {}, 8);
        steps.add("nitrogen-ability", hover, ready, () -> {
            var lines = Screen.getTooltipFromItem(mc, mc.player.getInventory().getItem(9));
            String ability = Component.translatable(translation).getString();
            if (!I18n.exists(translation) || lines.size() < 2 || !lines.get(1).getString().equals(ability)
                    || lines.stream().filter(line -> line.getString().equals(ability)).count() != 1)
                throw new IllegalStateException("Expected one " + translation + " after the name, got " + lines);
            capture.accept("nitrogen-ability");
        }, 12);
        steps.add("nitrogen-close", close, closed, () -> {}, 6);
        steps.add("nitrogen-clear", () -> server.accept(p -> {
            var stack = p.getInventory().getItem(9);
            if (stack.getCount() != 1 || !id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())))
                    || p.containerMenu != p.inventoryMenu || !p.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("Inventory changed while reading ability");
            p.getInventory().setItem(9, ItemStack.EMPTY);
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getInventory().getItem(9).isEmpty(), () -> {}, 6);
        if (!sequel) pack(mc, false);
    }

    // Aether I ships ability translations in a separate built-in pack. Preserve the initial selection.
    private void pack(Minecraft mc, boolean enable) {
        steps.add(enable ? "nitrogen-pack" : "nitrogen-restore", () -> {
            var repo = mc.getResourcePackRepository();
            if (enable) added = !repo.getSelectedIds().contains(PACK);
            if (!added) return;
            if (!(enable ? repo.addPack(PACK) : repo.removePack(PACK)))
                throw new IllegalStateException("Cannot change Aether tooltips in " + repo.getAvailableIds());
            reload = mc.reloadResourcePacks();
        }, () -> !added || reload.isDone(), () -> {
            if (added) reload.join();
        }, 12);
    }
}
