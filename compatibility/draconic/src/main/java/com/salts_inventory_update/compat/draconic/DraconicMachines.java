package com.salts_inventory_update.compat.draconic;

import codechicken.lib.data.MCDataByteBuf;
import com.brandon3055.brandonscore.lib.IRSSwitchable;
import com.brandon3055.brandonscore.lib.datamanager.IManagedData;
import com.brandon3055.brandonscore.lib.datamanager.ManagedBool;
import com.brandon3055.brandonscore.lib.datamanager.ManagedEnum;
import com.brandon3055.draconicevolution.inventory.DETileMenu;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.brandon3055.draconicevolution.inventory.FlowGateMenu;
import com.brandon3055.draconicevolution.inventory.GeneratorMenu;
import com.brandon3055.draconicevolution.inventory.TransfuserMenu;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityNeoForge;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Keep the original block menus and native sync. Only the controls present on
 * each hosted panel can send an action to its corresponding live session. */
public final class DraconicMachines implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String MOD = "draconicevolution";
    static final String FLOW_GATE = MOD + ":flow_gate";
    static final String GENERATOR = MOD + ":generator";
    static final String TRANSFUSER = MOD + ":energy_transfuser";
    static final String DISENCHANTER = MOD + ":disenchanter";
    static final ResourceLocation FLOW = ResourceLocation.parse("salts_inventory_compat:draconic/flow");
    static final ResourceLocation CONTROL = ResourceLocation.parse("salts_inventory_compat:draconic/control");
    static final ResourceLocation EXTRACT = ResourceLocation.parse("salts_inventory_compat:draconic/extract");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private DraconicMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    static void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            bind(FLOW_GATE);
            bind(GENERATOR);
            bind(TRANSFUSER);
            bind(DISENCHANTER);
        });
    }

    private static void bind(String key) {
        var type = NativeMenuSupport.type(key);
        if (type == null || !BOUND.add(type)) return;
        SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS.bind(type);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, new DraconicMachines());
        if (key.equals(DISENCHANTER)) DesktopServerApi.registerNativePayload(type, EXTRACT, DraconicMachines::extract);
        else if (key.equals(FLOW_GATE)) DesktopServerApi.registerNativePayload(type, FLOW, DraconicMachines::flow);
        else DesktopServerApi.registerNativePayload(type, CONTROL, DraconicMachines::control);
    }

    private static boolean supported(AbstractContainerMenu menu) {
        return menu instanceof FlowGateMenu || menu instanceof GeneratorMenu || menu instanceof TransfuserMenu || menu instanceof DisenchanterMenu;
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return supported(menu);
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    public static boolean viewing(Player player, Object tile) {
        return player instanceof ServerPlayer server && !server.hasDisconnected()
                && DesktopSessions.hasOpenSessionMatching(player, menu -> supported(menu)
                        && menu instanceof DETileMenu<?> machine && machine.player == player
                        && machine.tile == tile && machine.tile.getLevel() == player.level() && menu.stillValid(player));
    }

    private static boolean active(DesktopServerPayloadContext<AbstractContainerMenu> context, DETileMenu<?> menu) {
        var player = context.player();
        return context.visible() && player == menu.player && !player.isSpectator()
                && player.level() == menu.tile.getLevel() && menu.stillValid(player);
    }

    static boolean allowed(DETileMenu<?> menu, IManagedData field) {
        if (field == null || !field.flags().allowClientControl) return false;
        if (menu.tile instanceof IRSSwitchable && field == menu.tile.getDataManager().getDataByName("rs_mode")) return true;
        if (menu instanceof GeneratorMenu generator) return field == generator.tile.mode;
        if (menu instanceof TransfuserMenu charger) {
            if (field == charger.tile.balancedMode) return true;
            for (var port : charger.tile.ioModes) if (field == port) return true;
        }
        return false;
    }

    private static void control(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        byte[] data = context.data();
        if (data.length != 2 || !(context.menu() instanceof DETileMenu<?> menu) || !active(context, menu)) return;
        var field = menu.tile.getDataManager().getDataByIndex(Byte.toUnsignedInt(data[0]));
        if (!allowed(menu, field)) return;
        int value = Byte.toUnsignedInt(data[1]);
        if (field instanceof ManagedEnum<?> mode) {
            if (!setMode(mode, value)) return;
        } else if (field instanceof ManagedBool flag && value <= 1) {
            flag.set(value != 0);
        } else return;
        context.broadcastChanges();
    }

    private static <E extends Enum<E>> boolean setMode(ManagedEnum<E> mode, int value) {
        E[] values = mode.get().getDeclaringClass().getEnumConstants();
        if (value >= values.length) return false;
        mode.set(values[value]);
        mode.validate();
        return true;
    }

    private static void flow(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof FlowGateMenu menu) || !active(context, menu)) return;
        byte[] data = context.data();
        if (data.length != 1 + Long.BYTES) return;
        int signal = Byte.toUnsignedInt(data[0]);
        long limit = ByteBuffer.wrap(data).getLong(1);
        if (signal > 1 || limit < 0) return;
        // The publisher owns the CC override and upper bound on throughput.
        var buffer = Unpooled.buffer();
        try {
            var request = new MCDataByteBuf(buffer, context.player().registryAccess());
            request.writeString(Long.toString(limit));
            menu.tile.receivePacketFromClient(request, context.player(), signal);
            context.broadcastChanges();
        } finally {
            buffer.release();
        }
    }

    private static void extract(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof DisenchanterMenu menu) || !active(context, menu)) return;
        byte[] data = context.data();
        if (data.length == 0 || data.length > 256) return;
        var selected = ResourceLocation.tryParse(new String(data, StandardCharsets.UTF_8));
        var stack = menu.tile.itemHandler.getStackInSlot(0);
        var choices = stack.get(DataComponents.ENCHANTMENTS);
        if (selected == null || choices == null || choices.keySet().stream().noneMatch(entry ->
                entry.unwrapKey().map(key -> key.location().equals(selected)).orElse(false))) return;
        // Let the original handler validate XP, consume the book and build the output.
        var buffer = Unpooled.buffer();
        try {
            var request = new MCDataByteBuf(buffer, context.player().registryAccess());
            request.writeResourceLocation(selected);
            menu.tile.receivePacketFromClient(request, context.player(), 1);
            context.broadcastChanges();
        } finally {
            buffer.release();
        }
    }
}
