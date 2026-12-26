package com.salts_inventory_update.compat.nativewindows;

import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

final class KitchenCodecs {
    private KitchenCodecs() {}

    static final Identifier ENERGY = Identifier.parse(OvenPower.CHANNEL);

    static final StreamCodec<RegistryFriendlyByteBuf, RequestAvailableCraftablesMessage> AVAILABLE =
            RequestAvailableCraftablesMessage.STREAM_CODEC;
    static final StreamCodec<RegistryFriendlyByteBuf, RequestSelectionRecipesMessage> SELECT =
            RequestSelectionRecipesMessage.STREAM_CODEC;
    static final StreamCodec<RegistryFriendlyByteBuf, CraftRecipeMessage> CRAFT =
            CraftRecipeMessage.STREAM_CODEC;
    static final StreamCodec<RegistryFriendlyByteBuf, AvailableCraftablesListMessage> LIST =
            AvailableCraftablesListMessage.STREAM_CODEC;
    static final StreamCodec<RegistryFriendlyByteBuf, SelectionRecipesListMessage> RECIPES =
            SelectionRecipesListMessage.STREAM_CODEC;
    static final StreamCodec<RegistryFriendlyByteBuf, KitchenFeedbackMessage> FEEDBACK =
            KitchenFeedbackMessage.STREAM_CODEC;
    static final StreamCodec<RegistryFriendlyByteBuf, ClientboundOvenResultsPacket> OVEN =
            ClientboundOvenResultsPacket.STREAM_CODEC;

    static boolean valid(CustomPacketPayload message) {
        if (message instanceof RequestSelectionRecipesMessage request) return request.lockedInputs().size() <= 9;
        return !(message instanceof CraftRecipeMessage craft) || craft.lockedInputs().size() <= 9;
    }
}
