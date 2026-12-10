package xyz.n501yhappy.carryyou.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.services.MessageService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.NotificationService;
import xyz.n501yhappy.carryyou.utils.CarryLogger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class MainCommand implements CommandExecutor, TabExecutor {
    private final CarryService carryService;
    private final NotificationService notificationService;
    private final MessageService messageService;
    private final JavaPlugin plugin;

    private static final List<String> SUB_COMMANDS = Arrays.asList("on", "off", "reload");

    public MainCommand(CarryService carryService,
                       NotificationService notificationService,
                       MessageService messageService,
                       JavaPlugin plugin) {
        this.carryService = carryService;
        this.notificationService = notificationService;
        this.messageService = messageService;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player) {
                boolean current = carryService.isCarryDisabled(player.getUniqueId());
                carryService.setCarryDisabled(player.getUniqueId(), !current);
                notificationService.info(sender, messageService.getMessage(current ? "Carry.enable" : "Carry.disable"));

            }
            return true;
        }
        if (args[0].equalsIgnoreCase("reload")) {
            return handleReload(sender);
        } else if (args[0].equalsIgnoreCase("on")) {
            if (sender instanceof Player)
                carryService.setCarryDisabled(((Player) sender).getUniqueId(), false);
            notificationService.info(sender, messageService.getMessage("Carry.enable"));
            return true;
        } else if (args[0].equalsIgnoreCase("off")) {
            handleToggle(sender,"off");
        }
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("carryyou.reload")) {
            notificationService.warn(sender, messageService.getMessage("Command.no-permission"));
            return true;
        }
        try {
            ConfigLoader.reload(plugin, messageService);
            notificationService.info(sender, messageService.getMessage("Plugin.plugin-reload"));
            return true;
        } catch (Exception e) {
            notificationService.error(sender, messageService.getMessage("Plugin.config-reload-error", e.getMessage()));
            CarryLogger.error(messageService.getMessage("Plugin.plugin-reload-error"), e);
            return true;
        }
    }
    private void handleToggle(CommandSender sender,String arg) {
        if (!(sender instanceof Player)) {
            notificationService.error(sender, messageService.getMessage("Plugin.command-sender-error"));
            return;
        }
        if(!sender.hasPermission("carryyou.can_toggle")){
            notificationService.warn(sender, messageService.getMessage("Command.no-permission"));
            return;
        }
        carryService.setCarryDisabled(((Player) sender).getUniqueId(), arg.equalsIgnoreCase("off"));
        notificationService.info(sender, messageService.getMessage("Carry.disable"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String input = args[0].toLowerCase();
            return SUB_COMMANDS.stream()
                    .filter(s -> s.startsWith(input))
                    .filter(s -> {
                        if (s.equals("off") || s.equals("on")) {
                            return sender.hasPermission("carryyou.can_toggle");
                        }
                        if (s.equals("reload")) {
                            return sender.hasPermission("carryyou.reload");
                        }
                        return false;
                    })
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
