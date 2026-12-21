package com.salts_inventory_update.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import com.salts_inventory_update.inventory.InventoryExpansion;
import com.salts_inventory_update.inventory.InventoryExpansionAccess;
import com.salts_inventory_update.inventory.PlayerExtraInventory;

@Mixin(Player.class)
public abstract class PlayerInventoryExpansionMixin implements InventoryExpansionAccess {
    @Unique
    private PlayerExtraInventory salts_inventory_update$extraInventory;

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void salts_inventory_update$readExpansionInventory(ValueInput input, CallbackInfo ci) {
        InventoryExpansion.load((Player) (Object) this, input);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("RETURN"))
    private void salts_inventory_update$saveExpansionInventory(ValueOutput output, CallbackInfo ci) {
        InventoryExpansion.save((Player) (Object) this, output);
    }

    @Override
    public PlayerExtraInventory salts_inventory_update$getExtraInventory() {
        if (this.salts_inventory_update$extraInventory == null) {
            this.salts_inventory_update$extraInventory = new PlayerExtraInventory((Player) (Object) this);
        }
        return this.salts_inventory_update$extraInventory;
    }
}
