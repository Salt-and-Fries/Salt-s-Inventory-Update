package com.salts_inventory_update.compat.pneumatic.mixin;

import me.desht.pneumaticcraft.common.network.PacketSyncSmartChest;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.common.network.PacketSyncSmartChest", remap = false)
public interface PneumaticChestInvoker {
    @Invoker(value = "<init>", remap = false)
    static PacketSyncSmartChest siu$read(FriendlyByteBuf data) { throw new AssertionError(); }
}
