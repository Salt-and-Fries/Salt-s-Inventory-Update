package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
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
public final class CompactMachineRooms implements DesktopServerWindowHandler<AbstractContainerMenu, CompactMachineRooms.Origin> {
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

    /** Only server menus accepted by SIU receive a source check. A native menu has no desktop binding. */
    public interface Hosted {
        void siu$bindRoom(Predicate<ServerPlayer> valid);
    }

    static final class Origin {
        final BlockEntity machine;
        final Predicate<ServerPlayer> valid;
        boolean back;
        Origin(BlockEntity machine, Predicate<ServerPlayer> valid) {
            this.machine = machine;
            this.valid = valid;
        }
    }

    private static String code(AbstractContainerMenu menu) {
        try {
            return (String) menu.getClass().getField("roomCode").get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Compact Machines room code", failure);
        }
    }

    private static Object read(Method method, Object owner, Object... args) {
        try {
            return method.invoke(owner, args);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Compact Machines room identity", failure);
        }
    }

    private static Origin origin(ServerPlayer player, String code) throws ReflectiveOperationException {
        var data = Class.forName("dev.compactmods.machines.api.attachment.CMDataAttachments");
        var attachment = player.getClass().getMethod("getExistingData", Supplier.class);
        var position = (Optional<?>) read(attachment, player, data.getField("OPEN_MACHINE_POS").get(null));
        var level = player.level();
        UUID owner = player.getUUID();
        if (position.orElse(null) instanceof GlobalPos pos && pos.dimension() == level.dimension()
                && level.hasChunkAt(pos.pos())) {
            var machine = level.getBlockEntity(pos.pos());
            if (machine != null && machine.getClass().getName().equals(
                    "dev.compactmods.machines.machine.block.BoundCompactMachineBlockEntity")) {
                var connected = machine.getClass().getMethod("connectedRoom");
                if (code.equals(read(connected, machine))) {
                    return new Origin(machine, p -> p.getUUID().equals(owner) && p.level() == level
                            && !machine.isRemoved() && p.canInteractWithBlock(pos.pos(), 1.0)
                            && level.hasChunkAt(pos.pos()) && level.getBlockEntity(pos.pos()) == machine
                            && code.equals(read(connected, machine)));
                }
            }
        }
        // Inside a room no exterior machine needs to stay loaded. The server's current-room
        // attachment changes on exit, including transfers to another room in the same level.
        var current = data.getField("CURRENT_ROOM_CODE").get(null);
        return new Origin(null, p -> p.getUUID().equals(owner) && p.level() == level
                && code.equals(((Optional<?>) read(attachment, p, current)).orElse(null)));
    }

    @Override public Origin createState(DesktopServerSessionContext<AbstractContainerMenu, Origin> context) {
        try {
            var source = origin(context.player(), code(context.menu()));
            ((Hosted) context.menu()).siu$bindRoom(source.valid);
            return source;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Compact Machines preview origin", failure);
        }
    }

    @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, Origin> context) {
        var source = context.state();
        var player = context.player();
        if (source == null || source.machine == null || !source.back || !context.individualClose()
                || !source.valid.test(player)) return;
        // 7.0.89's PlayerRequestedRoomUIPacket handler is empty. Reuse the
        // original block's preview request with a server-owned position.
        var pos = source.machine.getBlockPos();
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        source.machine.getBlockState().useWithoutItem(player.level(), player, hit);
    }
}
