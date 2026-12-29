package com.salts_inventory_update.controlify;

import com.salts_inventory_update.controlify.input.ControlifyInputBridge;
import dev.isxander.controlify.api.ControlifyEntrypoint;
import dev.isxander.controlify.api.action.ActionAccessor;
import dev.isxander.controlify.api.action.ActionEvents;
import dev.isxander.controlify.api.action.ActionSpec;
import dev.isxander.controlify.api.action.BuiltinActionLayers;
import dev.isxander.controlify.api.contextual.ContextualEvents;
import dev.isxander.controlify.api.screenop.ScreenopEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Both loaders discover this service before Controlify builds its registries. */
public final class WorkspaceControlifyEntrypoint implements ControlifyEntrypoint {
    public static ActionAccessor recipeWheel;
    public static ActionAccessor creativeSearch;

    @Override public void onControlifyInitialize() {
        ActionEvents.REGISTER_ACTIONS.subscribeForever(registry -> {
            recipeWheel = registry.register(action("contextual_recipe_wheel"));
            creativeSearch = registry.register(action("creative_search"));
        });
        ContextualEvents.REGISTER_DOMAINS.subscribeForever(WorkspaceActionGuide::initialize);
        ScreenopEvents.REGISTER_SCREEN_BEHAVIOURS.subscribeForever(registry -> {
            registry.<RadialInventoryScreen>register(RadialInventoryScreen.class, 10000, ControlifyInputBridge::behaviour);
            WorkspaceSearchKeyboard.register(registry);
        });
    }

    private static ActionSpec action(String path) {
        return ActionSpec.builder().id(Identifier.fromNamespaceAndPath("salts_inventory_controlify", path))
                .category(Component.translatable("controlify.binding_category.salts_inventory_controlify"))
                .name(Component.translatable("controlify.binding.salts_inventory_controlify." + path))
                .layer(BuiltinActionLayers.CONTAINER).build();
    }
}
