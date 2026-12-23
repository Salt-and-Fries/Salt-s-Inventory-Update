package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativePayload;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSetupContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import io.netty.buffer.Unpooled;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Publisher textures, gauges, animation and ME controls all share the same transform. */
public record ModularBeeWindow(String name) implements DesktopNativeTemplate<AbstractContainerMenu, Component> {
    private static final List<MenuType<?>> TYPES = new ArrayList<>();

    static void install() {
        if (!DesktopEnvironment.isModLoaded(ModularBeeMenus.MOD)) return;
        ModularBeeMenus.bind();
        for (String name : ModularBeeMenus.NAMES) {
            String id = ModularBeeMenus.MOD + ":" + name;
            var type = NativeMenuSupport.type(id);
            if (type == null || TYPES.contains(type)) continue;
            NativeWindowPolish.installTemplate(ModularBeeMenus.MOD, id, () -> new ModularBeeWindow(name));
            TYPES.add(type);
        }
    }

    @Override public boolean supportsGhostIngredients() { return ModularBeeMenus.filter(name); }

    // The opening title is empty. MBBaseGui draws its own heading at y=6,
    // outside the machine face. Preserve that name in the desktop title bar.
    @Override public Component createState(DesktopWindowSetupContext<AbstractContainerMenu> context) {
        var host = (BlockEntity) ForeignMenuAccess.invoke(context.model(), "getHost");
        if (supportsGhostIngredients() || name.equals("modular_overclocker"))
            return (Component) ForeignMenuAccess.invoke(host, "getDisplayName");
        return host.getBlockState().getBlock().getName();
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Component> context) {
        return context.state();
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Component> context) {
        return NativeBatchLayouts.center(layout(name), context.fontWidth(title(context)) + 100);
    }

    static DesktopNativeLayout layout(String name) {
        var plan = DesktopNativeLayout.builder();
        switch (name) {
            case "bee_extractor", "modular_beehive_core", "modular_centrifuge_core" -> {
                return plan.keep("machine", new DesktopWindowBounds(7, 16, 162, 54), 0, 9)
                        .keep("upgrades", new DesktopWindowBounds(177, 7, 18, 72), 170, 0).build();
            }
            case ModularBeeMenus.IMPORT -> {
                // Keep Config and Storage headings with their respective grids.
                return plan.keep("hatch", new DesktopWindowBounds(18, 15, 140, 64), 0, 0).build();
            }
            default -> {
                // The overclocker status reaches the right edge of the machine face.
                return plan.keep("machine", new DesktopWindowBounds(4, 16, 168, 54), 0, 0).build();
            }
        }
    }

    public static boolean send(AbstractContainerScreen<?> owner, String action, Object[] args) {
        var menu = owner.getMenu();
        if (!TYPES.contains(menu.getType())) return false;
        var channel = Objects.requireNonNull(BuiltInRegistries.MENU.getKey(menu.getType()))
                .withPath(ModularBeeMenus.FILTER);
        byte[] data = switch (action) {
            case "enable_filter", "filter_mode" -> new byte[]{
                    (byte) (action.equals("enable_filter") ? ModularBeeMenus.ENABLE : ModularBeeMenus.MODE),
                    (byte) ((boolean) args[0] ? 1 : 0)};
            case "display_slot_click" -> new byte[]{ModularBeeMenus.CURSOR, ((Integer) args[0]).byteValue()};
            case "jei_slot" -> {
                var player = net.minecraft.client.Minecraft.getInstance().player;
                if (player == null) yield null;
                var sample = DesktopPayloadCodecs.encode(player.registryAccess(), ItemStack.STREAM_CODEC, (ItemStack) args[1]);
                yield ByteBuffer.allocate(2 + sample.length).put((byte) ModularBeeMenus.GHOST)
                        .put(((Integer) args[0]).byteValue()).put(sample).array();
            }
            default -> null;
        };
        return DesktopClientApi.routeNativePayload(owner, channel, data) != DesktopNativePayload.UNHOSTED;
    }

    // The publisher already addresses its deltas by container ID. Resolve the
    // exact hosted menu and invoke the same decoder, never switch player ownership.
    public static boolean update(Player player, int id, byte[] raw) {
        if (player.containerMenu.containerId == id) return false;
        for (var type : TYPES) {
            var menu = DesktopClientApi.findHostedMenu(id, type);
            if (menu == null) continue;
            var buf = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(raw), player.registryAccess());
            try {
                ForeignMenuAccess.invoke(menu, "receiveUpdate", new Class<?>[]{RegistryFriendlyByteBuf.class}, buf);
            } finally {
                buf.release();
            }
            return true;
        }
        return false;
    }
}
