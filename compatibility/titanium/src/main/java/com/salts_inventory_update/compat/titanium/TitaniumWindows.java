package com.salts_inventory_update.compat.titanium;

import com.hrznstudio.titanium.block.tile.GeneratorTile;
import com.hrznstudio.titanium.block.tile.MachineTile;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.drawers.DrawerWindows;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Shared addon transport. Each consumer must identify its own provider. */
public final class TitaniumWindows {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    static final List<String> TRANSPORT = List.of("industrialforegoing:conveyor", "industrialforegoing:transporter");
    private static final String STORAGE = "com.buuz135.industrial.block.transportstorage.tile.";
    static final String CONTROLLER = STORAGE + "BlackHoleControllerTile";
    static final String PLACED_BAG = "com.buuz135.industrial.block.tool.tile.InfinityBackpackTile";

    private TitaniumWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("industrialforegoing", TitaniumWindows::installIndustrial));
    }

    public static void initializeDyson() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("dysoncubeproject", TitaniumWindows::install));
    }

    static final String SUSHI = "sushigocrafting";

    public static void initializeSushi() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register(SUSHI, TitaniumWindows::install));
    }

    public static boolean sushi(AbstractContainerMenu menu) {
        if (!(menu instanceof BasicAddonContainer addon) || menu.getClass() != BasicAddonContainer.class)
            return false;
        var owner = addon.getProvider();
        return owner != null && SushiDevice.find(owner.getClass().getName()) != null;
    }

    public static boolean dyson(AbstractContainerMenu menu) {
        if (!(menu instanceof BasicAddonContainer addon) || menu.getClass() != BasicAddonContainer.class)
            return false;
        var owner = addon.getProvider();
        return owner != null && switch (owner.getClass().getName()) {
            case "com.buuz135.dysoncubeproject.block.tile.EMRailEjectorBlockEntity",
                 "com.buuz135.dysoncubeproject.block.tile.RayReceiverBlockEntity" -> true;
            default -> false;
        };
    }

    static MenuType<?> installIndustrial() {
        for (var id : TRANSPORT) NativeMenuSupport.bindNative(NativeMenuSupport.type(id), true);
        return install();
    }

    static boolean machine(AbstractContainerMenu menu) {
        if (!(menu instanceof BasicAddonContainer addon) || menu.getClass() != BasicAddonContainer.class)
            return false;
        var provider = addon.getProvider();
        if (provider == null) return false;
        String name = provider.getClass().getName();
        // Forge's original Black Hole family inherits ActiveTile directly.
        // Its unit and tank use virtual cells instead of an upper inventory.
        if (!(provider instanceof MachineTile<?> || provider instanceof GeneratorTile<?>))
            return name.equals(PLACED_BAG) || name.equals(CONTROLLER) || name.equals(STORAGE + "BlackHoleUnitTile")
                    || name.equals(STORAGE + "BlackHoleTankTile");
        return name.startsWith("com.buuz135.industrial.block.")
                || name.equals("com.buuz135.industrialforegoingsouls.block.tile.SoulLaserBaseBlockEntity");
    }

    public interface Harness {
        ItemStack siu$stack();
    }

    private static final String INFINITY = "com.buuz135.industrial.item.infinity.item.ItemInfinity";
    private static final String BACKPACK = INFINITY + "Backpack";

    /** ItemInfinity wraps the server harness in an Optional. The backpack and
     * decoded client containers carry the harness directly. Never infer the
     * backing stack from the selected hand or the shared Titanium type. */
    public static ItemStack infinity(AbstractContainerMenu menu) {
        if (!(menu instanceof BasicAddonContainer addon)) return ItemStack.EMPTY;
        boolean dedicatedBag = menu.getClass().getName().equals("com.buuz135.industrial.container.BackpackContainer");
        if (!dedicatedBag && menu.getClass() != BasicAddonContainer.class) return ItemStack.EMPTY;
        Object provider = addon.getProvider();
        if (provider instanceof Optional<?> optional) provider = optional.orElse(null);
        if (!(provider instanceof Harness harness)) return ItemStack.EMPTY;
        var stack = harness.siu$stack();
        return switch (stack.getItem().getClass().getName()) {
            case BACKPACK -> stack;
            case INFINITY + "Drill", INFINITY + "Hammer", INFINITY + "Saw",
                 INFINITY + "Trident", INFINITY + "Launcher", INFINITY + "Nuke" ->
                    dedicatedBag ? ItemStack.EMPTY : stack;
            default -> ItemStack.EMPTY;
        };
    }

    static boolean backpack(ItemStack stack) {
        return stack.getItem().getClass().getName().equals(BACKPACK);
    }

    static boolean owns(AbstractContainerMenu menu) {
        return machine(menu) || !infinity(menu).isEmpty();
    }

    public static synchronized MenuType<?> install() {
        var type = NativeMenuSupport.type("titanium:addon_container");
        if (type != null && BOUND.add(type)) {
            boolean drawers = DesktopEnvironment.isModLoaded("functionalstorage");
            boolean industrial = DesktopEnvironment.isModLoaded("industrialforegoing");
            boolean controllers = DesktopEnvironment.isModLoaded("dysoncubeproject");
            boolean kitchens = DesktopEnvironment.isModLoaded(SUSHI);
            java.util.function.Predicate<AbstractContainerMenu> hosted = menu ->
                    industrial && owns(menu) || controllers && dyson(menu) || kitchens && sushi(menu);
            DesktopMenuBindings.register(type, new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }

                // The recognized machines, handhelds and backpack can use
                // only widgets, or have lower wells outside the upper plate.
                @Override public boolean allowsNativeGeometry(AbstractContainerMenu menu) { return hosted.test(menu); }
            }, false, null, null, new DesktopMenuBindings.GesturePolicy() {
                @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) {
                    return hosted.test(menu) || drawers && DrawerWindows.owns(menu);
                }

                @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) {
                    return !useNativeQuickMove(menu);
                }
            });
        }
        return type;
    }
}
