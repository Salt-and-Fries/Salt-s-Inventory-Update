package com.salts_inventory_update.api.client.desktop;

import net.minecraft.resources.Identifier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.ContainerInput;

public interface DesktopInputContext<T, S> extends DesktopWindowContext<T, S> {
    boolean shiftDown();

    boolean ctrlDown();

    boolean altDown();

    /** Accepts an SDL mouse button ID, such as {@code InputConstants.MOUSE_BUTTON_LEFT}. */
    boolean mouseButtonDown(int button);

    boolean sendMenuButton(int buttonId);

    boolean sendRename(String name);

    /** The button follows container-menu conventions (0 for primary, 1 for secondary), not SDL IDs. */
    boolean clickSlot(int menuSlotId, int button, ContainerInput input);

    boolean quickMoveSlot(int menuSlotId);

    enum TransferTarget { STORAGE, INVENTORY, HOTBAR }

    /**
     * Send a registered storage action to the visible menu selected by the same focus rules as
     * quick move. Only player-to-storage, storage-to-player and internal player moves qualify.
     * The factory receives the destination and may return null to decline. A true result means
     * sent, with final authorization, availability and mutation left to the server.
     */
    default boolean sendTransferPayload(int menuSlotId, Identifier channel,
            java.util.function.Function<TransferTarget, byte[]> payload) { return false; }

    boolean toggleRecipeBook();

    boolean setRecipeBookSearch(String search);

    /**
     * Route a player-inventory command to the selected supported crafting
     * table, or the visible Character grid when no table is selected. The server
     * authorizes the target session and its registered handler as usual.
     * Returns false if no available crafting window can receive the action.
     */
    default boolean sendCraftingPayload(Identifier channel, byte[] data,
            java.util.function.Predicate<net.minecraft.world.inventory.AbstractContainerMenu> accepts) { return false; }

    boolean sendPayload(Identifier channel, byte[] data);



    <P> boolean sendPayload(Identifier channel, P payload, StreamCodec<? super RegistryFriendlyByteBuf, P> codec);
}
