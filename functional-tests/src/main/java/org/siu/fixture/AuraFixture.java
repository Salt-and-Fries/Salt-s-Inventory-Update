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

    /** Use both native serializers. The crate knows its data component (or Forge NBT)
     * and the publisher provides a fully charged creative example of the aura cache. */
    public static void eye(ServerPlayer player, ServerLevel level, BlockPos pos, Item eye, Item cache) {
        var tile = level.getBlockEntity(pos);
        try {
            var stack = new ItemStack(eye);
            tile.getClass().getMethod("modifyDrop", ItemStack.class).invoke(tile, stack);
            var samples = (List<?>) cache.getClass().getMethod("getCreativeTabItems").invoke(cache);
            var charged = ((ItemStack) samples.get(1)).copy();
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            player.getInventory().setItem(1, charged);
            player.getInventory().setItem(12, stack.copy());
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare named Ender Ocular", error);
        }
    }

    public static boolean paid(ServerPlayer player, Item cache) {
        try {
            var samples = (List<?>) cache.getClass().getMethod("getCreativeTabItems").invoke(cache);
            var actual = player.getInventory().getItem(1);
            return actual.is(cache) && !ItemStack.matches(actual, (ItemStack) samples.get(1));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot compare aura levels", error);
        }
    }

    public static boolean three(ItemStack stack) {
        return stack.is(Items.EMERALD) && stack.getCount() == 3;
    }

    public static boolean stock(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu, boolean deposited) {
        var source = player.getInventory().getItem(9);
        var target = menu.getSlot(0).getItem();
        return menu.slots.size() == 63 && (deposited ? three(target) && source.isEmpty() : three(source) && target.isEmpty())
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    public static void book(ServerPlayer player, String version) {
        try {
            var key = Class.forName("net.minecraft.resources.ResourceLocation");
            var id = version.equals("1.20.1") ? key.getConstructor(String.class, String.class).newInstance("naturesaura", "book")
                    : key.getMethod("fromNamespaceAndPath", String.class, String.class).invoke(null, "naturesaura", "book");
            var api = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            var stack = Class.forName(api.getName() + "$IPatchouliAPI").getMethod("getBookStack", key)
                    .invoke(api.getMethod("get").invoke(null), id);
            player.setItemInHand(InteractionHand.MAIN_HAND, (ItemStack) stack);
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot prepare the Book of Natural Aura", error);
        }
    }
}
