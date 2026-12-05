package xyz.n501yhappy.carryyou.utils;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Furnace;
import org.bukkit.block.Sign;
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

    public static void applyCarriedBlock(Block block, CarriedBlock carriedBlock) {
        block.setType(carriedBlock.material(), false);

        BlockState state = block.getState();
        BlockState source = carriedBlock.blockState();

        if (state instanceof org.bukkit.block.Chest dstChest && source instanceof org.bukkit.block.Chest srcChest) {
            dstChest.getBlockInventory().setContents(srcChest.getBlockInventory().getContents());
        } else if (state instanceof Furnace dstFurnace && source instanceof Furnace srcFurnace) {
            dstFurnace.getInventory().setContents(srcFurnace.getInventory().getContents());
            dstFurnace.setBurnTime(srcFurnace.getBurnTime());
            dstFurnace.setCookTime(srcFurnace.getCookTime());
            dstFurnace.setCookTimeTotal(srcFurnace.getCookTimeTotal());
        } else if (state instanceof Sign dstSign && source instanceof Sign srcSign) {
            String[] lines = srcSign.getLines();
            for (int i = 0; i < lines.length; i++) {
                dstSign.setLine(i, lines[i]);
            }
            dstSign.setColor(srcSign.getColor());
            dstSign.setGlowingText(srcSign.isGlowingText());
        } else if (state instanceof org.bukkit.block.ShulkerBox dstShulker && source instanceof org.bukkit.block.ShulkerBox srcShulker) {
            dstShulker.getInventory().setContents(srcShulker.getInventory().getContents());
        }
    }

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
