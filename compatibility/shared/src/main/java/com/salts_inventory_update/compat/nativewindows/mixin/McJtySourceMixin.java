package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import com.salts_inventory_update.compat.nativewindows.McJtyMenus;
import java.util.IdentityHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** GenericContainer.stillValid checks access on its cached block entity. A
 * replacement at the same position must not inherit the old window. */
@Pseudo
@Mixin(targets = "mcjty.lib.container.GenericContainer", remap = false)
abstract class McJtySourceMixin implements DesktopNativeItemSource, McJtyMenus.ShapeOwner {
    @Shadow public abstract BlockPos getPos();
    @Shadow public abstract Player getPlayer();
    @Shadow public abstract Slot getSlotByInventoryAndIndex(String owner, int index);
    @Unique private IdentityHashMap<Slot, Integer> siu$playerSlots;

    @Unique private boolean siu$editingShape;

    @Override public boolean siu$editingShape() { return siu$editingShape; }
    @Override public void siu$editingShape(boolean active) { siu$editingShape = active; }

    @Override public Inventory siu$inventory() { return getPlayer().getInventory(); }

    @Override public int siu$playerIndex(Slot slot) {
        // The lookup is linear in the upstream menu. Resolve once per menu,
        // never per rendered cell. This also covers recipe slots after the hotbar.
        if (siu$playerSlots == null) {
            var slots = new IdentityHashMap<Slot, Integer>(36);
            for (int i = 0; i < 36; i++) {
                var playerSlot = getSlotByInventoryAndIndex("player", i);
                if (playerSlot != null) slots.put(playerSlot, i);
            }
            siu$playerSlots = slots;
        }
        return siu$playerSlots.getOrDefault(slot, -1);
    }

    @Override public @Nullable BlockPos desktopSourcePosition() {
        var menu = (AbstractContainerMenu) (Object) this;
        return McJtyMenus.placed(menu.getType()) ? getPos() : null;
    }

    @Override public ItemStack desktopSourceItem(ServerPlayer owner) {
        return McJtyMenus.source(((AbstractContainerMenu) (Object) this).getType(), owner);
    }
}
