package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeItemSource;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Silent Gear and the earlier Silent's Gems portable containers. */
final class SilentGearMenus {
    static final String MOD = "silentgear";
    static final String GEMS = "silentgems";
    static final String BOOK = "blueprint_book";
    static final String CRUDE = "crude_mixer";
    static final List<String> MACHINES = List.of("metal_press", "material_grader", "starlight_charger", "salvager");
    static final List<String> MIXERS = List.of("metal_alloyer", "refabricator", "recrystallizer", CRUDE,
            "super_mixer", "paint_mixer");
    static final List<String> BAGS = List.of("gem_bag", "flower_basket");
    static final String ALLOY = "net.silentchaos512.gear.block.alloymaker.AlloyMakerContainer";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private SilentGearMenus() {}

    enum WorkChannel {
        FORGE("network"), ALLOY_UPDATE("alloy_maker_update"), WORK_MODE("toggle_work_mode");

        final String path;

        WorkChannel(String path) {
            this.path = path;
        }
    }

    static void initialize(WorkChannel channel) {
        if (DesktopEnvironment.isModLoaded(MOD))
            DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, () -> bind(channel)));
        if (channel == WorkChannel.FORGE && DesktopEnvironment.isModLoaded(GEMS))
            DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(GEMS, () -> {
                for (var name : BAGS) {
                    var type = NativeMenuSupport.type(GEMS + ":" + name);
                    if (type == null || !BOUND.add(type)) continue;
                    NativeMenuSupport.bindNative(type, false);
                    DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < menu.slots.size() - 36);
                }
            }));
    }

    private static void bind(WorkChannel work) {
        boolean legacy = work == WorkChannel.FORGE;
        for (var name : MACHINES) {
            var type = NativeMenuSupport.type(MOD + ":" + name);
            NativeMenuSupport.bindNative(type, name.equals("starlight_charger") || name.equals("metal_press"));
        }
        for (var name : MIXERS) {
            var type = NativeMenuSupport.type(MOD + ":" + name);
            if (type == null || !BOUND.add(type)) continue;
            boolean paint = name.equals("paint_mixer");
            NativeMenuSupport.bindNative(type, !paint);
            String owner = legacy ? "net.silentchaos512.gear.block.compounder.CompounderContainer"
                    : paint ? "net.silentchaos512.gear.block.paintmixer.PaintMixerMenu" : ALLOY;
            var channel = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(type))
                    .withPath(work.path);
            DesktopServerApi.registerNativePayload(type, channel,
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                var menu = context.menu();
                int mode = workMode(context.data(), legacy);
                if (!valid(context) || !owner.equals(menu.getClass().getName()) || mode < 0) {
                    context.reject("Invalid Silent Gear work mode");
                    return;
                }
                // All three publisher setters write field 1, including the block's
                // side effects. No reliance on a globally active vanilla menu.
                menu.setData(1, mode);
                context.broadcastChanges();
            });
        }
        var book = NativeMenuSupport.type(MOD + ":" + BOOK);
        if (book == null || !BOUND.add(book)) return;
        NativeMenuSupport.bindNative(book, true);
        try {
            var item = Class.forName("net.silentchaos512.gear.item.blueprint.book.BlueprintBookItem");
            var select = item.getMethod("setSelectedSlot", ItemStack.class, int.class);
            var id = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(book)).withPath("desktop_select_blueprint");
            DesktopServerApi.registerNativePayload(book, id,
                    (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> select(context, item, select));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot bind Blueprint Book selection", failure);
        }
    }

    static int workMode(byte[] data, boolean legacy) {
        // Forge's SimpleChannel prefixes CompounderUpdatePacket with its discriminator.
        if (legacy ? data.length != 2 || data[0] != 14 : data.length != 1) return -1;
        int value = data[data.length - 1];
        return value == 0 || value == 1 ? value : -1;
    }

    private static boolean valid(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        return context.visible() && !context.player().isSpectator() && context.menu().stillValid(context.player());
    }

    private static void select(DesktopServerPayloadContext<AbstractContainerMenu> context,
                               Class<?> item, Method select) {
        var menu = context.menu();
        byte[] data = context.data();
        int slot = data.length == 1 ? data[0] : -1;
        var player = context.player();
        if (!valid(context) || !(menu instanceof DesktopNativeItemSource source) || slot < 0 || slot >= 54
                || slot >= menu.slots.size() - 36 || !menu.getSlot(slot).isActive() || !menu.getSlot(slot).hasItem()) {
            context.reject("Choose an occupied blueprint slot");
            return;
        }
        // The publisher's bookSlot lookup matches equal stacks and misses offhand
        // books. The request carries only the blueprint index, never an inventory index.
        ItemStack book = source.desktopSourceItem(player);
        if (!item.isInstance(book.getItem()) || book.isEmpty() || !owns(player.getInventory(), book)) {
            context.reject("Blueprint Book is no longer in its owner's inventory");
            return;
        }
        try {
            select.invoke(null, book, slot);
            player.getInventory().setChanged();
            context.broadcastChanges();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select blueprint", failure);
        }
    }

    private static boolean owns(net.minecraft.world.entity.player.Inventory inventory, ItemStack book) {
        for (int index = 0; index < inventory.getContainerSize(); index++)
            if (inventory.getItem(index) == book) return true;
        return false;
    }
}
