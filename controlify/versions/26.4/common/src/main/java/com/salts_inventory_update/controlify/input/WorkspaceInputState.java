package com.salts_inventory_update.controlify.input;

import dev.isxander.controlify.api.action.Action;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.utils.event.EventSource;
import dev.isxander.controlify.impl.controller.ControllerImpl;
import dev.isxander.controlify.impl.input.signal.PhysicalInputSignal;
import dev.isxander.controlify.impl.input.signal.PhysicalSignal;
import net.minecraft.resources.Identifier;

import java.util.HashMap;
import java.util.Map;

/** Controlify 4 emits changes. Keep only the active device and retain pre-deadzone
 * stick angles separately from the filtered values used for activation. */
public final class WorkspaceInputState {
    public static final WorkspaceInputState current = new WorkspaceInputState();
    static final WorkspaceInputState previous = new WorkspaceInputState();
    static final WorkspaceInputState raw = new WorkspaceInputState();
    private static EventSource.Subscription mapped;
    private static EventSource.Subscription processed;
    private static Controller device;
    private final Map<Identifier, Float> held = new HashMap<>();

    private WorkspaceInputState() { }

    static void attach(Controller controller) {
        if (device == controller) return;
        if (mapped != null) mapped.close();
        if (processed != null) processed.close();
        mapped = processed = null;
        current.held.clear();
        previous.held.clear();
        raw.held.clear();
        device = controller;
        if (controller instanceof ControllerImpl active) {
            var pipeline = active.input().inputPipeline();
            mapped = pipeline.sourceMappedPhysicalSignals().subscribe(raw::accept);
            processed = pipeline.sourceProcessedPhysicalSignals().subscribe(current::accept);
        }
    }

    static void advance() {
        previous.held.clear();
        previous.held.putAll(current.held);
    }

    private void accept(PhysicalSignal signal) {
        if (signal instanceof PhysicalInputSignal.AxisMoved axis) set(axis.input(), axis.value());
        if (signal instanceof PhysicalInputSignal.ButtonChanged button) set(button.input(), button.state() ? 1f : 0f);
    }

    private void set(Identifier key, float value) {
        if (value == 0) held.remove(key);
        else held.put(key, value);
    }

    public float getAxisState(Identifier key) { return held.getOrDefault(key, 0f); }
    public boolean isButtonDown(Identifier key) { return getAxisState(key) > 0; }
    public boolean neutral(float threshold) {
        for (var value : held.values()) if (value > threshold) return false;
        return true;
    }

    public boolean down(Action action, float threshold) {
        for (var binding : action.bindings()) {
            var inputs = binding.input().physicalInputs();
            if (inputs.isEmpty()) continue;
            boolean active = true;
            for (var id : inputs) if (getAxisState(id) <= threshold) {
                active = false;
                break;
            }
            if (active) return true;
        }
        return false;
    }

    static boolean uses(Action action, Identifier input) {
        for (var binding : action.bindings()) if (binding.input().physicalInputs().contains(input)) return true;
        return false;
    }
}
