package carryyou.api.exceptions;

import org.bukkit.entity.Entity;

import java.util.UUID;

/**
 * 这是一个小问题，如果你在实体操作中执行了关于方块对象的方法，听起来有些抽象（（
 * 比如你在执行 {@link carryyou.api.CarryManagerAPI#dropEntity(Entity, double, boolean)} 的时候传入了一个 方块盔甲架 的时候被抛出
 *
 * 本方法在将会抛出对应的错误的实体uuid
 */

public class UnexpectedBlockObject extends RuntimeException{
    private final UUID targetUUID;

    public UnexpectedBlockObject(UUID targetUUID) {
        super(String.format("Idiot! You're trying to throw a lifeless block using the method for throwing living creatures! %s is not alive!",targetUUID));
        this.targetUUID = targetUUID;
    }

    public UnexpectedBlockObject(String message, Throwable cause) {
        super(message, cause);
        this.targetUUID = null;
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }
}
