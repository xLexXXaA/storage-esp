package com.example.storageesp;

/** Типы хранилищ. Цвет по умолчанию в формате ARGB. */
public enum Category {
    CHEST(true, 0xFF33FF33),
    TRAPPED_CHEST(true, 0xFFFF3333),
    BARREL(true, 0xFFC8893C),
    SHULKER_BOX(true, 0xFFB044FF),
    ENDER_CHEST(true, 0xFF00C8B4),
    HOPPER(true, 0xFFFF9900),
    DISPENSER(true, 0xFFBBBBBB),   // раздатчик и выбрасыватель
    FURNACE(true, 0xFFFFE066),     // печь, плавильня, коптильня
    BREWING_STAND(true, 0xFFFF66CC),
    CRAFTER(true, 0xFF996633),
    SHELF(true, 0xFFD2B48C),
    OTHER_BLOCK(false, 0xFF6699FF), // полка, ваза, проигрыватель, кафедра, костёр
    CHEST_MINECART(true, 0xFF99FF00),
    HOPPER_MINECART(true, 0xFFFF6600),
    CHEST_BOAT(true, 0xFF33CCFF),
    PACK_ANIMAL(true, 0xFFFFFFFF),  // ослы, мулы, ламы с сундуком
    ITEM_FRAME(false, 0xFFFFFF00),
    ARMOR_STAND(false, 0xFFFF99AA),
    COPPER_GOLEM(false, 0xFFE07848),
    OTHER_ENTITY(true, 0xFF3355FF); // прочие сущности-контейнеры

    public final boolean defaultEnabled;
    public final int defaultColor;

    Category(boolean enabled, int color) {
        this.defaultEnabled = enabled;
        this.defaultColor = color;
    }

    public String translationKey() {
        return "storageesp.category." + name().toLowerCase(java.util.Locale.ROOT);
    }
}
