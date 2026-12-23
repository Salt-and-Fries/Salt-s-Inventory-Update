package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.CompactNativeTemplate;
import me.desht.modularrouters.client.gui.filter.ModFilterScreen;
import me.desht.modularrouters.client.gui.filter.TagFilterScreen;
import me.desht.modularrouters.item.smartfilter.ModFilter;
import me.desht.modularrouters.item.smartfilter.TagFilter;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Filter replies are complete lists. A hidden editor only needs its latest reply.
 * The template belongs to one session and cannot address another open editor.
 */
abstract class FilterSync extends CompactNativeTemplate<Void> {
    private ItemStack pending = ItemStack.EMPTY;

    FilterSync() {
        super(view -> RouterClient.editor(view, false));
    }

    final void receive(DesktopWindowContext<AbstractContainerMenu, Void> context, byte[] data) {
        var player = context.minecraft().player;
        if (player == null) return;
        pending = RouterControls.readSync(player.level().registryAccess(), data);
        tick(context);
    }

    @Override public void tick(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (pending.isEmpty() || !context.visible() || !(context instanceof DesktopNativeContext<?, ?> owner)) return;
        var stack = pending;
        if (owner.runNativeAction(screen -> {
            if (screen instanceof ModFilterScreen mods && mods.getMenu() == context.model()
                    && stack.getItem() instanceof ModFilter) mods.resync(stack);
            if (screen instanceof TagFilterScreen tags && tags.getMenu() == context.model()
                    && stack.getItem() instanceof TagFilter) tags.resync(stack);
        })) pending = ItemStack.EMPTY;
    }
}
