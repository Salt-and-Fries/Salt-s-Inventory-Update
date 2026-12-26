package org.siu.fixture;

import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Curios 5 returns a Forge LazyOptional. The newer releases return Optional directly. */
public record CurioGear(String group, int index) {
    private static final String API = "top.theillusivec4.curios.api.";

    private Object slots(Player player) throws ReflectiveOperationException {
        Object access = Class.forName(API + "CuriosApi")
                .getMethod("getCuriosInventory", LivingEntity.class).invoke(null, player);
        var inventory = access instanceof Optional<?> direct ? direct
                : (Optional<?>) access.getClass().getMethod("resolve").invoke(access);
        var handler = (Optional<?>) Class.forName(API + "type.capability.ICuriosItemHandler")
                .getMethod("getStacksHandler", String.class).invoke(inventory.orElseThrow(), group);
        return Class.forName(API + "type.inventory.ICurioStacksHandler")
                .getMethod("getStacks").invoke(handler.orElseThrow());
    }

    private static Class<?> stackType() throws ReflectiveOperationException {
        return Class.forName(API + "type.inventory.IDynamicStackHandler");
    }

    public ItemStack equipped(Player player) {
        try {
            return (ItemStack) stackType().getMethod("getStackInSlot", int.class).invoke(slots(player), index);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Missing Curios slot " + group + "[" + index + "]", ex);
        }
    }

    /** Simulate a server-side equipment replacement outside the open menu. */
    public boolean replaceWithCopy(ServerPlayer player) {
        var before = equipped(player);
        if (before.isEmpty()) throw new IllegalStateException("Missing replacement source");
        try {
            stackType().getMethod("setStackInSlot", int.class, ItemStack.class).invoke(slots(player), index, before.copy());
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Cannot replace Curios item", ex);
        }
        var after = equipped(player);
        return after != before && ItemStack.matches(before, after);
    }

    public void exchange(ServerPlayer player) {
        try {
            var held = player.getMainHandItem();
            var existing = equipped(player);
            if (held.isEmpty() == existing.isEmpty()) throw new IllegalStateException("Expected one wearable item");
            stackType().getMethod("setStackInSlot", int.class, ItemStack.class).invoke(slots(player), index, held);
            player.setItemInHand(InteractionHand.MAIN_HAND, existing);
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Unable to exchange Curios item", ex);
        }
    }
}
