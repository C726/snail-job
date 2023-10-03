package com.aizuda.easy.retry.server.job.task.handler.executor;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;
import com.aizuda.easy.retry.server.job.task.handler.interrupt.JobTaskInstanceInterrupt;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 13:04:09
 * @since 2.4.0
 */
public class JobExecutorFactory {

    private static final ConcurrentHashMap<TaskInstanceTypeEnum, JobExecutor> CACHE = new ConcurrentHashMap<>();

    public static void registerJobExecutor(TaskInstanceTypeEnum taskInstanceType, JobExecutor executor) {
        CACHE.put(taskInstanceType, executor);
    }

    public static JobExecutor getJobExecutor(Integer type) {
        return CACHE.get(TaskInstanceTypeEnum.valueOf(type));
    }
}
