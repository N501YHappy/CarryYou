package xyz.n501yhappy.carryyou.services.carryservice;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.*;
import xyz.n501yhappy.carryyou.models.CarryTarget;
import xyz.n501yhappy.carryyou.services.CarryBlockService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.services.CooldownService;
import xyz.n501yhappy.carryyou.utils.Cooldown;
import xyz.n501yhappy.carryyou.utils.TargetTrace;
import xyz.n501yhappy.carryyou.utils.state.ChickenState;

import java.util.UUID;

public class CarryActionService {
    private final CarryService carryService;
    private final CarryBlockService carryBlockService;
    private final Cooldown carryCooldown;
    private final Cooldown actionCooldown; // 用于 drop 后的冷却，防止 drop 和 carry 同时触发

    public CarryActionService(CarryService carryService,
                              CarryBlockService carryBlockService,
                              CooldownService cooldownService) {
        this.carryService = carryService;
        this.carryBlockService = carryBlockService;
        this.carryCooldown = cooldownService.carry();
        this.actionCooldown = cooldownService.action();
    }

    /**
     * 尝试抓取准星指向的目标。
     *
     * @return true 表示这次交互归我处理，可以取消事件
     */
    public boolean carry(Player player) {
        if (player.getEquipment().getItemInMainHand().getType() != Material.AIR) return false;
        if (player.getGameMode() == GameMode.SPECTATOR) return false;
        if (carryService.isCarrying(player.getUniqueId())) return false;

        CarryTarget target = TargetTrace.traceResult(player);
        if (target == null) return false;

        if (target instanceof CarryTarget.EntityTarget) {
            return carryEntity(player, ((CarryTarget.EntityTarget) target).entity());
        }
        if (target instanceof CarryTarget.BlockTarget) {
            return carryBlock(player, ((CarryTarget.BlockTarget) target).block());
        }
        return false;
    }

    private boolean carryEntity(Player player, Entity target) {
        if (!isValidTarget(player, target)) return false;
        if (!carryService.checkCarry(player, target)) return false;

        if (carryService.carry(player, target)) {
            updateCarryCooldown(player);
        }
        return true;
    }

    private boolean carryBlock(Player player, Block block) {
        if (!isValidBlock(block)) return false;

        Entity target = carryBlockService.carryUp(player, block);
        if (target == null) return false;

        if (carryService.carry(player, target)) {
            updateCarryCooldown(player);
        } else {
            carryBlockService.rollback(target, block);
        }
        return true;
    }

    private void updateCarryCooldown(Player player) {
        carryCooldown.updateCooldown(player.getUniqueId());
        actionCooldown.updateCooldown(player.getUniqueId());
    }

    /**
     * 把抱着的实体扔出去
     *
     * @return true 表示这次交互归我处理，可以取消事件
     */
    public boolean throwEntity(Player player, double power) {
        if (!carryService.isCarrying(player.getUniqueId())) return false;
        if (!actionCooldown.checkCooldown(player.getUniqueId())) return false;

        UUID targetUUID = carryService.getTargetByCarrier(player.getUniqueId());
        if (targetUUID == null) return false;

        Entity target = Bukkit.getEntity(targetUUID);
        if (target == null) {
            carryService.remove(player.getUniqueId(), targetUUID);
            return false;
        }

        carryService.drop(target, power, false);
        actionCooldown.updateCooldown(player.getUniqueId());
        return true;
    }

    /**
     * 扔方块
     *
     * @return true 表示这次交互归我处理，可以取消事件
     */
    public boolean throwBlock(Player player, Block block, BlockFace face) {
        if (!carryService.isCarrying(player.getUniqueId())) return false;
        if (!actionCooldown.checkCooldown(player.getUniqueId())) return false;
        if (block == null || face == null) return false;

        UUID carried = carryService.getTargetByCarrier(player.getUniqueId());
        if (carried == null) return false;

        CarryBlockService.DropResult dropResult = carryBlockService.drop(player, carried, block, face);

        return switch (dropResult) {
            case SUCCESS -> {
                carryService.remove(player.getUniqueId(), carried);
                ChickenState.getInstance().remove(carried);
                actionCooldown.updateCooldown(player.getUniqueId());
                yield true;
            }
            case NOT_EXISTS -> {
                carryService.remove(player.getUniqueId(), carried);
                yield false;
            }
            case CANCELLED -> false;
        };
    }

    private boolean isValidTarget(Player player, Entity target) {
        if (target == null) return false;
        if (target.getUniqueId().equals(player.getUniqueId())) return false;
        if (carryService.isCarried(target.getUniqueId())) return false;
        if (target instanceof LivingEntity) return true;
        if (target instanceof TNTPrimed) return true;
        if (target instanceof WitherSkull) return true;
        if (target.getType().getName().contains("fireball")) return true;
        if (target.getType().getName().contains("minecart")) return true;
        if (target.getType().getName().contains("boat")) return true;
        return target.getType().getName().contains("wind");
    }

    private boolean isValidBlock(Block block) {
        if (block == null) return false;
        Material type = block.getType();
        if (type == Material.CHEST) return true;
        if (type == Material.TRAPPED_CHEST) return true;
        if (type == Material.OAK_SIGN) return true;
        if (type == Material.FURNACE) return true;
        if (type.name().endsWith("SHULKER_BOX")) return true; // 包含染色变体
        return false;
    }
}
