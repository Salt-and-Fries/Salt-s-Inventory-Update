package org.siu.fixture;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Exercise the publishers' own player attachment and flight attribute alongside live inventory clicks. */
public final class FlightGear {
    public static final int PACK = 9;
    public static final int CHEST = 6;
    private final boolean forge;
    private BlockPos feet;
    private BlockState ground;
    private BlockState space;
    private String lastWait;

    public FlightGear(String version) {
        forge = version.equals("1.20.1");
    }

    public static boolean reloadKey(Minecraft mc) {
        String name = "auroras.key.reload_aurora_configs";
        var keys = Arrays.stream(mc.options.keyMappings).filter(key -> key.getName().equals(name)).toList();
        return keys.size() == 1 && keys.get(0).isUnbound()
                && Component.translatable(name).getString().equals("Reload Aurora Configs");
    }

    public void light(ServerPlayer player, ServerLevel level, Consumer<String> command) {
        feet = player.blockPosition();
        ground = level.getBlockState(feet.below());
        space = level.getBlockState(feet);
        command.accept("gamemode survival @a");
        command.accept("effect give @a minecraft:fire_resistance 60 0 true");
        level.setBlockAndUpdate(feet.below(), Blocks.SOUL_SOIL.defaultBlockState());
        level.setBlockAndUpdate(feet, Blocks.SOUL_FIRE.defaultBlockState());
    }

    public void extinguish(ServerPlayer player, ServerLevel level, Consumer<String> command) {
        boolean lit = burning(player, true);
        level.setBlockAndUpdate(feet, space);
        level.setBlockAndUpdate(feet.below(), ground);
        player.clearFire();
        command.accept("effect clear @a minecraft:fire_resistance");
        if (!lit || !burning(player, false)) throw new IllegalStateException("Soul fire did not toggle on the server");
    }

    public void prepareWings(ServerPlayer player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(PACK, new ItemStack(Items.ELYTRA));
        player.inventoryMenu.broadcastFullState();
        if (!equipped(player, false)) throw new IllegalStateException("Server did not seed the expected flight state");
    }

    private boolean waiting(Player player, String reason) {
        if (player instanceof ServerPlayer || !reason.equals(lastWait)) {
            System.out.println("SIU_GEAR " + (player instanceof ServerPlayer ? "server" : "client") + " awaiting " + reason);
            if (!(player instanceof ServerPlayer)) lastWait = reason;
        }
        return false;
    }

    public boolean burning(Player player, boolean expected) {
        if (player.isOnFire() != expected) return waiting(player, "vanilla fire=" + expected);
        try {
            String root = "cy.jdkdigital.blueflame.";
            var mod = Class.forName(root + "BlueFlame");
            if (forge) {
                var key = mod.getField("BLUE_FLAME_CAPABILITY").get(null);
                var provider = Class.forName("net.minecraftforge.common.capabilities.ICapabilityProvider");
                var cap = provider.getMethod("getCapability", key.getClass()).invoke(player, key);
                Object state = ((Optional<?>) cap.getClass().getMethod("resolve").invoke(cap)).orElseThrow();
                return (boolean) Class.forName(root + "cap.IBlueFlameProvider").getMethod("isOnFire").invoke(state) == expected
                        || waiting(player, "Blue Flame capability=" + expected);
            }
            var key = mod.getField("BLUE_FLAME_HANDLER").get(null);
            var holder = Class.forName("net.neoforged.neoforge.attachment.IAttachmentHolder");
            var state = holder.getMethod("getData", Supplier.class).invoke(player, key);
            return (boolean) state.getClass().getMethod("isOnFire").invoke(state) == expected
                    || waiting(player, "Blue Flame attachment=" + expected);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Blue Flame", failure);
        }
    }

    public boolean equipped(Player player, boolean expected) {
        var wings = player.getItemBySlot(EquipmentSlot.CHEST);
        var pack = player.getInventory().getItem(PACK);
        if (!(expected ? pack : wings).isEmpty() || !ItemStack.matches(expected ? wings : pack, new ItemStack(Items.ELYTRA))
                || !player.inventoryMenu.getCarried().isEmpty())
            return waiting(player, "elytra worn=" + expected + ", pack=" + pack + ", chest=" + wings
                    + ", cursor=" + player.inventoryMenu.getCarried());
        try {
            String root = forge ? "top.theillusivec4" : "com.illusivesoulworks";
            var api = Class.forName(root + ".caelus.api.CaelusApi");
            var instance = api.getMethod("getInstance").invoke(null);
            var decision = (Enum<?>) api.getMethod("canFallFly", LivingEntity.class).invoke(instance, player);
            return decision.name().equals(expected ? "ALLOW" : "DEFAULT")
                    || waiting(player, "Caelus worn=" + expected + ", observed=" + decision);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Caelus flight state", failure);
        }
    }
}
