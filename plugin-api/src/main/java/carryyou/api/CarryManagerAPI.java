package carryyou.api;

import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.UUID;

/**
 * CarryYou 的对外 API,管理实际的抓举丢弃动作
 *
 * <p>先用 {@link #getInstance()} 拿到实例，再喊下面的方法干活。
 * 实例是 CarryYou 启动时塞进来的，没加载好时可能 {@code null}</p>
 */
public abstract class CarryManagerAPI {
    protected static CarryManagerAPI instance;

    /**
     * 拿到 CarryYou 的 API 实例。
     *
     * @return CarryService的实例
     */
    public static CarryManagerAPI getInstance() {
        return instance;
    }

    /**
     * 让 {@code carrier} 把 {@code target} 抓起来。
     *
     * <p>会触发 {@link carryyou.api.events.PlayerCarryEvent}</p>
     *
     * @param carrier 抓人的那个
     * @param target  被抓的那个
     * @return 抓成了返回 {@code true}；没抓成返回 {@code false}，比如它已经在抓别人、头上已经坐了人，或者事件被取消啦
     */
    public abstract boolean carry(Entity carrier, Entity target);

    /**
     * 强行丢出去，把被抓的放下来，而且不会触发 {@link carryyou.api.events.PlayerDropEvent}。
     *
     * <p>要是抓的是方块，会直接变回掉落物哦。</p>
     *
     * @param target 被抓的那个
     * @param power  甩出去的劲儿，{@code 0} 就是原地放下
     * @return 放下了返回 {@code true}；它压根没被任何人抓着时返回 {@code false}
     */
    public abstract boolean dropForce(Entity target, double power);

    /**
     * 把被抓的放下来。
     *
     * <p>会触发 {@link carryyou.api.events.PlayerDropEvent}
     *
     * @param target  被抓的那个
     * @param power   甩出去的劲儿，{@code 0} 就是原地放下
     * @param isForce 要不要强行放下（跳过能被取消的事件）
     * @return 放下了返回 {@code true}；它没被任何人抓着时返回 {@code false}
     */
    public abstract boolean drop(Entity target, double power,boolean isForce);

    /**
     * 抱起一个方块
     *
     * <p>会触发 {@link carryyou.api.events.PlayerCarryEvent}
     *
     * @param carrier 抓方块的那个
     * @param block 那个方块
     *
     * @return 操作是否成功
     */
    public abstract boolean carryBlock(Player carrier, Block block);

    /**
     * 丢出（放下）一个方块
     *
     * <p>不会触发 {@link carryyou.api.events.PlayerDropEvent}
     *
     * @param carrier 抓方块的那个
     * @param clickedBlock 被点击的方块
     * @param face 点击面
     *
     * @return 操作是否成功
     */

    public abstract boolean dropBlock(Player carrier, Block clickedBlock, BlockFace face);
    /**
     * 看看抓人的那位手里抓的是谁。
     *
     * @param carrierUUID 抓人的那个的 UUID
     * @return 被抓的那个的 UUID；手里空空的就返回 {@code null}
     */
    public abstract UUID getTargetByCarrier(UUID carrierUUID);

    /**
     * 看看这个被抓的到底是被谁抓着的。
     *
     * @param targetUUID 被抓的那个的 UUID
     * @return 抓人的那个的 UUID；没人抓它就返回 {@code null}
     */
    public abstract UUID getCarrierByTarget(UUID targetUUID);

    /**
     * 看看抓人的那位手里抓的那个的实体对象
     *
     * @param carrierUUID 抓人的那个的 UUID
     * @return 被抓的那个实体；手里空空或者实体没加载就返回 {@code null}
     */
    public abstract Entity getTargetEntityByCarrier(UUID carrierUUID);

    /**
     * 通过被抓的获取抓他的实体对象
     *
     * @param targetUUID 被抓的那个的 UUID
     * @return 抓人的那个实体；没人抓它或者实体没加载就返回 {@code null}
     */
    public abstract Entity getCarrierEntityByTarget(UUID targetUUID);

    /**
     * 看看抓人的那位现在手里有没有抓着东西。
     *
     * @param carrierUUID 抓人的那个的 UUID
     * @return 抓着东西返回 {@code true}
     */
    public abstract boolean isCarrying(UUID carrierUUID);

    /**
     * 看看这个实体现在是不是正被人抓着。
     *
     * @param targetUUID 被抓的那个的 UUID
     * @return 正被抓着返回 {@code true}
     */
    public abstract boolean isCarried(UUID targetUUID);

    /**
     * 看看抓人的那位抓着的到底是不是方块。
     *
     * @param carrierUUID 抓人的那个的 UUID
     * @return 抓着方块返回 {@code true}；抓着普通实体或者啥也没抓返回 {@code false}
     */
    public abstract boolean isCarryingBlock(UUID carrierUUID);

    /**
     * 看看这个被抓的其实是不是方块。
     *
     * @param targetUUID 被抓的那个的 UUID
     * @return 是方块返回 {@code true}
     */
    public abstract boolean isCarriedBlock(UUID targetUUID);

    /**
     * 设置某个实体让不让别人抓。
     *
     * <p>设成 {@code true} 之后，正常的抓人流程就会绕开它。</p>
     *
     * @param uuid     实体的 UUID
     * @param disabled {@code true} 就是不让抓
     */
    public abstract void setCarryDisabled(UUID uuid, boolean disabled);

    /**
     * 看看这个实体到底让不让别人抓。
     *
     * @param uuid 实体的 UUID
     * @return 不让抓返回 {@code true}；没设置过的话默认 {@code false}
     */
    public abstract boolean isCarryDisabled(UUID uuid);
}
