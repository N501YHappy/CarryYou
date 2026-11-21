package xyz.n501yhappy.carryyou.configs;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.n501yhappy.carryyou.services.MessageService;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public final class ConfigLoader {

    
    public static boolean check_update = true;
    public static String prefix = "&7[&aCarry&bYou&7] ";
    public static double needed_cps = 6.0;
    public static int cooldown = 1000;
    public static String progress_bar_left = "§7[";
    public static String progress_bar_right = "§7]";
    public static String progress_bar_empty = "§c♡";
    public static String progress_bar_filled = "§c♥";
    public static int progress_bar_length = 20;
    public static List<String> deny_worlds = new ArrayList<>();
    public static List<String> deny_entities = new ArrayList<>();
    public static double throw_power_attack = 1.5;
    public static double throw_power_interact = 0.5;
    public static boolean trigger_shift_f = false;
    public static boolean with_chicken = true;public static boolean with_creeper = true;

    private ConfigLoader() {
    }

    /**
     * Loads the main config and language file into the static fields.
     *
     * <p>Saves the default resources when missing, falls back to {@code en_us}
     * for unknown locales, translates {@code &} color codes, and normalizes
     * world and entity name casing.
     *
     * @param plugin          plugin whose data folder and config are used
     * @param message_service service receiving the loaded language configuration
     */
    public static void load(JavaPlugin plugin, MessageService message_service) {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();

        prefix = translateColors(config.getString("prefix", "&7[&aCarry&bYou&7] "));
        String locales = config.getString("locales", "zh_cn");

        locales = locales.toLowerCase();

        if (!isValidLocale(locales)) {
            plugin.getLogger().log(Level.WARNING, "The \"" + locales + "\" language file was not found; it has been replaced with en_us.");
            locales = "en_us";
        }
        File lang_file = new File(plugin.getDataFolder().getPath() + "/langs/" + locales + ".yml");
        if (!lang_file.exists()) {
            plugin.saveResource("langs/" + locales + ".yml", true);
        }
        message_service.setLangConfig(YamlConfiguration.loadConfiguration(lang_file));

        check_update = config.getBoolean("check_update", true);
        needed_cps = config.getDouble("needed_cps", 6.0);
        cooldown = (int) config.getDouble("cooldown", 1000);

        if (config.contains("progress_bar")) {
            progress_bar_left = translateColors(config.getString("progress_bar.left", "&7["));
            progress_bar_right = translateColors(config.getString("progress_bar.right", "&7]"));
            progress_bar_empty = translateColors(config.getString("progress_bar.empty", "&c♡"));
            progress_bar_filled = translateColors(config.getString("progress_bar.filled", "&c♥"));
            progress_bar_length = config.getInt("progress_bar.length", 20);
        }
        deny_worlds = config.getStringList("deny_worlds");
        for (int i = 0; i < deny_worlds.size(); i++) {
            deny_worlds.set(i, deny_worlds.get(i).toLowerCase());
        }
        deny_entities = config.getStringList("deny_entities");
        for (int i = 0; i < deny_entities.size(); i++) {
            deny_entities.set(i, deny_entities.get(i).toUpperCase());
        }
        if (config.contains("throw_power")) {
            throw_power_attack = config.getDouble("throw_power.attack", 0.9);
            throw_power_interact = config.getDouble("throw_power.interact", 0.9);
        }
        if (config.contains("trigger")) {
            trigger_shift_f = config.getBoolean("trigger.shift_f", true);
        }
        if (config.contains("fun")) {
            with_chicken = config.getBoolean("fun.with_chicken", true);
            with_creeper = config.getBoolean("fun.with_creeper", true);
        }
    }

    /**
     * Reloads the configuration.
     *
     * @param plugin          plugin whose data folder and config are used
     * @param message_service service receiving the loaded language configuration
     * @see #load(JavaPlugin, MessageService)
     */
    public static void reload(JavaPlugin plugin, MessageService message_service) {
        load(plugin, message_service);
    }

    /**
     * Translates {@code &}-style color codes to section-sign codes.
     *
     * @param text raw text, may be {@code null}
     * @return the translated text, or an empty string for {@code null}
     */
    private static String translateColors(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    /**
     * Checks whether a bundled language file exists for the locale.
     *
     * @param locale lower-case locale code
     * @return {@code true} for {@code en_us} or {@code zh_cn}
     */
    private static boolean isValidLocale(String locale) {
        return locale.equals("en_us") || locale.equals("zh_cn");
    }
}
