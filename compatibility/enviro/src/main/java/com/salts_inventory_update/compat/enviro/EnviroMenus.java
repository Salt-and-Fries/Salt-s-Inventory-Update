package com.salts_inventory_update.compat.enviro;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.enviro.mixin.TilePacketAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import com.valoryk.envirocore.core.types.cat_list_machine.nw.SetModePacket;
import com.valoryk.envirocore.core.types.cat_list_machine.nw.SetRecipePacket;
import com.valoryk.envirocore.core.types.cat_list_machine.obj.AbstractCatListMachineTile;
import com.valoryk.envirocore.m_machines.m_assembler.net.SetStackSizePacket;
import com.valoryk.vlib.core.obj.container.config.ISidedConfigurable;
import com.valoryk.vlib.core.obj.container.config.SidedConfigPacket;
import com.valoryk.vlib.core.obj.tileentity.base.IReceivePacketFromClient;
import com.valoryk.vlib.core.obj.tileentity.base.network.BaseTilePacket;
import com.valoryk.vlib.core.ui.container.IVLTileContainer;
import com.valoryk.vlib.core.util.math.RelativeDirection;
import com.valoryk.vlib.multiblock.ui.ControllerAutoPacket;
import io.netty.buffer.Unpooled;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Route ValkyrieLib's tile-bound controls only inside the matching desktop session. */
public final class EnviroMenus implements DesktopServerWindowHandler<AbstractContainerMenu, Void> {
    static final String CORE = "envirocore";
    static final String TECH = "envirotech";
    static final String ASSEMBLER = CORE + ":assembler";
    static final String GRINDER = CORE + ":lens_grinder";
    static final String PROGRAMMER = CORE + ":memory_programmer";
    static final String MINER = TECH + ":void_miner";

    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final EnviroMenus HANDLER = new EnviroMenus();

    private EnviroMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    static void register() {
        DesktopEnvironment.registerIntegration(CORE, () -> {
            bind(ASSEMBLER);
            bind(GRINDER);
            bind(PROGRAMMER);
        });
        if (DesktopEnvironment.isModLoaded(TECH))
            DesktopEnvironment.registerIntegration(TECH, () -> bind(MINER));
    }

    private static void bind(String id) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.bindNative(type, true);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        DesktopServerApi.registerWindow(type, HANDLER);
        if (id.equals(MINER)) {
            controls(type, Control.AUTO);
        } else {
            controls(type, Control.SIDES);
            if (id.equals(ASSEMBLER)) controls(type, Control.SIZE);
            else controls(type, Control.RECIPE, Control.MODE);
        }
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof IVLTileContainer<?> container && container.getTile() instanceof IReceivePacketFromClient;
    }
    @Override public boolean usesNativeOpening() { return true; }
    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    // 3.2.1 Forge uses a discriminator on each mod's main channel. 3.2.2
    // NeoForge uses a distinct typed channel for each lowercase class name.
    public static Control control(AbstractContainerMenu menu, BaseTilePacket packet) {
        if (menu == null || menu.getType() == null) return null;
        var key = net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(menu.getType());
        if (key == null) return null;
        return switch (key.toString()) {
            case ASSEMBLER -> packet instanceof SetStackSizePacket ? Control.SIZE
                    : packet instanceof SidedConfigPacket ? Control.SIDES : null;
            case GRINDER, PROGRAMMER -> packet instanceof SetModePacket ? Control.MODE
                    : packet instanceof SetRecipePacket ? Control.RECIPE
                    : packet instanceof SidedConfigPacket ? Control.SIDES : null;
            case MINER -> packet instanceof ControllerAutoPacket ? Control.AUTO : null;
            default -> null;
        };
    }

    public enum Control {
        SIDES(0, SidedConfigPacket.class, SidedConfigPacket::new),
        AUTO(1, ControllerAutoPacket.class, ControllerAutoPacket::new),
        RECIPE(0, SetRecipePacket.class, SetRecipePacket::new),
        MODE(1, SetModePacket.class, SetModePacket::new),
        SIZE(2, SetStackSizePacket.class, SetStackSizePacket::new);

        final int id;
        final String path;
        final Function<FriendlyByteBuf, BaseTilePacket> decode;

        Control(int id, Class<? extends BaseTilePacket> type, Function<FriendlyByteBuf, BaseTilePacket> decode) {
            this.id = id;
            this.path = type.getSimpleName().toLowerCase(Locale.ROOT);
            this.decode = decode;
        }

        public ResourceLocation channel(boolean indexed) {
            var namespace = this == SIDES || this == AUTO ? "valkyrielib" : CORE;
            return ResourceLocation.tryParse(namespace + ":main" + (indexed ? "" : "/" + path));
        }

        public byte[] encode(BaseTilePacket packet, boolean indexed) {
            var buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                if (indexed) buffer.writeVarInt(id);
                packet.toBytes(buffer);
                var bytes = new byte[buffer.readableBytes()];
                buffer.readBytes(bytes);
                return bytes;
            } finally {
                buffer.release();
            }
        }
    }

    private static void controls(MenuType<AbstractContainerMenu> menu, Control... allowed) {
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            for (var control : allowed)
                register(menu, control.channel(false), context -> receive(context, false, control));
        } else register(menu, allowed[0].channel(true), context -> receive(context, true, allowed));
    }

    private static void register(MenuType<AbstractContainerMenu> type, ResourceLocation channel,
                                 DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler) {
        DesktopServerApi.registerNativePayload(type, channel, handler);
    }

    private static void receive(DesktopServerPayloadContext<AbstractContainerMenu> context, boolean indexed, Control... allowed) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !context.menu().stillValid(player)) return;
        var data = context.data();
        if (data.length < Long.BYTES || data.length > 4096) return;
        var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        BaseTilePacket packet;
        try {
            int id = indexed ? buf.readVarInt() : allowed[0].id;
            Control selected = null;
            for (var control : allowed) if (control.id == id) selected = control;
            if (selected == null) return;
            packet = selected.decode.apply(buf);
            if (buf.isReadable()) return;
        } catch (RuntimeException malformed) {
            context.reject("Malformed Environmental machine action");
            return;
        } finally {
            buf.release();
        }
        DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
            if (player.containerMenu != context.menu()) return;
            var access = (TilePacketAccess) packet;
            var tile = access.siu$openTile(player);
            if (!(tile instanceof IReceivePacketFromClient receiver) || tile.getLevel() != player.level()
                    || player.level().getBlockEntity(tile.getBlockPos()) != tile || !valid(tile, packet)) return;
            access.siu$sender(player);
            receiver.receiveData(packet);
        });
        context.broadcastChanges();
    }

    private static boolean valid(BlockEntity tile, BaseTilePacket packet) {
        if (packet instanceof SetStackSizePacket size) return size.getStackSize() == 1 || size.getStackSize() == 64;
        if (packet instanceof SetRecipePacket recipe) return recipe.getRecipe() != null
                && tile instanceof AbstractCatListMachineTile<?, ?> machine
                && machine.getRegistry().getRecipe(tile.getLevel().getRecipeManager(), recipe.getRecipe()) != null;
        if (packet instanceof SetModePacket mode) return mode.getMode() != null;
        if (packet instanceof ControllerAutoPacket auto) return auto.getMode() != null && auto.getOrientation() != null;
        if (!(packet instanceof SidedConfigPacket sides) || !(tile instanceof ISidedConfigurable configurable)) return false;
        var config = configurable.getSidedConfigCopy(ISidedConfigurable.ConfigType.ITEM).orElse(null);
        var data = sides.getData();
        if (config == null || data == null || data.size() != 1 || !data.contains(config.getName(), Tag.TAG_COMPOUND))
            return false;
        var tag = data.getCompound(config.getName());
        int remaining = tag.size();
        for (var direction : RelativeDirection.values()) {
            if (!tag.contains(direction.name(), Tag.TAG_INT_ARRAY)) continue;
            remaining--;
            var slots = tag.getIntArray(direction.name());
            if (slots.length > config.getTotalSlots() || slots.length > 0 && config.getDisabledDirections().contains(direction))
                return false;
            var seen = new boolean[config.getTotalSlots()];
            for (var slot : slots) {
                if (slot < 0 || slot >= seen.length || seen[slot]) return false;
                seen[slot] = true;
            }
        }
        return remaining == 0;
    }
}
