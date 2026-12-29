package com.example.storageesp;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Главное меню: переключатели типов, выбор цвета, дистанция и толщина. */
public class ConfigScreen extends Screen {
    private final Screen parent;
    private final EspConfig config;
    private final StorageScanner scanner;

    public ConfigScreen(Screen parent, EspConfig config, StorageScanner scanner) {
        super(Component.literal("Storage ESP"));
        this.parent = parent;
        this.config = config;
        this.scanner = scanner;
    }

    @Override
    protected void init() {
        int left = width / 2 - 198;
        int top = 24;
        Category[] all = Category.values();

        for (int i = 0; i < all.length; i++) {
            Category category = all[i];
            EspConfig.Entry entry = config.get(category);
            int x = left + (i % 3) * 133;
            int y = top + (i / 3) * 22;

            addRenderableWidget(Button.builder(label(category), button -> {
                entry.enabled = !entry.enabled;
                button.setMessage(label(category));
                scanner.requestScan();
            }).bounds(x, y, 108, 20).build());

            addRenderableWidget(Button.builder(
                    Component.literal("■").withStyle(s -> s.withColor(entry.color & 0xFFFFFF)),
                    button -> minecraft.gui.setScreen(new ColorScreen(this, category, entry))
            ).bounds(x + 109, y, 20, 20).build());
        }

        int y = top + 7 * 22 + 4; // 20 типов = 7 рядов
        addRenderableWidget(new ValueSlider(left, y, 196, "storageesp.distance",
                16, 1024, 16, config.maxDistance, v -> config.maxDistance = (int) v));
        addRenderableWidget(new ValueSlider(left + 199, y, 196, "storageesp.line_width",
                0.5, 8, 0.5, config.lineWidth, v -> config.lineWidth = (float) v));
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 - 75, y + 26, 150, 20).build());
    }

    private Component label(Category category) {
        return Component.translatable(category.translationKey())
                .append(": ")
                .append(CommonComponents.optionStatus(config.get(category).enabled));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        config.save();
        scanner.requestScan();
        minecraft.gui.setScreen(parent);
    }
}
