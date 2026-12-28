package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;

/** Published mob categories, configuration screens and the End Enderman's teleport flash. */
public final class OverhaulGear {
    private static final String CREEPER = "tech.thatgravyboat.creeperoverhaul.";
    private static final String ENDER = "tech.alexnijjar.endermanoverhaul.";
    private static final String CONFIG = "com.teamresourceful.resourcefulconfig.";
    private static final String ENEMY = "endermanoverhaul:end_enderman";
    private final boolean legacy;
    private final boolean ender;
    private final Minecraft mc = Minecraft.getInstance();
    private Screen parent, settings;
    private Mob attacker;
    private net.minecraft.world.phys.Vec3 beforeTeleport;

    public OverhaulGear(String version, boolean ender) {
        this.legacy = version.equals("1.20.1");
        this.ender = ender;
    }

    public List<CatalogProbe> items() {
        var egg = new CatalogProbe("creeperoverhaul", "creeperoverhaul", null,
                "creeperoverhaul:jungle_creeper_spawn_egg", "jungle creeper spawn egg", false);
        if (!ender) return List.of(egg);
        return List.of(egg, new CatalogProbe("endermanoverhaul", "endermanoverhaul", null,
                "endermanoverhaul:bubble_pearl", "bubble pearl", false));
    }

    public void schedule(HostedSteps steps, Supplier<?> current, Consumer<Screen> show, Runnable inventory,
                         BooleanSupplier ready, Runnable hover, Runnable close, Consumer<Consumer<ServerPlayer>> server,
                         BooleanSupplier done, Consumer<String> capture) {
        steps.add("mobgear-parent", () -> show.accept(parent = new PauseScreen(true)),
                () -> current.get() == parent, () -> {}, 5);
        settings("creeper", steps, current, show, capture);
        if (ender) settings("ender", steps, current, show, capture);
        steps.add("mobgear-exit", () -> parent.onClose(), () -> current.get() == null, () -> {}, 5);
        if (!ender) return;

        steps.add("ender-inventory", inventory, ready, () -> {}, 6);
        steps.add("ender-pearl", hover, ready, () -> {
            var pearl = mc.player.inventoryMenu.getSlot(37).getItem();
            var tip = Component.translatable("tooltip.endermanoverhaul.bubble_pearl").getString();
            if (!pearl.getHoverName().getString().equals("Bubble Pearl")
                    || Screen.getTooltipFromItem(mc, pearl).stream().filter(c -> c.getString().contains(tip)).count() != 1)
                throw new IllegalStateException("Missing Bubble Pearl description on " + pearl);
            capture.accept("ender-pearl");
        }, 10);
        steps.add("ender-stow", close, () -> current.get() == null, () -> {}, 4);
        steps.add("ender-spawn", () -> server.accept(this::spawn),
                () -> done.getAsBoolean() && !mc.player.level().getEntitiesOfClass(Mob.class,
                        mc.player.getBoundingBox().inflate(5), OverhaulGear::endEnderman).isEmpty(), () -> {}, 12);
        // The attack packet can arrive before this frame's HUD render. Capture after
        // a client tick while the teleport and damage conditions still overlap.
        steps.add("ender-flash", () -> server.accept(player -> attack(player, 1)),
                () -> done.getAsBoolean() && flash() && mc.player.hurtTime > 5, () -> {
                    if (current.get() != null) throw new IllegalStateException("HUD occluded during teleport");
                    capture.accept("ender-flash");
                }, 1);
        steps.add("ender-clear", () -> {}, () -> mc.player.hurtTime == 0, () -> {
            capture.accept("ender-clear");
            if (flash()) throw new IllegalStateException("Enderman flash still armed seven ticks after damage ended");
        }, 7);
        steps.add("ender-sync", () -> {
            ItemStack pearl = mc.player.inventoryMenu.getSlot(37).getItem().copy();
            server.accept(player -> {
                attacker.discard();
                if (pearl.isEmpty() || !ItemStack.matches(pearl, player.inventoryMenu.getSlot(37).getItem())
                        || !player.inventoryMenu.getCarried().isEmpty() || player.containerMenu != player.inventoryMenu)
                    throw new IllegalStateException("Inventory changed after attack");
            });
        }, done, () -> {}, 6);
    }

    private void settings(String label, HostedSteps steps, Supplier<?> current, Consumer<Screen> show,
                          Consumer<String> capture) {
        boolean creeper = label.equals("creeper");
        steps.add(label + "-settings", () -> show.accept(settings = config(creeper)),
                () -> current.get() == settings && !settings.children().isEmpty(),
                () -> capture.accept(label + "-settings"), 10);
        if (creeper && !legacy) {
            // Run the published action only up to the unauthenticated modal. Never initiate login.
            steps.add("creeper-login", () -> {
                try {
                    var config = Class.forName(CREEPER + "common.config.ClientConfig");
                    ((Runnable) config.getField("openCosmeticsScreen").get(null)).run();
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Missing cosmetics action", error);
                }
            }, () -> current.get() instanceof Screen s && s.getClass().getName().equals(CONFIG + "api.client.GenericModalOverlay")
                    && s.children().stream().anyMatch(child -> child.getClass().getSimpleName().equals("LoginModal")),
                    () -> capture.accept("creeper-login"), 9);
            steps.add("creeper-cancel", () -> ((Screen) current.get()).onClose(), () -> current.get() == settings,
                    () -> {}, 6);
        }
        steps.add(label + "-return", () -> settings.onClose(), () -> current.get() == parent, () -> {}, 6);
    }

    private Screen config(boolean creeper) {
        try {
            var owner = Class.forName(creeper ? CREEPER + "Creepers" : ENDER + "EndermanOverhaul");
            var registry = owner.getField("CONFIGURATOR").get(null);
            var key = Class.forName(creeper ? CREEPER + "common.config." + (legacy ? "CreepersConfig" : "ClientConfig")
                    : ENDER + "client.config.EndermanOverhaulClientConfig");
            if (!legacy) return (Screen) Class.forName(CONFIG + "api.client.ResourcefulConfigScreen")
                    .getMethod("get", Screen.class, registry.getClass(), Class.class).invoke(null, parent, registry, key);
            var config = registry.getClass().getMethod("getConfig", Class.class).invoke(registry, key);
            var type = Class.forName(CONFIG + "client.ConfigScreen");
            return (Screen) type.getConstructor(Screen.class, type, Class.forName(CONFIG + "common.config.ResourcefulConfig"))
                    .newInstance(parent, null, config);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot open registered mob settings", error);
        }
    }

    private static boolean endEnderman(Entity entity) {
        return ENEMY.equals(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
    }

    private void spawn(ServerPlayer player) {
        var level = (ServerLevel) player.level();
        var server = level.getServer();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        server.getCommands().performPrefixedCommand(source, "difficulty normal");
        server.getCommands().performPrefixedCommand(source,
                "execute at @a run summon " + ENEMY + " ~2 ~ ~ {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
        var mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(5), OverhaulGear::endEnderman);
        if (mobs.size() != 1) throw new IllegalStateException("Expected one End Enderman");
        attacker = mobs.get(0);
    }

    /** Send a real teleport packet without an attack (also possible from the mod's items).
     * The following ordinary attack must not reuse that effect, even with a missing HUD frame. */
    public void ordinaryHit(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server,
                            BooleanSupplier done, Consumer<String> capture) {
        if (!ender) return;
        steps.add("ender-teleport", () -> {
            beforeTeleport = mc.player.position();
            server.accept(player -> {
                try {
                    var utils = Class.forName(ENDER + (legacy ? "common.ModUtils" : "common.utils.ModUtils"));
                    utils.getMethod("teleportTarget", net.minecraft.world.level.Level.class,
                            net.minecraft.world.entity.LivingEntity.class, int.class).invoke(null, player.level(), player, 12);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Cannot send Enderman teleport", error);
                }
            });
        }, () -> done.getAsBoolean() && !mc.player.position().equals(beforeTeleport) && mc.player.hurtTime == 0, () -> {
            if (flash()) throw new IllegalStateException("Flash outlived the damage window");
        }, 15);
        steps.add("ender-second-spawn", () -> server.accept(this::spawn),
                () -> done.getAsBoolean() && !mc.player.level().getEntitiesOfClass(Mob.class,
                        mc.player.getBoundingBox().inflate(5), OverhaulGear::endEnderman).isEmpty(), () -> {}, 10);
        steps.add("ender-ordinary", () -> server.accept(player -> attack(player, 0)),
                () -> done.getAsBoolean() && mc.player.hurtTime > 5, () -> {
                    if (flash()) throw new IllegalStateException("Stray flash from a previous teleport");
                    capture.accept("ender-ordinary");
                }, 1);
        steps.add("ender-remove", () -> server.accept(player -> attacker.discard()), done, () -> {}, 6);
    }

    private void attack(ServerPlayer player, float teleportChance) {
        // Make this single attack deterministic without changing the saved setting.
        try {
            var chance = Class.forName(ENDER + "common.config.EndermanOverhaulConfig")
                    .getField("endEndermanTeleportChance");
            float previous = chance.getFloat(null);
            try {
                chance.setFloat(null, teleportChance);
                if (!(boolean) attacker.getClass().getMethod("doHurtTarget", Entity.class).invoke(attacker, player))
                    throw new IllegalStateException("End Enderman missed");
            } finally {
                chance.setFloat(null, previous);
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot trigger End Enderman attack", error);
        }
    }

    private static boolean flash() {
        try {
            return Class.forName(ENDER + "client.gui.FlashOverlay").getField("shouldFlash").getBoolean(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot observe End Enderman flash", error);
        }
    }
}
