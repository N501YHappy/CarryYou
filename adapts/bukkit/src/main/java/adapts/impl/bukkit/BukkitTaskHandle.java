package adapts.impl.bukkit;

import adapts.impl.TaskHandle;
import org.bukkit.scheduler.BukkitTask;

public class BukkitTaskHandle implements TaskHandle {
    private final BukkitTask task;

    public BukkitTaskHandle(BukkitTask task) {
        this.task = task;
    }

    @Override
    public void cancel() {
        task.cancel();
    }
}
