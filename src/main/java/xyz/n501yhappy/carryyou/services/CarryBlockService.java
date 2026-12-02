package xyz.n501yhappy.carryyou.services;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import xyz.n501yhappy.carryyou.models.CarriedBlock;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores snapshots of blocks that are currently being carried.
 *
 * <p>Carried blocks are represented by a temporary entity (see the NMS module).
 * The snapshot is keyed by that entity's UUID so the original block data and
 * inventory contents can be restored when the block is placed again.
 *
 * <p>Instances are created by the plugin composition root and injected into
 * every consumer.
 */
public class CarryBlockService {
    private final Map<UUID, CarriedBlock> carriedBlocks = new ConcurrentHashMap<>();

    public CarryBlockService() {}

    public void register(UUID entityId, CarriedBlock block) {
        carriedBlocks.put(entityId, block);
    }

    public CarriedBlock get(UUID entityId) {
        return carriedBlocks.get(entityId);
    }

    public boolean isCarriedBlock(UUID entityId) {
        return carriedBlocks.containsKey(entityId);
    }

    public CarriedBlock remove(UUID entityId) {
        Entity blockEntity = Bukkit.getEntity(entityId);
        if(blockEntity != null) blockEntity.remove();
        return carriedBlocks.remove(entityId);
    }

    public void cleanInvalid() {
        carriedBlocks.keySet().removeIf(entityId -> Bukkit.getEntity(entityId) == null);
    }

    public void cleanup() {
        for (UUID entityId : carriedBlocks.keySet()) {
            Entity entity = Bukkit.getEntity(entityId);
            if (entity != null) entity.remove();
        }
        carriedBlocks.clear();
    }
}
