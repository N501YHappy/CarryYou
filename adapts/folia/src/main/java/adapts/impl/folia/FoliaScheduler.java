package adapts.impl.folia;

import adapts.impl.TaskHandle;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

public class FoliaScheduler implements adapts.impl.schedulerImpl {

    @Override
    public FoliaTaskHandle GlobalRegionScheduler_runAtFixedRate(Plugin plugin, Runnable runnable, long delay, long period) {
        return new FoliaTaskHandle(Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, scheduledTask -> runnable.run(), delay, period));
    }

    @Override
    public void EntityScheduler_execute(Plugin plugin, Entity entity, Runnable task) {
        entity.getScheduler().run(plugin, scheduledTask -> task.run(), null);
    }
    @Override
    public void EntityScheduler_runDelayed(Plugin plugin, Entity entity, Runnable task,long delay) {
        entity.getScheduler().runDelayed(plugin, scheduledTask -> task.run(), null,delay);
    }

    @Override
    public TaskHandle EntityScheduler_runAtFixedRate(Plugin plugin, Entity entity,
                                                     Runnable task, Runnable retired,
                                                     long delay, long period) {
        ScheduledTask scheduled = entity.getScheduler().runAtFixedRate(
                plugin, scheduledTask -> task.run(), retired, delay, period);
        return scheduled == null ? null : new FoliaTaskHandle(scheduled);
    }
    @Override
    public void AsyncScheduler_run(Plugin plugin,Runnable task){
        Bukkit.getAsyncScheduler().runNow(plugin,scheduledTask -> task.run());
    }

    @Override
    public void cancelTasks(Plugin plugin) {
        Bukkit.getGlobalRegionScheduler().cancelTasks(plugin);
    }

    @Override
    public boolean isOwnedByCurrentRegion(Entity entity) {
        return Bukkit.isOwnedByCurrentRegion(entity);
    }

    @Override
    public boolean isOwnedByCurrentRegion(Block block) {
        return Bukkit.isOwnedByCurrentRegion(block);
    }

    @Override
    public boolean isOwnedByCurrentRegion(Location location) {
        return Bukkit.isOwnedByCurrentRegion(location);
    }
}
