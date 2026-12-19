package adapts.impl;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

/**
 * 平台调度器静态门面，所有方法转发到当前平台（Bukkit / Folia）实现
 */
public final class MicheleScheduler {
    private static volatile schedulerImpl backend;
    private static volatile boolean folia;

    private MicheleScheduler() {}

    public static void init(boolean isPaper) throws ReflectiveOperationException {
        if (backend != null) return;
        synchronized (MicheleScheduler.class) {
            if (backend == null) {
                String pkg = MicheleScheduler.class.getPackage().getName() + "." + (isPaper ? "folia" : "bukkit");
                schedulerImpl impl = newInstance(pkg, (isPaper ? "Folia" : "Bukkit") + "Scheduler");
                folia = isPaper;
                backend = impl;
            }
        }
    }
    
    public static boolean isFolia() {
        return folia;
    }

    public static TaskHandle GlobalRegionScheduler_runAtFixedRate(Plugin plugin, Runnable runnable, long delay, long period) {
        return backend.GlobalRegionScheduler_runAtFixedRate(plugin, runnable, delay, period);
    }

    public static void EntityScheduler_execute(Plugin plugin, Entity entity, Runnable task) {
        backend.EntityScheduler_execute(plugin, entity, task);
    }

    public static void EntityScheduler_runDelayed(Plugin plugin, Entity entity, Runnable task, long delay) {
        backend.EntityScheduler_runDelayed(plugin, entity, task, delay);
    }

    public static TaskHandle EntityScheduler_runAtFixedRate(Plugin plugin, Entity entity,
                                                            Runnable task, Runnable retired,
                                                            long delay, long period) {
        return backend.EntityScheduler_runAtFixedRate(plugin, entity, task, retired, delay, period);
    }

    public static void AsyncScheduler_run(Plugin plugin, Runnable task) {
        backend.AsyncScheduler_run(plugin, task);
    }

    public static void cancelTasks(Plugin plugin) {
        backend.cancelTasks(plugin);
    }

    public static boolean isOwnedByCurrentRegion(Entity entity) {
        return backend.isOwnedByCurrentRegion(entity);
    }

    public static boolean isOwnedByCurrentRegion(Block block) {
        return backend.isOwnedByCurrentRegion(block);
    }

    public static boolean isOwnedByCurrentRegion(Location location) {
        return backend.isOwnedByCurrentRegion(location);
    }

    private static <T> T newInstance(String pkg, String c) throws ReflectiveOperationException {
        Class<?> type = Class.forName(pkg + "." + c);
        return newInstance(type);
    }

    @SuppressWarnings("unchecked")
    private static <T> T newInstance(Class<?> type) throws ReflectiveOperationException {
        return (T) type.getDeclaredConstructor().newInstance();
    }
}
