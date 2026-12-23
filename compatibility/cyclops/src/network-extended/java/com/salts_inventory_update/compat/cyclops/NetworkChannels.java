package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsMenus.route;
import static com.salts_inventory_update.compat.cyclops.CyclopsUpdates.allow;

import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.nbt.ByteTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.helper.ValueNotifierHelpers;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingPlanBase;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientCraftingJobsPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientSlotClickResultPacket;

/** Extra channels shipped by the current Integrated Terminals and Crafting releases. */
public final class NetworkChannels {
    public static final int TAB_UPDATES = 6;
    static final Map<String, Consumer<MenuType<AbstractContainerMenu>>> ADDITIONAL = Map.of(
            "integratedterminals:part_terminal_storage_part", NetworkChannels::storage,
            DynamicsMenus.PORTABLE, NetworkChannels::storage,
            DynamicsMenus.PART_PLAN, NetworkChannels::plan,
            DynamicsMenus.ITEM_PLAN, NetworkChannels::plan,
            "integratedcrafting:part_interface_crafting_attuned_recipes", type ->
                    route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, AttunedRecipes::allows));

    private NetworkChannels() {}

    private static void storage(MenuType<AbstractContainerMenu> type) {
        allow(type, TerminalStorageIngredientCraftingJobsPacket.ID,
                TerminalStorageIngredientCraftingJobsPacket.CODEC);
        allow(type, TerminalStorageIngredientSlotClickResultPacket.ID,
                TerminalStorageIngredientSlotClickResultPacket.CODEC);
    }

    private static void plan(MenuType<AbstractContainerMenu> type) {
        route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, NetworkChannels::notification);
    }

    private static boolean notification(AbstractContainerMenu menu, ValueNotifyPacket packet) {
        var fields = (ValueFields) packet;
        if (!(menu instanceof ContainerTerminalStorageCraftingPlanBase<?> plan)
                || fields.siu$valueId() != plan.getNotifyOnCompletionValueId()
                || fields.siu$value().size() != 1) return false;
        var flag = fields.siu$value().get(ValueNotifierHelpers.KEY);
        return ByteTag.valueOf(true).equals(flag) || ByteTag.valueOf(false).equals(flag);
    }
}
