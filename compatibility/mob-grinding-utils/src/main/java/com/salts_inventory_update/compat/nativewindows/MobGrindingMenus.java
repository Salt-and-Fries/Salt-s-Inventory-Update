package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Only the active machine may receive its own buttons. Forge uses four
 * SimpleChannel discriminators, NeoForge a single position-and-button payload. */
enum MobGrindingMenus {
    HOPPER("absorption_hopper", "AbsorptionHopper", "hopper", 0, 12),
    FAN("fan", "Fan", "fan", 3, 0),
    SOLIDIFIER("solidifier", "XPSolidifier", "tile", 5, 1),
    SPAWNER("entity_spawner", "MGUSpawner", "tile", 6, 6),
    SAW("saw", "Saw", "saw", -1, -1);

    static final String MOD = "mob_grinding_utils";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    final String id;
    private final String owner;
    private final String field;
    private final int discriminator;
    private final int lastButton;

    MobGrindingMenus(String path, String suffix, String field, int discriminator, int lastButton) {
        this.id = MOD + ":" + path + "_container";
        this.owner = MOD + ".inventory.server.Container" + suffix;
        this.field = field;
        this.discriminator = discriminator;
        this.lastButton = lastButton;
    }

    static void initialize(boolean forge) {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind(forge));
    }

    static void bind(boolean forge) {
        CompatibilityRegistrations.register(MOD, () -> {
            for (var machine : values()) {
                var type = NativeMenuSupport.type(machine.id);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true);
                if (machine == SAW) continue;
                DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action = c -> machine.handle(c, forge);
                var menu = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type));
                DesktopServerApi.registerNativePayload(type, menu.withPath(forge ? "network" : "gui_link"), action);
            }
        });
    }

    private void handle(DesktopServerPayloadContext<AbstractContainerMenu> context, boolean forge) {
        var player = context.player();
        var menu = context.menu();
        if (!context.visible() || player.isSpectator() || !menu.getClass().getName().equals(owner)
                || !menu.stillValid(player)) return;
        var level = player.level();
        BlockEntity machine;
        try {
            machine = (BlockEntity) menu.getClass().getField(field).get(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Mob Grinding Utils machine", failure);
        }
        if (machine == null || machine.isRemoved()) return;
        var pos = machine.getBlockPos();
        if (!pos.closerToCenterThan(player.position(), 8) || level.getBlockEntity(pos) != machine) return;
        int button = decode(context.data(), forge, level.dimension().location().toString(), player.getId(), pos);
        if (button < 0) {
            context.reject("Invalid button or mismatched Mob Grinding Utils machine");
            return;
        }
        if (forge) {
            legacyClick(machine, button);
            var state = machine.getBlockState();
            level.sendBlockUpdated(pos, state, state, 3);
        } else {
            ForeignMenuAccess.invoke(machine, "buttonClicked", new Class<?>[]{int.class}, button);
        }
        context.broadcastChanges();
    }

    int decode(byte[] payload, boolean forge, String dimension, int playerId, BlockPos owner) {
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload));
        try {
            if (forge) {
                if (buffer.readVarInt() != discriminator) return -1;
                if ((this == HOPPER || this == SPAWNER)
                        && (!dimension.equals(buffer.readUtf()) || playerId != buffer.readInt())) return -1;
            }
            if (buffer.readableBytes() != 12) return -1;
            int button;
            BlockPos target;
            if (forge) {
                button = buffer.readInt();
                target = buffer.readBlockPos();
            } else {
                target = buffer.readBlockPos();
                button = buffer.readInt();
            }
            return owner.equals(target) && button >= 0 && button <= lastButton ? button : -1;
        } catch (IndexOutOfBoundsException | DecoderException invalid) {
            return -1;
        } finally {
            buffer.release();
        }
    }

    private void legacyClick(BlockEntity machine, int button) {
        if (this == SOLIDIFIER) {
            ForeignMenuAccess.invoke(machine, button == 0 ? "toggleOutput" : "toggleOnOff");
        } else if (this == HOPPER && button < 6) {
            ForeignMenuAccess.invoke(machine, "toggleMode", new Class<?>[]{Direction.class}, Direction.from3DDataValue(button));
        } else if (button == (this == HOPPER ? 6 : 0)) {
            ForeignMenuAccess.invoke(machine, "toggleRenderBox");
        } else {
            ForeignMenuAccess.invoke(machine, "toggleOffset", new Class<?>[]{int.class}, button);
        }
    }
}
