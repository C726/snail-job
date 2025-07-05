package com.aizuda.snailjob.client.job.core.timer;

import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.TimeUnit;

/**
 * @author opensnail
 * @date 2023-10-08 22:23:57
 * @since 2.4.0
 */
public class TimerManager {

    private static final HashedWheelTimer wheelTimer;

    static {
        String namePrefix = "job-task-timer-wheel-";
        AtomicInteger threadNumber = new AtomicInteger(1);
        wheelTimer = new HashedWheelTimer(
            r -> {
                Thread thread = new Thread(r);
                thread.setName(namePrefix + threadNumber.getAndIncrement());
                thread.setDaemon(false);
                thread.setPriority(Thread.NORM_PRIORITY);
                return thread;
            }, 1,
                TimeUnit.SECONDS, 1024);
    }

    private TimerManager() {
    }

    public static Timeout add(TimerTask task, long delay, TimeUnit unit) {
        return wheelTimer.newTimeout(task, delay, unit);
    }
}
