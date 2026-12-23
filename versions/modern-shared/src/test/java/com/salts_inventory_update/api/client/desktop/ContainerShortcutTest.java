package com.salts_inventory_update.api.client.desktop;

import com.salts_inventory_update.integration.DesktopRegistrationScope;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContainerShortcutTest {
    @Test void filteredAttachmentsRequireAnExplicitOwnerAndRollbackNormally() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        var id = BuiltInRegistries.MENU.getKey(MenuType.CRAFTING).withSuffix("/test_filtered_shortcut");
        var kind = DesktopWorkspaceWindow.Kind.OTHER;
        var attachment = new DesktopBuiltinAttachment() {};
        var owner = new Menu(1);
        assertThrows(IllegalArgumentException.class, () ->
                DesktopClientApi.registerBuiltinAttachment(id, kind, () -> attachment));
        var done = new IllegalStateException("roll back test");
        assertSame(done, assertThrows(IllegalStateException.class, () -> DesktopRegistrationScope.run("test", () -> {
            DesktopClientApi.registerBuiltinAttachment(id, kind, menu -> menu == owner, () -> attachment);
            assertTrue(DesktopClientApi.createBuiltinAttachments(kind, owner).contains(attachment));
            assertFalse(DesktopClientApi.createBuiltinAttachments(kind, null).contains(attachment));
            assertFalse(DesktopClientApi.createBuiltinAttachments(kind, new Menu(1)).contains(attachment));
            assertFalse(DesktopClientApi.createBuiltinAttachments(DesktopWorkspaceWindow.Kind.STORAGE, owner).contains(attachment));
            throw done;
        })));
        assertFalse(DesktopClientApi.createBuiltinAttachments(kind, owner).contains(attachment));
    }

    private static final class Menu extends AbstractContainerMenu {
        Menu(int id) { super(MenuType.CRAFTING, id); }
        @Override public ItemStack quickMoveStack(Player player, int slot) { return ItemStack.EMPTY; }
        @Override public boolean stillValid(Player player) { return true; }
    }
}
