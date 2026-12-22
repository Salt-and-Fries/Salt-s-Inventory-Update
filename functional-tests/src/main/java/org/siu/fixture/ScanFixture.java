package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared initial inventory. Read the real Thaumaturge research ledger on each side. */
public final class ScanFixture {
    public static final String TOOL = "thaumaturge:thaumometer";
    public static final int HELD = 9, CLAY = 10;
    private static final String API = "com.leclowndu93150.thaumaturge.api.";

    private ScanFixture() {}

    public static void seed(ServerPlayer player, Item tool) {
        if (tool == Items.AIR || known(player, Items.CLAY_BALL) || known(player, Items.DIRT))
            throw new IllegalStateException("Expected a Thaumometer and a new research profile");
        player.getInventory().setItem(HELD, new ItemStack(tool));
        player.getInventory().setItem(CLAY, new ItemStack(Items.CLAY_BALL, 7));
        player.inventoryMenu.broadcastChanges();
    }

    public static boolean known(Player player, Item item) {
        try {
            var key = Class.forName(API + "research.scan.ScanKeys").getMethod("item", Item.class);
            var knowledge = Class.forName(API + "capability.KnowledgeAccess").getMethod("of", Player.class)
                .invoke(null, player);
            return (boolean) Class.forName(API + "capability.IPlayerKnowledge")
                .getMethod("isResearchKnown", key.getReturnType()).invoke(knowledge, key.invoke(null, item));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the Thaumaturge research key", failure);
        }
    }
}
