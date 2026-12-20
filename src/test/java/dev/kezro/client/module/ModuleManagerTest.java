package dev.kezro.client.module;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleManagerTest {
    @Test
    void registersAndFindsModuleById() {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule("hud.fps", ModuleCategory.HUD);

        manager.register(module);

        assertTrue(manager.findModule("hud.fps").isPresent());
        assertEquals(module, manager.findModule("hud.fps").orElseThrow());
        assertTrue(manager.findModule("missing").isEmpty());
        assertEquals(List.of(module), manager.getModules());
    }

    @Test
    void rejectsDuplicateIds() {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("utility.zoom", ModuleCategory.UTILITY));

        assertThrows(
                IllegalArgumentException.class,
                () -> manager.register(new TestModule("utility.zoom", ModuleCategory.MISC))
        );
        assertEquals(1, manager.getModules().size());
    }

    @Test
    void preservesRegistrationOrder() {
        ModuleManager manager = new ModuleManager();
        TestModule first = new TestModule("hud.fps", ModuleCategory.HUD);
        TestModule second = new TestModule("utility.zoom", ModuleCategory.UTILITY);
        manager.register(first);
        manager.register(second);

        assertEquals(List.of(first, second), manager.getModules());
    }

    @Test
    void filtersByCategory() {
        ModuleManager manager = new ModuleManager();
        TestModule fps = new TestModule("hud.fps", ModuleCategory.HUD);
        TestModule coords = new TestModule("hud.coordinates", ModuleCategory.HUD);
        TestModule zoom = new TestModule("utility.zoom", ModuleCategory.UTILITY);
        manager.register(fps);
        manager.register(zoom);
        manager.register(coords);

        assertEquals(List.of(fps, coords), manager.getModules(ModuleCategory.HUD));
        assertEquals(List.of(zoom), manager.getModules(ModuleCategory.UTILITY));
        assertTrue(manager.getModules(ModuleCategory.MISC).isEmpty());
    }

    @Test
    void enablesAndDisablesOnlyWhenStateChanges() {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule("misc.sample", ModuleCategory.MISC);
        manager.register(module);

        assertTrue(manager.enableModule(module.getId()));
        assertFalse(manager.enableModule(module.getId()));
        assertTrue(module.isEnabled());
        assertEquals(1, module.enableCalls);

        assertTrue(manager.disableModule(module.getId()));
        assertFalse(manager.disableModule(module.getId()));
        assertFalse(module.isEnabled());
        assertEquals(1, module.disableCalls);
    }

    @Test
    void toggleReturnsTheResultingState() {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule("misc.toggle", ModuleCategory.MISC);
        manager.register(module);

        assertTrue(manager.toggleModule(module.getId()));
        assertTrue(module.isEnabled());
        assertFalse(manager.toggleModule(module.getId()));
        assertFalse(module.isEnabled());
        assertEquals(1, module.enableCalls);
        assertEquals(1, module.disableCalls);
    }

    @Test
    void activeModulesContainsOnlyEnabledModules() {
        ModuleManager manager = new ModuleManager();
        TestModule first = new TestModule("misc.first", ModuleCategory.MISC);
        TestModule second = new TestModule("misc.second", ModuleCategory.MISC);
        manager.register(first);
        manager.register(second);
        manager.enableModule(first.getId());

        assertEquals(List.of(first), manager.getActiveModules());
    }

    @Test
    void ticksOnlyEnabledModules() {
        ModuleManager manager = new ModuleManager();
        TestModule enabled = new TestModule("misc.enabled", ModuleCategory.MISC);
        TestModule disabled = new TestModule("misc.disabled", ModuleCategory.MISC);
        manager.register(enabled);
        manager.register(disabled);
        manager.enableModule(enabled.getId());

        manager.tick();

        assertEquals(1, enabled.tickCalls);
        assertEquals(0, disabled.tickCalls);
    }

    @Test
    void failedEnableLeavesModuleDisabledAndCanBeRetried() {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule("misc.fail-enable", ModuleCategory.MISC);
        module.failEnable = true;
        manager.register(module);

        assertThrows(IllegalStateException.class, () -> manager.enableModule(module.getId()));
        assertFalse(module.isEnabled());

        module.failEnable = false;
        assertTrue(manager.enableModule(module.getId()));
        assertTrue(module.isEnabled());
    }

    @Test
    void failedDisableStillLeavesModuleDisabled() {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule("misc.fail-disable", ModuleCategory.MISC);
        manager.register(module);
        manager.enableModule(module.getId());
        module.failDisable = true;

        assertThrows(IllegalStateException.class, () -> manager.disableModule(module.getId()));
        assertFalse(module.isEnabled());
        assertDoesNotThrow(manager::tick);
        assertEquals(0, module.tickCalls);
    }

    @Test
    void tickFailureDisablesFailingModuleAndContinues() {
        ModuleManager manager = new ModuleManager();
        TestModule failing = new TestModule("misc.failing", ModuleCategory.MISC);
        TestModule healthy = new TestModule("misc.healthy", ModuleCategory.MISC);
        failing.failTick = true;
        manager.register(failing);
        manager.register(healthy);
        manager.enableModule(failing.getId());
        manager.enableModule(healthy.getId());

        manager.tick();

        assertFalse(failing.isEnabled());
        assertEquals(1, failing.tickCalls);
        assertEquals(1, failing.disableCalls);
        assertEquals(1, healthy.tickCalls);

        manager.tick();
        assertEquals(1, failing.tickCalls);
        assertEquals(2, healthy.tickCalls);
    }

    @Test
    void rejectsUnknownModuleOperations() {
        ModuleManager manager = new ModuleManager();

        assertThrows(IllegalArgumentException.class, () -> manager.enableModule("missing"));
        assertThrows(IllegalArgumentException.class, () -> manager.disableModule("missing"));
        assertThrows(IllegalArgumentException.class, () -> manager.toggleModule("missing"));
    }

    @Test
    void moduleIdsMustBeStableLowercaseIdentifiers() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestModule("HUD.FPS", ModuleCategory.HUD)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new TestModule("hud fps", ModuleCategory.HUD)
        );
    }

    @Test
    void categoryIdsAreStableAndResolvable() {
        assertEquals("hud", ModuleCategory.HUD.getId());
        assertEquals(ModuleCategory.HUD, ModuleCategory.fromId("hud").orElseThrow());
        assertTrue(ModuleCategory.fromId("unknown").isEmpty());
        assertTrue(ModuleCategory.fromId(null).isEmpty());
    }

    private static final class TestModule extends Module {
        private int enableCalls;
        private int disableCalls;
        private int tickCalls;
        private boolean failEnable;
        private boolean failDisable;
        private boolean failTick;

        private TestModule(String id, ModuleCategory category) {
            super(id, id, "Test module", category);
        }

        @Override
        protected void onEnable() {
            enableCalls++;
            if (failEnable) {
                throw new IllegalStateException("Expected test enable failure");
            }
        }

        @Override
        protected void onDisable() {
            disableCalls++;
            if (failDisable) {
                throw new IllegalStateException("Expected test disable failure");
            }
        }

        @Override
        protected void onTick() {
            tickCalls++;
            if (failTick) {
                throw new IllegalStateException("Expected test tick failure");
            }
        }
    }
}
