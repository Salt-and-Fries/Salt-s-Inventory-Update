package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.commoncapabilities.api.ingredient.IngredientComponent;
import org.cyclops.cyclopscore.helper.ValueNotifierHelpers;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integratedcrafting.inventory.container.ContainerPartInterfaceCraftingSettings;

/** Only the installed crafting interface adds these properties to a part. */
final class CraftingSettings {
    private CraftingSettings() {}

    static boolean allows(AbstractContainerMenu menu, ValueNotifyPacket packet) {
        if (!(menu instanceof ContainerPartInterfaceCraftingSettings settings)) return false;
        if (PartValues.allows(menu, packet)) return true;
        var fields = (ValueFields) packet;
        var data = fields.siu$value();
        if (data.size() != 1) return false;
        var tag = data.get(ValueNotifierHelpers.KEY);
        int id = fields.siu$valueId();
        if (id == settings.getLastDisableCraftingCheckValueId() || id == settings.getLastBlockingModeValueId())
            return ByteTag.ZERO.equals(tag) || ByteTag.ONE.equals(tag);
        if (!(tag instanceof IntTag number)) return false;
        if (id == settings.getLastChannelInterfaceCraftingValueId()) return true;
        int side = CyclopsInt.get(number);
        if (side < -1 || side >= 6) return false;
        for (var component : IngredientComponent.REGISTRY)
            if (id == settings.getTargetSideOverrideValueId(component)) return true;
        return false;
    }
}
