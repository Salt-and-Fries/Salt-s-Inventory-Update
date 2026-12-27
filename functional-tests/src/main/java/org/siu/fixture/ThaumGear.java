package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;

/** The publisher serializes a pouch or jar into the original device on removal. */
public enum ThaumGear {
    POUCH("pouch", "focus_pouch", "thaumaturge:focus_1", 17),
    HARNESS("harness", "thaumostatic_harness", "thaumaturge:jar_normal", 0),
    MIRROR("mirror", "hand_mirror", "minecraft:diamond", 0);

    private static final String TT = "com.leclowndu93150.thaumaturge.";
    public static final String DESTINATION = "thaumaturge:mirror";
    public final String label, id, sample;
    public final int cell;

    ThaumGear(String name, String item, String sample, int cell) {
        label = "gear-" + name;
        id = "thaumaturge:" + item;
        this.sample = sample;
        this.cell = cell;
    }

    public void seed(String version, ServerPlayer player, ServerLevel level, BlockPos at, Block mirror,
            Function<String, Item> items) {
        if (this == HARNESS && version.equals("1.21.1")) requireProduction();
        if (this == POUCH) ThaumFixture.unlock(player);
        if (this == MIRROR) {
            level.setBlock(at.below(), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(at, mirror.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP), 3);
        }
        var stack = new ItemStack(items.apply(sample));
        if (this == HARNESS) fillJar(stack, level);
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(items.apply(id)));
        player.getInventory().setItem(9, stack);
        player.getInventory().setItem(11, new ItemStack(items.apply(id)));
        player.inventoryMenu.broadcastFullState();
    }

    private static void requireProduction() {
        try {
            boolean production = Class.forName("net.neoforged.fml.loading.FMLEnvironment")
                    .getField("production").getBoolean(null);
            boolean ide = Class.forName("net.minecraft.SharedConstants").getField("IS_RUNNING_IN_IDE").getBoolean(null);
            System.out.println("THAUM_GEAR production=" + production + " ide=" + ide);
            if (!production || ide) throw new IllegalStateException("Expected production NeoForge client");
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Cannot identify NeoForge mode", error); }
    }

    private static void fillJar(ItemStack jar, Level level) {
        try {
            var key = Class.forName(TT + "api.aspect.TTAspects").getField("POTENTIA").get(null);
            var aspect = Class.forName(TT + "api.aspect.Aspects")
                    .getMethod("resolve", Level.class, ResourceKey.class).invoke(null, level, key);
            var list = Class.forName(TT + "api.aspect.AspectList");
            var amount = Class.forName(TT + "api.aspect.AspectInstance").getConstructor(Holder.class, int.class)
                    .newInstance(aspect, 37);
            var fuel = list.getMethod("ofEntries", List.class).invoke(null, List.of(amount));
            var adapter = Class.forName(TT + "content.essentia.item.ComponentEssentia");
            var contents = adapter.getMethod("jar", ItemStack.class).invoke(null, jar);
            adapter.getMethod("setAspects", list).invoke(contents, fuel);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Missing Potentia", error); }
    }

    public static void bind(BlockPos pos) {
        var mc = Minecraft.getInstance();
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.outlineHit(mc, pos));
    }

    public void open(boolean offhand) {
        var mc = Minecraft.getInstance();
        mc.gameMode.useItem(mc.player, offhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
    }

    public boolean ready(Player player, boolean offhand, Function<String, Item> items) {
        var source = offhand ? player.getOffhandItem() : player.getMainHandItem();
        return source.is(items.apply(id)) && player.getInventory().getItem(11).is(source.getItem())
                && (offhand ? player.getMainHandItem().isEmpty() && saved(source, items)
                        : player.getInventory().getItem(9).is(items.apply(sample)));
    }

    private ItemStack content(ItemStack source) {
        try {
            if (this == POUCH) {
                var entries = (List<?>) Class.forName(TT + "content.casters.FocusPouchItem")
                        .getMethod("getInventory", ItemStack.class).invoke(null, source);
                if (entries.size() != 18) throw new IllegalStateException("Unexpected pouch size");
                for (int i = 0; i < 18; i++)
                    if (i != cell && !((ItemStack) entries.get(i)).isEmpty())
                        throw new IllegalStateException("Unexpected focus in cell " + i);
                return (ItemStack) entries.get(cell);
            }
            return (ItemStack) Class.forName(TT + "content.equipment.hover.ThaumostaticHarnessItem")
                    .getMethod("getJar", ItemStack.class).invoke(null, source);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Missing held contents", error); }
    }

    private boolean saved(ItemStack source, Function<String, Item> items) {
        var stack = content(source);
        return stack.is(items.apply(sample)) && stack.getCount() == 1 && (this != HARNESS || fuel(stack));
    }

    private static boolean fuel(ItemStack jar) {
        try {
            var adapter = Class.forName(TT + "content.essentia.item.ComponentEssentia");
            var contents = adapter.getMethod("jar", ItemStack.class).invoke(null, jar);
            var aspects = adapter.getMethod("getAspects").invoke(contents);
            var entries = (List<?>) aspects.getClass().getMethod("entries").invoke(aspects);
            if (entries.size() != 1) return false;
            var entry = entries.get(0);
            return (int) entry.getClass().getMethod("amount").invoke(entry) == 37
                    && (boolean) Class.forName(TT + "content.equipment.hover.ThaumostaticHarnessItem")
                        .getMethod("isFuelJar", ItemStack.class).invoke(null, jar);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException("Invalid fuel", error); }
    }

    public void toOffhand(ServerPlayer player, Function<String, Item> items) {
        var source = player.getMainHandItem();
        if (!saved(source, items) || !content(player.getInventory().getItem(11)).isEmpty()
                || player.getInventory().countItem(items.apply(sample)) != 0 || !player.getOffhandItem().isEmpty())
            throw new IllegalStateException(label + " did not persist its only sample");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setItemInHand(InteractionHand.OFF_HAND, source);
        player.inventoryMenu.broadcastFullState();
    }

    public boolean balanced(Player player, AbstractContainerMenu menu, boolean taken, Function<String, Item> items) {
        var stack = menu.getSlot(cell).getItem();
        var expected = items.apply(sample);
        return menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && player.getInventory().countItem(expected) == (taken ? 1 : 0)
                && (taken || this == MIRROR ? stack.isEmpty()
                    : stack.is(expected) && stack.getCount() == 1 && (this != HARNESS || fuel(stack)));
    }

    public boolean returned(ServerPlayer player, BlockPos at, Function<String, Item> items) {
        var inventory = player.getInventory();
        if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                || inventory.countItem(items.apply(id)) != 2 || !inventory.getItem(11).is(items.apply(id))) return false;
        if (this == MIRROR) {
            var drops = player.level().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(4)).stream()
                    .filter(e -> e.getItem().is(Items.DIAMOND)).mapToInt(e -> e.getItem().getCount()).sum();
            return drops == 1 && inventory.countItem(Items.DIAMOND) == 0 && player.getMainHandItem().hasFoil();
        }
        return content(player.getOffhandItem()).isEmpty() && content(inventory.getItem(11)).isEmpty()
                && inventory.countItem(items.apply(sample)) == 1 && inventory.getItem(9).is(items.apply(sample))
                && (this != HARNESS || fuel(inventory.getItem(9)));
    }
}
