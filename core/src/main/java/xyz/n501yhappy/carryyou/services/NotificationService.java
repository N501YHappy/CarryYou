package xyz.n501yhappy.carryyou.services;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.ansi.ANSIComponentSerializer;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.utils.Misc;

import java.time.Duration;

/**
 * 向玩家或控制台发送格式化、带颜色的消息和标题。
 */
public class NotificationService {

    /**
     * 创建该服务。
     */
    public NotificationService(){
    }

    /**
     * 发送一条提示性消息
     *
     * @param sender  接收者
     * @param message 消息文本，可包含颜色代码
     */
    public void info(CommandSender sender, String message){
        send(sender, ConfigLoader.prefix + "§a " + message);
    }

    /**
     * 发送一条格式化的提示性消息
     *
     * @param sender  接收者
     * @param message 格式字符串
     * @param vars    {@link String#format(String, Object...)} 的参数
     */
    public void info(CommandSender sender, String message, Object... vars){
        info(sender, String.format(message, vars));
    }

    /**
     * 发送一条警告消息
     *
     * @param sender  接收者
     * @param message 消息文本，可包含颜色代码
     */
    public void warn(CommandSender sender, String message){
        send(sender, ConfigLoader.prefix + "§6 " + message);
    }

    /**
     * 发送一条格式化的警告消息
     *
     * @param sender  接收者
     * @param message 格式字符串
     * @param vars    {@link String#format(String, Object...)} 的参数
     */
    public void warn(CommandSender sender, String message, Object... vars){
        warn(sender, String.format(message, vars));
    }

    /**
     * 发送一条错误消息
     *
     * @param sender  接收者
     * @param message 消息文本，可包含颜色代码
     */
    public void error(CommandSender sender, String message){
        send(sender, ConfigLoader.prefix + "§c " + message);
    }

    /**
     * 发送一条格式化的错误消息
     *
     * @param sender  接收者
     * @param message 格式字符串
     * @param vars    {@link String#format(String, Object...)} 的参数
     */
    public void error(CommandSender sender, String message, Object... vars){
        error(sender, String.format(message, vars));
    }

    /**
     * 发信息
     *
     * @param sender        接收者
     * @param legacyMessage 使用分节符颜色代码的消息
     */
    private void send(CommandSender sender, String legacyMessage){
        Component component = LegacyComponentSerializer.legacySection()
                .deserialize(legacyMessage);

        if (Misc.isPaper()) {
            sender.sendMessage(component);
            return;
        }

        if (sender instanceof ConsoleCommandSender) {
            sender.sendMessage(ANSIComponentSerializer.ansi().serialize(component));
        } else {
            sender.sendMessage(LegacyComponentSerializer.legacySection().serialize(component));
        }
    }

    /**
     * 向玩家显示标题和副标题
     *
     * @param player   接收者
     * @param title    主标题
     * @param subtitle 副标题
     * @param fadeIn   淡入时间
     * @param stay     停留时间
     * @param fadeOut  淡出时间
     */
    public void title(Player player, String title, String subtitle, int fadeIn, int stay, int fadeOut){
        Title titleComponent = Title.title(
                LegacyComponentSerializer.legacySection().deserialize(title),
                LegacyComponentSerializer.legacySection().deserialize(subtitle),
                Title.Times.times(
                        Duration.ofMillis(fadeIn * 50L),
                        Duration.ofMillis(stay * 50L),
                        Duration.ofMillis(fadeOut * 50L))
        );
        if (Misc.isPaper()) {
            player.showTitle(titleComponent);
        } else {
            player.sendTitle(title, subtitle, fadeIn, stay, fadeOut);
        }
    }
}