package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.handler.codec.DecoderException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Both variants of each ME hatch share one menu. Their filter cells are never storage. */
final class ModularBeeMenus implements DesktopMenuBindings.SlotAccess {
    static final String MOD = "modularbees";
    static final String ROOT = "com.glodblock.github.modularbees.";
    static final String EXPORT = "modular_me_export";
    static final String IMPORT = "modular_me_import";
    static final String FILTER = "siu_filter";
    static final List<String> NAMES = List.of("bee_extractor", "modular_beehive_core", "modular_centrifuge_core",
            "modular_beehive_alveary", "modular_beehive_feeder", "modular_beehive_treater", "modular_dragon_hive",
            "modular_overclocker", "modular_centrifuge_import", "modular_centrifuge_heater",
            "modular_centrifuge_gearbox", EXPORT, IMPORT);
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final ModularBeeMenus ACCESS = new ModularBeeMenus();
    static final int ENABLE = 0, MODE = 1, CURSOR = 2, GHOST = 3;

    private ModularBeeMenus() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (String name : NAMES) {
                var type = NativeMenuSupport.type(MOD + ":" + name);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true, ACCESS, null);
                if (filter(name)) {
                    DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action = ModularBeeMenus::handle;
                    DesktopServerApi.registerNativePayload(type, Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type))
                            .withPath(FILTER), action);
                }
            }
        });
    }

    static boolean filter(String name) { return EXPORT.equals(name) || IMPORT.equals(name); }

    @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
    @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
        return slot.getClass().getName().equals(ROOT + "container.slot.DisplaySlot");
    }

    static boolean valid(byte[] data, boolean export, int slots) {
        if (data.length < 2) return false;
        int value = Byte.toUnsignedInt(data[1]);
        return switch (data[0]) {
            case ENABLE, MODE -> export && data.length == 2 && value <= 1;
            case CURSOR -> data.length == 2 && value < slots;
            case GHOST -> data.length > 2 && value < slots;
            default -> false;
        };
    }

    private static void handle(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        var menu = context.menu();
        var data = context.data();
        String owner = menu.getClass().getName();
        boolean export = owner.equals(ROOT + "xmod.ae.container.ContainerMEExport");
        if (!context.visible() || player.isSpectator() || !menu.stillValid(player)
                || !(export || owner.equals(ROOT + "xmod.ae.container.ContainerMEImport"))
                || !valid(data, export, menu.slots.size())
                || !(ForeignMenuAccess.invoke(menu, "getHost") instanceof BlockEntity block)
                || block.isRemoved() || !block.getBlockPos().closerToCenterThan(player.position(), 8)
                || player.level().getBlockEntity(block.getBlockPos()) != block) {
            context.reject("Inactive Modular Bees filter or invalid action");
            return;
        }
        int value = Byte.toUnsignedInt(data[1]);
        if (data[0] == ENABLE || data[0] == MODE) {
            ForeignMenuAccess.invoke(menu, data[0] == ENABLE ? "setEnableFilter" : "setWhitelist",
                    new Class<?>[]{boolean.class}, value == 1);
        } else {
            var slot = menu.getSlot(value);
            if (!ACCESS.isVirtualSlot(menu, slot) || !slot.isActive()) {
                context.reject("Expected an active Modular Bees display slot");
                return;
            }
            ItemStack sample;
            try {
                sample = data[0] == CURSOR ? context.carriedStack()
                        : DesktopPayloadCodecs.decode(player.registryAccess(), ItemStack.STREAM_CODEC,
                                Arrays.copyOfRange(data, 2, data.length));
            } catch (DecoderException | IllegalArgumentException | IndexOutOfBoundsException invalid) {
                context.reject("Invalid Modular Bees display sample");
                return;
            }
            // DisplaySlot.set delegates to the real filter inventory. Never give
            // it the server cursor or a reference to an ordinary inventory cell.
            slot.set(sample.copy());
        }
        context.broadcastChanges();
    }
}
