package com.salts_inventory_update.compat.curios;

import java.util.List;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Native Curios launcher at the vanilla player-preview anchor in Character. */
public final class CuriosCharacterButton implements DesktopBuiltinAttachment {
    private static final int Y = 9, SIZE = 10;
    static boolean available(Player player) {
        if (!CuriosCompatBootstrap.originalLayout()) return true;
        if (player == null) return false;
        var inventory = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(player).orElse(null);
        if (inventory == null) return false;
        for (var group : inventory.getCurios().values()) if (group.isVisible() && group.getSlots() > 0) return true;
        return false;
    }
    private static boolean contains(DesktopWindowContext<?, ?> c, double x, double y) {
        int bx=com.salts_inventory_update.compat.aether.AetherEquipmentClient.generalButtonX(c);
        return x >= bx && x < bx + SIZE
            && y >= c.contentY() + Y && y < c.contentY() + Y + SIZE && available(c.minecraft().player);
    }
    @Override public void render(DesktopRenderContext<AbstractContainerMenu, Void> c) {
        if (!available(c.minecraft().player)) return;
        boolean hover = contains(c, c.mouseX(), c.mouseY());
        c.texture(CuriosClientIntegration.CONTROLS, com.salts_inventory_update.compat.aether.AetherEquipmentClient.generalButtonX(c), c.contentY() + Y,
            50, hover ? 14 : 0, SIZE, SIZE, 14, 14, 256, 256);
    }
    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        CuriosClientIntegration.closeAttached(context.windowHandle().instanceId());
    }
    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event, boolean doubleClick) {
        if (!contains(c, event.x(), event.y())) return false;
        if (event.button() == 0) CuriosClientIntegration.toggle(c.windowHandle());
        return true;
    }
    @Override public boolean appendTooltip(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
        if (!contains(c, x, y)) return false;
        c.tooltip(Component.translatable("key.curios.open.desc"), x, y); return true;
    }
    @Override public List<DesktopWindowRegion> regions(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        if (!available(c.minecraft().player)) return List.of();
        return List.of(DesktopWindowRegion.interactive(com.salts_inventory_update.compat.aether.AetherEquipmentClient.generalButtonX(c) - c.windowX(),
            c.contentY() - c.windowY() + Y, SIZE, SIZE).withRole(DesktopHitRole.CONTROL));
    }
}
