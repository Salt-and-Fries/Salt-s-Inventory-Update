package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** The 26.2 and 26.3 releases still have a craftable guide but no reader without Patchouli. */
public final class CropGuide {
    private static final Identifier GUIDE = Identifier.fromNamespaceAndPath("croptopia", "guide");

    private CropGuide() {}

    public static boolean missingReader() {
        return DesktopEnvironment.isModLoaded("croptopia") && !DesktopEnvironment.isModLoaded("patchouli");
    }

    public static void append(ItemStack stack, List<Component> lines) {
        if (GUIDE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) {
            lines.add(Component.translatable("salts_inventory_compat.croptopia.no_reader").withStyle(ChatFormatting.GRAY));
        }
    }
}
