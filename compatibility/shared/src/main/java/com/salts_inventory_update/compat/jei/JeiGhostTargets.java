package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets.Drag;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets.Target;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/** Let each publisher select supported types and perform the actual sample edit.
 * Never keep a JEI callback after its corresponding drag is released. */
final class JeiGhostTargets<T> implements Drag {
    private final IJeiRuntime runtime;
    private final AbstractContainerScreen<?> owner;
    private final ITypedIngredient<T> ingredient;
    private final List<IGhostIngredientHandler<AbstractContainerScreen<?>>> active = new ArrayList<>();
    private List<Target> areas = new ArrayList<>();

    private JeiGhostTargets(IJeiRuntime runtime, AbstractContainerScreen<?> owner, ITypedIngredient<T> ingredient) {
        this.runtime = runtime;
        this.owner = owner;
        this.ingredient = ingredient;
    }

    // Classic Pipes builds no targets in preview mode. These three providers
    // only construct rectangles and callbacks on start. They have no drag
    // state, and send a filter edit only from the accepted target.
    private static boolean startOnly(IGhostIngredientHandler<?> handler) {
        return switch (handler.getClass().getName()) {
            case "jagm.classicpipes.compat.FabricJEIPlugin$2",
                 "jagm.classicpipes.compat.ForgeJEIPlugin$2",
                 "jagm.classicpipes.compat.NeoForgeJEIPlugin$2" -> true;
            default -> false;
        };
    }

    static boolean offers(IJeiRuntime runtime, AbstractContainerScreen<?> owner, ITypedIngredient<?> ingredient) {
        for (var handler : runtime.getScreenHelper().<AbstractContainerScreen<?>>getGhostIngredientHandlers(owner)) {
            if (!handler.getTargetsTyped(owner, ingredient, startOnly(handler)).isEmpty()) return true;
        }
        return false;
    }

    static <I> Optional<Drag> begin(IJeiRuntime runtime, AbstractContainerScreen<?> owner, ITypedIngredient<I> ingredient) {
        var drag = new JeiGhostTargets<>(runtime, owner, ingredient);
        boolean ready = false;
        try {
            for (var handler : runtime.getScreenHelper().<AbstractContainerScreen<?>>getGhostIngredientHandlers(owner)) {
                if (!startOnly(handler) && handler.getTargetsTyped(owner, ingredient, false).isEmpty()) continue;
                drag.active.add(handler);
                for (var target : handler.getTargetsTyped(owner, ingredient, true))
                    drag.areas.add(area(handler, target));
            }
            drag.areas = List.copyOf(drag.areas);
            ready = !drag.areas.isEmpty();
            return ready ? Optional.of(drag) : Optional.empty();
        } finally {
            if (!ready) drag.close();
        }
    }

    private static Target area(IGhostIngredientHandler<?> handler, IGhostIngredientHandler.Target<?> target) {
        var box = target.getArea();
        return new Target(new DesktopWindowBounds(box.getX(), box.getY(), box.getWidth(), box.getHeight()),
                handler.shouldHighlightTargets());
    }

    @Override public List<Target> targets() { return areas; }

    @Override public boolean supportsSlotSample(Target destination, Slot slot) {
        if (active.size() != 1 || !areas.contains(destination)
                || !slot.getClass().getName().equals(
                        "aztech.modern_industrialization.inventory.ConfigurableItemStack$ConfigurableItemSlot")) return false;
        // MI asks the slot to simulate a player lock before offering it. Re-query
        // that same handler on release so a newly occupied cell can decline.
        String handler = active.get(0).getClass().getName();
        return switch (owner.getClass().getName()) {
            case "aztech.modern_industrialization.machines.gui.MachineScreen" -> handler.equals(
                    "aztech.modern_industrialization.compat.viewer.impl.jei.MIGhostIngredientHandler");
            case "aztech.modern_industrialization.client.machines.gui.MachineScreen" -> handler.equals(
                    "aztech.modern_industrialization.client.compat.viewer.impl.jei.MIGhostIngredientHandler");
            default -> false;
        };
    }

    @Override public void accept(Target destination) {
        if (!areas.contains(destination)) return;
        // Dynamic screens can replace slots between press and release.
        for (var handler : active) {
            for (var target : handler.getTargetsTyped(owner, ingredient, startOnly(handler))) {
                if (!destination.equals(area(handler, target))) continue;
                T copy = runtime.getIngredientManager().getIngredientHelper(ingredient.getType())
                        .copyIngredient(ingredient.getIngredient());
                target.accept(copy);
                return;
            }
        }
    }

    @Override public void close() {
        areas = List.of();
        RuntimeException error = null;
        for (var handler : active) {
            try {
                handler.onComplete();
            } catch (RuntimeException failure) {
                if (error == null) error = failure;
                else error.addSuppressed(failure);
            }
        }
        active.clear();
        if (error != null) throw error;
    }
}
