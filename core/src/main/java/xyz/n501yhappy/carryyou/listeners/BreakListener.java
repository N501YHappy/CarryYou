package xyz.n501yhappy.carryyou.listeners;

import carryyou.api.events.PlayerBreakEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.potion.PotionEffectType;
import org.spigotmc.event.entity.EntityDismountEvent;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.services.BreakService;
import xyz.n501yhappy.carryyou.services.MessageService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.NotificationService;
import xyz.n501yhappy.carryyou.utils.methods.RideMethod;

import java.util.UUID;

public class BreakListener implements Listener {
    private final CarryService carryService;
    private final NotificationService notificationService;
    private final MessageService messageService;
    private final BreakService breakService;

    public BreakListener(CarryService carryService,
                         NotificationService notificationService,
                         MessageService messageService,
                         BreakService breakService) {
        this.carryService = carryService;
        this.notificationService = notificationService;
        this.messageService = messageService;
        this.breakService = breakService;
    }

    private boolean enabled(){
        return (ConfigLoader.needed_cps > 0.0d);
    }

    @EventHandler
    public void onBreak(PlayerInteractEvent event) {
        if(!enabled()) return;
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();
        Action action = event.getAction();
        if (action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK) return;
        if (event.isCancelled()) return;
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
        breakService.click(player);
        if (breakService.reachTarget(playerUUID)){
            Entity carrier = carryService.getCarrierEntityByTarget(playerUUID);
            if (carrier == null) return;
            PlayerBreakEvent breakEvent = new PlayerBreakEvent(carrier, player);
            Bukkit.getPluginManager().callEvent(breakEvent);
            if (breakEvent.isCancelled()) return;

            World world = player.getWorld();
            Location particleLocation = player.getLocation();
            world.spawnParticle(Particle.SMOKE_LARGE, particleLocation, 10, 0.5, 0.5, 0.5, 0.1);
            world.spawnParticle(Particle.EXPLOSION_HUGE, particleLocation, 1);
            carryService.dropForce(player,0);
        }
    }
    @EventHandler
    public void onBreak_Dismount(EntityDismountEvent event) {
        if(!enabled()) {
            if (carryService.getCarryMethod() instanceof RideMethod){
                carryService.dropForce(event.getEntity(),0);
            }
            return;
        }
        if (!carryService.isCarrying(event.getDismounted().getUniqueId())) return;
        if(event.getEntity() instanceof Player player){
            UUID playerUUID = player.getUniqueId();

            if (!carryService.isCarried(playerUUID)) return;
            event.setCancelled(true);
        }
    }
}
