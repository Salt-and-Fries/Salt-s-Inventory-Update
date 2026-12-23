package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsMenus.route;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.cyclops.mixin.TerminalRequest;
import com.salts_inventory_update.compat.cyclops.mixin.ValueFields;
import java.util.Arrays;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.ByteTag;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.helper.ValueNotifierHelpers;
import org.cyclops.cyclopscore.inventory.ItemLocation;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integrateddynamics.api.part.PartPos;
import org.cyclops.integratedterminals.core.client.gui.CraftingOptionGuiData;
import org.cyclops.integratedterminals.core.terminalstorage.crafting.HandlerWrappedTerminalCraftingOption;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageBase;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingOptionAmountBase;
import org.cyclops.integratedterminals.inventory.container.ContainerTerminalStorageCraftingPlanBase;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientCraftingOptionDataPacketAbstract;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemOpenPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientOpenCraftingJobAmountGuiPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientOpenCraftingPlanGuiPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientPartOpenPacket;

/** A terminal can open a quantity page or shift directly to the plan. Preserve
 * the exact originating cable face or portable slot in both directions. */
final class TerminalPlanner {
    private TerminalPlanner() {}

    static void select(MenuType<AbstractContainerMenu> type) {
        amount(type);
        plan(type);
    }

    static void register(MenuType<AbstractContainerMenu> type, boolean preview, boolean portable) {
        if (preview) {
            amount(type);
            route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, TerminalPlanner::notification);
        } else plan(type);
        if (portable) {
            route(type, TerminalStorageIngredientItemOpenPacket.ID, TerminalStorageIngredientItemOpenPacket.CODEC,
                    TerminalPlanner::backToItem);
        } else {
            route(type, TerminalStorageIngredientPartOpenPacket.ID, TerminalStorageIngredientPartOpenPacket.CODEC,
                    TerminalPlanner::backToPart);
        }
    }

    private static void amount(MenuType<AbstractContainerMenu> type) {
        route(type, TerminalStorageIngredientOpenCraftingJobAmountGuiPacket.ID,
                TerminalStorageIngredientOpenCraftingJobAmountGuiPacket.CODEC, TerminalPlanner::request);
    }

    private static void plan(MenuType<AbstractContainerMenu> type) {
        route(type, TerminalStorageIngredientOpenCraftingPlanGuiPacket.ID,
                TerminalStorageIngredientOpenCraftingPlanGuiPacket.CODEC, TerminalPlanner::request);
    }

    private static boolean notification(AbstractContainerMenu menu, ValueNotifyPacket packet) {
        var fields = (ValueFields) packet;
        if (!(menu instanceof ContainerTerminalStorageCraftingPlanBase<?> plan)
                || fields.siu$valueId() != plan.getNotifyOnCompletionValueId()
                || fields.siu$value().size() != 1) return false;
        var flag = fields.siu$value().get(ValueNotifierHelpers.KEY);
        return ByteTag.valueOf(true).equals(flag) || ByteTag.valueOf(false).equals(flag);
    }

    private static boolean request(AbstractContainerMenu menu,
            TerminalStorageIngredientCraftingOptionDataPacketAbstract<?, ?, ?, ?> packet) {
        var route = (TerminalRequest) packet;
        if (packet.getAmount() < 1 || !route.siu$plan().isEmpty() || route.siu$option().isEmpty()) return false;
        var component = packet.getIngredientComponent();
        if (menu instanceof ContainerTerminalStorageBase<?> terminal) {
            return terminal.getLocation() == route.siu$location()
                    && terminal.getLocationInstance().equals(route.siu$origin())
                    && packet.getTabName().equals(terminal.getSelectedTab())
                    && packet.getChannel() == terminal.getSelectedChannel()
                    && terminal.getTabServer(packet.getTabName()) instanceof TerminalControls.IngredientTab tab
                    && component != null && component.getName().toString().equals(tab.siu$ingredient())
                    && tab.siu$offers(packet.getChannel(), route.siu$option());
        }

        // Between pages only quantity is editable. Never accept a client plan.
        var source = source(menu);
        return source != null && source.getLocation() == route.siu$location()
                && source.getLocationInstance().equals(route.siu$origin())
                && source.getComponent() == component && source.getChannel() == packet.getChannel()
                && source.getTabName().equals(packet.getTabName()) && source.getCraftingOption() != null
                && HandlerWrappedTerminalCraftingOption.serialize(
                        ((ContainerExtended) menu).getHolderLookupProvider(), source.getCraftingOption())
                        .equals(route.siu$option());
    }

    private static CraftingOptionGuiData<?, ?, ?> source(AbstractContainerMenu menu) {
        if (menu instanceof ContainerTerminalStorageCraftingOptionAmountBase<?> amount)
            return amount.getCraftingOptionGuiData();
        if (menu instanceof ContainerTerminalStorageCraftingPlanBase<?> plan)
            return plan.getCraftingOptionGuiData();
        return null;
    }

    // The return packets have no public getters. Match the publisher's encoding
    // of the server's return route including tab, channel and exact owner.
    private static boolean backToItem(AbstractContainerMenu menu, TerminalStorageIngredientItemOpenPacket actual) {
        var data = source(menu);
        if (data == null || !(data.getLocationInstance() instanceof ItemLocation item)
                || !(((ContainerExtended) menu).getHolderLookupProvider() instanceof RegistryAccess access)) return false;
        var expected = new TerminalStorageIngredientItemOpenPacket(item, data.getTabName(), data.getChannel());
        var codec = TerminalStorageIngredientItemOpenPacket.CODEC;
        return Arrays.equals(DesktopPayloadCodecs.encode(access, codec, expected),
                DesktopPayloadCodecs.encode(access, codec, actual));
    }

    private static boolean backToPart(AbstractContainerMenu menu, TerminalStorageIngredientPartOpenPacket actual) {
        var data = source(menu);
        if (data == null || !(data.getLocationInstance() instanceof PartPos part)
                || !(((ContainerExtended) menu).getHolderLookupProvider() instanceof RegistryAccess access)) return false;
        var expected = new TerminalStorageIngredientPartOpenPacket(
                part.getPos().getBlockPos(), part.getSide(), data.getTabName(), data.getChannel());
        var codec = TerminalStorageIngredientPartOpenPacket.CODEC;
        return Arrays.equals(DesktopPayloadCodecs.encode(access, codec, expected),
                DesktopPayloadCodecs.encode(access, codec, actual));
    }
}
