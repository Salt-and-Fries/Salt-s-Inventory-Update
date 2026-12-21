package com.salts_inventory_update.client;

import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RecipeBookMenuScopeTest {
    private static sun.misc.Unsafe unsafe;
    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();
        var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); field.setAccessible(true);
        unsafe = (sun.misc.Unsafe) field.get(null);
    }
    private static Minecraft client() throws Exception {
        var minecraft = (Minecraft) unsafe.allocateInstance(Minecraft.class);
        minecraft.player = (LocalPlayer) unsafe.allocateInstance(LocalPlayer.class);
        return minecraft;
    }
    private static CraftingMenu menu(Minecraft client, int id) { return new CraftingMenu(id, new Inventory(client.player)); }

    @Test void initializationCannotLeaveTheDetachedMenuAsTheActiveOwner() throws Exception {
        var client = client(); var previous = menu(client, 0); var detached = menu(client, 7);
        client.player.containerMenu = previous;
        var book = new RecipeBookComponent() {
            @Override public void init(int width, int height, Minecraft mc, boolean narrow, RecipeBookMenu<?, ?> target) {
                assertSame(detached, target); assertEquals(360, width); assertEquals(240, height);
                mc.player.containerMenu = target; // Vanilla 1.21.1 initializer's observed side effect.
            }
        };
        RecipeBookMenuScope.initialize(client, book, 360, 240, detached);
        assertSame(previous, client.player.containerMenu);
    }

    @Test void optionalBookInitializationFailureRestoresTheExactPreviousMenu() throws Exception {
        var client = client(); var legitimateNative = menu(client, 4); var detached = menu(client, 8);
        client.player.containerMenu = legitimateNative;
        var failure = new IllegalStateException("optional recipe-book initialization failed");
        var book = new RecipeBookComponent() {
            @Override public void init(int width, int height, Minecraft mc, boolean narrow, RecipeBookMenu<?, ?> target) {
                mc.player.containerMenu = target; throw failure;
            }
        };
        assertSame(failure, assertThrows(IllegalStateException.class, () -> RecipeBookMenuScope.initialize(client, book, 300, 200, detached)));
        assertSame(legitimateNative, client.player.containerMenu);
    }

    @Test void nestedBookInitializationRestoresEachOwnersScope() throws Exception {
        var client = client(); var original = menu(client, 0); var outer = menu(client, 5); var inner = menu(client, 6);
        client.player.containerMenu = original;
        var book = new RecipeBookComponent() {
            @Override public void init(int width, int height, Minecraft mc, boolean narrow, RecipeBookMenu<?, ?> target) {
                mc.player.containerMenu = target;
                if (target == outer) {
                    RecipeBookMenuScope.initialize(mc, this, width, height, inner);
                    assertSame(outer, mc.player.containerMenu);
                }
            }
        };
        RecipeBookMenuScope.initialize(client, book, 300, 200, outer);
        assertSame(original, client.player.containerMenu);
    }
}
