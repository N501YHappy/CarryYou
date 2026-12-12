package xyz.n501yhappy.carryyou.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.spigotmc.event.entity.EntityMountEvent;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.utils.Checkers;

public class CycleListener implements Listener {
    private final CarryService carryService;

    public CycleListener(CarryService carryService) {
        this.carryService = carryService;
    }

    @EventHandler
    public void onMount(EntityMountEvent event){
        Entity want = event.getEntity();
        Entity target = event.getMount();
        if(carryService.isCarrying(want.getUniqueId()) && Checkers.hasMountCircle(target,want)){
            carryService.dropEntity(target,0,false);
        }
    }
}
