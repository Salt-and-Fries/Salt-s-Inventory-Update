package org.siu.fixture;

import static org.siu.fixture.RefinedFixture.field;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;

/** A player's two independent changes can reach the server in the same tick. */
public final class RefinedCard {
    private List<?> defaults;

    public static boolean applies(String label) {
        return label.equals("rs-security_card") || label.equals("rs-fallback_security_card");
    }

    public void edit(AbstractContainerScreen<?> screen, boolean reset, Consumer<AbstractWidget> click) {
        if (!reset) defaults = List.copyOf((List<?>) field(screen.getMenu(), "permissions"));
        if (!matches(screen, reset)) throw new IllegalStateException("Incorrect starting state for card edits");
        var rows = (List<?>) field(screen, "permissions");
        for (int i = 0; i < 2; i++) {
            var control = (AbstractWidget) field(rows.get(i), reset ? "resetButton" : "checkbox");
            if (!control.visible || !control.active) throw new IllegalStateException("Disabled card control " + i);
            click.accept(control);
        }
    }

    public boolean matches(AbstractContainerScreen<?> screen, boolean changed) {
        var values = (List<?>) field(screen.getMenu(), "permissions");
        var rows = (List<?>) field(screen, "permissions");
        if (defaults.size() < 3 || values.size() != defaults.size() || rows.size() != values.size()) return false;
        for (int i = 0; i < defaults.size(); i++) {
            var before = defaults.get(i);
            var current = values.get(i);
            boolean dirty = changed && i < 2;
            boolean expected = (boolean) field(before, "allowed") != dirty;
            if ((boolean) field(before, "dirty") || field(before, "permission") != field(current, "permission")
                    || (boolean) field(current, "allowed") != expected || (boolean) field(current, "dirty") != dirty
                    || (boolean) field(field(rows.get(i), "checkbox"), "selected") != expected
                    || ((AbstractWidget) field(rows.get(i), "resetButton")).active != dirty) return false;
        }
        return true;
    }

    /** Read the actual held card. Its server-side menu does not own the policy. */
    public boolean stored(ItemStack stack, boolean changed) {
        try {
            var type = Class.forName("com.refinedmods.refinedstorage.common.security.AbstractSecurityCardItem");
            var getPolicy = type.getDeclaredMethod("getPolicy", ItemStack.class);
            var getDirty = type.getDeclaredMethod("getDirtyPermissions", ItemStack.class);
            getPolicy.setAccessible(true);
            getDirty.setAccessible(true);
            var policy = (Optional<?>) getPolicy.invoke(stack.getItem(), stack);
            var allowed = (Set<?>) field(policy.orElseThrow(), "allowedPermissions");
            var edited = (Set<?>) getDirty.invoke(stack.getItem(), stack);
            if (edited.size() != (changed ? 2 : 0)) return false;
            for (int i = 0; i < defaults.size(); i++) {
                var permission = field(defaults.get(i), "permission");
                boolean dirty = changed && i < 2;
                boolean expected = (boolean) field(defaults.get(i), "allowed") != dirty;
                if (allowed.contains(permission) != expected || edited.contains(permission) != dirty) return false;
            }
            return stack.getCount() == 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the card's stored selections", failure);
        }
    }
}
