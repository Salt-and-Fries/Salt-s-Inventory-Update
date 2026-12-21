package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;

import java.util.UUID;
import com.salts_inventory_update.compat.equipment.EquipmentPanelSelection;
import static com.salts_inventory_update.compat.equipment.EquipmentPanelSelection.Kind.CURIOS;
import io.netty.buffer.Unpooled;
import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.client.KeyRegistry;

public final class CuriosClientIntegration {
    static final ResourceLocation ART = ResourceLocation.fromNamespaceAndPath("curios", "textures/gui/curios/inventory.png");
    private static int heldDesktopKey = -1;
    private CuriosClientIntegration() { }
    public static void initialize() {
        DesktopMenuFactories.register(CuriosIntegration.MENU.get(), (minecraft, player, id, data) -> {
            RegistryFriendlyByteBuf buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
            try {
                var menu = new CuriosDesktopMenu(id, player.getInventory(), buffer);
                if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Curios opening data");
                return menu;
            } finally { buffer.release(); }
        });
        DesktopClientApi.registerWindow(CuriosIntegration.MENU.get(), new CuriosPanelDefinition());
        DesktopClientApi.onClientTick(mc -> { if (mc.player == null) EquipmentPanelSelection.DESKTOP.clear(); });
        DesktopClientApi.registerBuiltinAttachment(CuriosIntegration.id("curios_character_button"),
            DesktopWorkspaceWindow.Kind.CHARACTER, CuriosCharacterButton::new);
        // A GUI does not enqueue gameplay key-mapping clicks. Handle only keys the desktop
        // leaves unconsumed, so typing in search/name fields and modal input retain priority.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.KeyPressed.Post event) -> {
            var mc = Minecraft.getInstance();
            var workspace = DesktopClientApi.currentWorkspace().orElse(null);
            if (mc.player == null || !mc.isWindowActive() || !DesktopClientApi.isDesktopAvailable()
                || workspace == null || !workspace.isNativeScreenActive() || mc.screen != event.getScreen()
                || !KeyRegistry.openCurios.matches(event.getKeyCode(), event.getScanCode())) return;
            // Screen events include repeats. One physical press must toggle exactly once.
            if (heldDesktopKey != event.getKeyCode()) {
                heldDesktopKey = event.getKeyCode();
                toggle(workspace.ensureWindow(DesktopWorkspaceWindow.Kind.CHARACTER));
            }
            event.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((InputEvent.Key event) -> {
            if (event.getAction() == InputConstants.RELEASE && event.getKey() == heldDesktopKey) heldDesktopKey = -1;
            else if (event.getAction() == InputConstants.PRESS && Minecraft.getInstance().screen == null
                && KeyRegistry.openCurios.matches(event.getKey(), event.getScanCode())) heldDesktopKey = event.getKey();
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (ClientTickEvent.Post event) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null || !mc.isWindowActive()) { heldDesktopKey = -1; return; }
            if (!DesktopClientApi.isDesktopAvailable() || mc.screen != null) return;
            var workspace = DesktopClientApi.currentWorkspace().orElse(null);
            if (!KeyRegistry.openCurios.consumeClick()) return;
            if (workspace == null) {
                DesktopClientApi.openPlayerWorkspace();
                workspace = DesktopClientApi.currentWorkspace().orElse(null);
            }
            if (workspace != null) toggle(workspace.ensureWindow(DesktopWorkspaceWindow.Kind.CHARACTER));
        });
    }
    static void toggle(DesktopWindowHandle owner) {
        if (!owner.isOpen() || !DesktopClientApi.isDesktopAvailable()) return;
        if (!EquipmentPanelSelection.DESKTOP.request(owner.instanceId(), CURIOS, System.nanoTime())) return;
        com.salts_inventory_update.compat.aether.AetherEquipmentClient.closeAttached(owner.instanceId());
        PacketDistributor.sendToServer(new CuriosIntegration.Open(owner.instanceId()));
    }
    static void opened(UUID owner, DesktopWindowHandle panel) {
        if (!com.salts_inventory_update.compat.aether.AetherEquipmentClient.generalOpened(owner,panel)
            || !EquipmentPanelSelection.DESKTOP.accept(owner, CURIOS, panel)) panel.close();
    }
    public static void closeAttached(UUID owner) { EquipmentPanelSelection.DESKTOP.close(owner, CURIOS); }
    static void closed(UUID owner, DesktopWindowHandle panel) { EquipmentPanelSelection.DESKTOP.closed(owner, CURIOS, panel); }
}
