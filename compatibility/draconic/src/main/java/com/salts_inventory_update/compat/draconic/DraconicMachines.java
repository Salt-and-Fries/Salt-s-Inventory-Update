package com.salts_inventory_update.compat.draconic;

import com.brandon3055.brandonscore.lib.IRSSwitchable;
import com.brandon3055.brandonscore.lib.datamanager.IManagedData;
import com.brandon3055.brandonscore.lib.datamanager.ManagedBool;
import com.brandon3055.brandonscore.lib.datamanager.ManagedByte;
import com.brandon3055.brandonscore.lib.datamanager.ManagedEnum;
import com.brandon3055.draconicevolution.inventory.DETileMenu;
import com.brandon3055.draconicevolution.inventory.DisenchanterMenu;
import com.brandon3055.draconicevolution.inventory.DraconiumChestMenu;
import com.brandon3055.draconicevolution.inventory.EnergyCoreMenu;
import com.brandon3055.draconicevolution.inventory.EntityDetectorMenu;
import com.brandon3055.draconicevolution.inventory.FlowGateMenu;
import com.brandon3055.draconicevolution.inventory.GrinderMenu;
import com.brandon3055.draconicevolution.inventory.FusionCraftingCoreMenu;
import com.brandon3055.draconicevolution.inventory.GeneratorMenu;
import com.brandon3055.draconicevolution.inventory.ReactorMenu;
import com.brandon3055.draconicevolution.inventory.TransfuserMenu;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.Unpooled;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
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
    static final String FUSION = MOD + ":fusion_crafting_core";
    static final String ENERGY = MOD + ":energy_core";
    static final String DETECTOR = MOD + ":entity_detector";
    static final String GRINDER = MOD + ":grinder";
    static final String CHEST = MOD + ":draconium_chest";
    static final String REACTOR = MOD + ":reactor";
    static final ResourceLocation REACTOR_CONTROL = DraconicVersion.channel("reactor");
    static final String GENERATOR = MOD + ":generator";
    static final String TRANSFUSER = MOD + ":energy_transfuser";
    static final String DISENCHANTER = MOD + ":disenchanter";
    static final ResourceLocation FILTER = DraconicVersion.channel("filter");
    static final ResourceLocation SIGNAL = DraconicVersion.channel("signal");
    static final ResourceLocation CRAFT = DraconicVersion.channel("craft");
    static final ResourceLocation TRANSFER = DraconicVersion.channel("transfer");
    static final ResourceLocation FLOW = DraconicVersion.channel("flow");
    static final ResourceLocation CONTROL = DraconicVersion.channel("control");
    static final ResourceLocation EXTRACT = DraconicVersion.channel("extract");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private DraconicMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    static void register() {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            bind(FLOW_GATE);
            bind(GENERATOR);
            bind(FUSION);
            bind(TRANSFUSER);
            bind(DISENCHANTER);
            bind(GRINDER);
            bind(DETECTOR);
            bind(ENERGY);
            bind(CHEST);
            bind(REACTOR);
        });
    }

    private static void bind(String key) {
        var type = NativeMenuSupport.type(key);
        if (type == null || !BOUND.add(type)) return;
        var slots = DraconicVersion.slots();
        if (key.equals(REACTOR)) DesktopMenuBindings.register(type, new ReactorControls.DerivedSlots(slots), true, null, null, slots);
        else slots.bind(type);
        DesktopMenuBindings.registerStorage(type, (menu, slot) ->
                menu instanceof DraconiumChestMenu chest && chest.chestInv.indexOf(slot) >= 0);
        DesktopServerApi.registerWindow(type, key.equals(CHEST) ? new DraconiumChest() : new DraconicMachines());
        if (key.equals(REACTOR)) {
            DesktopServerApi.registerNativePayload(type, REACTOR_CONTROL, ReactorControls::apply);
        } else if (key.equals(ENERGY) || key.equals(GRINDER) || key.equals(DETECTOR)) {
            if (!key.equals(ENERGY)) DesktopServerApi.registerNativePayload(type, FILTER, DraconicFilters::apply);
            DesktopServerApi.registerNativePayload(type, SIGNAL, DraconicMachines::signal);
            if (!key.equals(DETECTOR)) DesktopServerApi.registerNativePayload(type, CONTROL, DraconicMachines::control);
        } else if (key.equals(FUSION)) {
            DesktopServerApi.registerNativePayload(type, CRAFT, DraconicMachines::craft);
            DesktopServerApi.registerNativePayload(type, TRANSFER, DraconicMachines::transfer);
        } else if (key.equals(DISENCHANTER)) DesktopServerApi.registerNativePayload(type, EXTRACT, DraconicMachines::extract);
        else if (key.equals(FLOW_GATE)) DesktopServerApi.registerNativePayload(type, FLOW, DraconicMachines::flow);
        else DesktopServerApi.registerNativePayload(type, CONTROL, DraconicMachines::control);
    }

    private static boolean supported(AbstractContainerMenu menu) {
        return menu instanceof FlowGateMenu || menu instanceof GeneratorMenu || menu instanceof TransfuserMenu || menu instanceof DisenchanterMenu
                || menu instanceof FusionCraftingCoreMenu || menu instanceof GrinderMenu || menu instanceof EntityDetectorMenu
                || menu instanceof EnergyCoreMenu || menu instanceof DraconiumChestMenu || menu instanceof ReactorMenu;
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return supported(menu);
    }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Void> context) {
        if (context.menu() instanceof ReactorMenu menu) ReactorControls.prepare(menu);
    }

    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    public static boolean viewing(Player player, Object tile) {
        return player instanceof ServerPlayer server && !server.hasDisconnected()
                && DesktopSessions.hasOpenSessionMatching(player, menu -> supported(menu)
                        && menu instanceof DETileMenu<?> machine && machine.player == player
                        && machine.tile == tile && machine.tile.getLevel() == player.level() && menu.stillValid(player));
    }

    static boolean active(DesktopServerPayloadContext<AbstractContainerMenu> context, DETileMenu<?> menu) {
        var player = context.player();
        return context.visible() && player == menu.player && !player.isSpectator()
                && player.level() == menu.tile.getLevel() && menu.stillValid(player);
    }

    static boolean allowed(DETileMenu<?> menu, IManagedData field) {
        if (field == null || !field.flags().allowClientControl) return false;
        if (menu.tile instanceof IRSSwitchable && field == menu.tile.getDataManager().getDataByName("rs_mode")) return true;
        if (menu instanceof EnergyCoreMenu core) return EnergyCoreControls.allowed(core, field);
        if (menu instanceof DraconiumChestMenu chest)
            return field == chest.tile.colour || field == chest.tile.smeltingLogic.feedMode;
        if (menu instanceof GeneratorMenu generator) return field == generator.tile.mode;
        if (menu instanceof GrinderMenu grinder) {
            var tile = grinder.tile;
            return field == tile.aoe || field == tile.showAOE || field == tile.collectItems || field == tile.collectXP;
        }
        if (menu instanceof TransfuserMenu charger) {
            if (field == charger.tile.balancedMode) return true;
            for (var port : charger.tile.ioModes) if (field == port) return true;
        }
        return false;
    }

    private static void control(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        byte[] data = context.data();
        if (data.length < 1 || data.length > 257 || !(context.menu() instanceof DETileMenu<?> menu) || !active(context, menu)) return;
        var field = menu.tile.getDataManager().getDataByIndex(Byte.toUnsignedInt(data[0]));
        if (!allowed(menu, field)) return;
        if (menu instanceof DraconiumChestMenu chest && field == chest.tile.colour) {
            if (data.length == 5) {
                chest.tile.colour.set(ByteBuffer.wrap(data).getInt(1));
                context.broadcastChanges();
            }
            return;
        }
        if (menu instanceof EnergyCoreMenu core) {
            if (EnergyCoreControls.apply(core, field, data)) context.broadcastChanges();
            return;
        }
        if (data.length != 2) return;
        int value = Byte.toUnsignedInt(data[1]);
        if (field instanceof ManagedEnum<?> mode) {
            if (!setMode(mode, value)) return;
        } else if (field instanceof ManagedBool flag && value <= 1) {
            flag.set(value != 0);
        } else if (field instanceof ManagedByte area && menu instanceof GrinderMenu grinder
                && area == grinder.tile.aoe && value >= 1 && value <= grinder.tile.getMaxAOE()) {
            area.set(value);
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

    private static void signal(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof DETileMenu<?> menu) || !active(context, menu)) return;
        byte[] data = context.data();
        if (data.length != 2) return;
        int action = Byte.toUnsignedInt(data[0]);
        int value = Byte.toUnsignedInt(data[1]);
        // Detector actions 0..7 select step size, 8 toggles pulse mode.
        // Grinder action 1 claims all XP, one, five or ten levels.
        if (menu instanceof EnergyCoreMenu core) {
            if (value != 0 || (action != 1 && action != 2) || action == 2 && core.tile.active.get()) return;
        } else if (menu instanceof EntityDetectorMenu) {
            if (action > 8 || value > (action == 8 ? 0 : 1)) return;
        } else if (!(menu instanceof GrinderMenu) || action != 1 || value > 3) return;
        var buffer = Unpooled.buffer();
        try {
            var request = DraconicVersion.request(buffer, context.player());
            request.writeByte(value);
            menu.tile.receivePacketFromClient(request, context.player(), action);
            context.broadcastChanges();
        } finally {
            buffer.release();
        }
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
            var request = DraconicVersion.request(buffer, context.player());
            request.writeString(Long.toString(limit));
            menu.tile.receivePacketFromClient(request, context.player(), signal);
            context.broadcastChanges();
        } finally {
            buffer.release();
        }
    }

    private static void craft(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (context.data().length == 0 && context.menu() instanceof FusionCraftingCoreMenu menu && active(context, menu)) {
            menu.tile.startCraft();
            context.broadcastChanges();
        }
    }

    private static void transfer(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof FusionCraftingCoreMenu menu) || !active(context, menu)
                || menu.tile.isCrafting() || !context.carriedStack().isEmpty()) return;
        byte[] data = context.data();
        if (data.length < 2 || data.length > 257 || (data[0] != 0 && data[0] != 1)) return;
        var id = ResourceLocation.tryParse(new String(data, 1, data.length - 1, StandardCharsets.UTF_8));
        if (id == null) return;
        var recipe = DraconicVersion.recipe(context.player(), id);
        if (recipe != null && FusionTransfer.move(menu, recipe, data[0] == 1)) context.broadcastChanges();
    }

    private static void extract(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        if (!(context.menu() instanceof DisenchanterMenu menu) || !active(context, menu)) return;
        byte[] data = context.data();
        if (data.length == 0 || data.length > 256) return;
        var selected = ResourceLocation.tryParse(new String(data, StandardCharsets.UTF_8));
        if (selected == null) return;
        // Let the original handler validate XP, consume the book and build the output.
        var buffer = Unpooled.buffer();
        try {
            var request = DraconicVersion.request(buffer, context.player());
            if (!DraconicVersion.writeEnchant(menu, request, selected)) return;
            menu.tile.receivePacketFromClient(request, context.player(), 1);
            context.broadcastChanges();
        } finally {
            buffer.release();
        }
    }
}
