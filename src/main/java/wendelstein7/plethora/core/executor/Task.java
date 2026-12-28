package wendelstein7.plethora.core.executor;

import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.MethodResult;
import wendelstein7.plethora.api.method.FutureMethodResult;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

import static wendelstein7.plethora.Plethora.log;

/**
 * Represents an evaluation of a {@link FutureMethodResult} on the main thread.
 *
 * This will wait for the requirement to be resolved, execute the callback and either provide an exception, the result
 * or continue to unwrap the next {@link FutureMethodResult}.
 *
 * @see TaskRunner
 */
public class Task {
    private volatile boolean done = false;
    private Callable<FutureMethodResult> callback;
    private FutureMethodResult.Resolver resolver;
    private boolean resolved;

    /** Whether this is still in the queue of a {@link TaskRunner}. */
    final AtomicBoolean queued = new AtomicBoolean();

    MethodResult result;
    LuaException error;

    Task(Callable<FutureMethodResult> callback, FutureMethodResult.Resolver resolver) {
        this.callback = callback;
        this.resolver = resolver;
    }

    private void finish(@Nullable MethodResult result) {
        // Set this last, as the computer thread may look at the result as soon as we are done.
        this.result = result;
        done = true;
        whenDone();
    }

    private void finish(@Nonnull LuaException error) {
        this.error = error;
        done = true;
        whenDone();
    }

    public boolean update() {
        // The computer may have used all of its time already, no matter for how long this task has been ready.
        while (!done && (resolved || (resolved = resolver.update())) && canWork()) {
            long start = System.nanoTime();
            try {
                FutureMethodResult next = callback.call();
                if (next.isFinal()) {
                    finish(next.getResult());
                    return true;
                }
                resolver = next.getResolver();
                resolved = false;
                callback = next.getCallback();
            } catch (LuaException e) {
                finish(e);
                return true;
            } catch (Exception | LinkageError | VirtualMachineError e) {
                finish(new LuaException("Java Exception Thrown: " + e));
                log.error("Unexpected error", e);
                return true;
            } catch (Error e) {
                finish(new LuaException("Java Exception Thrown: " + e));
                log.error("Unexpected error", e);
                throw e;
            } finally {
                submitTiming(System.nanoTime() - start);
            }
        }

        return done;
    }

    final void cancel() {
        done = true;
    }

    final boolean isDone() {
        return done;
    }

    /**
     * Finalise the task (fire events, etc...)
     */
    void whenDone() {
    }

    /**
     * Submit some timings for a task
     *
     * @param time How long this task took
     */
    void submitTiming(long time) {
    }

    /**
     * Determine we should continue to work after executing a task
     *
     * @return If we should continue to work
     */
    boolean canWork() {
        return true;
    }
}
