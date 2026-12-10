package xyz.n501yhappy.carryyou.utils;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntSupplier;

/**
 * Tracks a per-UUID cooldown in milliseconds.
 *
 * <p>{@link #checkCooldown(UUID)} only reads the current state; call
 * {@link #updateCooldown(UUID)} to start a new cooldown after a successful action.
 *
 * <p>The duration may either be fixed or supplied dynamically, which lets a
 * cooldown follow configuration reloads without any explicit refresh step.
 */
public class Cooldown {
    private final Map<UUID,Long> last_action = new ConcurrentHashMap<>();
    private final IntSupplier duration;

    /**
     * 创建一个冷却对象
     *
     * @param cooldown 以毫秒为单位的冷却
     */
    public Cooldown(int cooldown){
        this(() -> cooldown);
    }

    /**
     * 创建一个冷却对象
     *
     * @param duration 用一个毫秒为单位的冷却的供给者创建
     */
    public Cooldown(IntSupplier duration){
        this.duration = duration;
    }

    /**
     * 检查是否完成冷却
     *
     * @param uuid 要被查的
     * @return {@code true} 如果完成冷却
     */
    public boolean checkCooldown(UUID uuid){
        long now = System.currentTimeMillis();
        Long last = last_action.get(uuid);

        if (last == null) { // 第一次没有
            return true;
        }
        return (now - last >= duration.getAsInt());
    }

    /**
     * 开始一个人的冷却
     *
     * @param uuid UUID 被开始的人
     */
    public void updateCooldown(UUID uuid){
        long now = System.currentTimeMillis();
        last_action.put(uuid, now);
    }

    /**
     * 返回剩下时间
     *
     * @param uuid 被查的人
     * @return 返回一个非负的生育秒数 返回 {@code 0} 如果完成冷却
     */
    public Integer getRemains(UUID uuid){
        Long last = last_action.get(uuid);
        if (last == null) {
            return 0;
        }
        long remaining = duration.getAsInt() - (System.currentTimeMillis() - last);
        return (int) Math.max(remaining, 0);
    }
}
