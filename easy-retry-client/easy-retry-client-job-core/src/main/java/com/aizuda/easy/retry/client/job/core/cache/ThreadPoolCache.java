package com.aizuda.easy.retry.client.job.core.cache;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author: www.byteblogs.com
 * @date : 2023-09-27 17:12
 */
@Component
public class ThreadPoolCache {

   private static final ConcurrentHashMap<Long, ThreadPoolExecutor> CACHE_THREAD_POOL = new ConcurrentHashMap<>();

   public static void createThreadPool(Long taskId, int parallelNum) {
       ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(
           parallelNum, parallelNum, 10, TimeUnit.SECONDS, new LinkedBlockingQueue<>()
       );

       CACHE_THREAD_POOL.put(taskId, threadPoolExecutor);
   }
}
