package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** NeoForge sends the native PlayMessageType on one channel per action. */
final class ColonySamples {
    private ColonySamples() {}

    static ColonyLessons.Samples read(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var input = NativePayloads.buffer(context.data(), context.player().registryAccess());
        try {
            return ColonyLessons.Samples.read(input, input.readVarInt(),
                    () -> ItemStack.OPTIONAL_STREAM_CODEC.decode(input));
        } finally {
            input.release();
        }
    }
}
