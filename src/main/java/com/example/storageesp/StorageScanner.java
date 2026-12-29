package com.example.storageesp;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractChestedHorse;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.*;

/**
 * Раз в полсекунды собирает список целей, чтобы не обходить мир каждый кадр.
 * Чанки отслеживаются событиями Fabric API, поэтому Mixin не нужен.
 */
public class StorageScanner {
    private static final int INTERVAL_TICKS = 10;

    public record BlockTarget(AABB box, Category category) {}
    public record EntityTarget(Entity entity, Category category) {}

    private final EspConfig config;
    private final Set<LevelChunk> chunks = new HashSet<>();
    private final List<BlockTarget> blocks = new ArrayList<>();
    private final List<EntityTarget> entities = new ArrayList<>();
    private int cooldown;

    public StorageScanner(EspConfig config) {
        this.config = config;
    }

    public void register() {
        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> chunks.add(chunk));
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> chunks.remove(chunk));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            chunks.clear();
            blocks.clear();
            entities.clear();
        });
    }

    public List<BlockTarget> blocks() { return blocks; }
    public List<EntityTarget> entities() { return entities; }
    public void requestScan() { cooldown = 0; }

    public void tick(Minecraft client) {
        if (!config.active || client.level == null || --cooldown > 0) return;
        cooldown = INTERVAL_TICKS;
        blocks.clear();
        entities.clear();

        // Чанки старого измерения выбрасываем
        chunks.removeIf(chunk -> chunk.getLevel() != client.level);

        for (LevelChunk chunk : chunks) {
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                Category category = categoryOf(be);
                if (category == null || !config.get(category).enabled) continue;
                AABB box = boxOf(client, be);
                if (box != null) blocks.add(new BlockTarget(box, category));
            }
        }

        for (Entity entity : client.level.entitiesForRendering()) {
            Category category = categoryOf(entity);
            if (category != null && config.get(category).enabled) {
                entities.add(new EntityTarget(entity, category));
            }
        }
    }

    private static Category categoryOf(BlockEntity be) {
        // Ловушка наследуется от сундука, поэтому проверяется раньше.
        // Медные сундуки тоже ChestBlockEntity.
        if (be instanceof TrappedChestBlockEntity) return Category.TRAPPED_CHEST;
        if (be instanceof ChestBlockEntity) return Category.CHEST;
        if (be instanceof BarrelBlockEntity) return Category.BARREL;
        if (be instanceof ShulkerBoxBlockEntity) return Category.SHULKER_BOX;
        if (be instanceof EnderChestBlockEntity) return Category.ENDER_CHEST;
        if (be instanceof HopperBlockEntity) return Category.HOPPER;
        if (be instanceof DispenserBlockEntity) return Category.DISPENSER; // включая Dropper
        if (be instanceof AbstractFurnaceBlockEntity) return Category.FURNACE;
        if (be instanceof BrewingStandBlockEntity) return Category.BREWING_STAND;
        if (be instanceof CrafterBlockEntity) return Category.CRAFTER;
        if (be instanceof ShelfBlockEntity) return Category.SHELF;
        if (be instanceof ChiseledBookShelfBlockEntity || be instanceof DecoratedPotBlockEntity
                || be instanceof JukeboxBlockEntity || be instanceof LecternBlockEntity
                || be instanceof CampfireBlockEntity) return Category.OTHER_BLOCK;
        // Запасной вариант: любой другой контейнер
        return be instanceof Container ? Category.OTHER_BLOCK : null;
    }

    private static Category categoryOf(Entity e) {
        if (e instanceof MinecartChest) return Category.CHEST_MINECART;
        if (e instanceof MinecartHopper) return Category.HOPPER_MINECART;
        if (e instanceof AbstractChestBoat) return Category.CHEST_BOAT;
        if (e instanceof AbstractChestedHorse horse) return horse.hasChest() ? Category.PACK_ANIMAL : null;
        // Следующие показываем только если в них что-то есть
        if (e instanceof ItemFrame frame) return frame.getItem().isEmpty() ? null : Category.ITEM_FRAME;
        if (e instanceof CopperGolem golem) return golem.getMainHandItem().isEmpty() ? null : Category.COPPER_GOLEM;
        if (e instanceof ArmorStand stand) {
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (!stand.getItemBySlot(slot).isEmpty()) return Category.ARMOR_STAND;
            }
            return null;
        }
        return e instanceof Container ? Category.OTHER_ENTITY : null;
    }

    /** Бокс блока по его форме. Двойной сундук объединяется в один бокс. */
    private static AABB boxOf(Minecraft client, BlockEntity be) {
        BlockPos pos = be.getBlockPos();
        BlockState state = be.getBlockState();
        AABB box = shapeBox(client, state, pos);
        if (box == null || !(state.getBlock() instanceof ChestBlock)) return box;

        ChestType type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.SINGLE) return box;

        BlockPos otherPos = pos.relative(ChestBlock.getConnectedDirection(state));
        BlockState other = client.level.getBlockState(otherPos);
        if (!(other.getBlock() instanceof ChestBlock)) return box; // вторая половина не загружена
        if (type == ChestType.LEFT) return null;                   // бокс нарисует правая половина

        AABB otherBox = shapeBox(client, other, otherPos);
        return otherBox == null ? box : box.minmax(otherBox);
    }

    private static AABB shapeBox(Minecraft client, BlockState state, BlockPos pos) {
        VoxelShape shape = state.getShape(client.level, pos);
        return shape.isEmpty() ? null : shape.bounds().move(pos);
    }
}
