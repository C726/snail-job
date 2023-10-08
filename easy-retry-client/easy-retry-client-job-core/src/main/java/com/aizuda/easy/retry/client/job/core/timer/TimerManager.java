package com.aizuda.easy.retry.client.job.core.timer;

import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.TimerTask;
import org.springframework.scheduling.concurrent.CustomizableThreadFactory;

import java.util.concurrent.TimeUnit;

/**
 * @author www.byteblogs.com
 * @date 2023-10-08 22:23:57
 * @since 2.4.0
 */
public class TimerManager {

    private static HashedWheelTimer wheelTimer;

    private TimerManager() {
        wheelTimer = new HashedWheelTimer(
                new CustomizableThreadFactory("job-task-timer-wheel-"), 100,
                TimeUnit.MILLISECONDS, 1024);
    }

    public static Timeout add(TimerTask task, long delay, TimeUnit unit) {
       return wheelTimer.newTimeout(task, delay, unit);
    }
}
