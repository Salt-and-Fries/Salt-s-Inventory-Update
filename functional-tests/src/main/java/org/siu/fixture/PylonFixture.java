package org.siu.fixture;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Pylons 4, 5 and 6 display the same work state, range and owner in different menu implementations. */
public record PylonFixture(String owner, String work, String range) {
    // HarvesterPylonContainer snapshots this field once in its opening data. The first
    // work tick depends on world time and block position, so waiting a fixed time races it.
    public static boolean missingInventory(ServerLevel level, BlockPos pos) {
        try {
            var tile = level.getBlockEntity(pos);
            var state = tile.getClass().getDeclaredField("workStatus");
            state.setAccessible(true);
            return ((Enum<?>) state.get(tile)).name().equals("MISSING_INVENTORY");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Harvester work status", error);
        }
    }

    public static boolean warning(AbstractContainerMenu menu) {
        try {
            return ((Enum<?>) get(menu, "getWorkStatus")).name().equals("MISSING_INVENTORY");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Harvester menu warning", error);
        }
    }

    public static PylonFixture read(AbstractContainerMenu menu) {
        try {
            return new PylonFixture((String) get(menu, "getOwnerName"), text(menu, "getWorkComponent"),
                    (boolean) get(menu, "shouldRenderRange") ? text(menu, "getRangeComponent") : "");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Pylons menu state", error);
        }
    }

    private static Object get(Object instance, String name) throws ReflectiveOperationException {
        return instance.getClass().getMethod(name).invoke(instance);
    }

    private static String text(Object menu, String name) throws ReflectiveOperationException {
        return ((Component) get(menu, name)).getString();
    }

    public boolean toggled(AbstractContainerMenu menu) {
        var after = read(menu);
        return owner.equals(after.owner) && !work.equals(after.work) && range.equals(after.range);
    }

    public boolean rangeChanged(AbstractContainerMenu menu) {
        var after = read(menu);
        return owner.equals(after.owner) && !work.equals(after.work) && !after.range.isEmpty() && !range.equals(after.range);
    }

    public boolean matches(ServerPlayer user, ServerLevel level, BlockPos position, AbstractContainerMenu menu) {
        var tile = level.getBlockEntity(position);
        if (tile == null || !equals(read(menu)) || owner.isBlank()) return false;
        try {
            int size = (int) get(tile, "getSelectedRange");
            return user.getUUID().equals(get(tile, "getOwner")) && owner.equals(get(tile, "getOwnerName"))
                    && work.equals((boolean) get(tile, "shouldWork") ? "On" : "Off")
                    && (range.isEmpty() || range.equals(size + "x" + size));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Pylons block state", error);
        }
    }

    /** Exercise the actual permission gate with a second server identity, outside the owner's team. */
    public static boolean denied(ServerPlayer user, ServerLevel level, BlockPos pos) {
        try {
            var guest = ServerPeer.at(level, user, new UUID(0, 518211), "PylonGuest");
            var tile = level.getBlockEntity(pos);
            if (tile == null || !user.getUUID().equals(get(tile, "getOwner")))
                throw new IllegalStateException("Pylon did not retain the placing player");
            var access = tile.getClass().getMethod("canAccess", Player.class);
            boolean ownerAccess = (boolean) access.invoke(tile, user);
            boolean visitorAccess = (boolean) access.invoke(tile, guest);
            if (!ownerAccess || visitorAccess)
                throw new IllegalStateException("Pylon permissions owner=" + ownerAccess + " visitor=" + visitorAccess);
            var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
            Object range = get(tile, "getSelectedRange");
            Object work = get(tile, "shouldWork");
            var routed = guest.gameMode.useItemOn(guest, level, guest.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
            if (routed.consumesAction() || guest.containerMenu != guest.inventoryMenu)
                throw new IllegalStateException("Guest entered Pylon through game mode, result=" + routed);
            // The game mode can replace an empty-hand rejection with PASS. Require
            // the block's own FAIL and an unchanged player menu instead.
            BlockState state = level.getBlockState(pos);
            Object result;
            try {
                result = BlockState.class.getMethod("useWithoutItem", Level.class, Player.class, BlockHitResult.class)
                        .invoke(state, level, guest, hit);
            } catch (NoSuchMethodException forge) {
                result = BlockState.class.getMethod("use", Level.class, Player.class, InteractionHand.class, BlockHitResult.class)
                        .invoke(state, level, guest, InteractionHand.MAIN_HAND, hit);
            }
            System.out.println("PYLON_ACCESS block=" + state.getBlock() + " owner=" + ownerAccess
                    + " guest=" + visitorAccess + " routed=" + routed + " blockUse=" + result);
            return result == InteractionResult.FAIL && guest.containerMenu == guest.inventoryMenu
                    && tile == level.getBlockEntity(pos) && user.getUUID().equals(get(tile, "getOwner"))
                    && range.equals(get(tile, "getSelectedRange")) && work.equals(get(tile, "shouldWork"));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot verify the second Pylons identity", error);
        }
    }

    public static boolean tool(Player user, AbstractContainerMenu menu, boolean inside) {
        return (inside ? menu.getSlot(0).getItem().is(Items.IRON_HOE) : !menu.getSlot(0).hasItem())
                && user.getInventory().countItem(Items.IRON_HOE) == (inside ? 0 : 1)
                && menu.getCarried().isEmpty() && user.inventoryMenu.getCarried().isEmpty();
    }
}
