package xyz.n501yhappy.carryyou.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffectType;
import org.spigotmc.event.entity.EntityDismountEvent;
import xyz.n501yhappy.carryyou.services.BreakService;
import xyz.n501yhappy.carryyou.services.MessageService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.NotificationService;

import java.util.UUID;

public class BreakListener implements Listener {
    private final CarryService carryService;
    private final NotificationService notificationService;
    private final MessageService messageService;
    private final BreakService breakService;

    /**
     * Creates the listener.
     *
     * @param carryService        carry service
     * @param notificationService message delivery service
     * @param messageService      localized message resolver
     * @param breakService        break-free progress tracker
     */
    public BreakListener(CarryService carryService,
                         NotificationService notificationService,
                         MessageService messageService,
                         BreakService breakService) {
        this.carryService = carryService;
        this.notificationService = notificationService;
        this.messageService = messageService;
        this.breakService = breakService;
    }

    @EventHandler
    public void onBreak(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();
        if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) return;
        if (!carryService.isCarried(playerUUID)) return;
        event.setCancelled(true);
        if (player.hasPotionEffect(PotionEffectType.WEAKNESS) && !player.isOp()) {
            notificationService.info(player,messageService.getMessage("Break.weakness"));
            return;
        }
        if (player.hasPermission("carryyou.unbreak") && !player.isOp()) {
            notificationService.warn(player, messageService.getMessage("Break.unbreak"));
            return;
        }
        breakService.addScore(playerUUID,1);
    }
    @EventHandler
    public void onBreak_Dismount(EntityDismountEvent event) {
        if (!carryService.isCarrying(event.getDismounted().getUniqueId())) return;
        if(event.getEntity() instanceof Player player){
            UUID playerUUID = player.getUniqueId();

            if (!carryService.isCarried(playerUUID)) return;
            event.setCancelled(true);
        }
    }
}
