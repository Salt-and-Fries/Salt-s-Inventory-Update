package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Carry the same storage bag from the main hand to the offhand and belt. */
public enum SatchelFixture {
    STORAGE("storage", "satchel"),
    OFFHAND("offhand", "satchel"),
    WORN("worn", "satchel"),
    T1("t1", "ritual_satchel_t1"),
    T2("t2", "ritual_satchel_t2"),
    ENDER("ender", "ender_satchel");

    public static final CurioGear BELT = new CurioGear("belt", 0);
    public static final String BOWL = "occultism:golden_sacrificial_bowl";
    public final String label, id;

    SatchelFixture(String label, String id) {
        this.label = "satchel-" + label;
        this.id = "occultism:" + id;
    }

    public boolean ritual() { return this == T1 || this == T2; }
    public boolean persisted() { return this == OFFHAND || this == WORN; }

    public void seed(ServerPlayer player, Function<String, Item> registry) {
        if (this == OFFHAND) {
            player.setItemInHand(InteractionHand.OFF_HAND, player.getMainHandItem());
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        } else if (this == WORN) {
            player.setItemInHand(InteractionHand.MAIN_HAND, player.getOffhandItem());
            player.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
            BELT.exchange(player);
        } else {
            if (!BELT.equipped(player).isEmpty()) BELT.exchange(player);
            player.getInventory().clearContent();
            var bag = registry.apply(id);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(bag));
            player.getInventory().setItem(9, new ItemStack(registry.apply(BOWL)));
            player.getInventory().setItem(10, new ItemStack(Items.DIRT, 4));
            player.getInventory().setItem(11, new ItemStack(bag));
        }
        player.inventoryMenu.broadcastFullState();
    }

    public boolean ready(Player player, Item bag) {
        var stack = switch (this) {
            case OFFHAND -> player.getOffhandItem();
            case WORN -> BELT.equipped(player);
            default -> player.getMainHandItem();
        };
        return stack.is(bag) && player.getInventory().getItem(11).is(bag) && !player.isCrouching();
    }

    public void open(Minecraft mc) {
        if (this == WORN) {
            try {
                var key = Class.forName("com.klikli_dev.occultism.handlers.ClientSetupEventHandler").getField("KEY_BACKPACK");
                // Occultism consumes this mapping synchronously in InputEvent.Key, not on the next tick.
                var handler = Class.forName("com.klikli_dev.occultism.handlers.ClientPlayerEventHandler");
                HostedInput.click((KeyMapping) key.get(null), () -> handler.getMethod("checkBackpackKey").invoke(null));
            } catch (ReflectiveOperationException error) {
                throw new IllegalStateException("Missing native satchel key", error);
            }
        } else mc.gameMode.useItem(mc.player, this == OFFHAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
    }

    public static int last(AbstractContainerMenu menu) { return menu.slots.size() - 37; }

    public boolean balanced(AbstractContainerMenu menu, Player player, Item bowl) {
        var stored = menu.getSlot(last(menu)).getItem();
        if (!stored.is(bowl) || stored.getCount() != 1 || !menu.getCarried().isEmpty()
                || !player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int i = 0; i < last(menu); i++) if (menu.getSlot(i).hasItem()) return false;
        for (int i = 0; i < 36; i++) if (player.getInventory().getItem(i).is(bowl)) return false;
        var dirt = player.getInventory().getItem(10);
        return dirt.is(Items.DIRT) && dirt.getCount() == 4;
    }
}
