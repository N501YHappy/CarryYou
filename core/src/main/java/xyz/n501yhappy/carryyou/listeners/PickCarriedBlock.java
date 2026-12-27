package xyz.n501yhappy.carryyou.listeners;

import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.ItemDespawnEvent;
import org.bukkit.event.entity.ItemMergeEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.persistence.PersistentDataType;
import xyz.n501yhappy.carryyou.CarryYou;
import carryyou.api.models.CarriedBlock;
import xyz.n501yhappy.carryyou.services.CarryBlockService;
import xyz.n501yhappy.carryyou.services.CarryService;
import xyz.n501yhappy.carryyou.utils.BlockEntity;

public class PickCarriedBlock implements Listener {
    private final CarryService carryService;
    private final CarryBlockService carryBlockService;

    public PickCarriedBlock(CarryService carryService, CarryBlockService carryBlockService) {
        this.carryService = carryService;
        this.carryBlockService = carryBlockService;
    }

    @EventHandler
    public void onPick(EntityPickupItemEvent event){
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        Item itemEntity = event.getItem();
        if (!(itemEntity.getPersistentDataContainer().has(CarryYou.CARRIED_BLOCK_KEY, PersistentDataType.INTEGER))) return;
        event.setCancelled(true);

        if (carryService.isCarrying(player.getUniqueId())) return;

        ItemStack itemStack = itemEntity.getItemStack();

        BlockState blockState = ((BlockStateMeta) itemStack.getItemMeta()).getBlockState();

        Entity blockEntity = BlockEntity.generate(blockState.getBlockData(), itemEntity.getLocation());
        CarriedBlock carriedBlock = new CarriedBlock(player.getUniqueId(), itemStack.getType(), blockState);

        carryService.carryEntity(player, blockEntity);
        carryBlockService.register(blockEntity.getUniqueId(), carriedBlock);

        itemEntity.remove();
    }

    @EventHandler
    public void onHopperPickup(InventoryPickupItemEvent event){
        Item item = event.getItem();
        if (item.getPersistentDataContainer().has(CarryYou.CARRIED_BLOCK_KEY, PersistentDataType.INTEGER)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemMerge(ItemMergeEvent event){
        if (event.getEntity().getPersistentDataContainer().has(CarryYou.CARRIED_BLOCK_KEY, PersistentDataType.INTEGER)
                || event.getTarget().getPersistentDataContainer().has(CarryYou.CARRIED_BLOCK_KEY, PersistentDataType.INTEGER)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onItemDespawn(ItemDespawnEvent event){
        if (event.getEntity().getPersistentDataContainer().has(CarryYou.CARRIED_BLOCK_KEY, PersistentDataType.INTEGER)) {
            event.setCancelled(true);
        }
    }
}
