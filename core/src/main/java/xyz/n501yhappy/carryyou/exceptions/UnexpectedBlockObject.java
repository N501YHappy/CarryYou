package xyz.n501yhappy.carryyou.exceptions;

import java.util.UUID;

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
