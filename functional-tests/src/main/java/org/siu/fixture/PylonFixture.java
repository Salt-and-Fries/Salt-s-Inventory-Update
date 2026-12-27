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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Pylons 4, 5 and 6 display the same work state, range and owner in different menu implementations. */
public record PylonFixture(String owner, String work, String range) {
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
            if (tile == null || !user.getUUID().equals(get(tile, "getOwner"))) return false;
            var access = tile.getClass().getMethod("canAccess", Player.class);
            if (!(boolean) access.invoke(tile, user) || (boolean) access.invoke(tile, guest)) return false;
            var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false);
            return guest.gameMode.useItemOn(guest, level, guest.getMainHandItem(), InteractionHand.MAIN_HAND, hit)
                    == InteractionResult.FAIL && guest.containerMenu == guest.inventoryMenu;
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
