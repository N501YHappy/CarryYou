package xyz.n501yhappy.carryyou.utils;

import org.bukkit.entity.Entity;

/**
 * 一个关于抓举方式的接口，用于填充 {@link xyz.n501yhappy.carryyou.services.CarryService} 的 {@code RideMethod}
 * 可以实现不同的抓举的样子
 */
public interface CarryMethod {
    /**
     * 检查实体是否可以接受新的被携带实体。
     *
     * @param entity 候选携带者
     * @return 如果该实体没有乘客则返回 {@code true}
     */
    boolean isEmpty(Entity entity);

    /**
     * 将 {@code carried} 放在 {@code carrier} 上
     *
     * @param carrier 将持有另一个实体的实体
     * @param carried 要附着的实体
     * @return 如果成功则返回 {@code true}
     */
    boolean carryOn(Entity carrier,Entity carried);

    /**
     * 将 {@code carried} 从 {@code carrier} 弄下来
     *
     * @param carrier 当前持有另一个实体的实体
     * @param carried 要分离的实体
     * @return 如果成功则返回 {@code true}
     */
    boolean drop(Entity carrier,Entity carried);


    /**
     * 返回当前抓举方式的名字（类名）
     *
     * @return 返回类名
     */
    String getName();
}