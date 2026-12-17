package xyz.n501yhappy.carryyou.runnables;

import adapts.impl.MicheleScheduler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import carryyou.api.events.PlayerBreakEvent;
import xyz.n501yhappy.carryyou.services.BreakService;
import xyz.n501yhappy.carryyou.services.MessageService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.NotificationService;

import java.util.UUID;

public class BreakRunnable implements Runnable {
    private final Plugin plugin;
    private final BreakService breakService;
    private final CarryService carryService;
    private final NotificationService notificationService;
    private final MessageService messageService;

    public BreakRunnable(Plugin plugin,
                         BreakService breakService,
                         CarryService carryService,
                         NotificationService notificationService,
                         MessageService messageService) {
        this.plugin = plugin;
        this.breakService = breakService;
        this.carryService = carryService;
        this.notificationService = notificationService;
        this.messageService = messageService;
    }

    public void run() {
        long currentTime = System.currentTimeMillis();
        for (UUID playerUUID : breakService.trackedPlayers()) {
            Player player = Bukkit.getPlayer(playerUUID);
            if (player == null || !player.isOnline() || !carryService.isCarried(playerUUID)) {
                breakService.removePlayer(playerUUID);
                continue;
            }

            //不想玩啦？
            if (breakService.isTimedOut(playerUUID, currentTime)) {
                player.sendTitle("", "", 0, 0, 0);
                breakService.removePlayer(playerUUID);
                continue;
            }

            //扣分！
            breakService.decayScore(playerUUID, currentTime);

            // 显示进度条
            String progressBar = breakService.progressBar(playerUUID);
            notificationService.title(player, progressBar, messageService.getMessage("Break.break-free-subtitle"), 0, 20, 10);

            //好耶！
            if (breakService.hasReachedTarget(playerUUID)) {
                Entity carrier = carryService.getCarrierEntityByTarget(playerUUID);
                if (carrier != null) {
                    PlayerBreakEvent event = new PlayerBreakEvent(carrier,player);
                    Bukkit.getPluginManager().callEvent(event);
                    if (event.isCancelled()) {
                        breakService.removePlayer(playerUUID);
                        continue;
                    }
                    MicheleScheduler.EntityScheduler_execute(plugin, player, () -> {
                        World world = player.getWorld();
                        Location particleLocation = player.getLocation();
                        world.spawnParticle(Particle.SMOKE_LARGE, particleLocation, 10, 0.5, 0.5, 0.5, 0.1);
                        world.spawnParticle(Particle.EXPLOSION_HUGE, particleLocation, 1);
                        carryService.dropForce(player,0);
                    });
                }
                breakService.removePlayer(playerUUID);
            }
        }
    }
}
