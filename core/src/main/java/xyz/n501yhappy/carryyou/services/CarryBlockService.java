package xyz.n501yhappy.carryyou.services;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.EquipmentSlot;
import carryyou.api.models.CarriedBlock;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;
import xyz.n501yhappy.carryyou.utils.BlockEntity;
import xyz.n501yhappy.carryyou.utils.CarryBlockUtils;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CarryBlockService {
    private final Map<UUID, CarriedBlock> carriedBlocks = new ConcurrentHashMap<>();

    public CarryBlockService() {
    }

    public enum DropResult {
        SUCCESS,
        CANCELLED,
        NOT_EXISTS
    }

    public Entity carryUp(Player player, Block block) {
        BlockBreakEvent break_event = new BlockBreakEvent(block, player);
        Bukkit.getServer().getPluginManager().callEvent(break_event);
        if (break_event.isCancelled()) return null;

        Entity carried = BlockEntity.generate(block,block.getLocation());

        CarriedBlock carriedBlock = new CarriedBlock(player.getUniqueId(), block);
        block.setType(Material.AIR);
        register(carried.getUniqueId(), carriedBlock);

        return carried;
    }

    public void rollback(Entity carried, Block source) {
        CarriedBlock snapshot = remove(carried.getUniqueId());
        if (snapshot != null) {
            CarryBlockUtils.applyCarriedBlock(source, snapshot);
        }
    }

    public DropResult drop(Player player, UUID carried, Block clickedBlock, BlockFace face) {
        Block target_block = player.getWorld().getBlockAt(clickedBlock.getLocation().add(face.getDirection()));

        BlockPlaceEvent place_event = new BlockPlaceEvent(
                target_block,
                target_block.getState(),
                clickedBlock,
                player.getInventory().getItemInMainHand(),
                player,
                true,
                EquipmentSlot.HAND
        );
        Bukkit.getServer().getPluginManager().callEvent(place_event);
        if (place_event.isCancelled()) return DropResult.CANCELLED;

        CarriedBlock carried_block = get(carried);
        if (carried_block == null) {
            remove(carried);
            return DropResult.NOT_EXISTS;
        }

        CarryBlockUtils.applyCarriedBlock(target_block, carried_block);
        remove(carried);
        return DropResult.SUCCESS;
    }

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
        if (blockEntity != null) blockEntity.remove();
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
