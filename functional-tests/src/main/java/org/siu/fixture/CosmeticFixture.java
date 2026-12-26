package org.siu.fixture;

import java.util.UUID;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Real helmet, cosmetic helmet and publisher death drops on both comparison clients. */
public final class CosmeticFixture {
    public static final String MENU = "cosmeticarmorreworked:inventorycosarmor";
    private static final String GUI = "lain.mods.cos.impl.client.gui.";

    private CosmeticFixture() {}

    public static void seed(ServerPlayer player) {
        player.getInventory().clearContent();
        player.inventoryMenu.getSlot(5).set(new ItemStack(Items.IRON_HELMET));
        player.inventoryMenu.getSlot(9).set(new ItemStack(Items.DIRT, 3));
        player.inventoryMenu.getSlot(10).set(new ItemStack(Items.DIAMOND_HELMET));
        player.inventoryMenu.broadcastChanges();
    }

    public static void launch(Screen screen, String version) {
        var button = screen.children().stream().filter(child ->
                child.getClass().getName().equals(GUI + "GuiCosArmorButton")).map(Button.class::cast)
                .filter(candidate -> candidate.visible && candidate.active).findFirst().orElseThrow();
        HostedInput.click(screen, version, button.getX() + 2, button.getY() + 2);
    }

    public static boolean visible(Screen screen) {
        return screen != null && screen.getClass().getName().equals(GUI + "GuiCosArmorInventory");
    }

    private static Object appearance(Player player) throws ReflectiveOperationException {
        String access = player instanceof ServerPlayer ? "getCAStacks" : "getCAStacksClient";
        return Class.forName("lain.mods.cos.api.CosArmorAPI").getMethod(access, UUID.class).invoke(null, player.getUUID());
    }

    public static boolean worn(Player player, AbstractContainerMenu menu, boolean hidden) {
        try {
            var inventory = appearance(player);
            return menu.getSlot(46).getItem().is(Items.DIAMOND_HELMET) && menu.getCarried().isEmpty()
                    && player.inventoryMenu.getSlot(5).getItem().is(Items.IRON_HELMET)
                    && (boolean) inventory.getClass().getMethod("isSkinArmor", int.class).invoke(inventory, 3) == hidden;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read cosmetic helmet visibility", failure);
        }
    }

    public static boolean dropped(ServerPlayer player) {
        try {
            if (!player.isDeadOrDying()) return false;
            var inventory = appearance(player);
            if (!((ItemStack) inventory.getClass().getMethod("getStackInSlot", int.class).invoke(inventory, 3)).isEmpty())
                return false;
            int appearance = 0, worn = 0;
            for (var entity : player.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(8))) {
                var stack = entity.getItem();
                if (stack.is(Items.DIAMOND_HELMET)) appearance += stack.getCount();
                if (stack.is(Items.IRON_HELMET)) worn += stack.getCount();
            }
            return appearance == 1 && worn == 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the cosmetic inventory after death", failure);
        }
    }

    public static Button respawn(Object screen) {
        if (!(screen instanceof DeathScreen death)) return null;
        String label = Component.translatable("deathScreen.respawn").getString();
        return death.children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(button -> button.active && button.visible && button.getMessage().getString().equals(label))
                .findFirst().orElse(null);
    }

    public static void revive(Screen screen, String version) {
        var button = respawn(screen);
        HostedInput.click(screen, version, button.getX() + 5, button.getY() + 5);
    }

    public static boolean cleared(Player player, AbstractContainerMenu menu) {
        return player.isAlive() && player.inventoryMenu.getSlot(5).getItem().isEmpty()
                && menu.slots.size() >= 50 && menu.getSlot(46).getItem().isEmpty() && menu.getCarried().isEmpty();
    }
}
