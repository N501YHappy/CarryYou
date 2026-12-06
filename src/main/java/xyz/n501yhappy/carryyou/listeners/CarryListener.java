package xyz.n501yhappy.carryyou.listeners;

import neko.nms.entitys.BlockEntityFactory;
import neko.nms.entitys.BlockEntityImpl;
import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.models.CarriedBlock;
import xyz.n501yhappy.carryyou.models.CarryTarget;
import xyz.n501yhappy.carryyou.services.CarryBlockService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.CooldownService;
import xyz.n501yhappy.carryyou.utils.CarryBlockUtils;
import xyz.n501yhappy.carryyou.utils.Cooldown;
import xyz.n501yhappy.carryyou.utils.TargetTrace;
import xyz.n501yhappy.carryyou.utils.state.ChickenState;

import java.util.UUID;

public class CarryListener implements Listener {
    private final CarryService carryService;
    private final CarryBlockService carryBlockService;
    private final Cooldown carryCooldown;
    private final Cooldown actionCooldown;

    public CarryListener(CarryService carryService,
                         CarryBlockService carryBlockService,
                         CooldownService cooldownService) {
        this.carryService = carryService;
        this.carryBlockService = carryBlockService;
        this.carryCooldown = cooldownService.carry();
        this.actionCooldown = cooldownService.action();
    }

    @EventHandler
    public void onActive(PlayerSwapHandItemsEvent event) {
        if (!ConfigLoader.trigger_shift_f) return; // 用shift+f进行触发时
        if (!event.getPlayer().isSneaking()) return;
        onCarry(event);
    }

    @EventHandler
    public void onActive(PlayerInteractEvent event) { // 用于判断右键方块
        if (ConfigLoader.trigger_shift_f) return; // 用shift+right click进行触发时

        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        // 左右手都会触发，这里做一下过滤
        if (!event.getPlayer().isSneaking()) return;
        onCarry(event);
    }

    @EventHandler
    public void onActive(PlayerInteractEntityEvent event) { //用于判断右键实体
        if (ConfigLoader.trigger_shift_f) return; // 用shift+right click进行触发时

        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        // 左右手都会触发，这里做一下过滤
        if (!event.getPlayer().isSneaking()) return;
        onCarry(event);
    }

    private <T extends PlayerEvent & Cancellable> void onCarry(T event){
        Player player = event.getPlayer();
        if (!(player.getEquipment().getItemInMainHand().getType() == Material.AIR)){
            return;
        }
        if (player.getGameMode() == GameMode.SPECTATOR) return;
        if (carryService.isCarrying(player.getUniqueId()))  return;

        CarryTarget target = TargetTrace.traceResult(player);

        if (target == null) return;

        Entity carried;
        Block carriedSource = null;
        CarriedBlock carriedBlock = null;

        if (target instanceof CarryTarget.EntityTarget){
            carried = ((CarryTarget.EntityTarget) target).entity();
            if (!isValidTarget(player, carried)) return;
            if (!carryService.checkCarry(player, carried)) return;
        }else {
            Block block = ((CarryTarget.BlockTarget) target).block();
            carriedSource = block;
            if(!isValidBlock(block)) return;

            BlockBreakEvent break_event = new BlockBreakEvent(block,player);
            Bukkit.getServer().getPluginManager().callEvent(break_event);
            if (break_event.isCancelled()) return;

            ItemStack itemStack= new ItemStack(block.getType());
            BlockEntityImpl blockEntity = BlockEntityFactory.getInstance().create(player,itemStack);
            if (blockEntity == null) return;

            carried = blockEntity.get(block.getLocation());

            carriedBlock = new CarriedBlock(player.getUniqueId(),block);

            block.setType(Material.AIR);
            carryBlockService.register(carried.getUniqueId(), carriedBlock);

        }

        event.setCancelled(true);
        if (!handlePickup(player, carried)){
            if (carriedBlock != null) {
                carryBlockService.remove(carried.getUniqueId());
                carried.remove();
                CarryBlockUtils.applyCarriedBlock(carriedSource, carriedBlock);
            }
        }
    }
    private boolean isValidTarget(Player player, Entity target) {
        if(target == null) return false;
        if(target.getUniqueId().equals(player.getUniqueId())) return false;
        if(carryService.isCarried(target.getUniqueId())) return false;
        if(target instanceof LivingEntity) return true;
        if(target instanceof TNTPrimed) return true;
        if(target instanceof WitherSkull) return true;
        if(target.getType().getName().contains("fireball")) return true;
        if(target.getType().getName().contains("minecart")) return true;
        if(target.getType().getName().contains("boat")) return true;
        return target.getType().getName().contains("wind");
    }
    private boolean isValidBlock(Block block){
        if (block == null) return false;
        Material type = block.getType();
        if (type == Material.CHEST) return true;
        if (type == Material.TRAPPED_CHEST) return true;
        if (type == Material.OAK_SIGN) return true;
        if (type == Material.FURNACE) return true;
        if (type.name().endsWith("SHULKER_BOX")) return true; // 包含染色变体
        return false;
    }

    private boolean handlePickup(Player player,Entity target) {
        if (carryService.carry(player, target)){
            carryCooldown.updateCooldown(player.getUniqueId());
            actionCooldown.updateCooldown(player.getUniqueId());
            return true;
        }
        return false;
    }
    @EventHandler
    public void onDrop(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (!carryService.isCarrying(player.getUniqueId())) return;
        if(carryService.isCarryingBlock(player.getUniqueId())){
            throwBlock(player,event.getClickedBlock(),event.getBlockFace(),event);
        }else{
            if (event.getAction() == Action.LEFT_CLICK_AIR || event.getAction() == Action.LEFT_CLICK_BLOCK) {
                throwEntity(player, ConfigLoader.throw_power_attack,event);
                return;
            }
            if (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK) {
                if (player.isSneaking()) return; //防止与抓举冲突

                throwEntity(player, ConfigLoader.throw_power_interact,event);
            }
        }
    }

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (!carryService.isCarrying(player.getUniqueId())) return;
        throwEntity(player, ConfigLoader.throw_power_attack,event);
    }

    @EventHandler
    public void onInteract(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();
        if (player.isSneaking()) return; //防止与抓举冲突
        if (!carryService.isCarrying(player.getUniqueId())) return;
        throwEntity(player, ConfigLoader.throw_power_interact,event);
    }

    private <T extends Cancellable> void throwEntity(Player player, double power,T event) {
        if (!actionCooldown.checkCooldown(player.getUniqueId())) return;
        UUID targetUUID = carryService.getTargetByCarrier(player.getUniqueId());
        if (targetUUID == null){
            return;
        }
        Entity target = Bukkit.getEntity(targetUUID);
        if (target == null){
            carryService.remove(player.getUniqueId(),targetUUID);
            return;
        }
        event.setCancelled(true);
        carryService.drop(target,power,false);
        actionCooldown.updateCooldown(player.getUniqueId());
    }

    private <T extends Cancellable> void throwBlock(Player player,Block block,BlockFace face, T event) {
        if (!actionCooldown.checkCooldown(player.getUniqueId())) return;
        if(block == null) return;
        UUID carried = carryService.getTargetByCarrier(player.getUniqueId());
        Block target_block = player.getWorld().getBlockAt(block.getLocation().add(face.getDirection()));

        BlockPlaceEvent place_event = new BlockPlaceEvent(
                target_block,
                target_block.getState(),
                block,
                player.getInventory().getItemInMainHand(),
                player,
                true,
                EquipmentSlot.HAND
        );
        Bukkit.getServer().getPluginManager().callEvent(place_event);
        if (place_event.isCancelled()) return;

        CarriedBlock carried_block = carryBlockService.get(carried);
        if (carried_block == null) {
            carryBlockService.remove(carried);
            carryService.remove(player.getUniqueId(), carried);
            return;
        }

        CarryBlockUtils.applyCarriedBlock(target_block,carried_block);

        carryBlockService.remove(carried);
        event.setCancelled(true);
        carryService.remove(player.getUniqueId(),carried);
        ChickenState.getInstance().remove(carried);
        actionCooldown.updateCooldown(player.getUniqueId());
    }
}
