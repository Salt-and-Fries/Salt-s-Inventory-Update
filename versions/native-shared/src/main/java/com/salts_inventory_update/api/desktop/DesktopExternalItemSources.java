package com.salts_inventory_update.api.desktop;

import com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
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
