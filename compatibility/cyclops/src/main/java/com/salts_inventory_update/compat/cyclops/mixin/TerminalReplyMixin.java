package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.cyclops.CyclopsUpdates;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** The publisher schedules some updates on the client executor. Address the
 * decoded reply itself so later callbacks cannot pick up a different terminal. */
@Pseudo
@Mixin(targets = {
        "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientChangeEventPacket",
        "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientMaxQuantityPacket",
        "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientCraftingJobsPacket",
        "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientCraftingOptionsPacket",
        "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemStackCraftingGridSetResult",
        "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientUpdateActiveStorageIngredientPacket",
        "org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientSlotClickResultPacket",
        "org.cyclops.integratedscripting.network.packet.TerminalScriptingModifiedScriptPacket",
        "org.cyclops.integratedscripting.network.packet.TerminalScriptingDeleteScriptPacket",
        "org.cyclops.integratedscripting.network.packet.TerminalScriptingSyntaxErrorPacket"
}, remap = false)
abstract class TerminalReplyMixin implements CyclopsUpdates.Reply {
    @Unique private AbstractContainerMenu siu$terminal;

    @Override public void siu$address(AbstractContainerMenu menu) { siu$terminal = menu; }

    // Storage deltas defer the menu read to lambda $1 on 1.21.11 and $0 elsewhere.
    @WrapOperation(method = {"actionClient", "lambda$actionClient$0", "lambda$actionClient$1"}, at = {
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;containerMenu:Lnet/minecraft/world/inventory/AbstractContainerMenu;"),
            @At(value = "FIELD", target = "Lnet/minecraft/world/entity/player/Player;f_36096_:Lnet/minecraft/world/inventory/AbstractContainerMenu;")},
            require = 1, allow = 2)
    private AbstractContainerMenu siu$terminalMenu(Player player, Operation<AbstractContainerMenu> read) {
        return siu$terminal == null ? read.call(player) : siu$terminal;
    }
}
