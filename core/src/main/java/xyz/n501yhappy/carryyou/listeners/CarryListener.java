package xyz.n501yhappy.carryyou.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.carryservice.CarryActionService;

/**
 * 只是监听事件，剩下的交给 {@link CarryActionService} 就好了
 */
public class CarryListener implements Listener {
    private final CarryService carryService;
    private final CarryActionService actionService;

    public CarryListener(CarryService carryService, CarryActionService actionService) {
        this.carryService = carryService;
        this.actionService = actionService;
    }

    @EventHandler
    public void onActive(PlayerSwapHandItemsEvent event) {
        if (!ConfigLoader.trigger_shift_f) return; // 用 shift+f 进行触发时
        if (!event.getPlayer().isSneaking()) return;
        onCarry(event);
    }

    @EventHandler
    public void onActive(PlayerInteractEvent event) { // 用于判断右键方块
        if (ConfigLoader.trigger_shift_f) return; // 用 shift+right click 进行触发时

        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        // 左右手都会触发，这里做一下过滤
        if (!event.getPlayer().isSneaking()) return;
        onCarry(event);
    }

    @EventHandler
    public void onActive(PlayerInteractEntityEvent event) { // 用于判断右键实体
        if (ConfigLoader.trigger_shift_f) return; // 用 shift+right click 进行触发时

        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        // 左右手都会触发，这里做一下过滤
        if (!event.getPlayer().isSneaking()) return;
        onCarry(event);
    }

    private <T extends PlayerEvent & Cancellable> void onCarry(T event) {
        if (actionService.carry(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrop(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!carryService.isCarrying(player.getUniqueId())) return;

        boolean needCancelled;
        if (carryService.isCarryingBlock(player.getUniqueId())) {
            needCancelled = actionService.throwBlock(player, event.getClickedBlock(), event.getBlockFace());
        } else if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
            needCancelled = actionService.throwEntity(player, ConfigLoader.throw_power_attack);
        } else if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            if (player.isSneaking()) return; // 防止与抓举冲突
            needCancelled = actionService.throwEntity(player, ConfigLoader.throw_power_interact);
        } else {
            return;
        }

        if (needCancelled) event.setCancelled(true);
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (actionService.throwEntity(player, ConfigLoader.throw_power_attack)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (player.isSneaking()) return; // 防止与抓举冲突
        if (actionService.throwEntity(player, ConfigLoader.throw_power_interact)) {
            event.setCancelled(true);
        }
    }
}
