package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class DummyFixture {
    public static final String SPAWNER = "trainingdummy:dummy_spawner";
    public static final String MENU = "trainingdummy:dummy";

    private DummyFixture() {}

    public static int place(ServerLevel level, ServerPlayer player, BlockPos pos, Item item) {
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
        var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false);
        var stack = new ItemStack(item);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK));
        player.getInventory().setItem(9, new ItemStack(Items.IRON_HELMET));
        var found = level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(0.4),
                entity -> entity.getClass().getName().equals("com.trainingdummy.entity.DummyEntity"));
        if (found.size() != 1) throw new IllegalStateException("Expected one placed Training Dummy, got " + found.size());
        if (!found.get(0).addEffect(new MobEffectInstance(MobEffects.GLOWING, 2400)))
            throw new IllegalStateException("Failed to give dummy a clearable effect");
        return found.get(0).getId();
    }

    public static void health(Screen screen, String version) {
        boolean classic = version.equals("1.21.1");
        CreativeInput.tap(screen, InputConstants.KEY_END, classic);
        for (int i = 0; i < 2; i++) CreativeInput.tap(screen, InputConstants.KEY_BACKSPACE, classic);
        CreativeInput.type(screen, "35", classic);
    }

    public static boolean settings(Object screen) {
        return screen != null && screen.getClass().getName().equals("com.trainingdummy.client.DummySettingsScreen");
    }

    public static boolean configured(ServerLevel level, int id) {
        if (!(level.getEntity(id) instanceof LivingEntity dummy)) return false;
        try {
            Class<?> type = dummy.getClass();
            return !dummy.hasEffect(MobEffects.GLOWING)
                    && (double) type.getMethod("getMaxHealthOverride").invoke(dummy) == 35
                    && (boolean) type.getMethod("isDisplayMetricCustomized").invoke(dummy)
                    && !type.getMethod("getDisplayMetric").invoke(dummy).toString().equals("PER_HIT");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read Training Dummy settings", e);
        }
    }

    public static boolean menu(AbstractContainerMenu menu) {
        return menu.getClass().getName().equals("com.trainingdummy.menu.DummyMenu")
                && menu.slots.size() >= 42 && menu.getSlot(0).mayPlace(new ItemStack(Items.IRON_HELMET));
    }

    public static boolean equipped(ServerLevel level, ServerPlayer player, int id) {
        return level.getEntity(id) instanceof LivingEntity dummy
                && dummy.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET)
                && player.getInventory().getItem(9).isEmpty()
                && player.inventoryMenu.getCarried().isEmpty();
    }
}
