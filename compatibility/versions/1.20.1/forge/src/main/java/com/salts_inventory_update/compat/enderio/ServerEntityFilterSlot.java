package com.salts_inventory_update.compat.enderio;

import com.enderio.api.capability.StoredEntityData;
import com.enderio.base.common.init.EIOCapabilities;
import com.enderio.base.common.menu.EntityFilterSlot;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

/** Ender IO 6 uses Minecraft.getInstance().level for egg previews even on a server. */
public final class ServerEntityFilterSlot extends EntityFilterSlot {
    private final ServerPlayer owner;

    public ServerEntityFilterSlot(Consumer<StoredEntityData> setter, int index, int x, int y, ServerPlayer owner) {
        super(setter, index, x, y);
        this.owner = owner;
    }

    @Override public Optional<StoredEntityData> getResourceFrom(ItemStack stack) {
        if (!(stack.getItem() instanceof SpawnEggItem egg) || stack.getCapability(EIOCapabilities.ENTITY_STORAGE).isPresent())
            return super.getResourceFrom(stack);
        // Create only the serialized sample. Do not add an entity to the world or consume the egg.
        var sample = egg.getType(stack.getTag()).create(owner.serverLevel());
        return sample instanceof LivingEntity living ? Optional.of(StoredEntityData.of(living)) : Optional.empty();
    }
}
