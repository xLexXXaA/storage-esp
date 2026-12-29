package com.example.storageesp;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Рисует боксы встроенными гизмосами игры. setAlwaysOnTop() даёт видимость
 * сквозь стены, а батчинг и совместимость с графическим бэкендом берёт на себя игра.
 */
public class EspRenderer {
    private final EspConfig config;
    private final StorageScanner scanner;

    public EspRenderer(EspConfig config, StorageScanner scanner) {
        this.config = config;
        this.scanner = scanner;
    }

    public void render(LevelRenderContext context) {
        if (!config.active || (scanner.blocks().isEmpty() && scanner.entities().isEmpty())) return;

        // Позиция камеры, а не игрока: дистанция верна и во freecam
        Vec3 camera = context.levelState().cameraRenderState.pos;
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);

        try (Gizmos.TemporaryCollection ignored = context.levelRenderer().collectPerFrameRenderThreadGizmos()) {
            for (StorageScanner.BlockTarget target : scanner.blocks()) {
                draw(camera, target.box(), target.category());
            }
            for (StorageScanner.EntityTarget target : scanner.entities()) {
                Entity e = target.entity();
                if (e.isRemoved()) continue;
                // Плавное движение между тиками
                AABB box = e.getBoundingBox().move(e.getPosition(partialTick).subtract(e.position()));
                draw(camera, box, target.category());
            }
        }
    }

    private void draw(Vec3 camera, AABB box, Category category) {
        EspConfig.Entry entry = config.get(category);
        double max = config.maxDistance;
        if (!entry.enabled || box.getCenter().distanceToSqr(camera) > max * max) return;
        Gizmos.cuboid(box, GizmoStyle.stroke(entry.color, config.lineWidth)).setAlwaysOnTop();
    }
}
