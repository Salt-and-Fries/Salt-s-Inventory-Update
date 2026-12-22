package com.salts_inventory_update.compat.sophisticated;

import java.util.List;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.equine.Llama;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Preserve the publisher's actual saddle inventory and vanilla equipment callbacks. */
public final class MovingSaddleSlot extends Slot {
    private final AbstractChestedHorse horse;
    private final Slot original;

    public static List<Slot> repair(AbstractChestedHorse horse, List<Slot> slots) {
        // The native factory returns the body slot first when it is usable. Match its
        // equipment predicates rather than relying on the sprite chosen for an empty slot.
        if (slots.size() != 1 || horse.canUseSlot(EquipmentSlot.BODY)
                && (horse.is(EntityTypeTags.CAN_WEAR_HORSE_ARMOR) || horse instanceof Llama)
                || !canEquipSaddle(horse)) return slots;
        return List.of(new MovingSaddleSlot(horse, slots.getFirst()));
    }

    private static boolean canEquipSaddle(AbstractChestedHorse horse) {
        return horse.canUseSlot(EquipmentSlot.SADDLE) && horse.is(EntityTypeTags.CAN_EQUIP_SADDLE);
    }

    private MovingSaddleSlot(AbstractChestedHorse horse, Slot original) {
        super(original.container, original.getContainerSlot(), original.x, original.y);
        this.horse = horse;
        this.original = original;
    }

    @Override public boolean mayPlace(ItemStack stack) {
        // The broken upstream slot casts itself to AbstractChestedHorse at the final check.
        return stack.is(Items.SADDLE) && !hasItem() && canEquipSaddle(horse);
    }

    @Override public void setByPlayer(ItemStack stack, ItemStack previous) { original.setByPlayer(stack, previous); }
    @Override public int getMaxStackSize() { return original.getMaxStackSize(); }
    @Override public boolean isActive() { return original.isActive(); }
    @Override public boolean mayPickup(Player player) { return original.mayPickup(player); }
    @Override public Identifier getNoItemIcon() { return original.getNoItemIcon(); }
}
