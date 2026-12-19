package xyz.n501yhappy.carryyou.utils.state;

import org.bukkit.entity.Chicken;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.Plugin;
import xyz.n501yhappy.carryyou.CarryYou;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;

public class ChickenState extends StatePusher {
    private static final int EFFECT_DURATION_TICKS = 30;
    private static volatile ChickenState instance;

    public static ChickenState getInstance() {
        ChickenState current = instance;
        if (current == null) {
            synchronized (ChickenState.class) {
                if (instance == null) {
                    instance = new ChickenState(CarryYou.getInstance());
                }
                current = instance;
            }
        }
        return current;
    }

    public ChickenState(Plugin plugin) {
        super(plugin, Chicken.class);
    }

    @Override
    public boolean trigger() {
        return ConfigLoader.with_chicken;
    }

    @Override
    protected void applyEffect(Entity entity) {
        if (entity instanceof LivingEntity living) {
            living.addPotionEffect(new PotionEffect(
                    PotionEffectType.SLOW_FALLING,
                    EFFECT_DURATION_TICKS,
                    1,
                    true,
                    false));
        }
    }
}
