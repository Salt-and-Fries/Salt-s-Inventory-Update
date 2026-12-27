package org.siu.fixture;

import static org.siu.fixture.RefinedFixture.field;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;

/** The Grid remains the network owner while both preview screens are local children. */
public final class RefinedGridPreview {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    private final String version;
    private final Supplier<Screen> screen;
    private AbstractContainerMenu grid;
    private Screen dialog;
    private Object request;

    public RefinedGridPreview(String version, Supplier<Screen> screen) {
        this.version = version;
        this.screen = screen;
    }

    public void add(Steps steps, Supplier<AbstractContainerMenu> source, Runnable clickOutput,
                    BooleanSupplier restored, Consumer<String> capture) {
        steps.add("rs-preview-list", () -> open(source.get(), clickOutput), () -> result(false), () -> {
            dialog = screen.get();
            request = field(((AbstractContainerScreen<?>) dialog).getMenu(), "currentRequest");
            capture.accept("rs-preview-list");
        }, 8);
        steps.add("rs-preview-tree", () -> toggle(true), () -> result(true) && zoom().active,
                () -> capture.accept("rs-preview-tree"), 8);
        steps.add("rs-preview-zoom", () -> {
            var button = zoom();
            HostedInput.click(dialog, version, button.getX() + 4, button.getY() + 4);
        }, () -> screen.get() != null && screen.get().getClass().getSimpleName().equals("FullscreenTreePreviewScreen")
                && field(screen.get(), "parent") == dialog && owner(), () -> {}, 6);
        steps.add("rs-preview-full", () -> {
            var tree = (AbstractWidget) field(screen.get(), "treePreviewWidget");
            double before = (double) field(tree, "targetZoom");
            HostedInput.scroll(screen.get(), version, tree.getWidth() / 2.0, tree.getHeight() / 2.0, 1);
            if ((double) field(tree, "targetZoom") <= before)
                throw new IllegalStateException("The full-screen tree did not zoom in");
        }, this::owner, () -> capture.accept("rs-preview-full"), 12);
        steps.add("rs-preview-back", () -> CreativeInput.tap(screen.get(), 256, CreativeInput.classic(version)),
                () -> result(true), () -> capture.accept("rs-preview-back"), 8);
        steps.add("rs-preview-list-restored", () -> toggle(false), () -> result(false),
                () -> capture.accept("rs-preview-list-restored"), 8);
        steps.add("rs-preview-cancel", this::cancel,
                () -> restored.getAsBoolean() && source.get() == grid && grid.getCarried().isEmpty(), () -> {}, 8);
    }

    public void open(AbstractContainerMenu grid, Runnable click) {
        this.grid = grid;
        click.run();
    }

    /** JEI should combine all eight slots of the chest into one craftable planks request. */
    public boolean chestIngredients() {
        if (!result(false)) return false;
        var menu = ((AbstractContainerScreen<?>) screen.get()).getMenu();
        var current = field(menu, "currentRequest");
        return ((java.util.List<?>) field(menu, "requests")).size() == 1
                && field(field(current, "resource"), "item") == Items.OAK_PLANKS
                && (double) field(current, "amount") == 8;
    }

    public void cancel() {
        var cancel = (AbstractWidget) field(screen.get(), "cancelButton");
        HostedInput.click(screen.get(), version, cancel.getX() + 4, cancel.getY() + 4);
    }

    private boolean owner() {
        return Minecraft.getInstance().player.containerMenu == grid && grid.getCarried().isEmpty();
    }

    private boolean result(boolean tree) {
        if (!(screen.get() instanceof AbstractContainerScreen<?> view) || !owner()
                || !view.getClass().getSimpleName().equals("AutocraftingPreviewScreen")
                || view.getMenu().containerId != 0 || (dialog != null && view != dialog)) return false;
        var current = field(view.getMenu(), "currentRequest");
        if (request != null && current != request) return false;
        var response = field(current, tree ? "treePreview" : "preview");
        return response != null && field(view.getMenu(), "style").toString().equals(tree ? "TREE" : "LIST")
                && field(response, "type").toString().equals("MISSING_RESOURCES")
                && !((AbstractWidget) field(view, "confirmButton")).active;
    }

    private AbstractWidget zoom() {
        return (AbstractWidget) field(dialog, "zoomButton");
    }

    private void toggle(boolean toTree) {
        var zoom = zoom();
        // The publisher places this local button immediately left of the zoom button.
        HostedInput.click(dialog, version, zoom.getX() - zoom.getWidth() / 2.0, zoom.getY() + 4);
        if (!field(((AbstractContainerScreen<?>) dialog).getMenu(), "style").toString().equals(toTree ? "TREE" : "LIST"))
            throw new IllegalStateException("Style switch ignored");
    }
}
