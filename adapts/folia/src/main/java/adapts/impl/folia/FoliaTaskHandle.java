package adapts.impl.folia;

import adapts.impl.TaskHandle;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

public class FoliaTaskHandle implements TaskHandle {
    private final ScheduledTask task;

    public FoliaTaskHandle(ScheduledTask task) {
        this.task = task;
    }

    @Override
    public void cancel() {
        task.cancel();
    }
}
