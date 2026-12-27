package com.salts_inventory_update.api.client.recipebrowser;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/**
 * Opt-in for browser providers that can invoke a menu's own transfer protocol.
 * Use this for network inventories and ghost patterns which are not transfers
 * between ordinary item slots. Merely opting in grants no server authority.
 */
public interface RecipeBrowserNativeTransfer extends RecipeBrowserAccess {
    /** A fast client-thread eligibility check. The provider must own a live menu. */
    boolean supportsNativeTransfer(AbstractContainerMenu menu);

    /** The provider may mark missing inputs even when a partial transfer is allowed. */
    record Feedback(int buttonColor, TransferOverlay overlay) {
        public Feedback {
            Objects.requireNonNull(overlay);
        }
    }

    /**
     * A single preview and invocation bound to the represented menu and recipe.
     * Supply the action name or error details lazily on hover. The argument
     * to transfer is the user's max-transfer request. Revalidate
     * the menu before sending through its existing authorized transport.
     */
    record Action(boolean enabled, Supplier<List<Component>> tooltip, Consumer<Boolean> transfer,
                  @Nullable Feedback feedback) {
        public Action(boolean enabled, Supplier<List<Component>> tooltip, Consumer<Boolean> transfer) {
            this(enabled, tooltip, transfer, null);
        }

        public Action {
            Objects.requireNonNull(tooltip);
            Objects.requireNonNull(transfer);
        }
    }
}
