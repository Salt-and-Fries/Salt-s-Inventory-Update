package com.salts_inventory_update.client;

import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.integration.DesktopClientEvents;
import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

/** A shared Creative modifier is a Character tap only if no preset was used while it was held. */
public final class CreativeHotbarShortcut {
    private static final CreativeHotbarShortcut WORLD = new CreativeHotbarShortcut();

    private @Nullable KeyMapping modifier;
    private boolean used;
    private boolean mirrored;

    private static @Nullable KeyMapping sharedModifier(Minecraft minecraft) {
        if (minecraft.player == null || !minecraft.player.isCreative()) return null;
        return sharedBinding(minecraft, WindowedInventoryClient.characterWindowKey());
    }

    static @Nullable KeyMapping sharedBinding(Minecraft minecraft, @Nullable KeyMapping character) {
        if (character == null || character.isUnbound()) return null;
        var options = minecraft.options;
        if (character.same(options.keySaveHotbarActivator)) return options.keySaveHotbarActivator;
        if (character.same(options.keyLoadHotbarActivator)) return options.keyLoadHotbarActivator;
        return null;
    }

    private static void collectClicks(Minecraft minecraft, boolean inWorld) {
        if (!inWorld || !minecraft.isWindowActive()) return;
        var shared = sharedModifier(minecraft);
        if (shared == null) return;
        var character = WindowedInventoryClient.characterWindowKey();
        while (character.consumeClick() | shared.consumeClick()) {
            WORLD.modifier = shared;
            if (DesktopClientEvents.toggleReserved(character)) WORLD.usedPreset();
        }
        if (!SaltsInventoryRuntime.isEnabled()) WORLD.usedPreset();
    }

    /** Run before vanilla consumes numbered hotbar bindings. Older clients update only one mapping per key. */
    public static void beforeWorldInput(Minecraft minecraft, boolean inWorld) {
        collectClicks(minecraft, inWorld);
        if (inWorld && WORLD.pending() && WindowedInventoryClient.characterWindowKey().isDown()
                && !WORLD.modifier.isDown()) {
            WORLD.modifier.setDown(true);
            WORLD.mirrored = true;
        }
    }

    /** A preset reads or replaces the whole bar. Its number is unrelated to the slot being protected. */
    public static boolean allowPreset(Minecraft minecraft) {
        WORLD.usedPreset();
        if (!SaltsInventoryRuntime.isEnabled() || minecraft.player == null
                || !DesktopItemSourceLocks.hasLockedSourceInRange(minecraft.player, 0, 9)) return true;
        WindowedInventoryClient.notifyLockedHotbar(minecraft);
        return false;
    }

    static void afterWorldInput(Minecraft minecraft, boolean inWorld) {
        // Input callbacks can also queue clicks between vanilla's key handling and our tick listener.
        collectClicks(minecraft, inWorld);
        if (!WORLD.pending()) return;
        WORLD.clearMirror();
        if (!inWorld || !minecraft.isWindowActive() || WORLD.modifier != sharedModifier(minecraft)) {
            WORLD.cancel();
        } else if (!WORLD.modifier.isDown() && !WindowedInventoryClient.characterWindowKey().isDown()
                && WORLD.finish() && SaltsInventoryRuntime.isEnabled()) {
            InventoryDesktopScreen.openOrToggleCharacter(minecraft);
        }
    }

    boolean defer(Minecraft minecraft) {
        var shared = sharedModifier(minecraft);
        if (shared == null) return false;
        modifier = shared;
        return true;
    }

    boolean pending() {
        return modifier != null;
    }

    void usedPreset() {
        if (pending()) used = true;
    }

    boolean finish() {
        boolean tap = pending() && !used;
        cancel();
        return tap;
    }

    void cancel() {
        clearMirror();
        modifier = null;
        used = false;
    }

    private void clearMirror() {
        if (mirrored) {
            modifier.setDown(false);
            mirrored = false;
        }
    }
}
