package com.salts_inventory_update.compat.nativewindows;

import com.blakebr0.cucumber.inventory.BaseItemStackHandler;
import com.blakebr0.cucumber.inventory.slot.BaseItemStackHandlerSlot;
import com.blakebr0.mysticalautomation.container.AwakeningAltarnatorContainer;
import com.blakebr0.mysticalautomation.container.CrafterContainer;
import com.blakebr0.mysticalautomation.container.EnchanternatorContainer;
import com.blakebr0.mysticalautomation.container.InfusionAltarnatorContainer;
import com.blakebr0.mysticalautomation.container.slot.FakeSlot;
import com.blakebr0.mysticalautomation.tileentity.AwakeningAltarnatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.CrafterTileEntity;
import com.blakebr0.mysticalautomation.tileentity.EnchanternatorTileEntity;
import com.blakebr0.mysticalautomation.tileentity.InfusionAltarnatorTileEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.fml.ModList;

/** Mirror the publisher's server-side input rules against this menu's live pattern. */
final class AutomationInputs {
    private AutomationInputs() {}

    static void bind(AbstractContainerMenu menu) {
        if (!ModList.get().getModContainerById(MysticalMenus.AUTOMATION).orElseThrow().getModInfo()
                .getVersion().toString().equals("1.0.9")) return;
        // In these client constructors the input predicate captures an extra,
        // never-synchronized pattern. Keep the real input slots and only replace
        // their validator. Fuel and output rules still come from the same machine.
        int firstPattern = menu instanceof EnchanternatorContainer ? 6 : 12;
        if (!(menu.getSlot(1) instanceof BaseItemStackHandlerSlot input)
                || !(menu.getSlot(firstPattern) instanceof FakeSlot sample)
                || !(input.getItemHandler() instanceof BaseItemStackHandler inventory)
                || !(sample.getItemHandler() instanceof BaseItemStackHandler recipe)) return;
        var rules = switch (menu) {
            case AwakeningAltarnatorContainer machine -> AwakeningAltarnatorTileEntity.createInventoryHandler(recipe, null);
            case CrafterContainer machine -> CrafterTileEntity.createInventoryHandler(recipe, null);
            case EnchanternatorContainer machine -> EnchanternatorTileEntity.createInventoryHandler(recipe, null);
            case InfusionAltarnatorContainer machine -> InfusionAltarnatorTileEntity.createInventoryHandler(recipe, null);
            default -> null;
        };
        if (rules != null) inventory.setCanInsert(rules::isItemValid);
    }
}
