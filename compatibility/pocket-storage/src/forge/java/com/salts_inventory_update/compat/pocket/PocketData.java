package com.salts_inventory_update.compat.pocket;

import com.flanks255.psu.gui.PSUContainer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Publisher types and data signatures for Forge 1.20.1. */
public final class PocketData {
    public static final String ROOT = "com.flanks255.psu.";
    static final boolean DROP = false;
    static final ResourceLocation CHANNEL = ResourceLocation.tryBuild("salts_inventory_compat", "pocket_storage");

    private PocketData() {}

    static boolean supports(AbstractContainerMenu menu) { return menu instanceof PSUContainer; }

    static AbstractContainerMenu create(int id, Inventory inventory, FriendlyByteBuf buf) {
        return PSUContainer.fromNetwork(id, inventory, buf);
    }

    static int size(AbstractContainerMenu menu) { return ((PSUContainer) menu).handler.getSlots(); }

    static boolean hasData(ItemStack stack) {
        return stack.hasTag();
    }

    static int revision(AbstractContainerMenu menu) {
        return ((PocketSessions.Revision) ((PSUContainer) menu).handler).siu$pocketRevision();
    }

    static CompoundTag save(AbstractContainerMenu menu, Player owner) {
        return ((PSUContainer) menu).handler.serializeNBT();
    }

    static void load(AbstractContainerMenu menu, Player owner, CompoundTag tag) {
        ((PSUContainer) menu).handler.deserializeNBT(tag);
    }

    static void apply(AbstractContainerMenu menu, PocketAction action) {
        ((PSUContainer) menu).networkSlotClick(action.index(), action.shift(), action.ctrl(), action.right());
    }
}
