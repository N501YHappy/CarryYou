package adapts.impl.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

public class BukkitScheduler implements adapts.impl.schedulerImpl {

    @Override
    public BukkitTaskHandle GlobalRegionScheduler_runAtFixedRate(Plugin plugin, Runnable runnable, long delay, long period) {
        return new BukkitTaskHandle(Bukkit.getScheduler().runTaskTimer(plugin, runnable, delay, period));
    }

    @Override
    public void EntityScheduler_execute(Plugin plugin, Entity entity, Runnable task) {
        Bukkit.getScheduler().runTask(plugin, task);
    }

    @Override
    public void EntityScheduler_runDelayed(Plugin plugin, Entity entity, Runnable task, long delay) {
        Bukkit.getScheduler().runTaskLater(plugin, task, delay);
    }

    @Override
    public adapts.impl.TaskHandle EntityScheduler_runAtFixedRate(Plugin plugin, Entity entity,
                                                                 Runnable task, Runnable retired,
                                                                 long delay, long period) {
        return new BukkitTaskHandle(Bukkit.getScheduler().runTaskTimer(plugin, task, delay, period));
    }

    @Override
    public void AsyncScheduler_run(Plugin plugin, Runnable task) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, task);
    }


    @Override
    public void cancelTasks(Plugin plugin) {
        Bukkit.getScheduler().cancelTasks(plugin);
    }

    @Override
    public boolean isOwnedByCurrentRegion(Entity entity) {
        return true;
    }

    @Override
    public boolean isOwnedByCurrentRegion(Block block) {
        return true;
    }

    @Override
    public boolean isOwnedByCurrentRegion(Location location) {
        return true;
    }
}
