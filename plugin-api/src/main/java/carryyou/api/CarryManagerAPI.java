package carryyou.api;

import org.bukkit.entity.Entity;

import java.util.UUID;

public abstract class CarryManagerAPI {
    protected static CarryManagerAPI instance;

    public static CarryManagerAPI getInstance() {
        return instance;
    }

    public abstract boolean carry(Entity carrier, Entity target);

    public abstract boolean dropForce(Entity target, double power);

    public abstract boolean drop(Entity target, double power,boolean isForce);

    public abstract UUID getTargetByCarrier(UUID carrierUUID);

    public abstract UUID getCarrierByTarget(UUID targetUUID);

    public abstract Entity getTargetEntityByCarrier(UUID carrierUUID);

    public abstract Entity getCarrierEntityByTarget(UUID targetUUID);

    public abstract boolean isCarrying(UUID carrierUUID);

    public abstract boolean isCarried(UUID targetUUID);

    public abstract boolean isCarryingBlock(UUID carrierUUID);

    public abstract boolean isCarriedBlock(UUID targetUUID);

    public abstract void setCarryDisabled(UUID uuid, boolean disabled);

    public abstract boolean isCarryDisabled(UUID uuid);
}
