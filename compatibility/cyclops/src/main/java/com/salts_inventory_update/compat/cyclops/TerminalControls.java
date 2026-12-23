package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.compat.cyclops.mixin.TerminalClick;
import com.salts_inventory_update.compat.cyclops.mixin.TerminalSelection;
import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.cyclops.cyclopscore.helper.ValueNotifierHelpers;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integratedterminals.api.terminalstorage.TerminalClickType;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientSlotClickPacket;

/** Reachable only for an installed storage terminal. Types and channel
 * identities come from the same publisher codecs that created the menu. */
public final class TerminalControls {
    private static final int CLICK_TYPES = TerminalClickType.values().length;

    private TerminalControls() {}

    public interface IngredientTab {
        String siu$ingredient();
        boolean siu$offers(int channel, CompoundTag option);
    }

    static boolean value(AbstractContainerMenu menu, ValueNotifyPacket packet) {
        if (!(menu instanceof ContainerTerminalStorageBase<?> terminal)) return false;
        var fields = (ValueFields) packet;
        var ids = (TerminalSelection) terminal;
        var data = fields.siu$value();
        if (data.size() != 1) return false;
        var tag = data.get(ValueNotifierHelpers.KEY);
        if (fields.siu$valueId() == ids.siu$selectedChannelValueId()) return tag instanceof IntTag;
        if (fields.siu$valueId() != ids.siu$selectedTabIndexValueId() || !(tag instanceof StringTag)) return false;
        for (String tab : terminal.getTabsServer().keySet()) if (StringTag.valueOf(tab).equals(tag)) return true;
        return false;
    }

    static boolean click(AbstractContainerMenu menu, TerminalStorageIngredientSlotClickPacket<?> packet) {
        if (!(menu instanceof ContainerTerminalStorageBase<?> terminal)) return false;
        var click = (TerminalClick) packet;
        if (click.siu$clickType() < 0 || click.siu$clickType() >= CLICK_TYPES) return false;
        int cell = click.siu$hoveredContainerSlot();
        return cell >= -1 && cell < menu.slots.size()
                && terminal.getTabServer(click.siu$tabId()) instanceof IngredientTab tab
                && tab.siu$ingredient().equals(click.siu$ingredientName());
    }
}
