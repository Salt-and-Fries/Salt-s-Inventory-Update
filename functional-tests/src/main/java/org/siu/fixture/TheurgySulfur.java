package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Theurgy 1.31.0 on Forge 1.20.1. Keep its generated sulfur subtype intact through recipe lookup. */
public final class TheurgySulfur {
    public static final String CATEGORY = "theurgy:liquefaction";
    public static final String RECIPE = "theurgy:liquefaction/alchemical_sulfur_iron_from_ingots_iron";
    public static final String VIEWER = "mezz.jei.gui.recipes.RecipesGui";
    public static final int SLOT = 10;

    private TheurgySulfur() {}

    public static void seed(ServerPlayer player, Level level) {
        try {
            // The mod's serializer fixes the source tag. A naked sulfur item does not select this subtype.
            var id = Class.forName("net.minecraft.resources.ResourceLocation");
            var key = id.getConstructor(String.class).newInstance(RECIPE);
            var recipes = Level.class.getMethod("getRecipeManager").invoke(level);
            var result = (Optional<?>) recipes.getClass().getMethod("byKey", id).invoke(recipes, key);
            var recipe = result.orElseThrow(() -> new IllegalStateException("Missing " + RECIPE));
            var sulfur = (ItemStack) recipe.getClass().getMethod("getResultItem", Class.forName("net.minecraft.core.RegistryAccess"))
                .invoke(recipe, level.registryAccess());
            player.getInventory().setItem(SLOT, sulfur.copy());
            player.inventoryMenu.broadcastFullState();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read " + RECIPE, failure);
        }
    }

    public static boolean retained(Player player) {
        var stack = player.getInventory().getItem(SLOT);
        if (stack.getCount() != 1 || !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()
                .equals("theurgy:alchemical_sulfur_iron")) return false;
        try {
            var item = Class.forName("com.klikli_dev.theurgy.content.item.AlchemicalSulfurItem");
            return "#forge:ingots/iron".equals(item.getMethod("getSourceItemId", ItemStack.class).invoke(null, stack));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot identify the sulfur's source", failure);
        }
    }

    public static boolean tooltip(Minecraft mc) { return tooltip(mc, ""); }

    public static boolean tooltip(Minecraft mc, String suffix) {
        try {
            var lines = Screen.getTooltipFromItem(mc, mc.player.getInventory().getItem(SLOT));
            for (var line : lines) {
                var contents = line.getContents();
                if (contents.getClass().getSimpleName().equals("TranslatableContents")
                        && ("item.theurgy.alchemical_sulfur_iron.tooltip" + suffix).equals(contents.getClass().getMethod("getKey").invoke(contents)))
                    return ((Object[]) contents.getClass().getMethod("getArgs").invoke(contents)).length == 3;
            }
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the sulfur tooltip", failure);
        }
    }

    /** Send the ordinary recipe key through Forge so vanilla JEI receives its real input event. */
    public static void lookup(Minecraft mc) {
        try {
            var keyboard = Minecraft.class.getField("keyboardHandler").get(mc);
            var method = keyboard.getClass().getDeclaredMethod("keyPress", long.class, int.class, int.class, int.class, int.class);
            method.setAccessible(true);
            var window = mc.getWindow().getClass().getMethod("getWindow").invoke(mc.getWindow());
            method.invoke(keyboard, window, InputConstants.KEY_R, 0, 1, 0);
            method.invoke(keyboard, window, InputConstants.KEY_R, 0, 0, 0);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot send recipe key", failure);
        }
    }

    /** Use JEI's published category instance, preserving JEI's item focus. */
    public static void select(Screen screen) {
        try {
            var field = screen.getClass().getDeclaredField("logic");
            field.setAccessible(true);
            var logic = field.get(screen);
            var api = Class.forName("mezz.jei.gui.recipes.IRecipeGuiLogic");
            var category = Class.forName("mezz.jei.api.recipe.category.IRecipeCategory");
            var target = Class.forName("com.klikli_dev.theurgy.integration.jei.JeiRecipeTypes").getField("LIQUEFACTION").get(null);
            for (var current : (List<?>) api.getMethod("getRecipeCategories").invoke(logic)) {
                if (target.equals(category.getMethod("getRecipeType").invoke(current))) {
                    api.getMethod("setRecipeCategory", category).invoke(logic, current);
                    if (api.getMethod("getSelectedRecipeCategory").invoke(logic) == current) return;
                }
            }
            throw new IllegalStateException("Missing JEI tab " + CATEGORY);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select " + CATEGORY, failure);
        }
    }
}
