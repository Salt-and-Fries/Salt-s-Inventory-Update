package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.CreateMenuHost;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Both Create providers use MenuBase.contentHolder for the actual block identity. */
@Pseudo
@Mixin(targets = {"com.simibubi.create.foundation.gui.menu.MenuBase",
        "com.zurrtum.create.foundation.gui.menu.MenuBase"}, remap = false)
public abstract class CreateHolderMixin implements CreateMenuHost {
    @Shadow public Object contentHolder;
    @Unique private Consumer<ServerPlayer> salts$request;

    @Override public Object salts$createHolder() { return contentHolder; }

    @Override public boolean salts$finishRequester(BlockPos target, Consumer<ServerPlayer> action) {
        if (!(contentHolder instanceof BlockEntity owner) || !owner.getBlockPos().equals(target)) return false;
        // The screen sends quantities before SIU closes the server menu. Create writes
        // its ghost inventory on removal, overwriting any earlier quantity changes.
        salts$request = server -> {
            if (!owner.isRemoved() && owner.getLevel() == server.level()
                    && server.level().isLoaded(target) && server.level().getBlockEntity(target) == owner)
                action.accept(server);
        };
        return true;
    }

    @Inject(method = {"removed", "method_7595", "m_6877_"}, at = @At("TAIL"), require = 1)
    private void salts$afterInventorySave(Player player, CallbackInfo ci) {
        var request = salts$request;
        salts$request = null;
        if (request != null && player instanceof ServerPlayer server) request.accept(server);
    }
}

