package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopItemSelection;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Method;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Use the publisher's methods on the stack in the owning session. The original packet
 * carries only a slot index and therefore cannot target a detached desktop menu. */
final class ArtificeSelections implements DesktopItemSelection {
    static final String MOD = "irons_artifice";
    private static final RegistrationSet<String> REGISTERED = new RegistrationSet<>();
    private static final String LEGACY = "io.redspace.irons_artifice.item.BulletContainerSelection";
    private final boolean playerSelection;
    private final Method count;
    private final Method selected;
    private final Method select;

    static synchronized void install() {
        if (!REGISTERED.add(MOD)) return;
        try {
            var registry = Class.forName("io.redspace.irons_artifice.registry.IronsArtificeItems");
            var box = (Item) ((Supplier<?>) registry.getField("BULLET_BOX").get(null)).get();
            DesktopItemSelection.register(box, new ArtificeSelections(box.getClass()));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot bind Artifice bullet selection", error);
        }
    }

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server ->
            DesktopEnvironment.registerIntegration(MOD, ArtificeSelections::install));
    }

    private ArtificeSelections(Class<?> boxes) throws ReflectiveOperationException {
        count = boxes.getMethod("numberOfStacksToShow", ItemStack.class);
        // Forge 1.20.1 stores selection on its extended player. Later releases use stack components.
        Class<?> owner;
        try {
            owner = Class.forName(LEGACY);
        } catch (ClassNotFoundException components) {
            owner = boxes;
        }
        playerSelection = owner != boxes;
        Class<?> target = playerSelection ? Player.class : ItemStack.class;
        selected = owner.getMethod(playerSelection ? "get" : "selectedIndex", target);
        select = owner.getMethod(playerSelection ? "set" : "toggleSelected", target, int.class);
    }

    @Override public int visibleCount(ItemStack stack) {
        return (int) invoke(count, stack);
    }

    @Override public int selectedIndex(Player player, ItemStack stack) {
        return (int) invoke(selected, playerSelection ? player : stack);
    }

    @Override public void select(Player player, ItemStack stack, int index) {
        // Core dispatches changed indices only, so the native toggle is idempotent on repeats.
        if (selectedIndex(player, stack) != index) invoke(select, playerSelection ? player : stack, index);
    }

    private static Object invoke(Method method, Object... args) {
        try {
            return method.invoke(null, args);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot apply Artifice bullet selection", failure);
        }
    }
}
