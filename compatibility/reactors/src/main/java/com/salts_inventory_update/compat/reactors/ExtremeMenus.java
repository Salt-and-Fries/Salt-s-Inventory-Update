package com.salts_inventory_update.compat.reactors;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import it.zerono.mods.extremereactors.gamecontent.CommonConstants;
import it.zerono.mods.zerocore.base.multiblock.part.AbstractMultiblockEntity;
import it.zerono.mods.zerocore.lib.item.inventory.container.ModTileContainer;
import it.zerono.mods.zerocore.lib.item.inventory.container.slot.type.SlotGeneric;
import it.zerono.mods.zerocore.lib.item.inventory.container.slot.type.SlotType;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

/** The assembled machine owns every slot and action. Never accept a block
 * position, command string or arbitrary command tag from the client. */
public final class ExtremeMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "bigreactors";
    static final String ACCESS = MOD + ":reactoraccessport";
    static final List<String> IDS = List.of(ACCESS, MOD + ":reactorchargingport", MOD + ":turbinechargingport",
            MOD + ":energizerchargingport", MOD + ":fluidizersolidinjector", MOD + ":reprocessoraccessport");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final ExtremeMenus HANDLER = new ExtremeMenus();
    static final ResourceLocation ACTION = ResourceLocation.tryParse("salts_inventory_compat:reactor/port");
    static final ResourceLocation READY = ResourceLocation.tryParse("salts_inventory_compat:reactor/ready");

    private ExtremeMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    static void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            for (var id : IDS) {
                var type = NativeMenuSupport.type(id);
                if (type == null || !BOUND.add(type)) continue;
                DesktopMenuBindings.register(type, PortSlots.INSTANCE, true, null, null, PortSlots.INSTANCE);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
                DesktopServerApi.registerWindow(type, HANDLER);
                if (id.equals(ACCESS) || id.endsWith("chargingport"))
                    DesktopServerApi.registerNativePayload(type, ACTION,
                            (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) ExtremeMenus::action);
                if (ExtremeVersion.REQUIRES_ACK)
                    DesktopServerApi.registerNativePayload(type, READY,
                            (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) ExtremeMenus::ready);
            }
        });
    }

    // ZeroCore wraps even the player's slots in a combined PlayerInvWrapper.
    // Slot.container is a shared placeholder and cannot identify their owner.
    private enum PortSlots implements DesktopMenuBindings.SlotAccess, DesktopMenuBindings.GesturePolicy {
        INSTANCE;

        @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
        @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
        @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) { return false; }
        @Override public boolean isPlayerInventorySlot(AbstractContainerMenu menu, Slot slot, Inventory inventory) {
            return physicalOwner(menu, slot) == inventory;
        }

        @Override public Object physicalOwner(AbstractContainerMenu menu, Slot slot) {
            if (!(slot instanceof SlotGeneric entry) || !(menu instanceof ModTileContainer<?> port))
                return slot.container;
            var type = entry.getTemplate().getType();
            return type == SlotType.PlayerHotbar || type == SlotType.PlayerInventory
                    ? port.getPlayer().getInventory() : entry.getItemHandler();
        }
    }

    static boolean bound(AbstractContainerMenu menu) {
        return menu instanceof ModTileContainer<?> && BOUND.contains(menu.getType());
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return bound(menu);
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    private static boolean live(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var menu = context.menu();
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !bound(menu) || !menu.stillValid(player)) return false;
        if (!(((ModTileContainer<?>) menu).getTileEntity() instanceof AbstractMultiblockEntity<?> part)
                || part.isRemoved() || part.getLevel() != player.level()
                || player.level().getBlockEntity(part.getBlockPos()) != part
                || player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(part.getBlockPos())) > 64) return false;
        return part.getMultiblockController().filter(controller -> controller.isAssembled()).isPresent();
    }

    private static void ready(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (context.data().length == 0 && live(context)) ExtremeVersion.ready((ModTileContainer<?>) context.menu());
    }

    enum Action {
        INPUT, OUTPUT, DUMP_FUEL, DUMP_WASTE, EJECT;

        String command() {
            return switch (this) {
                case INPUT -> CommonConstants.COMMAND_SET_INPUT;
                case OUTPUT -> CommonConstants.COMMAND_SET_OUTPUT;
                case DUMP_FUEL -> CommonConstants.COMMAND_DUMP_FUEL;
                case DUMP_WASTE -> CommonConstants.COMMAND_DUMP_WASTE;
                case EJECT -> it.zerono.mods.zerocore.base.CommonConstants.COMMAND_EJECT;
            };
        }

        boolean dump() { return this == DUMP_FUEL || this == DUMP_WASTE; }

        boolean offered(AbstractContainerMenu menu) {
            var id = BuiltInRegistries.MENU.getKey(menu.getType());
            return id != null && (this == EJECT ? id.getPath().endsWith("chargingport") : id.toString().equals(ACCESS));
        }
    }

    private static void action(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var data = context.data();
        if (data.length != 2 || data[0] < 0 || data[0] >= Action.values().length || data[1] < 0 || data[1] > 1
                || !live(context)) return;
        var action = Action.values()[data[0]];
        if (!action.offered(context.menu()) || !action.dump() && data[1] != 0) return;
        var options = new CompoundTag();
        if (action.dump()) options.putBoolean("void", data[1] == 1);
        ExtremeVersion.dispatch((ModTileContainer<?>) context.menu(), action.command(), options);
        context.broadcastChanges();
    }
}
