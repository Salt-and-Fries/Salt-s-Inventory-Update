package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Real inventory subjects and their JEI plugin categories. */
public enum JeiTabs {
    PROFESSION(Items.COMPOSTER, false, "com.mrbysco.justenoughprofessions.jei.ProfessionCategory"),
    BREED(Items.WHEAT, "Breeding"),
    TAME(Items.BONE, "Taming"),
    TRUST(Items.COD, "Trusting"),
    TEMPER(Items.SUGAR, "Temper"),
    DUPLICATE(Items.AMETHYST_SHARD, "AllayDuplication"),
    TRANSFORM(Items.SHEARS, "Transformation"),
    BRUSH(Items.SUSPICIOUS_SAND, true, "cy.jdkdigital.jearchaeology.jei.BrushRecipeCategory"),
    SNIFF(Items.TORCHFLOWER_SEEDS, false, "cy.jdkdigital.jearchaeology.jei.SniffRecipeCategory"),
    TEMPLATE(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE, true,
            "com.buuz135.smithingtemplateviewer.jei.JEISmithingViewerCategory"),
    CRAFT(Items.CRAFTING_TABLE, false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory"),
    SHARE(Items.CRAFTING_TABLE, false, "mezz.jei.library.plugins.vanilla.crafting.CraftingRecipeCategory");

    public final String label;
    public final Item item;
    public final String owner;
    private final boolean uses;

    JeiTabs(Item item, String category) {
        this(item, true, "com.christofmeg.justenoughbreeding.jei." + category + "Category");
    }

    JeiTabs(Item item, boolean uses, String owner) {
        this.item = item;
        this.uses = uses;
        this.owner = owner;
        label = "tabs-" + name().toLowerCase(Locale.ROOT);
    }

    public static List<JeiTabs> pages(Map<String, ?> mods) {
        var pages = new ArrayList<>(List.of(PROFESSION, BREED, TAME, TRUST, TEMPER, DUPLICATE, TRANSFORM));
        if (mods.containsKey("jearchaeology")) pages.addAll(List.of(BRUSH, SNIFF));
        if (mods.containsKey("smithingtemplateviewer")) pages.add(TEMPLATE);
        if (mods.containsKey("justenoughrecipesharing")) pages.add(SHARE);
        return pages;
    }

    public void lookup() {
        int key = uses ? InputConstants.KEY_U : InputConstants.KEY_R;
        try {
            try { HostedInput.hold(key, true); }
            finally { HostedInput.hold(key, false); }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not send JEI lookup for " + label, error);
        }
    }

    public static boolean inChat() {
        try {
            var type = Class.forName("com.ultramega.justenoughrecipesharing.client.ClientChatRecipeInteraction");
            var field = type.getDeclaredField("ENTRIES");
            field.setAccessible(true);
            return !((List<?>) field.get(null)).isEmpty();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect shared recipe hit targets", error);
        }
    }

    /** The publisher stores a drawable only after the server broadcasts a decodable recipe back. */
    public static int shared() {
        try {
            var type = Class.forName("com.ultramega.justenoughrecipesharing.client.ClientRecipeShareManager");
            var field = type.getDeclaredField("DRAWABLES");
            field.setAccessible(true);
            var received = (Map<?, ?>) field.get(null);
            for (Object entry : received.values()) {
                if (!SHARE.owner.equals(WorkshopFixture.read(entry, "category").getClass().getName()))
                    throw new IllegalStateException("Wrong shared recipe category");
            }
            return received.size();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect shared recipes", error);
        }
    }
}
