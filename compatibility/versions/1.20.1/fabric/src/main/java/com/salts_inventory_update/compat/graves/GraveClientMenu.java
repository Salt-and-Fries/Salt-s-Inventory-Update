package com.salts_inventory_update.compat.graves;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** The server retains the original SGUI handler. This is its client slot model. */
public final class GraveClientMenu extends ChestMenu {
    long real,take;
    GraveClientMenu(int id,Inventory inventory,long real,long take){
        super(UniversalGravesWindows.STORAGE,id,inventory,new SimpleContainer(45),5);
        this.real=real;this.take=take;
        for (int i = 0; i < 45; i++) {
            slots.set(i, new GraveSlot(i, slots.get(i)));
        }
    }

    private final class GraveSlot extends Slot {
        GraveSlot(int position, Slot original) {
            super(GraveClientMenu.this.getContainer(), position, original.x, original.y);
            index = position;
        }

        @Override public boolean mayPlace(ItemStack stack) { return false; }
        @Override public boolean mayPickup(Player player) {
            return index < 36 && (GraveClientMenu.this.take & (1L << index)) != 0;
        }
    }

    boolean real(int index){return index<36&&(real&(1L<<index))!=0;}
}
