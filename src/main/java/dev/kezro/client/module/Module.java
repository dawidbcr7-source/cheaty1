package dev.kezro.client.module;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Base class for a KEZRO feature module.
 *
 * <p>Module lifecycle methods are executed synchronously. Project code should
 * change module state on the Minecraft client thread. If {@link #onEnable()}
 * fails, the module remains disabled. If {@link #onDisable()} fails, the
 * module is still marked disabled so it cannot continue receiving ticks.</p>
 */
public abstract class Module {
    private static final Pattern VALID_ID = Pattern.compile("[a-z0-9][a-z0-9._-]*");

    private final String id;
    private final String name;
    private final String description;
    private final ModuleCategory category;

    private boolean enabled;
    private boolean changingState;

    protected Module(String id, String name, String description, ModuleCategory category) {
        this.id = requireValidId(id);
        this.name = requireText(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.category = Objects.requireNonNull(category, "category");
    }

    private static String requireValidId(String id) {
        Objects.requireNonNull(id, "id");
        if (!VALID_ID.matcher(id).matches()) {
            throw new IllegalArgumentException(
                    "Module ID must be lowercase and contain only a-z, 0-9, '.', '_' or '-': " + id
            );
        }
        return id;
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final String getDescription() {
        return description;
    }

    public final ModuleCategory getCategory() {
        return category;
    }

    public final boolean isEnabled() {
        return enabled;
    }

    /**
     * Changes the module state.
     *
     * @param targetState desired state
     * @return {@code true} only when the state actually changed
     * @throws IllegalStateException if a lifecycle callback attempts a nested
     *                               state transition
     */
    public final boolean setEnabled(boolean targetState) {
        if (changingState) {
            throw new IllegalStateException("Nested lifecycle transition for module: " + id);
        }

        if (enabled == targetState) {
            return false;
        }

        changingState = true;
        try {
            if (targetState) {
                // The module becomes enabled only after initialization succeeds.
                onEnable();
                enabled = true;
            } else {
                try {
                    onDisable();
                } finally {
                    // A failed cleanup must not leave the module ticking.
                    enabled = false;
                }
            }
            return true;
        } finally {
            changingState = false;
        }
    }

    /** Called once when the module transitions from disabled to enabled. */
    protected void onEnable() {
        // Optional lifecycle hook.
    }

    /** Called once when the module transitions from enabled to disabled. */
    protected void onDisable() {
        // Optional lifecycle hook.
    }

    /** Called by ModuleManager once per client tick while the module is enabled. */
    protected abstract void onTick();

    final void tickIfEnabled() {
        if (enabled) {
            onTick();
        }
    }
}
