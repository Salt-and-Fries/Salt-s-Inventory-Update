package org.siu.fixture;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;

/** Use the publisher's real recipe widget and verify changes in its per-entity settings. */
public final class BreedingControls {
    private Object key, toggle;
    private int x, y;
    private float scale, offset;

    /** Compare the original clients that reject the simulated click with the working desktop interaction. */
    public void probeRejectedClick(Object layout, BiConsumer<Integer, Integer> click) {
        bind(layout);
        click.accept(x + 53, y + 18);
    }

    public boolean unchanged() {
        return !expanded() && value("x") == offset && value("scale") == scale;
    }

    public void schedule(HostedSteps steps, Supplier<Object> layout, BiConsumer<Integer, Integer> click,
                         Consumer<String> capture) {
        steps.add("tabs-adjust", () -> {
            bind(layout.get());
            click.accept(x + 53, y + 18);
        }, this::expanded, () -> capture.accept("tabs-adjust"), 7);
        steps.add("tabs-grow", () -> click.accept(x + 8, y + 18),
                () -> expanded() && value("scale") > scale, () -> capture.accept("tabs-grow"), 6);
        steps.add("tabs-shrink", () -> click.accept(x + 19, y + 18),
                () -> value("scale") == scale, () -> {}, 5);
        steps.add("tabs-left", () -> click.accept(x + 30, y + 18),
                () -> value("x") < offset, () -> {}, 5);
        steps.add("tabs-right", () -> click.accept(x + 41, y + 18),
                () -> value("x") == offset, () -> {}, 5);
        steps.add("tabs-collapse", () -> click.accept(x + 53, y + 18),
                () -> !expanded() && value("x") == offset && value("scale") == scale, () -> {}, 6);
    }

    private void bind(Object layout) {
        Object area = WorkshopFixture.read(layout, "getRect");
        x = (int) WorkshopFixture.read(area, "getX");
        y = (int) WorkshopFixture.read(area, "getY");
        Object recipe = WorkshopFixture.read(layout, "getRecipe");
        var type = (EntityType<?>) (!recipe.getClass().isRecord()
                ? WorkshopFixture.member(recipe, "entityType") : WorkshopFixture.read(recipe, "entityType"));
        key = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        var widgets = (List<?>) WorkshopFixture.member(layout, "allWidgets");
        toggle = widgets.stream().filter(w -> w.getClass().getSimpleName().equalsIgnoreCase("JeiToggleButtonWidget"))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing animal preview controls"));
        scale = value("scale");
        offset = value("x");
    }

    private boolean expanded() { return (boolean) WorkshopFixture.member(toggle, "toggled"); }

    private float value(String name) {
        try {
            var manager = Class.forName("com.christofmeg.justenoughbreeding.config.MobOffsetManager");
            Object settings = manager.getMethod("get", key.getClass()).invoke(null, key);
            return (float) WorkshopFixture.read(settings, name);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect preview settings for " + key, error);
        }
    }
}
