package xyz.n501yhappy.carryyou.utils;

import org.bukkit.FluidCollisionMode;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import xyz.n501yhappy.carryyou.models.CarryTarget;

public class TargetTrace {
    private static final double MAX_RAY_DISTANCE = 3;
    private static final double MAX_RAY_DISTANCE_CREATIVE = MAX_RAY_DISTANCE + 2;

    public static CarryTarget traceResult(Player player){
        Location eyeLocation = player.getEyeLocation();
        Vector direction = eyeLocation.getDirection();

        RayTraceResult result = player.getWorld().rayTrace(
                eyeLocation,
                direction,
                (player.getGameMode() == GameMode.CREATIVE ? MAX_RAY_DISTANCE_CREATIVE : MAX_RAY_DISTANCE),
                FluidCollisionMode.NEVER,
                false,
                0.1,
                entity -> !entity.equals(player) && !entity.isDead()
        );

        if (result == null){
            return null;
        }else if(result.getHitBlock() != null){
            return new CarryTarget.BlockTarget(result.getHitBlock());
        }else if(result.getHitEntity() != null){
            return new CarryTarget.EntityTarget(result.getHitEntity());
        }
        return null;
    }
}
