package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Only NeoForge 7 has a physical upgrade menu. The preview and guide remain full-screen. */
final class CompactMachineRooms implements DesktopServerWindowHandler<AbstractContainerMenu, CompactMachineRooms.Origin> {
    static final String MOD = "compactmachines";
    static final String MENU = MOD + ":room_upgrades";
    static final ResourceLocation BACK = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "compactmachines/preview");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            var type = NativeMenuSupport.type(MENU);
            if (type == null || !BOUND.add(type)) return;
            // Insertion assigns an instance UUID. A generic transfer would
            // correctly reject the changed target stack. Use the native slots.
            DesktopMenuBindings.register(type, menu -> menu.slots.size(), true,
                    (player, menu, data) -> MENU + "/" + code(menu), null, new DesktopMenuBindings.GesturePolicy() {
                        @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
                    });
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopServerApi.registerWindow(type, new CompactMachineRooms());
            DesktopServerApi.registerNativePayload(type, BACK, context -> {
                if (context.data().length == 0 && context.carriedStack().isEmpty()
                        && context.state() instanceof Origin source) source.back = true;
            });
        });
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    static final class Origin {
        final BlockEntity machine;
        boolean back;
        Origin(BlockEntity machine) { this.machine = machine; }
    }

    private static String code(AbstractContainerMenu menu) {
        try {
            return (String) menu.getClass().getField("roomCode").get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Compact Machines room code", failure);
        }
    }

    private static boolean matches(ServerPlayer player, BlockEntity machine, AbstractContainerMenu menu) {
        return machine != null && !machine.isRemoved() && machine.getLevel() == player.level()
                && player.canInteractWithBlock(machine.getBlockPos(), 1.0)
                && player.level().hasChunkAt(machine.getBlockPos())
                && player.level().getBlockEntity(machine.getBlockPos()) == machine
                && machine.getClass().getName().equals("dev.compactmods.machines.machine.block.BoundCompactMachineBlockEntity")
                && code(menu).equals(ForeignMenuAccess.invoke(machine, "connectedRoom"));
    }

    @Override public Origin createState(DesktopServerSessionContext<AbstractContainerMenu, Origin> context) {
        // The keybinding opens an isolated menu inside the room. Only a real
        // preview can establish an originating block in the player's dimension.
        var player = context.player();
        try {
            var key = Class.forName("dev.compactmods.machines.api.attachment.CMDataAttachments")
                    .getField("OPEN_MACHINE_POS").get(null);
            var position = (Optional<?>) player.getClass().getMethod("getExistingData", Supplier.class).invoke(player, key);
            if (!(position.orElse(null) instanceof GlobalPos pos) || pos.dimension() != player.level().dimension()
                    || !player.level().hasChunkAt(pos.pos())) return null;
            var machine = player.level().getBlockEntity(pos.pos());
            return matches(player, machine, context.menu()) ? new Origin(machine) : null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Compact Machines preview origin", failure);
        }
    }

    @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, Origin> context) {
        var source = context.state();
        var player = context.player();
        if (source == null || !source.back || !context.individualClose()
                || !matches(player, source.machine, context.menu())) return;
        // 7.0.89's PlayerRequestedRoomUIPacket handler is empty. Reuse the
        // original block's preview request with a server-owned position.
        var pos = source.machine.getBlockPos();
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        source.machine.getBlockState().useWithoutItem(player.level(), player, hit);
    }
}
