package com.salts_inventory_update.compat.sophisticated;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Preserve the publisher's actual saddle inventory and vanilla equipment callbacks. */
public final class MovingSaddleSlot extends Slot {
    private static final Identifier ICON = Identifier.withDefaultNamespace("saddle");
    private final AbstractChestedHorse horse;
    private final Slot original;

    public static List<Slot> repair(Object owner, List<Slot> slots) {
        if (!(owner instanceof AbstractChestedHorse horse) || slots.size() != 1
                || !ICON.equals(slots.get(0).getNoItemIcon())) return slots;
        return List.of(new MovingSaddleSlot(horse, slots.get(0)));
    }

    private MovingSaddleSlot(AbstractChestedHorse horse, Slot original) {
        super(original.container, original.getContainerSlot(), original.x, original.y);
        this.horse = horse;
        this.original = original;
    }

    @Override public boolean mayPlace(ItemStack stack) {
        // The broken upstream slot casts itself to AbstractChestedHorse at the final check.
        return stack.is(Items.SADDLE) && !hasItem() && horse.canUseSlot(EquipmentSlot.SADDLE)
                && horse.is(EntityTypeTags.CAN_EQUIP_SADDLE);
    }

    @Override public void setByPlayer(ItemStack stack, ItemStack previous) { original.setByPlayer(stack, previous); }
    @Override public int getMaxStackSize() { return original.getMaxStackSize(); }
    @Override public boolean isActive() { return original.isActive(); }
    @Override public boolean mayPickup(Player player) { return original.mayPickup(player); }
    @Override public Identifier getNoItemIcon() { return ICON; }
}
