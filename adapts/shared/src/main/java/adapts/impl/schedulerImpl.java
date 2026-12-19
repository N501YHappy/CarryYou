package adapts.impl;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

public interface schedulerImpl {
    TaskHandle GlobalRegionScheduler_runAtFixedRate(Plugin plugin, Runnable runnable, long delay, long period);

    void EntityScheduler_execute(Plugin plugin, Entity entity, Runnable task);

    void EntityScheduler_runDelayed(Plugin plugin, Entity entity, Runnable task, long delay);

    TaskHandle EntityScheduler_runAtFixedRate(Plugin plugin, Entity entity, Runnable task, Runnable retired, long delay, long period);

    void AsyncScheduler_run(Plugin plugin, Runnable task);

    void cancelTasks(Plugin plugin);

    boolean isOwnedByCurrentRegion(Entity entity);

    boolean isOwnedByCurrentRegion(Block block);

    boolean isOwnedByCurrentRegion(Location location);
}
