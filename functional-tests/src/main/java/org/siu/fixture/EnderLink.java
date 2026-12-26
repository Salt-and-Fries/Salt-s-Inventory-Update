package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Two storage networks. The player deposits in one endpoint and reads from its peer. */
public enum EnderLink {
    PACK("pack", "enderthing:pack", "enderthing:key"),
    VAULT("vault", "enderthing:key_chest", "enderthing:key"),
    CHEST("chest", "enderstorage:ender_chest", "enderstorage:ender_item_storage"),
    POUCH("pouch", "enderstorage:ender_pouch", "enderstorage:ender_item_storage"),
    OWNED("owned", "enderstorage:ender_pouch", "enderstorage:ender_item_storage");

    public final String label, source, menu;
    private static final long KEY = 314;

    EnderLink(String name, String source, String menu) {
        this.label = "link-" + name;
        this.source = source;
        this.menu = menu;
    }

    public static List<EnderLink> routes(String version) {
        return version.startsWith("26.") ? List.of(PACK, VAULT) : List.of(values());
    }

    public static void seed(ServerPlayer player, Item pack) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(pack));
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 7));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean editing(Screen screen) {
        return screen != null && screen.getClass().getName().equals("dev.gigaherz.enderthing.gui.PasscodeScreen");
    }

    public static boolean selected(Screen screen, boolean typed) {
        if (!editing(screen)) return false;
        try {
            long code = screen.getClass().getField("currentCode").getLong(screen);
            return typed ? code == KEY : code >= 0 && code != KEY;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Enderthing's preview", failure);
        }
    }

    public static void type(Screen screen, String version) {
        CreativeInput.type(screen, Long.toString(KEY), version.equals("1.20.1") || version.equals("1.21.1"));
    }

    public static boolean configured(Player player) {
        return player.getInventory().countItem(Items.EMERALD) == 7 && saved(player);
    }

    public static boolean saved(Player player) {
        if (player.containerMenu != player.inventoryMenu) return false;
        try {
            return (long) Class.forName("dev.gigaherz.enderthing.KeyUtils")
                    .getMethod("getKey", ItemStack.class).invoke(null, player.getMainHandItem()) == KEY;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Enderthing's saved key", failure);
        }
    }

    public static void equip(ServerPlayer player, Item item) {
        var stack = new ItemStack(item);
        try {
            Class.forName("dev.gigaherz.enderthing.KeyUtils").getMethod("setKey", ItemStack.class, long.class)
                    .invoke(null, stack, KEY);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prime the Ender Key or Lock", failure);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.inventoryMenu.broadcastFullState();
    }

    public boolean deposits() { return this == PACK || this == CHEST; }
    private boolean block() { return this == VAULT || this == CHEST; }

    public void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, String version,
                        Function<String, Block> blocks, Function<String, Item> items) {
        if (this == PACK) {
            if (!configured(player)) throw new IllegalStateException("Ender Pack key or palette items changed");
            return;
        }
        try {
            if (block()) {
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                var block = blocks.apply(source);
                level.setBlockAndUpdate(pos, block.defaultBlockState());
                if (this == VAULT) {
                    var vault = level.getBlockEntity(pos);
                    vault.getClass().getMethod("setKey", long.class).invoke(vault, KEY);
                } else {
                    block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
                    player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 7));
                }
            } else {
                var pouch = new ItemStack(items.apply(source));
                if (this == OWNED) {
                    var freq = Class.forName("codechicken.enderstorage.api.Frequency");
                    boolean modern = version.equals("1.21.11");
                    Object value = modern ? freq.getField("DEFAULT").get(null) : freq.getConstructor().newInstance();
                    Object owned = freq.getMethod(version.equals("1.20.1") ? "setOwner" : "withOwner", Player.class)
                            .invoke(value, player);
                    freq.getMethod(modern ? "putComponent" : "writeToStack", ItemStack.class).invoke(owned, pouch);
                }
                player.setItemInHand(InteractionHand.MAIN_HAND, pouch);
            }
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot configure " + label, failure);
        }
    }

    public boolean ready(Minecraft mc, BlockPos pos, Function<String, Block> blocks, Function<String, Item> items) {
        var held = mc.player.getMainHandItem();
        return block() ? mc.level.getBlockState(pos).is(blocks.apply(source)) && held.isEmpty()
                : held.is(items.apply(source));
    }

    public void use(Minecraft mc, BlockPos pos) {
        if (block()) mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
        else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    public boolean verified(Player player, AbstractContainerMenu container) {
        if (!container.getCarried().isEmpty() || container.slots.size() <= 36) return false;
        var stack = container.getSlot(0).getItem();
        if (this == OWNED) return stack.isEmpty() && player.getInventory().countItem(Items.EMERALD) == 0;
        return stack.is(Items.EMERALD) && stack.getCount() == 7 && player.getInventory().countItem(Items.EMERALD) == 0;
    }
}
