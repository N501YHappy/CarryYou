package xyz.n501yhappy.carryyou.services.carryservice;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Stores carry relationships
 */
public class CarryRelationService {
    private final Map<UUID,UUID> carryMapping = new ConcurrentHashMap<>(); // carrier -> target
    private final Map<UUID,UUID> mappingCarry = new ConcurrentHashMap<>(); // target -> carrier (reverse lookup)
    private final Map<UUID,Boolean> carryDisabled = new ConcurrentHashMap<>(); // true = this entity refuses to be carried


    public void put(UUID carrierUUID, UUID targetUUID) {
        carryMapping.put(carrierUUID, targetUUID);
        mappingCarry.put(targetUUID, carrierUUID);
    }


    public void remove(UUID carrierUUID, UUID targetUUID) {
        carryMapping.remove(carrierUUID, targetUUID);
        mappingCarry.remove(targetUUID, carrierUUID);
    }


    public UUID getTargetByCarrier(UUID carrierUUID) {
        return carryMapping.get(carrierUUID);
    }



    public UUID getCarrierByTarget(UUID targetUUID) {
        return mappingCarry.get(targetUUID);
    }


    public Entity getTargetEntityByCarrier(UUID carrierUUID) {
        UUID targetUUID = getTargetByCarrier(carrierUUID);
        return targetUUID != null ? Bukkit.getEntity(targetUUID) : null;
    }


    public Entity getCarrierEntityByTarget(UUID targetUUID) {
        UUID carrierUUID = getCarrierByTarget(targetUUID);
        return carrierUUID != null ? Bukkit.getEntity(carrierUUID) : null;
    }


    public boolean isCarrying(UUID carrierUUID) {
        return carryMapping.containsKey(carrierUUID);
    }


    public boolean isCarried(UUID targetUUID) {
        return mappingCarry.containsKey(targetUUID);
    }


    public void setCarryDisabled(UUID uuid, boolean disabled) {
        carryDisabled.put(uuid, disabled);
    }


    public boolean isCarryDisabled(UUID uuid) {
        return carryDisabled.getOrDefault(uuid, false);
    }


    public Map<UUID, UUID> snapshot() {
        return Map.copyOf(carryMapping);
    }


    public void clear() {
        carryMapping.clear();
        mappingCarry.clear();
    }
}
