package com.example.storageesp;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Ползунки R, G, B и прозрачности для одного типа. */
public class ColorScreen extends Screen {
    private final Screen parent;
    private final EspConfig.Entry entry;

    public ColorScreen(Screen parent, Category category, EspConfig.Entry entry) {
        super(Component.translatable(category.translationKey()));
        this.parent = parent;
        this.entry = entry;
    }

    @Override
    protected void init() {
        channel(0, "storageesp.red", 16);
        channel(1, "storageesp.green", 8);
        channel(2, "storageesp.blue", 0);
        channel(3, "storageesp.alpha", 24);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 - 75, 160, 150, 20).build());
    }

    private void channel(int row, String key, int shift) {
        addRenderableWidget(new ValueSlider(width / 2 - 100, 60 + row * 23, 200, key,
                0, 255, 1, (entry.color >>> shift) & 255,
                v -> entry.color = (entry.color & ~(255 << shift)) | ((int) v << shift)));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractRenderState(context, mouseX, mouseY, delta);
        context.centeredText(font, title, width / 2, 16, 0xFFFFFFFF);
        context.fill(width / 2 - 40, 32, width / 2 + 40, 52, entry.color);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
