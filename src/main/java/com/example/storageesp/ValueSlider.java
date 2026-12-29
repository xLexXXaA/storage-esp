package com.example.storageesp;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;

/** Ползунок для числа в диапазоне [min, max] с заданным шагом. */
public class ValueSlider extends AbstractSliderButton {
    private final String key;
    private final double min, max, step;
    private final DoubleConsumer setter;

    public ValueSlider(int x, int y, int width, String key,
                       double min, double max, double step, double current, DoubleConsumer setter) {
        super(x, y, width, 20, Component.empty(), (current - min) / (max - min));
        this.key = key;
        this.min = min;
        this.max = max;
        this.step = step;
        this.setter = setter;
        updateMessage();
    }

    private double current() {
        return Math.round((min + value * (max - min)) / step) * step;
    }

    @Override
    protected void updateMessage() {
        double v = current();
        String shown = step >= 1 ? String.valueOf((int) v) : String.format("%.1f", v);
        setMessage(Component.translatable(key, shown));
    }

    @Override
    protected void applyValue() {
        setter.accept(current());
    }
}
