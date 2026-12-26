package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.McJtyMenus;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;

/** Route the loader's own provider and opening data through the editor's
 * original session. A late or duplicate return cannot open a new window. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.modules.builder.network.PacketOpenBuilderGui", remap = false)
abstract class McJtyCardReturnMixin {
    @Shadow @Final private BlockPos pos;

    @Group(name = "siuCardReturn", min = 1, max = 1)
    @WrapOperation(method = "lambda$handle$0", at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/network/NetworkHooks;openScreen(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/MenuProvider;Lnet/minecraft/core/BlockPos;)V"),
            remap = false, require = 0)
    private void siu$forge(ServerPlayer player, MenuProvider provider, BlockPos origin, Operation<Void> open) {
        siu$resume(player, () -> open.call(player, provider, origin));
    }

    @Group(name = "siuCardReturn", min = 1, max = 1)
    @WrapOperation(method = "lambda$handle$0", at = @At(value = "INVOKE",
            target = "Lmcjty/lib/container/MenuTools;open(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/MenuProvider;Ljava/util/function/Consumer;)V"),
            remap = false, require = 0)
    private void siu$fabric(Player player, MenuProvider provider, Consumer<?> writer, Operation<Void> open) {
        siu$resume(player, () -> open.call(player, provider, writer));
    }

    @Group(name = "siuCardReturn", min = 1, max = 1)
    @WrapOperation(method = {"lambda$handle$0", "lambda$handle$1"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;openMenu(Lnet/minecraft/world/MenuProvider;Ljava/util/function/Consumer;)Ljava/util/OptionalInt;"),
            remap = false, require = 0)
    private OptionalInt siu$neo(Player player, MenuProvider provider, Consumer<?> writer, Operation<OptionalInt> open) {
        OptionalInt[] result = {OptionalInt.empty()};
        siu$resume(player, () -> result[0] = open.call(player, provider, writer));
        return result[0];
    }

    private void siu$resume(Player player, Runnable open) {
        if (player instanceof ServerPlayer server && DesktopSessions.shouldCapture(server))
            McJtyMenus.shapeStep(server, pos, McJtyMenus.ShapeStep.RETURN, open);
        else open.run();
    }
}

