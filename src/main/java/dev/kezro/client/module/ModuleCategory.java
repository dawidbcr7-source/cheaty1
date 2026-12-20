package dev.kezro.client.module;

import java.util.Arrays;
import java.util.Optional;

/**
 * Stable categories used to organize KEZRO modules.
 *
 * <p>The serialized IDs are deliberately independent of enum names so that
 * internal Java refactors do not silently change the identifiers used by
 * future configuration files.</p>
 */
public enum ModuleCategory {
    HUD("hud"),
    VISUAL("visual"),
    UTILITY("utility"),
    PERFORMANCE("performance"),
    MISC("misc");

    private final String id;

    ModuleCategory(String id) {
        this.id = id;
    }

    /** Returns the stable, lowercase identifier of this category. */
    public String getId() {
        return id;
    }

    /**
     * Finds a category by its stable identifier.
     *
     * @param id stable category identifier
     * @return the matching category, or an empty optional when unknown
     */
    public static Optional<ModuleCategory> fromId(String id) {
        if (id == null || id.isBlank()) {
            return Optional.empty();
        }

        return Arrays.stream(values())
                .filter(category -> category.id.equals(id))
                .findFirst();
    }
}
