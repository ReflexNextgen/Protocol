package com.viaversion.viaversion.scheduler;

import com.viaversion.viaversion.api.scheduler.Scheduler;
import com.viaversion.viaversion.api.scheduler.Task;
import com.viaversion.viaversion.api.scheduler.TaskStatus;
import java.util.concurrent.TimeUnit;
import org.teavm.jso.browser.TimerHandler;
import org.teavm.jso.browser.Window;

public final class TaskScheduler implements Scheduler {
    @Override
    public Task execute(Runnable task) {
        return schedule(task, 0, TimeUnit.MILLISECONDS);
    }

    @Override
    public Task schedule(Runnable task, long delay, TimeUnit unit) {
        Timer timer = new Timer(false);
        timer.id = Window.setTimeout((TimerHandler) () -> {
            timer.done = true;
            task.run();
        }, (int) unit.toMillis(delay));
        return timer;
    }

    @Override
    public Task scheduleRepeating(Runnable task, long delay, long period, TimeUnit unit) {
        Timer timer = new Timer(true);
        timer.id = Window.setInterval((TimerHandler) task::run, (int) unit.toMillis(period));
        return timer;
    }

    @Override
    public void shutdown() {
    }

    private static final class Timer implements Task {
        private final boolean repeats;
        private int id;
        private boolean done;

        Timer(boolean repeats) {
            this.repeats = repeats;
        }

        @Override
        public TaskStatus status() {
            return done ? TaskStatus.STOPPED : TaskStatus.SCHEDULED;
        }

        @Override
        public void cancel() {
            done = true;
            if (repeats) {
                Window.clearInterval(id);
            } else {
                Window.clearTimeout(id);
            }
        }
    }
}
