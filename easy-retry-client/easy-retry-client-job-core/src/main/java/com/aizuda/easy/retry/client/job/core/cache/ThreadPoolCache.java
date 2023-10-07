package com.aizuda.easy.retry.client.job.core.cache;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * TODO 任务执行完成了，该如何优雅的终止线程池?????
 *
 * @author: www.byteblogs.com
 * @date : 2023-09-27 17:12
 * @since : 2.4.0
 */
@Component
public class ThreadPoolCache {
    private static final ConcurrentHashMap<Long, ThreadPoolExecutor> CACHE_THREAD_POOL = new ConcurrentHashMap<>();

    public static ThreadPoolExecutor createThreadPool(Long taskId, int parallelNum) {
        Supplier<ThreadPoolExecutor> supplier = () -> {

            ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
                    parallelNum, parallelNum, 10, TimeUnit.SECONDS, new LinkedBlockingQueue<>());
            threadPoolExecutor.allowCoreThreadTimeOut(true);
            return threadPoolExecutor;
         };

        ThreadPoolExecutor threadPoolExecutor = supplier.get();
        CACHE_THREAD_POOL.putIfAbsent(taskId, supplier.get());
        return threadPoolExecutor;
    }

    public static ThreadPoolExecutor getThreadPool(Long taskId) {
        return CACHE_THREAD_POOL.get(taskId);
    }

    public static void stopThreadPool(Long taskId) {
        ThreadPoolExecutor threadPoolExecutor = CACHE_THREAD_POOL.get(taskId);
        threadPoolExecutor.shutdownNow();
    }
}
