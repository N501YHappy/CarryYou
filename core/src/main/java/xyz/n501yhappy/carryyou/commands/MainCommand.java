package xyz.n501yhappy.carryyou.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.services.MessageService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.NotificationService;
import xyz.n501yhappy.carryyou.utils.CarryLogger;
import xyz.n501yhappy.carryyou.utils.state.ChickenState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class MainCommand implements CommandExecutor, TabExecutor {
    private final CarryService carryService;
    private final NotificationService notificationService;
    private final MessageService messageService;
    private final JavaPlugin plugin;

    private static final List<String> SUB_COMMANDS = Arrays.asList("on", "off", "reload", "debug");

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
        } else if (args[0].equalsIgnoreCase("debug")) {
            handleDebug(sender, args);
        }
        return true;
    }

    private void handleDebug(CommandSender sender, String[] args) {
        if (!sender.hasPermission("carryyou.debug")) {
            notificationService.warn(sender, messageService.getMessage("Command.no-permission"));
            return;
        }

        Player target;
        if (args.length >= 2) {
            target = Bukkit.getPlayerExact(args[1]);
            if (target == null) {
                notificationService.warn(sender, "Player not found: " + args[1]);
                return;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            notificationService.error(sender, messageService.getMessage("Plugin.command-sender-error"));
            return;
        }

        UUID uuid = target.getUniqueId();
        notificationService.info(sender, "Debug info - " + target.getName() + " (" + uuid + ")");
        notificationService.info(sender, "isCarrying: " + carryService.isCarrying(uuid));
        notificationService.info(sender, "isCarried: " + carryService.isCarried(uuid));
        notificationService.info(sender, "target: " + formatEntity(carryService.getTargetByCarrier(uuid)));
        notificationService.info(sender, "carrier: " + formatEntity(carryService.getCarrierByTarget(uuid)));
        notificationService.info(sender, "isCarryingBlock: " + carryService.isCarryingBlock(uuid));
        notificationService.info(sender, "isCarriedBlock: " + carryService.isCarriedBlock(uuid));
        notificationService.info(sender, "carryDisabled: " + carryService.isCarryDisabled(uuid));
        notificationService.info(sender, "withTarget: " + ChickenState.getInstance().isWithTarget(uuid));
        notificationService.info(sender, "hasTarget: " + ChickenState.getInstance().hasTarget(uuid));
        String methodName = carryService.getCarryMethodName(uuid);
        notificationService.info(sender, "carryMethod: " + (methodName == null ? "none" : methodName));
    }

    private String formatEntity(UUID uuid) {
        if (uuid == null) {
            return "Anon's Chest?!";
        }
        Entity entity = Bukkit.getEntity(uuid);
        if (entity == null) {
            return uuid.toString();
        }
        return entity.getName() + " (" + uuid + ")";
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
                        if (s.equals("debug")) {
                            return sender.hasPermission("carryyou.debug");
                        }
                        return false;
                    })
                    .collect(Collectors.toList());
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("debug") && sender.hasPermission("carryyou.debug")) {
            String input = args[1].toLowerCase();
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(name -> name.toLowerCase().startsWith(input))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
