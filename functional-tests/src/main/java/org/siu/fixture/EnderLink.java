package org.siu.fixture;

import java.util.List;
import java.util.UUID;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Two storage networks. The player deposits in one endpoint and reads from its peer. */
public enum EnderLink {
    PACK("pack", "enderthing:pack", "enderthing:key"),
    VAULT("vault", "enderthing:key_chest", "enderthing:key"),
    PRIVATE("private", "enderthing:pack", "enderthing:key"),
    BOUND("bound", "enderthing:key_chest", "enderthing:key"),
    OTHER("other", "enderthing:key_chest", "enderthing:key"),
    GLOBAL("global", "enderthing:pack", "enderthing:key"),
    CHEST("chest", "enderstorage:ender_chest", "enderstorage:ender_item_storage"),
    RETUNED("retuned", "enderstorage:ender_chest", "enderstorage:ender_item_storage"),
    POUCH("pouch", "enderstorage:ender_pouch", "enderstorage:ender_item_storage"),
    OWNED("owned", "enderstorage:ender_pouch", "enderstorage:ender_item_storage");

    public final String label, source, menu;
    private static final long KEY = 314;
    private static final UUID OTHER_OWNER = UUID.fromString("32b306d8-f063-44b7-87f1-c6d48f52d7b3");

    EnderLink(String name, String source, String menu) {
        this.label = "link-" + name;
        this.source = source;
        this.menu = menu;
    }

    public static List<EnderLink> routes(String version) {
        return version.startsWith("26.") ? List.of(PACK, VAULT, PRIVATE, BOUND, OTHER, GLOBAL) : List.of(values());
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
        equip(player, item, false, null);
    }

    private static void equip(ServerPlayer player, Item item, boolean personal, UUID owner) {
        var stack = new ItemStack(item);
        try {
            var keys = Class.forName("dev.gigaherz.enderthing.KeyUtils");
            keys.getMethod("setKey", ItemStack.class, long.class).invoke(null, stack, KEY);
            if (personal) keys.getMethod("setPrivate", ItemStack.class, boolean.class).invoke(null, stack, true);
            if (owner != null) keys.getMethod("setBound", ItemStack.class, UUID.class).invoke(null, stack, owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prime the Ender Key or Lock", failure);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.inventoryMenu.broadcastFullState();
    }

    public boolean deposits() { return this == PACK || this == CHEST || this == PRIVATE; }
    public int storageSlots(String version) {
        if (!menu.startsWith("enderstorage:")) return 27;
        return switch (version) {
            case "1.20.1" -> 9;
            case "1.21.11" -> 54;
            default -> 27;
        };
    }
    public boolean boundLock() { return this == BOUND || this == OTHER; }
    private boolean block() { return this == VAULT || frequencyChest() || boundLock(); }

    public boolean installed(ServerPlayer player, ServerLevel level, BlockPos pos) {
        var chest = level.getBlockEntity(pos);
        if (chest == null) return false;
        try {
            var type = chest.getClass();
            return (boolean) type.getMethod("isPrivate").invoke(chest)
                    && (long) type.getMethod("getKey").invoke(chest) == KEY
                    && (this == BOUND ? player.getUUID() : OTHER_OWNER).equals(type.getMethod("getPlayerBound").invoke(chest));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + label, failure);
        }
    }

    private static Object ownedFrequency(Player player, String version, Class<?> freq) throws ReflectiveOperationException {
        Object value = version.equals("1.21.11") ? freq.getField("DEFAULT").get(null) : freq.getConstructor().newInstance();
        return freq.getMethod(version.equals("1.20.1") ? "setOwner" : "withOwner", Player.class).invoke(value, player);
    }

    /** Change the block's channel without replacing the existing menu's storage. */
    public static void retune(ServerPlayer player, ServerLevel level, BlockPos pos, String version) {
        try {
            var freq = Class.forName("codechicken.enderstorage.api.Frequency");
            var chest = level.getBlockEntity(pos);
            chest.getClass().getMethod("setFreq", freq).invoke(chest, ownedFrequency(player, version, freq));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change the active Ender Chest channel", failure);
        }
    }

    public void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, String version,
                        Function<String, Block> blocks, Function<String, Item> items) {
        if (this == PACK) {
            if (!configured(player)) throw new IllegalStateException("Ender Pack key or palette items changed");
            return;
        }
        if (this == RETUNED) return;
        if (this == PRIVATE || this == GLOBAL) {
            if (this == PRIVATE) player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 11));
            equip(player, items.apply(source), this == PRIVATE, null);
            return;
        }
        if (boundLock()) {
            level.setBlockAndUpdate(pos, blocks.apply("minecraft:ender_chest").defaultBlockState());
            equip(player, items.apply("enderthing:lock"), true, this == BOUND ? player.getUUID() : OTHER_OWNER);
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
                    var owned = ownedFrequency(player, version, freq);
                    freq.getMethod(version.equals("1.21.11") ? "putComponent" : "writeToStack", ItemStack.class).invoke(owned, pouch);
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
        if (boundLock()) return mc.level.getBlockState(pos).is(blocks.apply("minecraft:ender_chest"))
                && held.is(items.apply("enderthing:lock")) && saved(mc.player);
        if (this == PRIVATE) return held.is(items.apply(source)) && saved(mc.player)
                && mc.player.getInventory().countItem(Items.DIAMOND) == 11;
        return block() ? mc.level.getBlockState(pos).is(blocks.apply(source)) && held.isEmpty()
                : held.is(items.apply(source));
    }

    public boolean frequencyChest() {
        return this == CHEST || this == RETUNED;
    }

    public static void aim(Minecraft mc, BlockPos pos) {
        // Aim at the body, below the small coloured pads on the lid.
        HostedInput.aim(mc, Vec3.atCenterOf(pos).add(0, -0.2, 0));
    }

    public static boolean targeted(Minecraft mc, BlockPos pos) {
        return mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && hit.getBlockPos().equals(pos) && !mc.player.isCrouching();
    }

    /** Ender Storage retraces on the server regardless of the hit sent by the client. */
    public static void confirmAim(ServerPlayer player, BlockPos pos) {
        try {
            var tracer = Class.forName("codechicken.lib.raytracer.RayTracer");
            var hit = (BlockHitResult) tracer.getMethod("retrace", Player.class).invoke(null, player);
            if (!Class.forName("codechicken.lib.raytracer.SubHitBlockHitResult").isInstance(hit)
                    || !hit.getBlockPos().equals(pos) || player.isCrouching()) {
                throw new IllegalStateException("Expected an Ender Chest sub-hit at " + pos + ", got " + hit
                        + " from " + player.getEyePosition() + " looking " + player.getViewVector(1.0f));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the Ender Storage hit", failure);
        }
    }

    public void use(Minecraft mc, BlockPos pos) {
        if (frequencyChest()) {
            if (!targeted(mc, pos)) throw new IllegalStateException("Lost the Ender Chest under the crosshair");
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, (BlockHitResult) mc.hitResult);
        } else if (block()) mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, pos));
        else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
    }

    /** Distinguish client and server cache ownership from the title and slot data. */
    public boolean legacyOwner(Player player, AbstractContainerMenu container) {
        try {
            Object storage = container.getClass().getField("chestInv").get(container);
            Object frequency = storage.getClass().getField("freq").get(storage);
            var type = frequency.getClass();
            Object uuid = type.getMethod("getOwner").invoke(frequency);
            Object name = type.getMethod("getOwnerName").invoke(frequency);
            if (this == RETUNED || this == OWNED)
                return player.getUUID().equals(uuid) && name instanceof net.minecraft.network.chat.Component owner
                        && owner.getString().equals(player.getName().getString());
            return uuid == null && name == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the Forge channel owner", failure);
        }
    }

    public boolean verified(Player player, AbstractContainerMenu container) {
        if (!container.getCarried().isEmpty() || container.slots.size() <= 36
                || player.getInventory().countItem(Items.EMERALD) != 0 || player.getInventory().countItem(Items.DIAMOND) != 0)
            return false;
        for (int cell = 1; cell < container.slots.size() - 36; cell++)
            if (container.getSlot(cell).hasItem()) return false;
        var stack = container.getSlot(0).getItem();
        if (this == OWNED || this == RETUNED || this == OTHER) return stack.isEmpty();
        if (this == PRIVATE || this == BOUND) return stack.is(Items.DIAMOND) && stack.getCount() == 11;
        return stack.is(Items.EMERALD) && stack.getCount() == 7;
    }
}
