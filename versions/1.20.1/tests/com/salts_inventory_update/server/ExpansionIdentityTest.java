package com.salts_inventory_update.server;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.inventory.InventoryExpansion;
import com.salts_inventory_update.inventory.InventoryExpansionAccess;
import com.salts_inventory_update.inventory.PlayerExtraInventory;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExpansionIdentityTest {
    private static final class TestPlayer extends ServerPlayer implements InventoryExpansionAccess {
        private Inventory inventory;
        private PlayerExtraInventory extra;
        private TestPlayer() { super(null, null, null); }
        @Override public Inventory getInventory() { return inventory; }
        @Override public PlayerExtraInventory salts_inventory_update$getExtraInventory() { return extra; }
    }

    private static TestPlayer player() throws Exception {
        var player = HeadlessFixtures.uninitialized(TestPlayer.class);
        player.setId(77);
        player.inventory = HeadlessFixtures.inventory(player);
        player.extra = new PlayerExtraInventory(player);
        return player;
    }

    @Test void sameEntityIdCannotShareActivationOrDisableAnotherInventory() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var first = player();
        var second = player();
        InventoryExpansion.setGameplayEnabled(first, true);
        assertTrue(InventoryExpansion.isTopologyEnabled(first));
        assertFalse(InventoryExpansion.isTopologyEnabled(second));
        InventoryExpansion.setTopologyEnabled(second, false);
        assertTrue(InventoryExpansion.isGameplayEnabled(first));
        InventoryExpansion.copyFrom(second, first, true);
        assertFalse(InventoryExpansion.isGameplayEnabled(first));
        assertTrue(InventoryExpansion.isGameplayEnabled(second));
        InventoryExpansion.setTopologyEnabled(second, false);
        assertFalse(InventoryExpansion.isGameplayEnabled(second));
    }
}
