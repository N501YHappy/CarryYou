package xyz.n501yhappy.carryyou.utils;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.util.Transformation;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

public class BlockEntity {
    public static Entity generate(Block block, Location location) {
        return generate(block.getBlockData(), location);
    }

    public static Entity generate(BlockData blockData, Location location) {
        BlockDisplay entity = location.getWorld().spawn(location, BlockDisplay.class, CreatureSpawnEvent.SpawnReason.CUSTOM);
        entity.setBlock(blockData);

        float BLOCK_SIZE = 1.0F;
        float BLOCK_BASE_OFFSET = -0.5F;
        entity.setTransformation(
                new Transformation(
                        new Vector3f(BLOCK_BASE_OFFSET * BLOCK_SIZE, 0.2f, BLOCK_BASE_OFFSET * BLOCK_SIZE),
                        new AxisAngle4f(),
                        new Vector3f(BLOCK_SIZE, BLOCK_SIZE, BLOCK_SIZE),
                        new AxisAngle4f()
                )
        );
        return entity;
    }
}
