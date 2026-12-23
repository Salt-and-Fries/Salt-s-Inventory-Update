package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import net.minecraft.nbt.IntTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.cyclopscore.helper.ValueNotifierHelpers;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integrateddynamics.block.BlockDelayConfig;
import org.cyclops.integrateddynamics.core.inventory.container.ContainerAspectSettings;
import org.cyclops.integrateddynamics.core.inventory.container.ContainerPartOffset;
import org.cyclops.integrateddynamics.core.inventory.container.ContainerPartSettings;
import org.cyclops.integrateddynamics.inventory.container.ContainerDelay;

/** Cyclops uses the same packet for read-only notifications and writable
 * controls. Only an actual editable field may post a value back to the owner. */
final class PartValues {
    private PartValues() {}

    static boolean allows(AbstractContainerMenu menu, ValueNotifyPacket packet) {
        var fields = (ValueFields) packet;
        int id = fields.siu$valueId();
        var data = fields.siu$value();
        if (data.size() != 1) return false;
        var tag = data.get(ValueNotifierHelpers.KEY);
        if (tag == null) return false;
        if (menu instanceof ContainerAspectSettings aspect) {
            // Properties are serialized by their own registered value types.
            return aspect.getPropertyIds().containsKey(id)
                    && aspect.getValue(id) != null
                    && tag.getClass().isInstance(aspect.getValue(id).get(ValueNotifierHelpers.KEY));
        }
        if (!(tag instanceof IntTag number)) return false;
        int value = CyclopsInt.get(number);
        if (menu instanceof ContainerDelay delay) {
            if (id == delay.getLastUpdateValueId()) return value >= 0;
            return id == delay.getLastCapacityValueId() && value >= 1 && value <= BlockDelayConfig.maxHistoryCapacity;
        }
        if (menu instanceof ContainerPartOffset offset) {
            return (id == offset.getLastXValueId() || id == offset.getLastYValueId() || id == offset.getLastZValueId())
                    && Math.abs((long) value) <= offset.getMaxOffset();
        }
        if (menu instanceof ContainerPartSettings settings) {
            if (id == settings.getLastSideValueId()) return value >= -1 && value < 6;
            if (id == settings.getLastUpdateValueId()) return value >= settings.getLastMinUpdateValue();
            return id == settings.getLastChannelValueId() || id == settings.getLastPriorityValueId();
        }
        return false;
    }
}
