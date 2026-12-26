package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Comparator;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Set up a new owner through Security Craft's own dialogs, then operate the device. */
public enum KeypadFixture {
    BRIEFCASE("briefcase"), FURNACE("keypad_furnace"), SMOKER("keypad_smoker"), BLAST("keypad_blast_furnace");

    public final String id;
    public final String label;

    KeypadFixture(String path) {
        id = "securitycraft:" + path;
        label = "lock-" + path;
    }

    public boolean portable() { return this == BRIEFCASE; }
    public String menu() { return portable() ? "securitycraft:briefcase_inventory" : id; }
    public Item input() {
        return switch (this) {
            case BRIEFCASE -> Items.EMERALD;
            case FURNACE -> Items.COBBLESTONE;
            case SMOKER -> Items.COD;
            case BLAST -> Items.RAW_IRON;
        };
    }

    public void prepare(ServerPlayer player, Level level, BlockPos pos, Function<String, Block> blocks,
                        Function<String, Item> items, String version) {
        if (portable()) {
            player.getInventory().clearContent();
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(id)));
        } else {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            OwnedDeviceFixture.place(player, level, pos, id, blocks.apply(id), version, items);
            player.getInventory().setItem(10, new ItemStack(Items.COAL));
        }
        player.getInventory().setItem(9, new ItemStack(input()));
        player.inventoryMenu.broadcastFullState();
    }

    public boolean ready(Minecraft mc, BlockPos pos) {
        return mc.player.getInventory().getItem(9).is(input()) && (portable()
                ? !mc.player.getMainHandItem().isEmpty() : mc.level.getBlockEntity(pos) != null);
    }

    public void use(Minecraft mc, BlockPos pos) {
        if (portable()) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        else mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
    }

    public boolean prompt(Object screen, boolean setup) {
        String expected = portable() ? "BriefcasePasscodeScreen" : setup ? "SetPasscodeScreen" : "CheckPasscodeScreen";
        if (screen == null || !screen.getClass().getName().equals("net.geforcemods.securitycraft.screen." + expected))
            return false;
        if (!portable()) return true;
        try {
            var mode = screen.getClass().getDeclaredField("isSetup");
            mode.setAccessible(true);
            return mode.getBoolean(screen) == setup;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify the briefcase prompt", failure);
        }
    }

    public void confirm(Object owner, String version) {
        var screen = (Screen) owner;
        boolean classic = version.equals("1.20.1") || version.equals("1.21.1");
        try {
            if (portable()) {
                // Turn the first wheel once, then activate the separate continue arrow.
                var buttons = screen.children().stream().filter(Button.class::isInstance).map(Button.class::cast).toList();
                var first = buttons.stream().min(Comparator.comparingInt((Button b) -> b.getY())
                        .thenComparingInt(b -> b.getX())).orElseThrow();
                screen.setFocused(first);
                CreativeInput.key(screen, InputConstants.KEY_SPACE, classic);
                screen.setFocused(buttons.stream().max(Comparator.comparingInt(b -> b.getX())).orElseThrow());
                CreativeInput.key(screen, InputConstants.KEY_SPACE, classic);
            } else {
                CreativeInput.type(screen, "2451", classic);
                CreativeInput.key(screen, InputConstants.KEY_RETURN, classic);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot submit the owner dialog", failure);
        }
    }

    public boolean inserted(AbstractContainerMenu menu, Player player) {
        return menu.getSlot(0).getItem().is(input()) && player.getInventory().getItem(9).isEmpty()
                && menu.getCarried().isEmpty();
    }

    public boolean cooked(AbstractContainerMenu menu, Player player) {
        var output = menu.getSlot(2).getItem();
        return output.is(switch (this) {
            case FURNACE -> Items.STONE;
            case SMOKER -> Items.COOKED_COD;
            case BLAST -> Items.IRON_INGOT;
            default -> throw new IllegalStateException("Expected a cooking device");
        }) && output.getCount() == 1 && !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()
                && player.getInventory().getItem(10).isEmpty() && menu.getCarried().isEmpty();
    }
}
