package carryyou.api.models;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

import java.util.UUID;

/**
 * 被抓起来抱着的方块快照。
 *
 * <p>方块被抱起来的时候，地上的方块会消失，这里记下它是什么方块、
 * 以及当时的方块状态（箱子里的东西、熔炉的燃烧进度、告示牌的文字之类）。
 * 放下来的时候 CarryYou 会照着这份快照还原。</p>
 *
 * <p>{@link #blockState()} 是抓取那一刻的快照，拿来做判断就好，别拿去改世界哦。</p>
 *
 * @param owner      把方块抱起来的那位的 UUID
 * @param material   方块的材质
 * @param blockState 抓取时的方块状态快照
 */
public record CarriedBlock(UUID owner, Material material, BlockState blockState) {

    /**
     * 用一个实际方块创建快照。
     *
     * @param owner 把方块抱起来的那位的 UUID
     * @param block 被抱起来的方块
     */
    public CarriedBlock(UUID owner, Block block) {
        this(owner, block.getType(), block.getState());
    }
}
