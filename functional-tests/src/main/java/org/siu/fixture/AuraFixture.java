package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Fill a named Ender Crate through its real block, then visit that channel via a paid Ocular use. */
public final class AuraFixture {
    public static final String CRATE = "naturesaura:ender_crate";
    public static final String EYE = "naturesaura:ender_access";
    public static final String CACHE = "naturesaura:aura_cache";
    public static final String BOOK = "naturesaura:book";
    public static final String GUIDE = "vazkii.patchouli.client.book.gui.GuiBookLanding";
    private static final String CHANNEL = "Starlight";

    private AuraFixture() {}

    public static void name(ServerPlayer player, ServerLevel level, BlockPos pos) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 3));
        player.inventoryMenu.broadcastFullState();
        var tile = level.getBlockEntity(pos);
        try {
            tile.getClass().getField("name").set(tile, CHANNEL);
            tile.setChanged();
            var state = level.getBlockState(pos);
            level.sendBlockUpdated(pos, state, state, 3);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot name Ender Crate", error);
        }
    }

    /** The crate knows its data component (or Forge NBT). Start with an empty cache. */
    public static void eye(ServerPlayer player, ServerLevel level, BlockPos pos, Item eye, Item cache) {
        var tile = level.getBlockEntity(pos);
        try {
            var stack = new ItemStack(eye);
            tile.getClass().getMethod("modifyDrop", ItemStack.class).invoke(tile, stack);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.getInventory().setItem(1, new ItemStack(cache));
            player.getInventory().setItem(12, stack.copy());
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare named Ender Ocular", error);
        }
    }

    public static boolean power(ServerPlayer player, Item cache, String version) {
        if (player.containerMenu != player.inventoryMenu || !charge(player, cache, version, false)) return false;
        try {
            var samples = (List<?>) cache.getClass().getMethod("getCreativeTabItems").invoke(cache);
            player.getInventory().setItem(1, ((ItemStack) samples.get(1)).copy());
            player.inventoryMenu.broadcastFullState();
            return true;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot power the Aura Cache", error);
        }
    }

    /** The Ocular charges exactly 10,000 Aura on the server for a successful use. */
    public static boolean charge(ServerPlayer player, Item cache, String version, boolean paid) {
        var actual = player.getInventory().getItem(1);
        if (!actual.is(cache) || !ItemStack.matches(player.getMainHandItem(), player.getInventory().getItem(12)))
            return false;
        try {
            boolean forge = version.equals("1.20.1");
            var field = Class.forName("de.ellpeck.naturesaura.api.NaturesAuraAPI")
                    .getField(forge ? "CAP_AURA_CONTAINER" : "AURA_CONTAINER_ITEM_CAPABILITY");
            var cap = ItemStack.class.getMethod("getCapability", field.getType()).invoke(actual, field.get(null));
            if (forge) cap = cap.getClass().getMethod("resolve").invoke(cap);
            var container = forge ? ((java.util.Optional<?>) cap).orElseThrow() : cap;
            var type = Class.forName("de.ellpeck.naturesaura.api.aura.container.IAuraContainer");
            int current = (int) type.getMethod("getStoredAura").invoke(container);
            int capacity = (int) type.getMethod("getMaxAura").invoke(container);
            return capacity > 10_000 && current == (paid ? capacity - 10_000 : 0);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot compare aura levels", error);
        }
    }

    public static boolean three(ItemStack stack) {
        return stack.is(Items.EMERALD) && stack.getCount() == 3;
    }

    public static boolean stock(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu, boolean deposited) {
        if (menu.slots.size() != 63) return false;
        for (int i = 1; i < 27; i++) if (menu.getSlot(i).hasItem()) return false;
        var source = player.getInventory().getItem(9);
        var target = menu.getSlot(0).getItem();
        return player.getInventory().countItem(Items.EMERALD) == (deposited ? 0 : 3)
                && (deposited ? three(target) && source.isEmpty() : three(source) && target.isEmpty())
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    public static void book(ServerPlayer player, String version) {
        player.setItemInHand(InteractionHand.MAIN_HAND, PatchouliFixture.stack(version, "naturesaura", "book"));
        player.inventoryMenu.broadcastFullState();
    }
}
