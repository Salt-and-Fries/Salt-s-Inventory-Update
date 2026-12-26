package org.siu.fixture;

import java.util.Locale;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Identical publisher block use, upgrade, slot contents and placement on both clients. */
public enum KitchenFixture {
    COUNTER("counter", "counter", 0),
    FRIDGE("white_fridge", "fridge", 0),
    DOUBLE_FRIDGE("red_fridge", "fridge", 53),
    SPICE_RACK("spice_rack", "spice_rack", 8),
    FRUIT_BASKET("fruit_basket", "fruit_basket", 0),
    OVEN("black_oven", "oven", 3),
    ELECTRIC_OVEN("white_oven", "oven", 3),
    COOKIE_JAR("cookie_jar", "cookie_jar", 4),
    CHICKEN_SINK("chicken_sink", "chicken_sink", 0);

    private static final String PREFIX = "cookingforblockheads:";
    public final String label, block, menu;
    public final int slot;

    KitchenFixture(String block, String menu, int slot) {
        label = "kitchen-" + name().toLowerCase(Locale.ROOT);
        this.block = PREFIX + block;
        this.menu = PREFIX + menu;
        this.slot = slot;
    }

    public static KitchenFixture find(String label) {
        return valueOf(label.substring("kitchen-".length()).toUpperCase(Locale.ROOT));
    }

    public String block(String version) {
        if (!version.equals("1.20.1")) return block;
        return switch (this) {
            case FRIDGE, DOUBLE_FRIDGE -> PREFIX + "fridge";
            case ELECTRIC_OVEN -> PREFIX + "oven";
            default -> block;
        };
    }

    // Both 1.20.1 and 26.x deliver directly to inventory. 1.21.x uses the cursor.
    public static boolean cursorBatch(String version) {
        return version.startsWith("1.21.");
    }

    public boolean supported(String version) {
        return version.startsWith("26.") || (this != COOKIE_JAR && this != CHICKEN_SINK);
    }

    public void place(Level level, BlockPos pos, ServerPlayer player, Block appliance, Function<String, Item> items) {
        player.getInventory().clearContent();
        // Colored replacements preserve the old appliance's inventory on recent versions.
        // Remove the previous fixture fully before placing an independent oven or fridge.
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        // Breaking a stocked appliance can drop its test items into the player's
        // emptied hand after clearContent(). Keep the next block-use fixture isolated.
        for (var drop : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(pos).inflate(1, 2, 1),
                entity -> entity instanceof net.minecraft.world.entity.item.ItemEntity)) drop.discard();
        level.setBlock(pos, appliance.defaultBlockState(), 3);
        appliance.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(appliance));
        if (this == DOUBLE_FRIDGE) {
            level.setBlock(pos.above(), appliance.defaultBlockState(), 3);
            appliance.setPlacedBy(level, pos.above(), level.getBlockState(pos.above()), player, new ItemStack(appliance));
        }
        if (upgrade() != null) player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(upgrade())));
        player.inventoryMenu.broadcastFullState();
    }

    public static final String BOARD = "cutting-board", BOARD_ID = PREFIX + "cutting_board";

    public static void boardStock(ServerPlayer player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.OAK_LOG));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean planks(ItemStack stack) {
        return stack.getItem() == Items.OAK_PLANKS && stack.getCount() == 4;
    }

    public static boolean delivered(net.minecraft.world.entity.player.Player player, AbstractContainerMenu menu) {
        return menu.getCarried().isEmpty() && !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()
                && planks(player.getInventory().getItem(9)) && player.getInventory().countItem(Items.OAK_LOG) == 0;
    }

    public static void ingredients(ServerPlayer player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.WHEAT, 6));
        player.inventoryMenu.broadcastFullState();
    }

    public static int recipe(AbstractContainerMenu menu, String label) {
        for (int i = 0; i < 12; i++) {
            var stack = menu.getSlot(i).getItem();
            if (!stack.isEmpty() && (label.endsWith("no_filter_edition") || stack.getItem() == Items.BREAD))
                return i;
        }
        return -1;
    }

    public static boolean selected(AbstractContainerMenu menu, String label) {
        int wheat = 0;
        for (int i = 12; i < 21; i++) {
            var stack = menu.getSlot(i).getItem();
            if (!stack.isEmpty() && label.endsWith("no_filter_edition")) return true;
            if (stack.getItem() == Items.WHEAT) wheat++;
        }
        return wheat == 3;
    }

    public static boolean crafts(String label) {
        return label.equals("cookbook-table") || label.equals("cookbook-crafting_book");
    }

    public static boolean cursorBread(ItemStack stack) {
        return stack.getItem() == Items.BREAD && stack.getCount() == 2;
    }

    public static boolean crafted(net.minecraft.world.entity.player.Player player) {
        int bread = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.getItem() == Items.WHEAT) return false;
            if (stack.getItem() == Items.BREAD) bread += stack.getCount();
        }
        return bread == 2;
    }

    public String upgrade() {
        return switch (this) {
            case ELECTRIC_OVEN -> PREFIX + "heating_unit";
            case DOUBLE_FRIDGE -> PREFIX + "preservation_chamber";
            default -> null;
        };
    }

    public static BlockHitResult basketHit(Minecraft client, BlockPos pos) {
        // The basket occupies only the bottom 1.6 pixels of the block.
        var hit = client.level.clip(new ClipContext(client.player.getEyePosition(), Vec3.atCenterOf(pos).add(0, -0.45, 0),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, client.player));
        if (!client.player.getMainHandItem().isEmpty() || hit.getType() != HitResult.Type.BLOCK || !pos.equals(hit.getBlockPos()))
            throw new IllegalStateException("Invalid fruit basket use " + hit + " with " + client.player.getMainHandItem());
        return hit;
    }

    public void install(Minecraft client, BlockPos pos) {
        var held = client.player.getMainHandItem();
        if (held.isEmpty()) throw new IllegalStateException("Missing " + upgrade());
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(-0.5, 0, 0), Direction.WEST, pos, false);
        if (!client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit).consumesAction())
            throw new IllegalStateException("Could not apply " + upgrade());
    }

    private Item sample() {
        return switch (this) {
            case OVEN, ELECTRIC_OVEN -> Items.COAL;
            case CHICKEN_SINK -> Items.WHEAT_SEEDS;
            case COOKIE_JAR -> Items.COOKIE;
            default -> Items.CARROT;
        };
    }

    public void seed(AbstractContainerMenu owner) {
        int cells = owner.slots.size() - 36;
        boolean valid = switch (this) {
            case COUNTER -> cells == 27 || cells == 54;
            case DOUBLE_FRIDGE -> cells == 54;
            case FRIDGE, FRUIT_BASKET -> cells == 27;
            case OVEN, ELECTRIC_OVEN -> cells == 20 && owner.getSlot(0).x == (this == OVEN ? 84 : 79);
            case SPICE_RACK -> cells == 9;
            case COOKIE_JAR -> cells == 5;
            case CHICKEN_SINK -> cells == 6;
        };
        var target = owner.getSlot(slot);
        var stack = new ItemStack(sample(), 3);
        if (!valid || !target.mayPlace(stack) || target.hasItem())
            throw new IllegalStateException("Unexpected " + label + " inventory with " + cells + " cells, x="
                    + owner.getSlot(0).x + ", target=" + target.getItem() + ", accepts=" + target.mayPlace(stack));
        target.set(stack);
        owner.broadcastChanges();
    }

    /** Move the tested coal back after the desktop's quick transfer. The
     * original observer leaves the same three coal in the fuel well. */
    public static void bake(AbstractContainerMenu menu, ServerPlayer player) {
        var fuel = menu.getSlot(3);
        if (!fuel.hasItem()) {
            for (int index = 0; index < 36; index++) {
                var stack = player.getInventory().getItem(index);
                if (stack.getItem() == Items.COAL) {
                    fuel.set(player.getInventory().removeItem(index, 3));
                    break;
                }
            }
        }
        if (!fuel.getItem().is(Items.COAL) || fuel.getItem().getCount() != 3 || menu.getSlot(0).hasItem())
            throw new IllegalStateException("Oven stock changed before baking");
        menu.getSlot(0).set(new ItemStack(Items.POTATO));
    }

    public static boolean cooking(AbstractContainerMenu menu, String version) {
        return menu.getSlot(3).getItem().getCount() == 2 && preview(menu, version);
    }

    static boolean preview(AbstractContainerMenu menu, String version) {
        var input = menu.getSlot(7).getItem();
        if (input.getItem() != Items.POTATO) return false;
        try {
            var oven = menu.getClass().getMethod("getOven").invoke(menu);
            float progress = ((Number) oven.getClass().getMethod("getCookProgress", int.class).invoke(oven, 0)).floatValue();
            // Newer previews are supplied by a per-menu publisher reply. The
            // 1.20.1 client instead resolves the displayed icon from its oven.
            var preview = version.equals("1.20.1")
                    ? oven.getClass().getMethod("getSmeltingResult", ItemStack.class).invoke(oven, input)
                    : ((java.util.List<?>) menu.getClass().getMethod("getResultItems").invoke(menu)).get(0);
            return progress > 0.15f && preview instanceof ItemStack stack && stack.getItem() == Items.BAKED_POTATO;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the publisher's oven preview", e);
        }
    }

    public static boolean baked(AbstractContainerMenu menu) {
        var output = menu.getSlot(4).getItem();
        return output.getItem() == Items.BAKED_POTATO && output.getCount() == 1
                && menu.getSlot(3).getItem().is(Items.COAL) && menu.getSlot(3).getItem().getCount() == 2
                && !menu.getSlot(7).hasItem() && !menu.getSlot(0).hasItem();
    }

    /** Reuse the original block entity. A fresh client menu must pick up the live preview or upper fridge contents. */
    public void reopen(Minecraft client, BlockPos pos) {
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, -0.5), Direction.NORTH, pos, false));
    }

    public boolean restored(AbstractContainerMenu menu, String version) {
        return menu.getCarried().isEmpty() && switch (this) {
            case DOUBLE_FRIDGE -> loaded(menu) && !menu.getSlot(26).hasItem();
            case OVEN -> cooking(menu, version);
            default -> throw new IllegalArgumentException("No persistence scenario for " + this);
        };
    }

    public boolean loaded(AbstractContainerMenu owner) {
        var stack = owner.getSlot(slot).getItem();
        return stack.getCount() == 3 && stack.is(sample()) && owner.getCarried().isEmpty();
    }

    public boolean transferred(AbstractContainerMenu owner, ServerPlayer player) {
        return owner.getSlot(slot).getItem().isEmpty() && owner.getCarried().isEmpty()
                && player.getInventory().countItem(sample()) == 3;
    }
}
