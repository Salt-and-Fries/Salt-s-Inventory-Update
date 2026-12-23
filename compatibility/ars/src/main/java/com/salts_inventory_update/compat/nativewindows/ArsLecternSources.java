package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources.Lease;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.OptionalInt;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jspecify.annotations.Nullable;

/** The provider is the network's main lectern. Only direct users must be near
 * that block. Other openings belong to the clicked satellite or the exact index
 * the server resolved, even when the network lives in a different dimension. */
public final class ArsLecternSources {
    private record Access(ServerPlayer owner, ItemStack index, @Nullable BlockEntity clicked) {}
    private static final ThreadLocal<Access> OPENING = new ThreadLocal<>();
    private static volatile BiFunction<Player, ItemStack, Lease> equipped;

    private ArsLecternSources() {}

    public static void equipment(BiFunction<Player, ItemStack, Lease> resolve) {
        equipped = resolve;
    }

    public static InteractionResult index(Player player, ItemStack stack, Supplier<InteractionResult> open) {
        if (!(player instanceof ServerPlayer server) || stack.isEmpty()) return open.get();
        return DesktopMenuBindings.openFromItem(server, stack, InteractionResult.FAIL,
                () -> during(new Access(server, stack, null), open));
    }

    public static OptionalInt open(BlockEntity clicked, Player player, MenuProvider main, Supplier<OptionalInt> original) {
        if (!(player instanceof ServerPlayer server) || !DesktopSessions.shouldCapture(server)) return original.get();
        Access outer = OPENING.get();
        ItemStack index = outer != null && outer.owner == server && outer.clicked == null ? outer.index : ItemStack.EMPTY;
        if (index.isEmpty() && main == clicked) return original.get();

        // A BlockEntity provider would record the main block's coordinates in
        // the player's dimension. Delegate the menu without that false identity.
        var provider = new SimpleMenuProvider(main::createMenu, main.getDisplayName());
        var captured = during(new Access(server, index, clicked),
                () -> DesktopSessions.openMenuSession(server, provider, null));
        return captured != null ? captured : original.get();
    }

    private static <T> T during(Access access, Supplier<T> action) {
        Access previous = OPENING.get();
        OPENING.set(access);
        try {
            return action.get();
        } finally {
            if (previous == null) OPENING.remove();
            else OPENING.set(previous);
        }
    }

    static @Nullable Lease acquire(Player player, AbstractContainerMenu menu) {
        Access access = OPENING.get();
        if (access == null || access.owner != player || access.clicked == null) return null;
        if (!menu.getClass().getName().equals(ArsLectern.MENU)
                || !(ArsLectern.member(menu, "te") instanceof BlockEntity main)) {
            throw new IllegalStateException("Missing main lectern for a linked opening");
        }
        boolean remote = !access.index.isEmpty();
        Lease gear = null;
        if (remote && DesktopMenuBindings.itemSourceSlot(menu) < 0) {
            var resolver = equipped;
            if (resolver == null) throw new IllegalStateException("No equipped index provider");
            gear = resolver.apply(player, access.index);
        }
        return new Link(access.owner, access.clicked, main, remote, gear);
    }

    private record Link(ServerPlayer owner, BlockEntity clicked, BlockEntity main, boolean remote,
                        @Nullable Lease gear) implements Lease {
        @Override public boolean isValid() {
            return (gear == null || gear.isValid())
                    && ArsLectern.live(owner, clicked)
                    && (remote || (clicked.getLevel() == owner.level() && Container.stillValidBlockEntity(clicked, owner)))
                    && (clicked == main || (ArsLectern.live(owner, main)
                            && ForeignMenuAccess.invoke(clicked, "getMainLectern") == main));
        }

        @Override public void close() {
            if (gear != null) gear.close();
        }
    }
}
