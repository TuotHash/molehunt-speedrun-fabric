package me.pxct.molehuntspeedrun;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class TickScheduler {
    private record ScheduledTask(long dueTick, Runnable task) {}

    private final List<ScheduledTask> tasks = new ArrayList<>();
    private long tick = 0L;

    public void scheduleAfter(long delayTicks, Runnable r) {
        tasks.add(new ScheduledTask(tick + Math.max(0L, delayTicks), r));
    }

    public void tick() {
        tick++;
        if (tasks.isEmpty()) return;
        List<ScheduledTask> due = new ArrayList<>();
        Iterator<ScheduledTask> it = tasks.iterator();
        while (it.hasNext()) {
            ScheduledTask t = it.next();
            if (t.dueTick <= tick) {
                it.remove();
                due.add(t);
            }
        }
        for (ScheduledTask t : due) {
            try {
                t.task.run();
            } catch (Throwable th) {
                MolehuntSpeedrun.LOGGER.error("Scheduled molehunt task threw", th);
            }
        }
    }

    public void clear() {
        tasks.clear();
    }
}
