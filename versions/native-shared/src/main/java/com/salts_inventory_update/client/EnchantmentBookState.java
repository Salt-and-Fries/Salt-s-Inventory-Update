package com.salts_inventory_update.client;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;

final class EnchantmentBookState {
    private final RandomSource random = RandomSource.create();
    private ItemStack last = ItemStack.EMPTY;
    private float flip;
    private float oFlip;
    private float flipT;
    private float flipA;
    private float open;
    private float oOpen;

    void tick(EnchantmentMenu menu) {
        ItemStack itemStack = menu.getSlot(0).getItem();
        if (!ItemStack.matches(itemStack, this.last)) {
            this.last = itemStack.copy();
            do {
                this.flipT += this.random.nextInt(4) - this.random.nextInt(4);
            } while (this.flip <= this.flipT + 1.0F && this.flip >= this.flipT - 1.0F);
        }

        this.oFlip = this.flip;
        this.oOpen = this.open;
        boolean hasCosts = false;
        for (int cost : menu.costs) {
            if (cost != 0) {
                hasCosts = true;
                break;
            }
        }

        this.open += hasCosts ? 0.2F : -0.2F;
        this.open = Mth.clamp(this.open, 0.0F, 1.0F);
        float flipDelta = Mth.clamp((this.flipT - this.flip) * 0.4F, -0.2F, 0.2F);
        this.flipA += (flipDelta - this.flipA) * 0.9F;
        this.flip += this.flipA;
    }

    float open(float partialTick) {
        return Mth.lerp(partialTick, this.oOpen, this.open);
    }

    float flip(float partialTick) {
        return Mth.lerp(partialTick, this.oFlip, this.flip);
    }
}
