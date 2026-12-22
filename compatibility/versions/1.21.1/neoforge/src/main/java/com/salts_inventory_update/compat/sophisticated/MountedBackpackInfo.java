package com.salts_inventory_update.compat.sophisticated;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Only resolved when a mounted backpack sends its contraption-specific client profile. */
public final class MountedBackpackInfo {
    public static final String CHANNEL = "sophisticatedbackpackscreateintegration:mounted_backpack_client_info";
    private static final String TYPE =
            "net.p3pp3rf1y.sophisticatedbackpackscreateintegration.backpack.MountedBackpackClientInfoPayload";

    private MountedBackpackInfo() {}

    @SuppressWarnings("unchecked")
    public static StreamCodec<ByteBuf, CustomPacketPayload> codec() {
        try {
            return (StreamCodec<ByteBuf, CustomPacketPayload>) Class.forName(TYPE).getField("STREAM_CODEC").get(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot find mounted backpack profile codec", failure);
        }
    }

    public static void apply(Player player, AbstractContainerMenu menu, CustomPacketPayload payload) {
        if (!MountedBackpack.MAIN.matches(menu)) return;
        AbstractContainerMenu previous = player.containerMenu;
        player.containerMenu = menu;
        try {
            // The publisher checks both the contraption and the local block before updating the wrapper.
            var type = Class.forName(TYPE);
            type.getMethod("handlePayload", type, IPayloadContext.class)
                    .invoke(null, payload, SophisticatedCoreCompat.officialPayloadContext(player));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot apply mounted backpack profile", failure);
        } finally {
            player.containerMenu = previous;
        }
    }
}
