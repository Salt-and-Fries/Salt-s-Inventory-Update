package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsUpdates.allow;
import static com.salts_inventory_update.compat.cyclops.CyclopsWire.route;

import com.salts_inventory_update.compat.cyclops.mixin.TerminalRequest;
import java.util.Arrays;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integratedterminals.core.terminalstorage.crafting.HandlerWrappedTerminalCraftingOption;
import org.cyclops.integratedterminals.network.packet.CancelCraftingJobPacket;
import org.cyclops.integratedterminals.network.packet.OpenCraftingJobsGuiPacket;
import org.cyclops.integratedterminals.network.packet.OpenCraftingJobsPlanGuiPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageChangeGuiState;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientChangeEventPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientCraftingOptionDataPacketAbstract;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientCraftingOptionsPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemOpenPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemStackCraftingGridBalance;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemStackCraftingGridClear;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemStackCraftingGridSetAutoRefill;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemStackCraftingGridSetResult;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientItemStackCraftingGridShiftClickOutput;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientMaxQuantityPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientOpenCraftingJobAmountGuiPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientOpenCraftingPlanGuiPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientPartOpenPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientSlotClickPacket;
import org.cyclops.integratedterminals.network.packet.TerminalStorageIngredientUpdateActiveStorageIngredientPacket;

public final class TerminalWire {
    private TerminalWire() {}

    static void storage(MenuType<AbstractContainerMenu> type) {
        select(type);
        route(type, ValueNotifyPacket::new, TerminalControls::value);
        route(type, () -> new TerminalStorageIngredientSlotClickPacket<>(),
                TerminalControls::click);
        route(type, TerminalStorageChangeGuiState::new);
        route(type, TerminalStorageIngredientItemStackCraftingGridBalance::new);
        route(type, TerminalStorageIngredientItemStackCraftingGridClear::new);
        route(type, TerminalStorageIngredientItemStackCraftingGridSetAutoRefill::new);
        route(type, TerminalStorageIngredientItemStackCraftingGridShiftClickOutput::new);
        allow(type, TerminalStorageIngredientChangeEventPacket::new);
        allow(type, TerminalStorageIngredientMaxQuantityPacket::new);
        allow(type, TerminalStorageIngredientCraftingOptionsPacket::new);
        allow(type, TerminalStorageIngredientItemStackCraftingGridSetResult::new);
        allow(type, () -> new TerminalStorageIngredientUpdateActiveStorageIngredientPacket<>());
    }

    static void select(MenuType<AbstractContainerMenu> type) {
        amount(type);
        plan(type);
    }

    static void register(MenuType<AbstractContainerMenu> type, boolean preview, boolean portable) {
        if (preview) amount(type);
        else plan(type);
        if (portable) {
            route(type, TerminalStorageIngredientItemOpenPacket::new,
                    (menu, packet) -> TerminalPlanner.backToItem(menu, matches(packet)));
        } else {
            route(type, TerminalStorageIngredientPartOpenPacket::new,
                    (menu, packet) -> TerminalPlanner.backToPart(menu, matches(packet)));
        }
    }

    private static void amount(MenuType<AbstractContainerMenu> type) {
        route(type, () -> new TerminalStorageIngredientOpenCraftingJobAmountGuiPacket<>(), TerminalWire::request);
    }

    private static void plan(MenuType<AbstractContainerMenu> type) {
        route(type, () -> new TerminalStorageIngredientOpenCraftingPlanGuiPacket<>(), TerminalWire::request);
    }

    private static boolean request(AbstractContainerMenu menu,
            TerminalStorageIngredientCraftingOptionDataPacketAbstract<?, ?, ?> packet) {
        return TerminalPlanner.request(menu, (TerminalRequest) packet, packet.getIngredientComponent(),
                packet.getAmount(), packet.getChannel(), packet.getTabName());
    }

    public static CompoundTag option(ServerPlayer owner, HandlerWrappedTerminalCraftingOption<?> option) {
        return HandlerWrappedTerminalCraftingOption.serialize(option);
    }

    static CompoundTag option(AbstractContainerMenu menu, HandlerWrappedTerminalCraftingOption<?> option) {
        return HandlerWrappedTerminalCraftingOption.serialize(option);
    }

    static void jobs(MenuType<AbstractContainerMenu> type, boolean detail) {
        if (detail) {
            route(type, OpenCraftingJobsGuiPacket::new,
                    (menu, packet) -> TerminalJobs.overview(menu, matches(packet)));
            route(type, CancelCraftingJobPacket::new,
                    (menu, packet) -> TerminalJobs.cancel(menu, matches(packet)));
        } else {
            route(type, OpenCraftingJobsPlanGuiPacket::new,
                    (menu, packet) -> TerminalJobs.detail(menu, matches(packet)));
        }
    }

    private static <P extends PacketBase> Predicate<P> matches(P actual) {
        byte[] received = CyclopsWire.encode(actual);
        return expected -> Arrays.equals(CyclopsWire.encode(expected), received);
    }
}
