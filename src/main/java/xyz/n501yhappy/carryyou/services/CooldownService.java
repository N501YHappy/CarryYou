package xyz.n501yhappy.carryyou.services;

import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.utils.Cooldown;

/**
 * Owns the cooldown trackers shared across the plugin.
 *
 * <p>The carry cooldown follows the configured duration dynamically, so a
 * configuration reload takes effect without an explicit refresh step.
 */
public class CooldownService {
    private static final int ACTION_COOLDOWN = 100;

    private final Cooldown carryCooldown;
    private final Cooldown actionCooldown;

    /**
     * Creates both cooldown trackers.
     */
    public CooldownService() {
        this.carryCooldown = new Cooldown(() -> ConfigLoader.cooldown);
        this.actionCooldown = new Cooldown(ACTION_COOLDOWN);
    }

    /**
     * @return the cooldown applied between successful carries
     */
    public Cooldown carry() {
        return carryCooldown;
    }

    /**
     * @return the short cooldown applied between throw/place actions
     */
    public Cooldown action() {
        return actionCooldown;
    }
}
