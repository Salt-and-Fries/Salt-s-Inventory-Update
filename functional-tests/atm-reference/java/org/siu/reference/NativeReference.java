package org.siu.reference;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/** Comparison fixture. The installed client and server own screen creation, interaction and rendering. */
@Mod("atm_ui_reference")
public final class NativeReference {
    private static final String CABLE = "powah-energy_cable";
    private static final String BOUNDARY = CABLE + "-synthetic-boundary";
    private record Plan(String scenario, String minecraft, LinkedHashMap<String, String> blocks) {}
    private record Step(String name, Runnable start, BooleanSupplier ready, int ticks, Runnable finish) {}
    private record Frame(String block, String screen, String menu, int slots, double guiScale, long elapsedMs) {}

    private final Path output = Path.of(System.getenv("ATM_REFERENCE_OUTPUT"));
    private final Gson gson = new Gson();
    private final Plan plan;
    private final Map<String, String> loaded = new TreeMap<>();
    private final Map<String, Frame> frames = new LinkedHashMap<>();
    private final List<String> closed = new ArrayList<>();
    private final ArrayDeque<Step> steps = new ArrayDeque<>();
    private final long started = System.currentTimeMillis();
    private Minecraft mc;
    private CompletableFuture<Void> pending = CompletableFuture.completedFuture(null);
    private BlockPos origin;
    private Slot waterSlot;
    private long deadline;
    private int ticks, settled;
    private Step step;
    private boolean finished;

    public NativeReference() throws IOException {
        plan = gson.fromJson(Files.readString(output.resolve("plan.json")), Plan.class);
        Files.createDirectory(output.resolve("screenshots"));
        schedule();
        NeoForge.EVENT_BUS.addListener(this::tick);
    }

    private void schedule() {
        // Match InWorldGameplayHarness world, placement, click and settling intervals.
        steps.add(new Step("world-create-and-connect", this::createWorld,
                () -> mc.player != null && mc.level != null && mc.getSingleplayerServer() != null, 40, () -> {}));
        steps.add(new Step("dismiss-loading-screen", () -> Client.screen(mc, null),
                () -> Client.screen(mc) == null, 15, () -> {}));
        steps.add(new Step("world-fixture", () -> server(this::platform), () -> origin != null, 10, () -> {}));
        if (plan.scenario.startsWith("atm")) inventory("pack-inventory", 20);
        if (plan.scenario.equals("tanks")) {
            steps.add(new Step("tank-seed", () -> server(p -> {
                p.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
                p.inventoryMenu.broadcastChanges();
            }), () -> mc.player.getInventory().getItem(9).is(Items.WATER_BUCKET) && mc.player.getMainHandItem().isEmpty(),
                    8, () -> {}));
        }
        plan.blocks.forEach((name, id) -> {
            if (!name.equals(BOUNDARY)) container(name, id);
        });
        steps.add(new Step("resource-pack-reload", () -> pending = mc.reloadResourcePacks(),
                () -> !Client.overlay(mc), 15, () -> {}));
        inventory("inventory-after-resource-reload", 10);
        // This deliberately synthetic hit can disconnect the upstream game. Keep it last.
        if (plan.blocks.containsKey(BOUNDARY)) container(BOUNDARY, plan.blocks.get(BOUNDARY));
    }

    private void inventory(String name, int delay) {
        steps.add(new Step(name, () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, delay, () -> capture(name, "")));
        close(name, false);
    }

    private void container(String name, String id) {
        steps.add(new Step("fixture-" + name, () -> server(p -> {
            place(p, id);
            if (name.equals(CABLE)) {
                var level = Client.level(p);
                var pos = origin.south();
                var cell = Client.block("powah:energy_cell_basic");
                level.setBlock(pos, cell.defaultBlockState(), 3);
                cell.setPlacedBy(level, pos, level.getBlockState(pos), p, new ItemStack(cell.asItem()));
            }
        }),
                () -> mc.level.getBlockState(origin).getBlock() == Client.block(id), 8, () -> {}));
        steps.add(new Step("open-" + name, () -> {
            var hit = name.equals(CABLE) ? mc.level.clip(new ClipContext(mc.player.getEyePosition(),
                    Vec3.atCenterOf(origin).add(0, 0, 0.25), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player))
                    : new BlockHitResult(new Vec3(origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ()),
                            Direction.NORTH, origin, false);
            require(hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(origin), "Missed " + name);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && mc.player.containerMenu != mc.player.inventoryMenu && view.getMenu() == mc.player.containerMenu,
                12, () -> capture(name, id)));
        if (id.equals("ae2:sky_stone_chest")) chestInteraction(id);
        if (id.equals("sophisticatedstorage:tank")) tankInteraction(id);
        close(name, true);
    }

    // Match InWorldGameplayHarness.hudPointerAt, including Minecraft versions without GLFW.
    static void pointer(Minecraft mc, AbstractContainerScreen<?> screen, int x, int y) {
        var window = mc.getWindow();
        try {
            var mouse = mc.mouseHandler;
            var px = mouse.getClass().getDeclaredField("xpos");
            var py = mouse.getClass().getDeclaredField("ypos");
            px.setAccessible(true);
            py.setAccessible(true);
            px.setDouble(mouse, (double) x * window.getScreenWidth() / window.getGuiScaledWidth());
            py.setDouble(mouse, (double) y * window.getScreenHeight() / window.getGuiScaledHeight());
            screen.mouseMoved(x, y);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot move the native cursor", failure);
        }
    }

    private void tankInteraction(String id) {
        steps.add(new Step("tank-pickup", () -> {
            var menu = mc.player.containerMenu;
            require(tankAmount(menu) == 0, "Expected empty tank");
            waterSlot = menu.slots.stream().filter(s -> s.getItem().is(Items.WATER_BUCKET)).findFirst().orElseThrow();
            Client.click(containerScreen(), waterSlot);
        }, () -> tankReady(mc.player.containerMenu, false), 6, () -> {}));
        for (boolean fill : List.of(true, false)) {
            String label = fill ? "tank-filled" : "tank-drained";
            // The upstream gauge occupies [7,25) by [17,107) relative to the GUI.
            steps.add(new Step(label, () -> {
                Client.hover(mc, containerScreen(), 0, 0);
                Client.click(containerScreen(), 16, 62);
            }, () -> tankReady(mc.player.containerMenu, fill), 8, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p ->
                    require(tankReady(p.containerMenu, fill), "Server mismatch for " + label)), () -> true, 3, () -> {}));
            if (fill) {
                steps.add(new Step("tank-park-bucket", () -> Client.click(containerScreen(), waterSlot),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && waterSlot.getItem().is(Items.BUCKET),
                        6, () -> {}));
                steps.add(new Step("tank-fluid-tooltip", () -> Client.hover(mc, containerScreen(), 16, 62),
                        () -> true, 8, () -> capture("tank-fluid-tooltip", id)));
                steps.add(new Step("tank-retrieve-bucket", () -> Client.click(containerScreen(), waterSlot),
                        () -> tankReady(mc.player.containerMenu, true), 6, () -> {}));
            }
        }
        steps.add(new Step("tank-return", () -> Client.click(containerScreen(), waterSlot),
                () -> mc.player.containerMenu.getCarried().isEmpty() && waterSlot.getItem().is(Items.WATER_BUCKET),
                6, () -> {
                    waterSlot = null;
                    server(p -> require(p.containerMenu.getCarried().isEmpty() && tankAmount(p.containerMenu) == 0
                            && p.getInventory().getItem(9).is(Items.WATER_BUCKET)
                            && p.inventoryMenu.slots.stream().mapToInt(s -> s.getItem().getCount()).sum() == 1,
                            "Water bucket not conserved"));
                }));
    }

    private static boolean tankReady(AbstractContainerMenu menu, boolean filled) {
        var stack = menu.getCarried();
        return stack.getCount() == 1 && stack.is(filled ? Items.BUCKET : Items.WATER_BUCKET)
                && tankAmount(menu) == (filled ? 1000 : 0);
    }

    private static int tankAmount(AbstractContainerMenu menu) {
        try {
            var fluid = menu.getClass().getMethod("getFluid").invoke(menu);
            return (Integer) fluid.getClass().getMethod("getAmount").invoke(fluid);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect stationary tank", failure);
        }
    }

    private void chestInteraction(String id) {
        steps.add(new Step("ae2-native-slot-pickup", () -> {
            var slot = mc.player.containerMenu.getSlot(0);
            require(slot.getItem().is(Items.DIRT) && slot.getItem().getCount() == 32, "Sky chest not seeded");
            Client.click(containerScreen(), slot);
        }, () -> mc.player.containerMenu.getCarried().getCount() == 32, 8,
                () -> capture("ae2-sky-chest-pickup", id)));
        steps.add(new Step("ae2-server-cursor", () -> server(p -> {
            var carried = p.containerMenu.getCarried();
            require(carried.is(Items.DIRT) && carried.getCount() == 32, "Server cursor mismatch");
        }), () -> true, 3, () -> {}));
        steps.add(new Step("ae2-store-in-player", () -> {
            var slot = mc.player.containerMenu.slots.stream()
                    .filter(s -> s.container == mc.player.getInventory() && s.getContainerSlot() == 9)
                    .findFirst().orElseThrow();
            Client.click(containerScreen(), slot);
        }, () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(9).getCount() == 32,
                8, () -> server(p -> {
                    var stored = p.getInventory().getItem(9);
                    require(stored.is(Items.DIRT) && stored.getCount() == 32 && p.containerMenu.getCarried().isEmpty(),
                            "Server inventory mismatch");
                })));
    }

    private void close(String name, boolean block) {
        steps.add(new Step("close-" + name, () -> containerScreen().onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 5, () -> {
                    if (block) closed.add(name);
                    server(p -> require(p.containerMenu == p.inventoryMenu, "Server did not close " + name));
                }));
    }

    private void createWorld() {
        for (var mod : ModList.get().getMods()) {
            String id = mod.getModId();
            require(!id.startsWith("salts_inventory") && !id.equals("salts_gameplay_qa"), "Unexpected SIU mod " + id);
            loaded.put(id, mod.getVersion().toString());
        }
        mc.options.pauseOnLostFocus = false;
        mc.options.renderDistance().set(2);
        mc.options.simulationDistance().set(5);
        mc.getWindow().setWindowed(1280, 900);
        mc.options.guiScale().set(2);
        mc.getTutorial().setStep(TutorialSteps.NONE);
        Client.createWorld(mc);
    }

    private void platform(ServerPlayer player) {
        origin = player.blockPosition().offset(2, 0, 0);
        var level = Client.level(player);
        for (int x = -1; x < 9; x++) for (int z = -2; z < 3; z++) {
            level.setBlock(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 3);
            for (int y = 0; y < 5; y++) level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        player.getInventory().clearContent();
        player.inventoryMenu.setCarried(ItemStack.EMPTY);
        var server = mc.getSingleplayerServer();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        for (String command : List.of("gamerule doDaylightCycle false", "time set noon", "weather clear"))
            server.getCommands().performPrefixedCommand(source, command);
    }

    private void place(ServerPlayer player, String id) {
        var block = Client.block(id);
        require(block != null && block != Blocks.AIR, "Missing block " + id);
        var level = Client.level(player);
        level.setBlock(origin, block.defaultBlockState(), 3);
        block.setPlacedBy(level, origin, level.getBlockState(origin), player, new ItemStack(block.asItem()));
        var entity = level.getBlockEntity(origin);
        if (entity instanceof Container container) {
            container.clearContent();
            if (id.equals("computercraft:printer")) {
                container.setItem(0, new ItemStack(Client.item("minecraft:black_dye")));
                container.setItem(1, new ItemStack(Items.PAPER));
            } else if (id.equals("computercraft:disk_drive")) {
                container.setItem(0, new ItemStack(Client.item("minecraft:music_disc_13")));
            } else if (!id.startsWith("computercraft:computer_") && !id.startsWith("computercraft:turtle_")
                    && container.getContainerSize() > 0) {
                container.setItem(0, new ItemStack(Items.DIRT, 32));
            }
        }
        if (id.equals("ae2:sky_stone_chest")) {
            try {
                var storage = entity.getClass().getMethod("getInternalInventory").invoke(entity);
                storage.getClass().getMethod("setItemDirect", int.class, ItemStack.class)
                        .invoke(storage, 0, new ItemStack(Items.DIRT, 32));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot seed native Sky Stone Chest", failure);
            }
        }
    }

    private void server(Consumer<ServerPlayer> action) {
        var integrated = mc.getSingleplayerServer();
        pending = CompletableFuture.runAsync(() -> action.accept(integrated.getPlayerList().getPlayers().getFirst()),
                integrated);
    }

    private AbstractContainerScreen<?> containerScreen() {
        if (Client.screen(mc) instanceof AbstractContainerScreen<?> screen && screen.getMenu() == mc.player.containerMenu)
            return screen;
        throw new IllegalStateException("Unexpected native screen " + Client.screen(mc));
    }

    private void capture(String name, String block) {
        var screen = containerScreen();
        var menu = screen.getMenu();
        if (name.equals(CABLE)) {
            try {
                require(menu.getClass().getMethod("getSide").invoke(menu) == Direction.SOUTH,
                        "Expected the connected south arm, not the default north side");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing Powah cable side", failure);
            }
        }
        String key = menu == mc.player.inventoryMenu ? "minecraft:inventory"
                : BuiltInRegistries.MENU.getKey(menu.getType()).toString();
        frames.put(name, new Frame(block, screen.getClass().getName(), key, menu.slots.size(),
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        var saved = new CompletableFuture<Void>();
        pending = saved;
        Client.capture(mc, image -> {
            try (image) {
                image.writeToFile(output.resolve("screenshots").resolve(name + ".png"));
                saved.complete(null);
            } catch (Exception failure) {
                saved.completeExceptionally(failure);
            }
        });
    }

    private void tick(ClientTickEvent.Post event) {
        if (finished || ++ticks < 15) return;
        mc = Minecraft.getInstance();
        try {
            Client.clearToasts(mc);
            if (step == null && mc.player == null && Client.overlay(mc)) return;
            if (!pending.isDone()) {
                checkDeadline();
                return;
            }
            pending.join();
            if (step == null) {
                step = steps.pollFirst();
                if (step == null) {
                    finish("passed");
                    return;
                }
                // Full-pack JEI registration blocks the first world ticks and resource reload.
                boolean loading = switch (step.name) {
                    case "world-create-and-connect" -> true;
                    case "world-fixture", "dismiss-loading-screen", "pack-inventory", "resource-pack-reload" ->
                            plan.scenario.startsWith("atm");
                    default -> false;
                };
                deadline = System.currentTimeMillis() + (loading ? 300000 : 45000);
                settled = 0;
                System.out.println("ATM_REFERENCE_STEP " + step.name);
                step.start.run();
                if (!pending.isDone()) return;
                pending.join();
            }
            if (!step.ready.getAsBoolean()) {
                // JEI can block rendering for over a minute. A completed operation must
                // still get its settling ticks when that synchronous work returns.
                checkDeadline();
                settled = 0;
            } else if (settled++ >= step.ticks) {
                step.finish.run();
                step = null;
            }
        } catch (Throwable failure) {
            failure.printStackTrace();
            finish("failed");
        }
    }

    private void checkDeadline() {
        if (System.currentTimeMillis() > deadline)
            throw new IllegalStateException("Timed out at " + (step == null ? "async completion" : step.name)
                    + ", screen " + Client.screen(mc));
    }

    private void finish(String status) {
        finished = true;
        try {
            var report = Map.of("plan", plan, "status", status, "loadedMods", loaded, "frames", frames,
                    "closedBlocks", closed, "elapsedMs", System.currentTimeMillis() - started,
                    "lastStep", step == null ? "async completion" : step.name);
            Files.writeString(output.resolve("results.json"), gson.toJson(report));
        } catch (IOException failure) {
            throw new IllegalStateException("Unable to record native observations", failure);
        } finally {
            mc.stop();
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
