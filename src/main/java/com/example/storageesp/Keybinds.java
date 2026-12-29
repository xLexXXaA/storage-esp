package com.example.storageesp;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Клавиши переназначаются в настройках управления, раздел Storage ESP. */
public final class Keybinds {
    private Keybinds() {}

    public static void register(EspConfig config, StorageScanner scanner) {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("storageesp", "main"));
        KeyMapping toggle = key("toggle", InputConstants.KEY_R, category);
        KeyMapping settings = key("settings", InputConstants.KEY_O, category);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                config.active = !config.active;
                config.save();
                scanner.requestScan();
                if (client.player != null) {
                    client.player.sendOverlayMessage(Component.translatable(
                            config.active ? "storageesp.on" : "storageesp.off"));
                }
            }
            while (settings.consumeClick()) {
                client.gui.setScreen(new ConfigScreen(client.gui.screen(), config, scanner));
            }
        });
    }

    private static KeyMapping key(String name, int code, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.storageesp." + name, InputConstants.Type.KEYBOARD, code, category));
    }
}
