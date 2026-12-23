package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

final class ProductiveMenus {
    private static final String METALWORKS = "productivemetalworks";
    static final Map<String, List<String>> MENUS = Map.of(
            "productivebees", List.of("advanced_beehive", "centrifuge", "powered_centrifuge", "heated_centrifuge",
                    "bottler", "feeder", "incubator", "catcher", "honey_generator", "gene_indexer", "breeding_chamber",
                    "cryo_stasis", "bee_squisher"),
            "productivetrees", List.of("sawmill", "stripper", "wood_worker", "pollen_sifter"),
            "productivefarming", List.of("feeding_trough", "farm_controller"),
            METALWORKS, List.of("foundry_controller"));
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ProductiveMenus() {}

    static void initialize() {
        if (MENUS.keySet().stream().anyMatch(DesktopEnvironment::isModLoaded))
            DesktopEnvironment.onServerStarting(server -> bind());
    }

    // The remote client needs these bindings even without an integrated server.
    static void bind() {
        MENUS.forEach((mod, machines) -> {
            if (!DesktopEnvironment.isModLoaded(mod)) return;
            CompatibilityRegistrations.register(mod, () -> {
                for (String name : machines) {
                    var type = NativeMenuSupport.type(mod + ":" + name);
                    if (type == null || !BOUND.add(type)) continue;
                    // The publisher sends the block position and, for the hive, the expansion state.
                    NativeMenuSupport.bindNative(type, true);
                    if (mod.equals(METALWORKS))
                        DesktopServerApi.registerNativePayload(type, Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type))
                                .withPath("move_foundry_fluid_data"), foundry());
                }
            });
        });
    }

    // Only NeoForge publishes the foundry. Resolve the bundled controller and codec
    // once on those machines, without requiring ProductiveLib on other loaders.
    private static DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> foundry() {
        try {
            String root = "cy.jdkdigital.productivemetalworks.";
            var owner = Class.forName(root + "common.menu.FoundryControllerContainer");
            var controller = Class.forName(root + "common.block.entity.FoundryControllerBlockEntity");
            var packet = Class.forName(root + "network.MoveFoundryFluidData");
            var codec = packet.getField("STREAM_CODEC");
            var decoder = codec.getType().getMethod("decode", Object.class);
            Object stream = codec.get(null);
            var pos = packet.getMethod("pos");
            var tank = packet.getMethod("tank");
            var entity = owner.getMethod("getBlockEntity");
            var fluids = controller.getField("fluidHandler");
            var tanks = fluids.getType().getMethod("getTanks");
            var move = controller.getMethod("moveTankFirst", int.class);
            return context -> {
                var player = context.player();
                var menu = context.menu();
                if (!context.visible() || player.isSpectator() || !owner.isInstance(menu) || !menu.stillValid(player)) {
                    context.reject("Inactive foundry");
                    return;
                }
                var data = Unpooled.wrappedBuffer(context.data());
                try {
                    Object action;
                    try {
                        action = decoder.invoke(stream, data);
                    } catch (InvocationTargetException failure) {
                        if (!(failure.getCause() instanceof DecoderException
                                || failure.getCause() instanceof IndexOutOfBoundsException)) throw failure;
                        context.reject("Invalid foundry fluid order");
                        return;
                    }
                    Object target = entity.invoke(menu);
                    int index = (int) tank.invoke(action);
                    if (data.isReadable() || !(target instanceof BlockEntity block) || !controller.isInstance(block)
                            || block.isRemoved() || !block.getBlockPos().equals(pos.invoke(action))
                            || player.level().getBlockEntity(block.getBlockPos()) != target
                            || index < 0 || index >= (int) tanks.invoke(fluids.get(target))) {
                        context.reject("Foundry tank is no longer available");
                        return;
                    }
                    move.invoke(target, index);
                    context.broadcastChanges();
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot reorder foundry tanks", failure);
                } finally {
                    data.release();
                }
            };
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind foundry controls", failure);
        }
    }
}
