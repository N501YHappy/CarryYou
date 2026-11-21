package xyz.n501yhappy.carryyou.utils;

import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.n501yhappy.carryyou.services.NotificationService;

/**
 * Static logging facade used across the plugin.
 *
 * <p>The single instance is created by the plugin composition root during
 * {@code onLoad}. The static helpers are kept for convenience so that pure
 * utility classes can log without receiving a logger dependency.
 */
public class CarryLogger {
    public static CarryLogger instance;

    private final CommandSender sender;
    private final NotificationService notificationService;

    /**
     * Creates the facade and registers it as the static instance.
     *
     * @param plugin              owning plugin, used to resolve the console sender
     * @param notificationService service used to format and deliver messages
     */
    public CarryLogger(JavaPlugin plugin, NotificationService notificationService){
        instance = this;
        this.sender = plugin.getServer().getConsoleSender();
        this.notificationService = notificationService;
    }

    /**
     * Logs an informational message to the console.
     *
     * @param message message text
     */
    public static void info(String message){
        instance.notificationService.info(instance.sender, message);
    }

    /**
     * Logs a warning to the console.
     *
     * @param message message text
     */
    public static void warn(String message){
        instance.notificationService.warn(instance.sender, message);
    }

    /**
     * Logs an error to the console and prints the stack trace.
     *
     * @param message message text
     * @param error   throwable whose stack trace should be printed
     */
    public static void error(String message,Throwable error){
        instance.notificationService.error(instance.sender, message);
        error.printStackTrace();
    }
}
