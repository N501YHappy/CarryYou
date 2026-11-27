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
    public static String serializer(ItemStack itemStack){
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream bukkitStream = new BukkitObjectOutputStream(outputStream)){
            bukkitStream.writeObject(itemStack);
            bukkitStream.flush();
            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            CarryLogger.error("Failed to serialize item",e);
            throw new IllegalStateException(e);
        }
    }

    public static ItemStack deserializer(String base64String){
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(Base64.getDecoder().decode(base64String));
             BukkitObjectInputStream bukkitStream = new BukkitObjectInputStream(inputStream)){
            inputStream.readAllBytes();
            return (ItemStack) bukkitStream.readObject();
        } catch (Exception e) {
            CarryLogger.error("Failed to deserialize item",e);
            throw new IllegalStateException(e);
        }
    }
    public static void dropAsItem(CarriedBlock carriedBlock,Location location){
        ItemStack itemStack = new ItemStack(carriedBlock.material());
        ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta instanceof BlockStateMeta){
            ((BlockStateMeta) itemMeta).setBlockState(carriedBlock.blockState());
        }
        itemStack.setItemMeta(itemMeta);
        String serialized = CarryBlockUtils.serializer(itemStack);
        Item itemEntity = location.getWorld().dropItem(location,itemStack);
        itemEntity.getPersistentDataContainer().set(CarryYou.CARRIED_BLOCK_KEY, PersistentDataType.STRING,serialized);
        itemEntity.setInvulnerable(true);
    }
}
