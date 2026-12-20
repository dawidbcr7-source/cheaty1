package dev.kezro.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Central registry and lifecycle coordinator for KEZRO modules.
 *
 * <p>Modules are visited in registration order. This manager is intended to be
 * used from the Minecraft client thread. It does not create worker threads and
 * does not allocate a per-tick snapshot.</p>
 */
public final class ModuleManager {
    private static final System.Logger LOGGER = System.getLogger(ModuleManager.class.getName());

    private final Map<String, Module> modulesById = new LinkedHashMap<>();
    private final List<Module> modules = new ArrayList<>();
    private final List<Module> readOnlyModules = Collections.unmodifiableList(modules);

    private boolean ticking;

    /**
     * Registers a module, preserving registration order.
     *
     * @throws IllegalArgumentException if another module already uses its ID
     * @throws IllegalStateException if registration is attempted during a tick
     */
    public void register(Module module) {
        Objects.requireNonNull(module, "module");

        if (ticking) {
            throw new IllegalStateException("Modules cannot be registered while ModuleManager is ticking");
        }
        if (modulesById.containsKey(module.getId())) {
            throw new IllegalArgumentException("A module with ID '" + module.getId() + "' is already registered");
        }

        modulesById.put(module.getId(), module);
        modules.add(module);
    }

    /** Returns the module registered under the given ID, if present. */
    public Optional<Module> findModule(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(modulesById.get(id));
    }

    /** Returns all registered modules in their stable registration order. */
    public List<Module> getModules() {
        return readOnlyModules;
    }

    /** Returns an immutable snapshot of modules belonging to the category. */
    public List<Module> getModules(ModuleCategory category) {
        Objects.requireNonNull(category, "category");

        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return List.copyOf(result);
    }

    /** Returns an immutable snapshot of currently enabled modules. */
    public List<Module> getActiveModules() {
        List<Module> result = new ArrayList<>();
        for (Module module : modules) {
            if (module.isEnabled()) {
                result.add(module);
            }
        }
        return List.copyOf(result);
    }

    /** Enables the named module. Returns true only if its state changed. */
    public boolean enableModule(String id) {
        return requireModule(id).setEnabled(true);
    }

    /** Disables the named module. Returns true only if its state changed. */
    public boolean disableModule(String id) {
        return requireModule(id).setEnabled(false);
    }

    /**
     * Toggles a module and returns its resulting state.
     */
    public boolean toggleModule(String id) {
        Module module = requireModule(id);
        boolean targetState = !module.isEnabled();
        module.setEnabled(targetState);
        return targetState;
    }

    /**
     * Updates every enabled module once, in registration order.
     *
     * <p>If a module throws a runtime exception in {@code onTick}, the manager
     * logs the failure and disables that module. Other modules still receive
     * their tick. The failing module is not retried on subsequent ticks unless
     * explicitly enabled again.</p>
     */
    public void tick() {
        if (ticking) {
            throw new IllegalStateException("ModuleManager.tick() cannot be called recursively");
        }

        ticking = true;
        try {
            for (int index = 0; index < modules.size(); index++) {
                Module module = modules.get(index);
                if (!module.isEnabled()) {
                    continue;
                }

                try {
                    module.tickIfEnabled();
                } catch (RuntimeException tickFailure) {
                    LOGGER.log(
                            System.Logger.Level.ERROR,
                            "Module '" + module.getId() + "' failed during onTick; disabling it.",
                            tickFailure
                    );
                    try {
                        module.setEnabled(false);
                    } catch (RuntimeException disableFailure) {
                        tickFailure.addSuppressed(disableFailure);
                        LOGGER.log(
                                System.Logger.Level.ERROR,
                                "Module '" + module.getId() + "' also failed during onDisable.",
                                disableFailure
                        );
                    }
                }
            }
        } finally {
            ticking = false;
        }
    }

    private Module requireModule(String id) {
        if (id == null) {
            throw new IllegalArgumentException("Module ID must not be null");
        }

        Module module = modulesById.get(id);
        if (module == null) {
            throw new IllegalArgumentException("No module registered with ID: " + id);
        }
        return module;
    }
}
