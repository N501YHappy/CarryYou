package xyz.n501yhappy.carryyou.utils;

import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import xyz.n501yhappy.carryyou.CarryYou;
import xyz.n501yhappy.carryyou.models.CarriedBlock;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;

public class CarryBlockUtils {
    public static void dropAsItem(CarriedBlock carriedBlock,Location location){
        ItemStack itemStack = new ItemStack(carriedBlock.material());
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta instanceof BlockStateMeta){
            ((BlockStateMeta) itemMeta).setBlockState(carriedBlock.blockState());
        }
        itemStack.setItemMeta(itemMeta);
        Item itemEntity = location.getWorld().dropItem(location,itemStack);
        itemEntity.getPersistentDataContainer().set(CarryYou.CARRIED_BLOCK_KEY, PersistentDataType.INTEGER,1);
        itemEntity.setInvulnerable(true);
    }
}
