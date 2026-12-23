package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.RegistrationSet;
import java.lang.reflect.Field;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The six native arrow actions update three independent recipe cursors. */
final class UncraftingControls {
    static final String MOD = "twilightforest";
    static final String MENU = MOD + ":uncrafting";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private UncraftingControls() {}

    static void bind(boolean legacy, BiConsumer<MenuType<AbstractContainerMenu>,
            DesktopServerPayloadHandler<AbstractContainerMenu>> register) {
        var type = NativeMenuSupport.type(MENU);
        if (type == null || !BOUND.add(type)) return;
        try {
            var owner = Class.forName("twilightforest.inventory.UncraftingMenu");
            Field[] cursors = {owner.getField("unrecipeInCycle"), owner.getField("ingredientsInCycle"),
                    owner.getField("recipeInCycle")};
            var disabled = ingredientPolicy(legacy);
            NativeMenuSupport.bindNative(type, false);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                @Override public boolean usesNativeOpening() { return true; }
                @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) {
                    return true;
                }
            });
            register.accept(type, (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                if (!owner.isInstance(context.menu()) || !context.visible() || context.player().isSpectator()
                        || !context.menu().stillValid(context.player())) return;
                apply(context, legacy, cursors, disabled);
            });
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot resolve Twilight Forest recipe controls", failure);
        }
    }

    private interface IngredientPolicy {
        boolean disabled() throws ReflectiveOperationException;
    }

    private static IngredientPolicy ingredientPolicy(boolean legacy) throws ReflectiveOperationException {
        // 4.3 always allows ingredient cycling. Later releases read a live world setting.
        if (legacy) return () -> false;
        Class<?> config;
        try {
            config = Class.forName("twilightforest.config.TFConfig");
        } catch (ClassNotFoundException fabricPort) {
            var accessor = Class.forName("twilightforest.TFCommon").getMethod("config");
            var setting = accessor.getReturnType().getMethod("getDisableIngredientSwitching");
            return () -> (boolean) setting.invoke(accessor.invoke(null));
        }
        Field setting = config.getField("disableIngredientSwitching");
        return () -> setting.getBoolean(null);
    }

    private static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context, boolean legacy,
                              Field[] cursors, IngredientPolicy policy) {
        byte[] bytes = context.data();
        // Forge 4.3 uses message 12 in twilightforest:channel. The dedicated
        // payload on later releases carries just one big-endian operation.
        int offset = legacy ? 1 : 0;
        if (bytes.length != offset + 4 || legacy && bytes[0] != 12) {
            context.reject("Unexpected uncrafting packet");
            return;
        }
        int operation = java.nio.ByteBuffer.wrap(bytes, offset, 4).getInt();
        if (operation < 0 || operation > 5) {
            context.reject("Unknown uncrafting control");
            return;
        }
        var menu = context.menu();
        try {
            int index = operation / 2;
            if (index == 1 && policy.disabled()) return;
            Field counter = cursors[index];
            counter.setInt(menu, counter.getInt(menu) + (operation % 2 == 0 ? 1 : -1));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot update uncrafting selection", failure);
        }
        // Slot 0 owns the item to dismantle. Slot 11 belongs to the assembly
        // matrix after the result and nine hidden uncrafting slots.
        menu.slotsChanged(menu.getSlot(operation < 4 ? 0 : 11).container);
        context.broadcastChanges();
    }
}
