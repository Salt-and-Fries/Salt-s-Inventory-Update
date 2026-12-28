package org.siu.fixture;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Track the contents of a carried block and the stored time shown on a working bottle. */
public final class CarryTools {
    private static final String PARCEL = "packingtape:packaged_block";
    private static final String BOTTLE = "tiab:time_in_a_bottle";
    private static final InteractionHand HAND = InteractionHand.MAIN_HAND;
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final boolean fabric;
    private BlockPos pos;
    private int stored;
    private CompletableFuture<Void> pending;

    public CarryTools(String version, boolean fabric) {
        this.version = version;
        this.fabric = fabric;
    }

    public void schedule(HostedSteps steps, Consumer<String> world, Consumer<String> inventory) {
        if (!fabric) parcel(steps, world, inventory);
        if (!version.equals("1.21.11")) bottle(steps, world, inventory);
    }

    private void parcel(HostedSteps steps, Consumer<String> world, Consumer<String> inventory) {
        steps.add("parcel-equip", () -> equip("packingtape:tape", p -> {
            p.getInventory().setItem(9, new ItemStack(Items.PAPER, 8));
            p.level().setBlock(pos, Blocks.BARREL.defaultBlockState(), 3);
            var barrel = (BarrelBlockEntity) p.level().getBlockEntity(pos);
            barrel.setItem(4, new ItemStack(Items.EMERALD, 7));
            barrel.setChanged();
        }), () -> done() && held("packingtape:tape") && mc.level.getBlockEntity(pos) instanceof BarrelBlockEntity,
                () -> {}, 8);
        steps.add("parcel-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 6);
        steps.add("parcel-packed", this::use, this::packed, () -> {
            world.accept("parcel-packed");
            mc.options.keyShift.setDown(false);
        }, 10);
        steps.add("parcel-break", () -> server(p -> {
            var level = p.level();
            p.setItemInHand(HAND, ItemStack.EMPTY);
            if (!level.destroyBlock(pos, true)) throw new IllegalStateException("Cannot break parcel");
            var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(1));
            if (drops.size() != 1 || !item(drops.get(0).getItem(), PARCEL))
                throw new IllegalStateException("Expected one packaged barrel, got " + drops);
            var drop = drops.get(0);
            drop.setNoPickUpDelay();
            drop.playerTouch(p);
            p.inventoryMenu.broadcastFullState();
        }), () -> done() && !mc.player.isCrouching() && held(PARCEL) && mc.level.isEmptyBlock(pos), () -> {}, 8);
        inventory.accept("parcel-item");
        steps.add("parcel-place", () -> mc.gameMode.useItemOn(mc.player, HAND,
                new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false)),
                () -> packed() && mc.player.getMainHandItem().isEmpty(), () -> {}, 8);
        steps.add("parcel-restored", this::use, () -> mc.level.getBlockEntity(pos) instanceof BarrelBlockEntity,
                () -> world.accept("parcel-restored"), 10);
        steps.add("parcel-server", () -> server(p -> {
            if (!(p.level().getBlockEntity(pos) instanceof BarrelBlockEntity barrel)
                    || !barrel.getItem(4).is(Items.EMERALD) || barrel.getItem(4).getCount() != 7
                    || !p.getMainHandItem().isEmpty() || p.containerMenu != p.inventoryMenu)
                throw new IllegalStateException("Barrel contents, hand or menu changed on unpack");
        }), this::done, () -> {}, 5);
    }

    private void bottle(HostedSteps steps, Consumer<String> world, Consumer<String> inventory) {
        steps.add("time-equip", () -> equip(BOTTLE, p -> {
            p.level().setBlock(pos, Blocks.FURNACE.defaultBlockState(), 3);
            String command = version.equals("1.20.1") ? "tiab addTime 3661" : "tiab time add @s 3661";
            mc.getSingleplayerServer().getCommands().performPrefixedCommand(p.createCommandSourceStack(), command);
        }), () -> done() && held(BOTTLE) && mc.level.getBlockState(pos).is(Blocks.FURNACE), () -> {}, 8);
        inventory.accept("time-full");
        // Bypass the furnace's own right-click menu, just as when using the bottle in survival.
        steps.add("time-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 6);
        steps.add("time-accelerated", this::use, () -> accelerated(mc.level), () -> {
            world.accept("time-accelerated");
            mc.options.keyShift.setDown(false);
        }, 10);
        steps.add("time-server", () -> server(p -> {
            if (!accelerated(p.level()) || !item(p.getMainHandItem(), BOTTLE) || p.containerMenu != p.inventoryMenu)
                throw new IllegalStateException("Server did not keep a single accelerator and bottle");
        }), () -> done() && !mc.player.isCrouching(), () -> {}, 5);
        inventory.accept("time-used");
    }

    private void equip(String id, Consumer<ServerPlayer> prepare) {
        pos = mc.player.blockPosition().east(2);
        mc.player.setYRot(-90);
        mc.player.setXRot(24);
        server(p -> {
            p.setGameMode(GameType.SURVIVAL);
            p.getInventory().clearContent();
            p.setItemInHand(HAND, new ItemStack(BuiltInRegistries.ITEM.stream()
                    .filter(i -> BuiltInRegistries.ITEM.getKey(i).toString().equals(id)).findFirst().orElseThrow()));
            prepare.accept(p);
            p.inventoryMenu.broadcastFullState();
        });
    }

    private boolean accelerated(Level level) {
        return level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(pos).inflate(1),
                e -> e.getClass().getSimpleName().equals("TimeAcceleratorEntity")).size() == 1;
    }

    private boolean packed() {
        return BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(pos).getBlock()).toString().equals(PARCEL);
    }

    private boolean held(String id) {
        return item(mc.player.getMainHandItem(), id);
    }

    private static boolean item(ItemStack stack, String id) {
        return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(id);
    }

    private void use() {
        mc.gameMode.useItemOn(mc.player, HAND, HostedInput.hit(mc, pos));
    }

    private void server(Consumer<ServerPlayer> action) {
        var server = mc.getSingleplayerServer();
        pending = CompletableFuture.runAsync(() -> action.accept(server.getPlayerList().getPlayers().get(0)), server);
    }

    private boolean done() {
        if (!pending.isDone()) return false;
        pending.join();
        return true;
    }

    public void tooltip(String name) {
        var lines = Screen.getTooltipFromItem(mc, mc.player.getMainHandItem()).stream().map(c -> c.getString()).toList();
        if (name.equals("parcel-item")) {
            if (!held(PARCEL) || lines.stream().noneMatch(s -> s.contains("Contains: Barrel")))
                throw new IllegalStateException("Missing packed contents " + lines);
            return;
        }
        var time = Pattern.compile("Stored time ([0-9]+):([0-9]+):([0-9]+)").matcher(String.join(" ", lines));
        if (!held(BOTTLE) || !time.find() || lines.stream().noneMatch(s -> s.contains("Total accumulated time")))
            throw new IllegalStateException("Missing bottle time " + lines);
        int seconds = Integer.parseInt(time.group(1)) * 3600 + Integer.parseInt(time.group(2)) * 60
                + Integer.parseInt(time.group(3));
        if (name.equals("time-full")) {
            if (seconds < 3661) throw new IllegalStateException("Bottle did not accumulate time " + lines);
            stored = seconds;
        } else if (seconds >= stored) {
            throw new IllegalStateException("Accelerator did not spend stored time " + lines);
        }
    }
}
