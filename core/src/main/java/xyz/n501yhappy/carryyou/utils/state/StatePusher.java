package xyz.n501yhappy.carryyou.utils.state;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 用来传递抓举的特殊状态，比如抓鸡可以缓降什么的
 */
public abstract class StatePusher {
    private final Plugin plugin;
    private final List<Class<?>> targetClasses;

    private final Object lock = new Object(); //一个锁，防止多线程并发下的错误
    private final Map<UUID, Boolean> hasTarget = new HashMap<>(); // 所在链上是否有目标生物
    private final Set<UUID> withTarget = new HashSet<>(); // 真正要有effect的那些
    private final Map<UUID, UUID> linked = new HashMap<>(); // 被抱起实体 -> 抱起者
    private final Map<UUID, BukkitTask> tasks = new HashMap<>(); //记录每个实体对应的effect task

    /**
     * 构造方法
     *
     * @param plugin        用于持有每个实体定时任务的插件
     * @param targetClasses 视为被追踪目标的实体类型
     */
    protected StatePusher(Plugin plugin, Class<?>... targetClasses) {
        this.plugin = plugin;
        this.targetClasses = List.of(targetClasses);
    }

    /**
     * 是不是目标
     *
     * @param entity 要检查的实体
     * @return 如果是返回 {@code true}
     */
    private boolean isTarget(Entity entity) {
        if (entity == null) return false;
        for (Class<?> targetClass : targetClasses) {
            if (targetClass.isInstance(entity)) return true;
        }
        return false;
    }

    public abstract boolean trigger();

    protected abstract void applyEffect(Entity entity);

    protected long effectInitialDelayTicks() {
        return 1L;
    }

    protected long effectPeriodTicks() {
        return 20L;
    }

    public void onCarry(Entity carrier, Entity carried) {
        if (!trigger()) return;
        synchronized (lock) {
            UUID carrierId = carrier.getUniqueId();
            UUID carriedId = carried.getUniqueId();

            if (isTarget(carried)) { // 被抱起的实体是目标：立即向下传播状态
                pushDown(carrierId, carriedId, true);
            } else {
                linked.put(carriedId, carrierId);
                if (hasTarget.getOrDefault(carriedId, false)) {
                    //被抱的存在状态，向下传递
                    pushDown(carrierId, carriedId, true);
                }
            }
        }
    }

    private void pushDown(UUID uuid, UUID fa, boolean add) {
        if (add) {
            hasTarget.put(uuid, true);
            deactivate(fa);

            UUID next = linked.get(uuid);
            if (next == null) {
                activate(uuid);
                return;
            }
            deactivate(uuid);
            pushDown(next, uuid, true);
        } else {
            if (hasTarget.getOrDefault(fa, false)) {
                activate(fa);
            }
            deactivate(uuid);

            Entity entity = Bukkit.getEntity(uuid);
            if (isTarget(entity)) return;
            hasTarget.put(uuid, false);
            UUID next = linked.get(uuid);
            if (next == null) return;
            pushDown(next, uuid, false);
        }
    }

    /**
     * 将实体加入 {@link #withTarget} 并启动它的专属定时任务。
     * 必须在持有 {@link #lock} 时调用。
     */
    private void activate(UUID uuid) {
        if (!withTarget.add(uuid)) return;

        Entity entity = Bukkit.getEntity(uuid);
        if (entity == null) return;

        BukkitTask handle = Bukkit.getScheduler().runTaskTimer(
                plugin,
                () -> tick(uuid, entity),
                effectInitialDelayTicks(),
                effectPeriodTicks());
        tasks.put(uuid, handle);
    }

    /**
     * 将实体从 {@link #withTarget} 中移除并取消它的专属定时任务。
     */
    private void deactivate(UUID uuid) {
        BukkitTask handle;
        synchronized (lock) {
            withTarget.remove(uuid);
            handle = tasks.remove(uuid);
        }
        if (handle != null) {
            handle.cancel();
        }
    }

    /**
     * 在服务端主线程上执行。
     */
    private void tick(UUID uuid, Entity entity) {
        synchronized (lock) {
            if (!withTarget.contains(uuid)) return;
        }
        if (!entity.isValid()) {
            deactivate(uuid);
            return;
        }
        applyEffect(entity);
    }

    public void onDrop(Entity carrier, Entity carried) {
        if (!trigger()) return;
        synchronized (lock) {
            UUID carrierId = carrier.getUniqueId();
            UUID carriedId = carried.getUniqueId();

            if (isTarget(carried) || hasTarget.getOrDefault(carrierId, false)) {
                pushDown(carrierId, carriedId, false);
            }
            if (!isTarget(carried)) {
                linked.remove(carriedId);
            }
        }
    }

    public boolean remove(UUID uuid) {
        BukkitTask handle;
        boolean removed;
        synchronized (lock) {
            removed = hasTarget.remove(uuid) != null;
            withTarget.remove(uuid);
            linked.remove(uuid);
            handle = tasks.remove(uuid);
        }
        if (handle != null) {
            handle.cancel();
        }
        return removed;
    }

    public void clear() {
        List<BukkitTask> handles;
        synchronized (lock) {
            handles = new ArrayList<>(tasks.values());
            tasks.clear();
            withTarget.clear();
            hasTarget.clear();
            linked.clear();
        }
        for (BukkitTask handle : handles) {
            handle.cancel();
        }
    }

    public List<UUID> getWithTarget() {
        synchronized (lock) {
            return new ArrayList<>(withTarget);
        }
    }

    public boolean isWithTarget(UUID uuid) {
        synchronized (lock) {
            return withTarget.contains(uuid);
        }
    }

    public boolean hasTarget(UUID uuid) {
        synchronized (lock) {
            return Boolean.TRUE.equals(hasTarget.get(uuid));
        }
    }
}
