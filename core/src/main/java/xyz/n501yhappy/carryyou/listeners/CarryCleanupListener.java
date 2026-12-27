package xyz.n501yhappy.carryyou.listeners;

import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.spigotmc.event.entity.EntityDismountEvent;
import xyz.n501yhappy.carryyou.services.BreakService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.utils.methods.RideMethod;
import xyz.n501yhappy.carryyou.utils.state.ChickenState;

import java.util.UUID;

public class CarryCleanupListener implements Listener { //这个监听器是为了防止坏蛋故意触发bug的.
    private final CarryService carryService;
    private final BreakService breakService;

    public CarryCleanupListener(CarryService carryService, BreakService breakService) {
        this.carryService = carryService;
        this.breakService = breakService;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID playerUUID = player.getUniqueId();
        if (carryService.isCarrying(playerUUID)) {
            Entity target = carryService.getTargetEntityByCarrier(playerUUID);
            if (target != null) carryService.dropForce(target,0);
        }
        if (carryService.isCarried(playerUUID)) {
            Entity carrier = carryService.getCarrierEntityByTarget(playerUUID);
            if (carrier != null) carryService.dropForce(player,0);
        }
        breakService.remove(playerUUID);
    }
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();
        UUID entityUUID = entity.getUniqueId();
        if (carryService.isCarried(entityUUID)) {
            Entity carrier = carryService.getCarrierEntityByTarget(entityUUID);
            if (carrier != null) {
                carryService.dropForce(entity,0);
            }
        }

        if (carryService.isCarrying(entityUUID)) {
            Entity target = carryService.getTargetEntityByCarrier(entityUUID);
            if (target != null) {
                carryService.dropForce(target,0);
            }
        }
        if (entity instanceof Player) {
            breakService.remove(entityUUID);
        }
        ChickenState.getInstance().remove(entityUUID);
    }
    @EventHandler
    public void onCreeperExplode(EntityExplodeEvent event) {
        if (event.getEntity().getType() != EntityType.CREEPER) return;
        Entity entity = event.getEntity();
        UUID entityUUID = entity.getUniqueId();

        if (carryService.isCarrying(entityUUID)) {
            Entity target = carryService.getTargetEntityByCarrier(entityUUID);
            if (target != null) {
                carryService.dropForce(target,0);
            }
        }
        if (entity instanceof Player) {
            breakService.remove(entityUUID);
        }
    }
    // 切换旁观的时候
    @EventHandler
    public void onChangingMode(PlayerGameModeChangeEvent event){
        Player player = event.getPlayer();
        if (event.getNewGameMode() != GameMode.SPECTATOR) return;
        UUID playerUUID = player.getUniqueId();
        if (carryService.isCarrying(playerUUID)) {
            Entity target = carryService.getTargetEntityByCarrier(playerUUID);
            if (target != null) carryService.dropForce(target,0);
        }
        if (carryService.isCarried(playerUUID)) {
            Entity carrier = carryService.getCarrierEntityByTarget(playerUUID);
            if (carrier != null) carryService.dropForce(player,0);
        }
        breakService.remove(playerUUID);
    }

    @EventHandler
    public void onDismount(EntityDismountEvent event) {
        Entity entity = event.getEntity();
        UUID entityUUID = entity.getUniqueId();
        if (!carryService.isCarried(entityUUID)) return;

        UUID carrierUUID = carryService.getCarrierByTarget(entityUUID);
        if (carrierUUID == null) return;

        String methodName = carryService.getCarryMethodName(carrierUUID);
        if (!RideMethod.class.getSimpleName().equals(methodName)) return;

        Entity carrier = carryService.getCarrierEntityByTarget(entityUUID);
        carryService.remove(carrierUUID, entityUUID);
        breakService.remove(entityUUID);

        if (carrier != null) ChickenState.getInstance().onDrop(carrier, entity);
        else ChickenState.getInstance().remove(carrierUUID);

        ChickenState.getInstance().remove(entityUUID);
    }
}
