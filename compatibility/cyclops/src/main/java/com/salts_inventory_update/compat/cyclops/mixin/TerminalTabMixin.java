package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.cyclops.CyclopsUpdates;
import com.salts_inventory_update.compat.cyclops.NetworkChannels;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Collection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import org.cyclops.cyclopscore.network.PacketBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.cyclops.TerminalControls;
import com.salts_inventory_update.compat.cyclops.TerminalOptions;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase;
import org.cyclops.integratedterminals.core.terminalstorage.crafting.HandlerWrappedTerminalCraftingOption;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentServer", remap = false)
abstract class TerminalTabMixin implements TerminalControls.IngredientTab {
    @Shadow @Final private IngredientComponent<?, ?> ingredientComponent;
    @Shadow @Final private ServerPlayer player;
    @Shadow @Final private Int2ObjectMap<Collection<HandlerWrappedTerminalCraftingOption<?>>> craftingOptions;
    @Unique private volatile CyclopsUpdates.Viewer siu$tabOwner;

    @Override public String siu$ingredient() { return ingredientComponent.getName().toString(); }

    @Override public boolean siu$offers(int channel, CompoundTag option) {
        // Only on an explicit request. The All view merges individual channels.
        for (var entry : craftingOptions.int2ObjectEntrySet()) {
            if (channel != -1 && entry.getIntKey() != channel) continue;
            for (var known : entry.getValue())
                if (TerminalOptions.encode(player.registryAccess(), known).equals(option))
                    return true;
        }
        return false;
    }

    @Inject(method = "init", at = @At("HEAD"))
    private void siu$bindTab(CallbackInfo ci) {
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (menu instanceof ContainerTerminalStorageBase<?> terminal && terminal.getTabsServer().containsValue(this))
            siu$tabOwner = ((CyclopsUpdates.Listener) terminal).siu$viewer();
    }

    @WrapOperation(method = {"sendToClient", "sendCraftingOptionsToClient",
            "updatePendingCraftingJobOutputs", "handleStorageSlotClick"}, at = {
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/PacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V"),
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/IPacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V")
    }, require = NetworkChannels.TAB_UPDATES, allow = NetworkChannels.TAB_UPDATES)
    private void siu$tabUpdate(@Coerce Object handler, PacketBase<?> packet, ServerPlayer player, Operation<Void> send) {
        var owner = siu$tabOwner;
        if (owner == null) send.call(handler, packet, player);
        else owner.send(player, packet);
    }
}
