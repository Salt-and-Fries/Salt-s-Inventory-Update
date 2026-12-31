package com.salts_inventory_update.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.integration.DesktopClientEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Screen.keyPressed omits the repeat flag. Keep it until the end of the input
 * tick, including across a screen close, so a hold cannot oscillate between the
 * world and desktop. Don't cancel the physical event used by other handlers.
 */
final class DesktopToggleInput {
    private static boolean characterRepeat;
    private static boolean browserRepeat;

    private DesktopToggleInput() {}

    static void observe(int action, boolean character, boolean browser) {
        if (action == InputConstants.RELEASE) return;
        if (character) characterRepeat = action == InputConstants.REPEAT;
        if (browser) browserRepeat = action == InputConstants.REPEAT;
    }

    static void character(Minecraft minecraft) {
        if (!characterRepeat) InventoryDesktopScreen.openOrToggleCharacter(minecraft);
    }

    static void character(Minecraft minecraft, CreativeHotbarShortcut preset) {
        if (!characterRepeat && !preset.defer(minecraft)) InventoryDesktopScreen.openOrToggleCharacter(minecraft);
    }

    static void browser(Minecraft minecraft) {
        if (!browserRepeat) InventoryDesktopScreen.openOrToggleJei(minecraft);
    }

    static void drain(Minecraft minecraft, boolean editing, KeyMapping character, KeyMapping browser) {
        drain(minecraft, editing, character);
        while (browser.consumeClick()) {
            if (!editing && !DesktopClientEvents.toggleReserved(browser)) browser(minecraft);
        }
        browserRepeat = false;
    }

    static void drain(Minecraft minecraft, boolean editing, KeyMapping character) {
        // Older clients send a shared key to just one binding after resetMapping,
        // newer clients queue it for both. In Survival one paired click is one
        // immediate press. Creative resolves the same pair on release instead.
        var alias = minecraft.player != null && !minecraft.player.isCreative()
                ? CreativeHotbarShortcut.sharedBinding(minecraft, character) : null;
        while (character.consumeClick() | (alias != null && alias.consumeClick())) {
            if (!editing && !DesktopClientEvents.toggleReserved(character)) character(minecraft);
        }
        characterRepeat = false;
    }
}
