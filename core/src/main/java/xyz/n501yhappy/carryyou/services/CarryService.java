package xyz.n501yhappy.carryyou.services;

import carryyou.api.CarryManagerAPI;
import carryyou.api.events.PlayerCarryEvent;
import carryyou.api.events.PlayerDropEvent;
import carryyou.api.exceptions.UnexpectedBlockObject;
import carryyou.api.models.CarriedBlock;
import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import xyz.n501yhappy.carryyou.configs.ConfigLoader;
import xyz.n501yhappy.carryyou.services.carryservice.CarryRelationService;
import xyz.n501yhappy.carryyou.utils.*;
import xyz.n501yhappy.carryyou.utils.methods.RideMethod;
import xyz.n501yhappy.carryyou.utils.state.ChickenState;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CarryService extends CarryManagerAPI {

    private final CarryRelationService relationService;

    private final CarryBlockService carryBlockService;
    private final CooldownService cooldownService;
    private final CarryMethod carryMethod;
    private final Map<UUID, String> carryMethodNames = new ConcurrentHashMap<>(); // carrier -> 抓举方式名称
    private final MessageService messageService;
    private final NotificationService notificationService;
    private final BreakService breakService;

    public CarryService(CarryBlockService carryBlockService,
                        CooldownService cooldownService,
                        CarryMethod carryMethod,
                        MessageService messageService,
                        NotificationService notificationService,
                        BreakService breakService) {
        instance = this;
        this.relationService = new CarryRelationService();
        this.carryBlockService = carryBlockService;
        this.cooldownService = cooldownService;
        this.carryMethod = carryMethod;
        this.messageService = messageService;
        this.notificationService = notificationService;
        this.breakService = breakService;
    }

    public static CarryService getInstance() {
        return (CarryService) instance;
    }

    @Override
    public boolean carryBlock(Player carrier, Block block) {
        Entity target = carryBlockService.carryUp(carrier, block);
        if (target == null) return false;

        if (carryEntity(carrier, target)) return true;
        carryBlockService.rollback(target, block);
        return false;
    }

    @Override
    public boolean dropBlock(Player carrier, Block clickedBlock, BlockFace face, boolean isForce) {
        if (carrier == null) return false;

        UUID carried = relationService.getTargetByCarrier(carrier.getUniqueId());
        if (carried == null || !carryBlockService.isCarriedBlock(carried)) return false;

        if (isForce){
            CarriedBlock carriedBlock = carryBlockService.get(carried);
            CarryBlockUtils.dropAsItem(carriedBlock,carrier.getLocation());
            carryBlockService.remove(carried);
            relationService.remove(carrier.getUniqueId(), carried);
            carryMethodNames.remove(carrier.getUniqueId());
            breakService.remove(carried);
            return true;
        }

        if (clickedBlock == null || face == null) return false;

        CarryBlockService.DropResult result = carryBlockService.drop(carrier, carried, clickedBlock, face);
        if (result == CarryBlockService.DropResult.SUCCESS) {
            relationService.remove(carrier.getUniqueId(), carried);
            carryMethodNames.remove(carrier.getUniqueId());
            ChickenState.getInstance().remove(carried);
            breakService.remove(carried);
            return true;
        }
        if (result == CarryBlockService.DropResult.NOT_EXISTS) {
            relationService.remove(carrier.getUniqueId(), carried);
            carryMethodNames.remove(carrier.getUniqueId());
            breakService.remove(carried);
        }
        return false;
    }

    @Override
    public boolean carryEntity(Entity carrier, Entity target) {
        UUID carrierUUID = carrier.getUniqueId();
        UUID targetUUID = target.getUniqueId();

        if (relationService.isCarrying(carrierUUID)) {
            UUID oldTarget = relationService.getTargetByCarrier(carrierUUID);
            if (Bukkit.getEntity(oldTarget) == null) {
                relationService.remove(carrierUUID, oldTarget);
                carryMethodNames.remove(carrierUUID);
            } else {
                return false;
            }
        }
        if (!carryMethod.isEmpty(carrier)) return false;

        if (carryMethod instanceof RideMethod) {
            if (Checkers.hasMountCircle(carrier, target)) return false;
        }

        PlayerCarryEvent event = new PlayerCarryEvent(carrier, target);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) return false;

        if (carryMethod.carryOn(carrier, target)) {
            relationService.put(carrierUUID, targetUUID);
            carryMethodNames.put(carrierUUID, carryMethod.getName());
            breakService.remove(targetUUID);
            if (!carryBlockService.isCarriedBlock(targetUUID)) {
                ChickenState.getInstance().onCarry(carrier, target);
            }
            return true;
        }
        return false;
    }


    @Override
    public boolean dropEntity(Entity target, double power, boolean isForce) {
        UUID targetUUID = target.getUniqueId();
        if (!relationService.isCarried(targetUUID)) return false;
        UUID carrierUUID = relationService.getCarrierByTarget(targetUUID);
        Entity carrier = carrierUUID != null ? Bukkit.getEntity(carrierUUID) : null;

        if (carrier == null) {
            relationService.remove(carrierUUID, targetUUID);
            if (carrierUUID != null) carryMethodNames.remove(carrierUUID);
            carryBlockService.remove(targetUUID);
            ChickenState.getInstance().remove(targetUUID);
            breakService.remove(targetUUID);
            return false;
        }

        if (!isForce) {
            PlayerDropEvent event = new PlayerDropEvent(carrier, target);
            Bukkit.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) return false;
        }

        if (carryBlockService.isCarriedBlock(targetUUID)) throw new UnexpectedBlockObject(targetUUID);

        relationService.remove(carrierUUID, targetUUID);
        if (!carryMethod.drop(carrier, target)) {
            relationService.put(carrierUUID, targetUUID);
            return false;
        }
        carryMethodNames.remove(carrierUUID);
        breakService.remove(targetUUID);
        ChickenState.getInstance().onDrop(carrier, target);

        Vector vec = ThrowVector.calcVector(carrier.getVelocity(), carrier.getLocation(), power);
        target.setVelocity(vec);

        return true;
    }

    public boolean dropForce(Entity target, double power) {
        UUID targetUUID = target.getUniqueId();
        if (isCarriedBlock(targetUUID)){
            return dropBlock((Player) getCarrierEntityByTarget(targetUUID),null,null,true);
        }else {
            return dropEntity(target,power,true);
        }

    }

    public void put(UUID carrierUUID, UUID targetUUID) {
        relationService.put(carrierUUID, targetUUID);
    }

    public void remove(UUID carrierUUID, UUID targetUUID) {
        relationService.remove(carrierUUID, targetUUID);
        carryMethodNames.remove(carrierUUID);
    }

    @Override
    public UUID getTargetByCarrier(UUID carrierUUID) {
        return relationService.getTargetByCarrier(carrierUUID);
    }

    @Override
    public UUID getCarrierByTarget(UUID targetUUID) {
        return relationService.getCarrierByTarget(targetUUID);
    }

    @Override
    public Entity getTargetEntityByCarrier(UUID carrierUUID) {
        return relationService.getTargetEntityByCarrier(carrierUUID);
    }

    @Override
    public Entity getCarrierEntityByTarget(UUID targetUUID) {
        return relationService.getCarrierEntityByTarget(targetUUID);
    }

    @Override
    public boolean isCarrying(UUID carrierUUID) {
        return relationService.isCarrying(carrierUUID);
    }

    @Override
    public boolean isCarried(UUID targetUUID) {
        return relationService.isCarried(targetUUID);
    }

    @Override
    public boolean isCarryingBlock(UUID carrierUUID) {
        if (!relationService.isCarrying(carrierUUID)) return false;
        return carryBlockService.isCarriedBlock(relationService.getTargetByCarrier(carrierUUID));
    }

    @Override
    public boolean isCarriedBlock(UUID targetUUID) {
        if (!relationService.isCarried(targetUUID)) return false;
        return carryBlockService.isCarriedBlock(targetUUID);
    }

    public void cleanup() {
        for (Map.Entry<UUID, UUID> entry : relationService.snapshot().entrySet()) {
            Entity carrier = Bukkit.getEntity(entry.getKey());
            Entity target = Bukkit.getEntity(entry.getValue());
            if (carrier != null && target != null && !carryMethod.isEmpty(carrier)) {
                carryMethod.drop(carrier, target);
            }
        }
        relationService.clear();
        carryMethodNames.clear();
    }

    @Override
    public void setCarryDisabled(UUID uuid, boolean disabled) {
        relationService.setCarryDisabled(uuid, disabled);
    }

    @Override
    public boolean isCarryDisabled(UUID uuid) {
        return relationService.isCarryDisabled(uuid);
    }

    public CarryMethod getCarryMethod() {
        return carryMethod;
    }

    public String getCarryMethodName(UUID carrierUUID) {
        return carryMethodNames.get(carrierUUID);
    }

    public boolean checkCarry(Player player, Entity target) {
        if (relationService.isCarryDisabled(target.getUniqueId())) return false;

        Cooldown cooldown = cooldownService.carry();
        if (!cooldown.checkCooldown(player.getUniqueId()) && !player.isOp()) {
            double remainingSeconds = cooldown.getRemains(player.getUniqueId()) / 1000.0;
            notificationService.warn(player, messageService.getMessage("Carry.cooldown", String.format("%.2f", remainingSeconds)));
            return false;
        }
        if (ConfigLoader.deny_worlds.contains(player.getWorld().getName()) && !player.isOp()) {
            notificationService.warn(player, messageService.getMessage("Carry.world-deny"));
            return false;
        }

        if (!player.hasPermission("carryyou.can") && !player.isOp()) {
            notificationService.warn(player, messageService.getMessage("Carry.permission-deny"));
            return false;
        }

        if (!Checkers.worldguard_check(target, player) && !player.isOp()) {
            notificationService.warn(player, messageService.getMessage("Carry.arean-deny"));
            return false;
        }

        if (!Checkers.residence_check(target, player) && !player.isOp()) {
            notificationService.warn(player, messageService.getMessage("Carry.arean-deny"));
            return false;
        }

        if (!Checkers.dominion_check(target, player) && !player.isOp()) {
            notificationService.warn(player, messageService.getMessage("Carry.arean-deny"));
            return false;
        }

        if (ConfigLoader.deny_entities.contains(target.getType().name()) && !player.isOp()) {
            notificationService.warn(player, messageService.getMessage("Carry.entity-deny"));
            return false;
        }

        if (target instanceof Player targetP) {
            if (targetP.hasPermission("carryyou.uncarried") && !player.isOp()) {
                notificationService.warn(player, messageService.getMessage("Carry.player-uncarried"));
                return false;
            }
            if (relationService.isCarryDisabled(targetP.getUniqueId()) && !player.isOp()) {
                notificationService.warn(player, messageService.getMessage("Carry.player-uncarried"));
                return false;
            }
        }

        return true;
    }

}
