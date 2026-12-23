package com.salts_inventory_update.compat.modular.mixin;

import me.desht.modularrouters.network.RouterSettingsMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "me.desht.modularrouters.network.RouterSettingsMessage", remap = false)
public interface RouterSettingsReader {
    @Invoker("<init>")
    static RouterSettingsMessage siu$decode(FriendlyByteBuf input) {
        throw new AssertionError();
    }

    @Accessor("pos") BlockPos siu$position();
}
