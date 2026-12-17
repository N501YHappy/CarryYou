package xyz.n501yhappy.carryyou.utils;

import adapts.impl.MicheleScheduler;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;

/**
 * 线程归属检查门面喵
 */
public final class RegionGuard {
    private RegionGuard() {
    }

    public static boolean owns(Entity entity) {
        return entity != null && MicheleScheduler.isOwnedByCurrentRegion(entity);
    }

    public static boolean owns(Block block) {
        return block != null && MicheleScheduler.isOwnedByCurrentRegion(block);
    }

    public static boolean owns(Location location) {
        return location != null && location.getWorld() != null
                && MicheleScheduler.isOwnedByCurrentRegion(location);
    }

    public static boolean isFolia() {
        return MicheleScheduler.isFolia();
    }
}
