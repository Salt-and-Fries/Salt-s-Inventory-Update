package com.salts_inventory_update.compat.nativewindows;

import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

final class KitchenCodecs {
    private KitchenCodecs() {}

    static final ResourceLocation ENERGY = ResourceLocation.parse(OvenPower.CHANNEL);

    static final StreamCodec<RegistryFriendlyByteBuf, RequestAvailableCraftablesMessage> AVAILABLE =
            StreamCodec.of(RequestAvailableCraftablesMessage::encode, RequestAvailableCraftablesMessage::decode);
    static final StreamCodec<RegistryFriendlyByteBuf, RequestSelectionRecipesMessage> SELECT =
            StreamCodec.of(RequestSelectionRecipesMessage::encode, RequestSelectionRecipesMessage::decode);
    static final StreamCodec<RegistryFriendlyByteBuf, CraftRecipeMessage> CRAFT =
            StreamCodec.of(CraftRecipeMessage::encode, CraftRecipeMessage::decode);
    static final StreamCodec<RegistryFriendlyByteBuf, AvailableCraftablesListMessage> LIST =
            StreamCodec.of(AvailableCraftablesListMessage::encode, AvailableCraftablesListMessage::decode);
    static final StreamCodec<RegistryFriendlyByteBuf, SelectionRecipesListMessage> RECIPES =
            StreamCodec.of(SelectionRecipesListMessage::encode, SelectionRecipesListMessage::decode);
    static final StreamCodec<RegistryFriendlyByteBuf, KitchenFeedbackMessage> FEEDBACK =
            StreamCodec.of(KitchenFeedbackMessage::encode, KitchenFeedbackMessage::decode);
    static final StreamCodec<RegistryFriendlyByteBuf, ClientboundOvenResultsPacket> OVEN =
            StreamCodec.of(ClientboundOvenResultsPacket::encode, ClientboundOvenResultsPacket::decode);

    static boolean valid(CustomPacketPayload message) {
        return !(message instanceof com.salts_inventory_update.compat.nativewindows.mixin.KitchenInputs inputs)
                || inputs.siu$locked().size() <= 9;
    }
}
