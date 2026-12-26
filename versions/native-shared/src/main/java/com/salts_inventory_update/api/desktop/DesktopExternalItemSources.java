package com.salts_inventory_update.api.desktop;

import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;
import com.salts_inventory_update.internal.desktop.AutomaticContainerSources;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Protects sources outside the player's vanilla inventory, such as accessory slots. */
public final class DesktopExternalItemSources {
    private DesktopExternalItemSources() {}

    /**
     * Registers a fallback for menus without a vanilla {@link DesktopItemSources.Source}.
     * Called on both sides. The integration owns the slot guard and its identity check.
     */
    public static void register(MenuType<?> type, Resolver resolver) {
        DesktopItemSourceLocks.registerExternal(type, resolver);
    }

    /**
     * Bind the next synchronous desktop menu to an already reserved equipment slot. Use this when
     * the menu type is shared with vanilla and only its opener knows the slot. The key must be
     * stable and unique for this player. The getter returns the live stack, never a copy.
     * Ownership of the lease transfers here, including when no desktop menu opens. Install any
     * returned replacement stack in that same slot, just as for {@link DesktopMenuBindings#openFromItem}.
     */
    public static <T> T open(ServerPlayer owner, String key, Supplier<ItemStack> current, Lease lease, Supplier<T> opener) {
        return AutomaticContainerSources.openEquipped(owner, key, current, lease, opener);
    }

    @FunctionalInterface
    public interface Resolver {
        /** Return null for other sources. Throw on acquisition failure to abort opening. */
        @Nullable Lease acquire(Player player, AbstractContainerMenu menu);
    }

    public interface Lease extends AutoCloseable {
        /** The server checks this before allowing further use. Must be side-effect free. */
        boolean isValid();

        /** Release this acquisition only. A replacement may already protect the same slot. */
        @Override void close();
    }
}
