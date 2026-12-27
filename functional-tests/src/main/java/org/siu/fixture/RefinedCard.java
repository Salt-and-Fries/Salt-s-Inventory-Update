package org.siu.fixture;

import static org.siu.fixture.RefinedFixture.field;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** A player's two independent changes can reach the server in the same tick. */
public final class RefinedCard {
    private static final UUID GUEST = UUID.fromString("a0c12e39-7379-4125-8081-46db00d09307");
    private static final String NAME = "Visitor";
    private List<?> defaults;
    private UUID bound;

    public static boolean applies(String label) {
        return label.equals("rs-security_card") || label.equals("rs-fallback_security_card");
    }

    /** A card issued to a visitor who isn't online. Only the actual connected player is selectable. */
    public static void bindVisitor(ServerPlayer player, ServerLevel level) {
        try {
            var stack = player.getMainHandItem();
            var guest = ServerPeer.at(level, player, GUEST, NAME);
            // NeoForge supplies an anonymous subclass. The package-private setter
            // lives on the publisher's card class, not the registered subclass.
            var type = Class.forName("com.refinedmods.refinedstorage.common.security.SecurityCardItem");
            var setter = type.getDeclaredMethod("setBoundPlayer", ServerPlayer.class, ItemStack.class);
            setter.setAccessible(true);
            setter.invoke(stack.getItem(), guest, stack);
            player.inventoryMenu.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot issue a test card", failure);
        }
    }

    public void edit(AbstractContainerScreen<?> screen, boolean reset, Consumer<AbstractWidget> click) {
        if (!reset) {
            defaults = List.copyOf((List<?>) field(screen.getMenu(), "permissions"));
            if (screen.getClass().getSimpleName().equals("SecurityCardScreen")) bound = GUEST;
        }
        if (!matches(screen, reset)) throw new IllegalStateException("Incorrect starting state for card edits");
        var rows = (List<?>) field(screen, "permissions");
        for (int i = 0; i < 2; i++) {
            var control = (AbstractWidget) field(rows.get(i), reset ? "resetButton" : "checkbox");
            if (!control.visible || !control.active) throw new IllegalStateException("Disabled card control " + i);
            click.accept(control);
        }
        if (!reset && bound != null) {
            var select = screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                    .filter(button -> button.getMessage().getString().equals(NAME)).findFirst().orElseThrow();
            click.accept(select);
            bound = Minecraft.getInstance().player.getUUID();
        }
    }

    public boolean matches(AbstractContainerScreen<?> screen, boolean changed) {
        if (bound != null && !bound.equals(field(field(screen.getMenu(), "boundTo"), "id"))) return false;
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
            if (bound != null) {
                var actor = (Optional<?>) Class.forName("com.refinedmods.refinedstorage.common.security.SecurityCardItem")
                        .getMethod("getActor", ItemStack.class)
                        .invoke(stack.getItem(), stack);
                if (!bound.equals(field(actor.orElseThrow(), "playerId"))) return false;
            }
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
