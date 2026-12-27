package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Position-backed menus must keep their original block entity and opening buffer. */
public final class XyMachines {
    static final String MOD = "xycraft_machines";
    static final List<String> MACHINES = List.of("engineering_table", "fabricator", "soaryn_box",
            "collector", "buffer", "charger", "proto", "tank", "ore_tap", "ore_tap_recipe_selection");
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private XyMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(MOD, () -> {
            for (String name : MACHINES) {
                var type = NativeMenuSupport.type(menu(name));
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true);
                XyWire.register(name, type);
            }
        });
    }

    static String menu(String name) { return MOD + ":" + name + "_menu"; }

    // Matches the four leading Forge channel discriminators. NeoForge assigns
    // a named channel to each of these same upstream packets.
    enum Action {
        CLICK("ghost_slot_click"), SCROLL("ghost_slot_scroll"),
        SET("ghost_slot_set"), MODE("menu_component_msg");

        final String id;
        Action(String id) { this.id = id; }
    }

    static void receive(DesktopServerPayloadContext<AbstractContainerMenu> c, Action action) {
        var player = c.player();
        var menu = c.menu();
        if (!c.visible() || player.isSpectator() || !menu.stillValid(player)) return;
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(c.data()));
        Runnable apply;
        try {
            apply = XyWire.decode(c, data, action);
            if (apply == null || data.isReadable()) {
                c.reject("Invalid XyCraft fabricator action");
                return;
            }
        } catch (DecoderException | IndexOutOfBoundsException malformed) {
            c.reject("Malformed XyCraft fabricator action");
            return;
        } finally {
            data.release();
        }
        // The publisher reads player.containerMenu to find the ghost recipe.
        // It may copy the mouse item but never consume it or change the desktop cursor.
        DesktopSessions.withSessionTransition(player, c.sessionId(), () -> {
            // Forge mirrors the cursor on every menu. Newer sessions leave it empty.
            var previous = menu.getCarried();
            menu.setCarried(c.carriedStack());
            try {
                apply.run();
            } finally {
                menu.setCarried(previous);
            }
            c.broadcastChanges();
        });
    }

    static boolean validMode(int component, byte[] data) {
        // Always on, high signal, or a single redstone pulse.
        return component == 1 && data.length == 1 && data[0] >= 0 && data[0] < 3;
    }
}
