package com.example.storageesp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;

/** Точка входа: связывает конфиг, клавиши, сканер и рендер. */
public class StorageEspClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EspConfig config = EspConfig.load();
        StorageScanner scanner = new StorageScanner(config);
        EspRenderer renderer = new EspRenderer(config, scanner);

        scanner.register();
        Keybinds.register(config, scanner);
        ClientTickEvents.END_CLIENT_TICK.register(scanner::tick);
        LevelRenderEvents.BEFORE_GIZMOS.register(renderer::render);
    }
}
