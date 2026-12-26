package org.siu.fixture;

import java.util.function.Consumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The older release has heart and armour overlays without the newer infuser screen. */
public final class UndergardenHud {
    private UndergardenHud() {}

    public static void configure(ServerPlayer player, Consumer<String> command, boolean active) {
        if (active) {
            command.accept("gamemode survival @a");
            command.accept("effect give @a undergarden:virulence 60");
            command.accept("effect give @a undergarden:brittleness 60");
        } else {
            command.accept("effect clear @a undergarden:virulence");
            command.accept("effect clear @a undergarden:brittleness");
        }
        player.setItemSlot(EquipmentSlot.HEAD, active ? new ItemStack(Items.IRON_HELMET) : ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean matches(Player player, boolean active) {
        var effects = player.getActiveEffects().stream().map(effect -> effect.getDescriptionId()).toList();
        var helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        return !player.isCreative() && player.inventoryMenu.getCarried().isEmpty()
            && player.containerMenu == player.inventoryMenu
            && effects.contains("effect.undergarden.virulence") == active
            && effects.contains("effect.undergarden.brittleness") == active
            && (active ? helmet.is(Items.IRON_HELMET) : helmet.isEmpty());
    }
}
