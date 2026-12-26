package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Both clients follow the same unfiltered recipe listing, mapped to their actual window. */
public abstract class CookbookNavigation {
    private static final int EGG = 16; // middle of the cake recipe
    private static final String BOOK = "cookbook-no_filter_edition";
    private final String version;
    private Item firstMushroom;
    private Item startingEgg;

    protected CookbookNavigation(String version) { this.version = version; }

    public static boolean applies(String label, String version) {
        return BOOK.equals(label) && (version.equals("1.21.1") || version.equals("26.1.2"));
    }

    protected abstract Screen owner();
    protected abstract AbstractContainerMenu menu();
    protected abstract double[] point(int x, int y);
    protected abstract void hover(int x, int y);
    protected abstract void schedule(String name, Runnable start, BooleanSupplier done, boolean capture);

    public final void addSteps() {
        if (version.equals("26.1.2")) cake();
        step("scrolled", this::findStew, () -> recipe(Items.RABBIT_STEW) >= 0, true);
        // KitchenScreen resolves ingredient presses through the hovered slot from the last frame.
        step("hover-stew", () -> over(recipe(Items.RABBIT_STEW)), () -> true, false);
        step("stew", () -> click(recipe(Items.RABBIT_STEW)), () -> mushroom() != null
                && matrix(Items.BAKED_POTATO) >= 0 && flag(menu(), "selectionHasNextRecipe"), true);
        step("hover-next", () -> hover(85, 46), () -> true, false);
        step("next", () -> {
            firstMushroom = mushroom();
            press(point(85, 46), false);
        }, () -> mushroom() != null && mushroom() != firstMushroom && flag(menu(), "selectionHasPreviousRecipe"), true);
        step("hover-previous", () -> hover(15, 46), () -> true, false);
        step("previous", () -> press(point(15, 46), false),
                () -> mushroom() == firstMushroom && flag(menu(), "selectionHasNextRecipe"), false);
        step("hover-potato", () -> over(matrix(Items.BAKED_POTATO)), () -> true, false);
        step("ingredient", () -> click(matrix(Items.BAKED_POTATO)),
                () -> matrix(Items.POTATO) >= 0 && mushroom() == null, true);
        step("search-focus", () -> hover(125, 0), () -> true, false);
        step("miss", () -> {
            press(point(125, 0), false);
            CreativeInput.type(owner(), "breadx", CreativeInput.classic(version));
        }, () -> CatalogFixture.empty(menu(), 0) && matrix(Items.POTATO) >= 0, false);
        step("edit", this::backspace, () -> recipe(Items.BREAD) >= 0 && matrix(Items.POTATO) >= 0, false);
        step("clear", () -> {
            press(point(125, 0), true);
            press(point(92, 82), false);
        }, () -> (int) inspect(menu(), "getItemListCount") > 12 && matrix(Items.POTATO) >= 0, false);
        step("history", this::backspace,
                () -> mushroom() == firstMushroom && matrix(Items.BAKED_POTATO) >= 0, true);
    }

    private void backspace() {
        CreativeInput.tap(owner(), InputConstants.KEY_BACKSPACE, CreativeInput.classic(version));
    }

    private void step(String action, Runnable start, BooleanSupplier done, boolean capture) {
        schedule(BOOK + "-" + action, start, () -> !flag(menu(), "isSelectionRecipesPending") && done.getAsBoolean(), capture);
    }

    private void cake() {
        step("cake", () -> click(recipe(Items.CAKE)), () -> {
            var slot = menu().getSlot(EGG);
            return slot.hasItem() && ((List<?>) inspect(slot, "getVisibleStacks")).size() > 1 && !flag(slot, "isLocked");
        }, false);
        step("hover-egg", () -> over(EGG), () -> true, false);
        step("locked", () -> {
            startingEgg = menu().getSlot(EGG).getItem().getItem();
            wheel(cell(EGG));
        }, () -> menu().getSlot(EGG).hasItem() && !menu().getSlot(EGG).getItem().is(startingEgg)
                && flag(menu().getSlot(EGG), "isLocked"), true);
        step("unlocked", () -> press(cell(EGG), true), () -> menu().getSlot(EGG).hasItem()
                && !flag(menu().getSlot(EGG), "isLocked"), true);
    }

    private void findStew() {
        hover(128, 36);
        // The real wheel advances a single three-item row, synchronously.
        int count = (int) inspect(menu(), "getItemListCount");
        if (count <= 12 || recipe(Items.RABBIT_STEW) >= 0) throw new IllegalStateException("Unexpected first page");
        int pages = (count + 2) / 3 - 4;
        for (int i = 0; i < pages && recipe(Items.RABBIT_STEW) < 0; i++) {
            Item next = menu().getSlot(3).getItem().getItem();
            wheel(point(128, 36));
            if (!menu().getSlot(0).getItem().is(next)) throw new IllegalStateException("Recipe list missed a row");
        }
    }

    private int recipe(Item item) { return find(0, 12, item); }
    private int matrix(Item item) { return find(12, 21, item); }
    private int find(int first, int end, Item item) {
        for (int i = first; i < end; i++) if (menu().getSlot(i).getItem().is(item)) return i;
        return -1;
    }
    private Item mushroom() {
        if (matrix(Items.BROWN_MUSHROOM) >= 0) return Items.BROWN_MUSHROOM;
        if (matrix(Items.RED_MUSHROOM) >= 0) return Items.RED_MUSHROOM;
        return null;
    }
    private void over(int index) {
        var slot = menu().getSlot(index);
        hover(slot.x + 8, slot.y + 8);
    }
    private double[] cell(int index) {
        var slot = menu().getSlot(index);
        return point(slot.x + 8, slot.y + 8);
    }
    private void click(int index) { press(cell(index), false); }
    private void press(double[] p, boolean secondary) {
        int button = secondary ? InputConstants.MOUSE_BUTTON_RIGHT : InputConstants.MOUSE_BUTTON_LEFT;
        HostedInput.click(owner(), version, p[0], p[1], button);
    }
    private void wheel(double[] p) {
        try {
            Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                    .invoke(owner(), p[0], p[1], 0d, -1d);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot scroll the cookbook", failure);
        }
    }
    private static boolean flag(Object target, String method) { return (boolean) inspect(target, method); }
    private static Object inspect(Object target, String method) {
        try { return target.getClass().getMethod(method).invoke(target); }
        catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot inspect " + method, failure); }
    }
}
