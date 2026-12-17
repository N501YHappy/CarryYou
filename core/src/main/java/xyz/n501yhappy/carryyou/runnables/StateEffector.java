package xyz.n501yhappy.carryyou.runnables;

import adapts.impl.MicheleScheduler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import xyz.n501yhappy.carryyou.utils.state.ChickenState;

import java.util.UUID;

public class StateEffector implements Runnable { //用于给予玩家特殊状态
    private final Plugin plugin;
    private final ChickenState chickenState = ChickenState.getInstance();
    private final int duration;

    public StateEffector(Plugin plugin, int duration) {
        this.plugin = plugin;
        this.duration = duration;
    }

    @Override
    public void run() {
        for (UUID uuid : chickenState.getWithTarget()) {
            Entity entity = Bukkit.getEntity(uuid);
            if (entity == null) {
                chickenState.remove(uuid);
                continue;
            }
            if (!(entity instanceof LivingEntity)) continue;
            MicheleScheduler.EntityScheduler_execute(plugin,entity,() -> {
                ((LivingEntity) entity).addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, duration+10, 1,true,false));
            });
        }
    }
}
