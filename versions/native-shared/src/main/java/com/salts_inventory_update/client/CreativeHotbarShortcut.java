package com.salts_inventory_update.client;

import com.salts_inventory_update.SaltsInventoryRuntime;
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
        var character = WindowedInventoryClient.characterWindowKey();
        if (character == null || character.isUnbound() || minecraft.player == null || !minecraft.player.isCreative()) {
            return null;
        }
        var options = minecraft.options;
        if (character.same(options.keySaveHotbarActivator)) return options.keySaveHotbarActivator;
        if (character.same(options.keyLoadHotbarActivator)) return options.keyLoadHotbarActivator;
        return null;
    }

    /** Run before vanilla consumes numbered hotbar bindings. Older clients update only one mapping per key. */
    public static void beforeWorldInput(Minecraft minecraft, boolean inWorld) {
        if (!inWorld || !minecraft.isWindowActive()) return;
        var shared = sharedModifier(minecraft);
        if (shared == null) return;
        var character = WindowedInventoryClient.characterWindowKey();
        while (character.consumeClick()) WORLD.modifier = shared;
        while (shared.consumeClick()) WORLD.modifier = shared;
        if (WORLD.modifier == shared && character.isDown() && !shared.isDown()) {
            shared.setDown(true);
            WORLD.mirrored = true;
        }
    }

    public static void usedWorldPreset() {
        WORLD.usedPreset();
    }

    static void afterWorldInput(Minecraft minecraft, boolean inWorld) {
        if (!WORLD.pending()) return;
        WORLD.clearMirror();
        if (!inWorld || !minecraft.isWindowActive() || !SaltsInventoryRuntime.isEnabled()
                || WORLD.modifier != sharedModifier(minecraft)) {
            WORLD.cancel();
        } else if (!WORLD.modifier.isDown() && !WindowedInventoryClient.characterWindowKey().isDown()
                && WORLD.finish()) {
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
