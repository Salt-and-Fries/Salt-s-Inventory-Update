package org.siu.fixture;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** Compare both Creative clients against the publisher's complete item order, including offscreen rows. */
public final class LightCategory {
    private LightCategory() {}

    public static boolean paged(String version) { return version.equals("26.2") || version.equals("26.3"); }

    public static void schedule(String version, CatalogProbe sample, KeyBindings.Steps steps,
                                Supplier<Screen> screen, Supplier<int[]> editor, Supplier<Collection<?>> items,
                                BooleanSupplier scrolled, BiConsumer<Integer, Integer> hover, Runnable ordinary,
                                Runnable returnToLights, Consumer<String> capture) {
        List<ItemStack> initial = new ArrayList<>();
        List<ItemStack> reversed = new ArrayList<>();
        List<ItemStack> sorted = new ArrayList<>();
        steps.add("lights-controls", () -> {
            initial.addAll(sample.category().getDisplayItems());
            reversed.addAll(expected(initial, false));
            sorted.addAll(expected(initial, true));
            if (same(initial, reversed) || same(reversed, sorted))
                throw new IllegalStateException("Category does not distinguish the two ordering modes");
            var search = editor.get();
            if (search[2] < 24) throw new IllegalStateException("Search too narrow after adding order controls");
            hover.accept(search[0] - 10, search[1] + 5);
        }, () -> same(initial, items.get()), () -> capture.accept("lights-controls"), 15);
        steps.add("lights-scroll", () -> {
            var search = editor.get();
            HostedInput.scroll(screen.get(), version, search[0] + 6, search[1] + 36, -1);
        }, scrolled, () -> {}, 6);
        steps.add("lights-reverse", () -> click(screen.get(), version, editor.get(), -10),
                () -> !scrolled.getAsBoolean() && same(reversed, items.get()), () -> {
                    saved(true, false);
                    capture.accept("lights-reverse");
                }, 8);
        steps.add("lights-color", () -> {
            int[] area = editor.get();
            hover.accept(area[0] - 24, area[1] + 5);
            click(screen.get(), version, area, -24);
        }, () -> same(sorted, items.get()), () -> {
            saved(true, true);
            capture.accept("lights-color");
        }, 15);
        steps.add("lights-ordinary", () -> {
            hover.accept(3, 3);
            ordinary.run();
        }, () -> editor.get() == null, () -> {}, 6);
        steps.add("lights-reopen", returnToLights, () -> editor.get() != null && same(sorted, items.get()),
                () -> capture.accept("lights-reopen"), 10);
        steps.add("lights-search", () -> {
            var area = editor.get();
            hover.accept(area[0] + 4, area[1] + 5);
            click(screen.get(), version, area, 4);
            CreativeInput.type(screen.get(), sample.query(), false);
        }, () -> items.get().size() == 1 && sample.found((ItemStack) items.get().iterator().next()),
                () -> capture.accept("lights-search"), 8);
        steps.add("lights-reset", () -> {
            click(screen.get(), version, editor.get(), -10);
            click(screen.get(), version, editor.get(), -24);
        }, () -> items.get().size() == 1 && sample.found((ItemStack) items.get().iterator().next()),
                () -> saved(false, false), 6);
        steps.add("lights-restore", () -> {
            var search = editor.get();
            click(screen.get(), version, search, search[2] - 4);
            CreativeInput.tap(screen.get(), com.mojang.blaze3d.platform.InputConstants.KEY_END, false);
            for (int i = 0; i < sample.query().length(); i++)
                CreativeInput.tap(screen.get(), com.mojang.blaze3d.platform.InputConstants.KEY_BACKSPACE, false);
        }, () -> same(initial, items.get()), () -> {}, 7);
    }

    public static Collection<?> nativeItems(Object menu) {
        try {
            var field = menu.getClass().getField("items");
            field.setAccessible(true);
            return (Collection<?>) field.get(menu);
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Missing native Creative items", failure); }
    }

    public static boolean nativeScrolled(Screen view) {
        try {
            var field = net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen.class
                    .getDeclaredField("scrollOffs");
            field.setAccessible(true);
            return field.getFloat(view) > 0;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Missing Creative scroll", failure); }
    }

    private static void click(Screen view, String version, int[] search, int dx) {
        HostedInput.click(view, version, search[0] + dx, search[1] + 5, 0);
    }

    private static boolean same(List<ItemStack> expected, Collection<?> actual) {
        if (expected.size() != actual.size()) return false;
        int index = 0;
        for (Object item : actual) if (!ItemStack.matches(expected.get(index++), (ItemStack) item)) return false;
        return true;
    }

    private static List<ItemStack> expected(List<ItemStack> initial, boolean color) {
        var copy = new ArrayList<>(initial);
        try {
            var type = Class.forName("com.mgen256.al.client.gui.CreativeTabOrderToggleBehavior");
            if (color) {
                var sort = type.getDeclaredMethod("reorderBySortingWithinTypeGroupsByColor", List.class);
                sort.setAccessible(true);
                sort.invoke(null, copy);
            }
            var reverse = type.getDeclaredMethod("reorderByReversingTypeGroups", List.class);
            reverse.setAccessible(true);
            reverse.invoke(null, copy);
            return copy;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException("Missing native sort", failure); }
    }

    private static void saved(boolean reverse, boolean color) {
        try {
            var path = Minecraft.getInstance().gameDirectory.toPath().resolve("config/additional_lights_client.json");
            var settings = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            if (settings.get("reverseOrderEnabled").getAsBoolean() != reverse
                    || settings.get("colorSortEnabled").getAsBoolean() != color)
                throw new IllegalStateException("Unexpected saved Additional Lights settings " + settings);
        } catch (IOException failure) { throw new IllegalStateException("Cannot read Additional Lights settings", failure); }
    }
}
