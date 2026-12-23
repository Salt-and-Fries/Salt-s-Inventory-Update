package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsUpdates.allow;
import static com.salts_inventory_update.compat.cyclops.CyclopsWire.route;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.cyclops.mixin.TerminalRequest;
import java.util.Arrays;
import java.util.function.Predicate;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.inventory.container.ContainerExtended;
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
        route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, TerminalControls::value);
        route(type, TerminalStorageIngredientSlotClickPacket.ID, TerminalStorageIngredientSlotClickPacket.CODEC,
                TerminalControls::click);
        route(type, TerminalStorageChangeGuiState.ID,
                TerminalStorageChangeGuiState.CODEC);
        route(type, TerminalStorageIngredientItemStackCraftingGridBalance.ID,
                TerminalStorageIngredientItemStackCraftingGridBalance.CODEC);
        route(type, TerminalStorageIngredientItemStackCraftingGridClear.ID,
                TerminalStorageIngredientItemStackCraftingGridClear.CODEC);
        route(type, TerminalStorageIngredientItemStackCraftingGridSetAutoRefill.ID,
                TerminalStorageIngredientItemStackCraftingGridSetAutoRefill.CODEC);
        route(type, TerminalStorageIngredientItemStackCraftingGridShiftClickOutput.ID,
                TerminalStorageIngredientItemStackCraftingGridShiftClickOutput.CODEC);
        allow(type, TerminalStorageIngredientChangeEventPacket.ID,
                TerminalStorageIngredientChangeEventPacket.CODEC);
        allow(type, TerminalStorageIngredientMaxQuantityPacket.ID,
                TerminalStorageIngredientMaxQuantityPacket.CODEC);
        allow(type, TerminalStorageIngredientCraftingOptionsPacket.ID,
                TerminalStorageIngredientCraftingOptionsPacket.CODEC);
        allow(type, TerminalStorageIngredientItemStackCraftingGridSetResult.ID,
                TerminalStorageIngredientItemStackCraftingGridSetResult.CODEC);
        allow(type, TerminalStorageIngredientUpdateActiveStorageIngredientPacket.ID,
                TerminalStorageIngredientUpdateActiveStorageIngredientPacket.CODEC);
    }

    static void select(MenuType<AbstractContainerMenu> type) {
        amount(type);
        plan(type);
    }

    static void register(MenuType<AbstractContainerMenu> type, boolean preview, boolean portable) {
        if (preview) amount(type);
        else plan(type);
        if (portable) {
            route(type, TerminalStorageIngredientItemOpenPacket.ID, TerminalStorageIngredientItemOpenPacket.CODEC,
                    (menu, packet) -> TerminalPlanner.backToItem(menu, matches(menu, TerminalStorageIngredientItemOpenPacket.CODEC, packet)));
        } else {
            route(type, TerminalStorageIngredientPartOpenPacket.ID, TerminalStorageIngredientPartOpenPacket.CODEC,
                    (menu, packet) -> TerminalPlanner.backToPart(menu, matches(menu, TerminalStorageIngredientPartOpenPacket.CODEC, packet)));
        }
    }

    private static void amount(MenuType<AbstractContainerMenu> type) {
        route(type, TerminalStorageIngredientOpenCraftingJobAmountGuiPacket.ID,
                TerminalStorageIngredientOpenCraftingJobAmountGuiPacket.CODEC, TerminalWire::request);
    }

    private static void plan(MenuType<AbstractContainerMenu> type) {
        route(type, TerminalStorageIngredientOpenCraftingPlanGuiPacket.ID,
                TerminalStorageIngredientOpenCraftingPlanGuiPacket.CODEC, TerminalWire::request);
    }

    private static boolean request(AbstractContainerMenu menu,
            TerminalStorageIngredientCraftingOptionDataPacketAbstract<?, ?, ?, ?> packet) {
        return TerminalPlanner.request(menu, (TerminalRequest) packet, packet.getIngredientComponent(),
                packet.getAmount(), packet.getChannel(), packet.getTabName());
    }

    public static CompoundTag option(ServerPlayer owner, HandlerWrappedTerminalCraftingOption<?> option) {
        return TerminalOptions.encode(owner.registryAccess(), option);
    }

    static CompoundTag option(AbstractContainerMenu menu, HandlerWrappedTerminalCraftingOption<?> option) {
        return TerminalOptions.encode(((ContainerExtended) menu).getHolderLookupProvider(), option);
    }

    static void jobs(MenuType<AbstractContainerMenu> type, boolean detail) {
        if (detail) {
            route(type, OpenCraftingJobsGuiPacket.ID, OpenCraftingJobsGuiPacket.CODEC,
                    (menu, packet) -> TerminalJobs.overview(menu, matches(menu, OpenCraftingJobsGuiPacket.CODEC, packet)));
            route(type, CancelCraftingJobPacket.ID, CancelCraftingJobPacket.CODEC,
                    (menu, packet) -> TerminalJobs.cancel(menu, matches(menu, CancelCraftingJobPacket.CODEC, packet)));
        } else {
            route(type, OpenCraftingJobsPlanGuiPacket.ID, OpenCraftingJobsPlanGuiPacket.CODEC,
                    (menu, packet) -> TerminalJobs.detail(menu, matches(menu, OpenCraftingJobsPlanGuiPacket.CODEC, packet)));
        }
    }

    private static <P> Predicate<P> matches(AbstractContainerMenu menu, StreamCodec<RegistryFriendlyByteBuf, P> codec,
                                            P actual) {
        if (!(menu instanceof ContainerExtended owner && owner.getHolderLookupProvider() instanceof RegistryAccess access))
            return expected -> false;
        byte[] received = DesktopPayloadCodecs.encode(access, codec, actual);
        return expected -> Arrays.equals(DesktopPayloadCodecs.encode(access, codec, expected), received);
    }
}
