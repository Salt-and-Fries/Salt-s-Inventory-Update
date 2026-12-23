package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.ResourceIds;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.enchantment.Enchantment;

/** Legacy QuarryPlus uses different menu sets on Forge and Fabric. */
public final class ClassicQuarryMenus {
    static final String MOD = "quarryplus";
    static final List<String> NAMES = List.of("placer_plus", "remote_placer", "filler", "adv_quarry", "flex_marker",
            "marker16", "y_setter", "quarry", "mover", "book_mover", "solid_fuel_quarry", "workbench",
            "adv_pump", "quarry_module", "creative_generator", "mini_quarry", "filter_module");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();
    public static final ResourceLocation TRANSFER = ResourceIds.of("salts_inventory_compat", "quarryplus/move");

    private ClassicQuarryMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register(MOD, ClassicQuarryMenus::install));
    }

    static synchronized void install() {
        for (String name : NAMES) {
            var type = NativeMenuSupport.type(MOD + ":gui_" + name);
            if (type == null || !INSTALLED.add(type)) continue;
            // 1201.1.136 obtains the module from the player's selected hand.
            // NetworkHooks supplies an empty writer for this menu, unlike the block machines.
            NativeMenuSupport.bindNative(type, !name.equals("filter_module"));
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            if (name.equals("mover")) installMover(type);
        }
    }

    public interface Mover {
        Optional<Enchantment> getEnchantment();
        void siu$transfer(Enchantment enchantment);
    }

    // The Forge mover alone addresses the vanilla player.containerMenu. The
    // desktop session already identifies the corresponding two temporary slots.
    private static void installMover(MenuType<AbstractContainerMenu> type) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> move = context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !(context.menu() instanceof Mover mover)
                    || !context.menu().stillValid(player)) return;
            var key = ResourceLocation.tryParse(new String(context.data(), StandardCharsets.UTF_8));
            if (key == null) return;
            BuiltInRegistries.ENCHANTMENT.getOptional(key).ifPresent(mover::siu$transfer);
            context.broadcastChanges();
        };
        DesktopServerApi.registerNativePayload(type, TRANSFER, move);
    }
}
