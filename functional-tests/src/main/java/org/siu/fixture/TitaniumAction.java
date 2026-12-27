package org.siu.fixture;

import java.util.function.BiConsumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** The native and desktop clients deliver the same gesture in their own coordinate systems. */
public record TitaniumAction(String name, Target target, int x, int y, boolean right, boolean capture,
                             Check check, BiConsumer<ServerPlayer, AbstractContainerMenu> setup) {
    public enum Target { PLAYER, SLOT, BUTTON, WAIT, REOPEN, SERVER, AUGMENT }

    @FunctionalInterface
    public interface Check {
        boolean matches(AbstractContainerMenu menu, Player player, ItemStack cursor) throws ReflectiveOperationException;
    }

    /** A whole bucket exchange. Native 4.0.19 rejects the simulated type change
     * and must recover through a real in-world interaction with the same block. */
    public record Fill(String tank, String bucket, int source, int after) implements Check {
        @Override public boolean matches(AbstractContainerMenu menu, Player player, ItemStack cursor)
                throws ReflectiveOperationException {
            return is(cursor, "minecraft:bucket", 1) && player.getInventory().getItem(source).isEmpty()
                    && fluid(menu, tank) == after;
        }

        public boolean rejected(AbstractContainerMenu menu, Player player) {
            try {
                return is(menu.getCarried(), bucket, 1) && player.getInventory().getItem(source).isEmpty()
                        && fluid(menu, tank) == after - 1000;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot inspect rejected " + tank + " transfer", e);
            }
        }
    }

    public TitaniumAction(String name, Target target, int x, int y, boolean right, boolean capture, Check check) {
        this(name, target, x, y, right, capture, check, null);
    }

    public boolean matches(AbstractContainerMenu menu, Player player, ItemStack cursor) {
        try {
            return check.matches(menu, player, cursor);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read Titanium machine at " + name, e);
        }
    }

    static TitaniumAction server(String name, BiConsumer<ServerPlayer, AbstractContainerMenu> setup) {
        return new TitaniumAction(name, Target.SERVER, 0, 0, false, false, (m,p,c) -> c.isEmpty(), setup);
    }

    static TitaniumAction take(String name, int playerSlot, String item, int count) {
        return new TitaniumAction(name, Target.PLAYER, playerSlot, 0, false, false,
                (m,p,c) -> p.getInventory().getItem(playerSlot).isEmpty() && is(c, item, count));
    }

    static Object provider(AbstractContainerMenu menu) throws ReflectiveOperationException {
        return menu.getClass().getMethod("getProvider").invoke(menu);
    }

    static int fluid(AbstractContainerMenu menu, String name) throws ReflectiveOperationException {
        var tile = provider(menu);
        var field = tile.getClass().getDeclaredField(name);
        field.setAccessible(true);
        var tank = field.get(tile);
        return (int) tank.getClass().getMethod("getFluidAmount").invoke(tank);
    }

    static boolean is(ItemStack stack, String id, int count) {
        return stack.getCount() == count && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    static int inventory(Player player, String id) {
        int result = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && is(stack, id, stack.getCount())) result += stack.getCount();
        }
        return result;
    }
}
