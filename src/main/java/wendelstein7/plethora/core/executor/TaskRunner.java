package wendelstein7.plethora.core.executor;

import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * This is a system capable of running a series of {@link Task}s.
 *
 * This can be created for a particular object (a tile entity, upgrade, etc...) or one can use the global
 * {@link #SHARED} instance. One should prefer the former, as this ensures execution is associated with that tile
 * (which is helpful for profiling and Forge tracking). However this is not always feasible (such as when you do not
 * have control over the object you are wrapping).
 */
public class TaskRunner { // TODO: Implements ITickable?
    public static final TaskRunner SHARED = new TaskRunner();

    private static final int MAX_TASKS_TOTAL = 5000;
    private static final int MAX_TASKS_TICK = 50;

    /** The tasks in the order they were submitted, so none of them have to wait longer than others. */
    private final Queue<Task> tasks = new ConcurrentLinkedQueue<>();

    /** The number of queued tasks, as the queue would have to count all of them. */
    private final AtomicInteger size = new AtomicInteger();

    private final AtomicLong tasksIssued = new AtomicLong(0);

    public void update() {
        Iterator<Task> tasks = this.tasks.iterator();

        int i = 0;
        while (tasks.hasNext()) {
            // Only count the tasks which are done. Those which are waiting (such as for energy) should not block others.
            Task task = tasks.next();
            if (!task.update()) continue;
            tasks.remove();
            removed(task);
            if (++i >= MAX_TASKS_TICK) break;
        }
    }

    boolean submit(Task task) {
        if (size.incrementAndGet() > MAX_TASKS_TOTAL) {
            size.decrementAndGet();
            return false;
        }

        task.queued.set(true);
        return tasks.add(task);
    }

    /** A task may reset its own runner, such as by breaking a block, so make sure to only count it once. */
    private void removed(Task task) {
        if (task.queued.getAndSet(false)) size.decrementAndGet();
    }

    public void reset() {
        for (Task task; (task = tasks.poll()) != null; ) removed(task);
    }

    public long getNewTaskId() {
        return tasksIssued.incrementAndGet();
    }
}
