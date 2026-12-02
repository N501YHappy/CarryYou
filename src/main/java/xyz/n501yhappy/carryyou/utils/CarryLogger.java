package xyz.n501yhappy.carryyou.utils;

import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.n501yhappy.carryyou.services.NotificationService;

/**
 * 用来向控制台输出东西的工具类
 *
 * <p>唯一实例由插件组合根在 {@code onLoad} 期间创建。保留静态辅助方法是为了方便，
 * 使纯工具类无需接收 logger 依赖即可记录日志。
 */
public class CarryLogger {
    public static CarryLogger instance;

    private final CommandSender sender;
    private final NotificationService notificationService;

    /**
     * 创建对象
     *
     * @param plugin              所属插件，用于解析控制台发送者
     * @param notificationService 用于格式化并投递消息的服务
     */
    public CarryLogger(JavaPlugin plugin, NotificationService notificationService){
        instance = this;
        this.sender = plugin.getServer().getConsoleSender();
        this.notificationService = notificationService;
    }

    /**
     * 向控制台记录一条信息性消息
     *
     * @param message 消息文本
     */
    public static void info(String message){
        instance.notificationService.info(instance.sender, message);
    }

    /**
     * 向控制台记录一条警告
     *
     * @param message 消息文本
     */
    public static void warn(String message){
        instance.notificationService.warn(instance.sender, message);
    }

    /**
     * 向控制台记录一条错误并打印堆栈跟踪
     *
     * @param message 消息文本
     * @param error   应打印其堆栈跟踪的 throwable
     */
    public static void error(String message,Throwable error){
        instance.notificationService.error(instance.sender, message);
        error.printStackTrace();
    }
}