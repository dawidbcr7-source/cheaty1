package dev.kezro.client;

import dev.kezro.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Main client entrypoint for KEZRO CLIENT. */
public final class KezroClient implements ClientModInitializer {
    public static final String MOD_ID = "kezro";
    public static final String DISPLAY_NAME = "KEZRO CLIENT";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final ModuleManager MODULE_MANAGER = new ModuleManager();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> MODULE_MANAGER.tick());
        LOGGER.info("{} initialized for Minecraft 1.21.11. ModuleManager is ready.", DISPLAY_NAME);
    }

    /** Returns the central registry used by KEZRO client features. */
    public static ModuleManager getModuleManager() {
        return MODULE_MANAGER;
    }
}
