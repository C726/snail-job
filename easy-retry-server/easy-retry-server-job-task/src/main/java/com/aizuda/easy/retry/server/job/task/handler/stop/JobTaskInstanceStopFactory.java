package com.aizuda.easy.retry.server.job.task.handler.stop;

import com.aizuda.easy.retry.server.job.task.enums.TaskTypeEnum;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 13:04:09
 * @since 2.4.0
 */
public class JobTaskInstanceStopFactory {

    private static final ConcurrentHashMap<TaskTypeEnum, JobTaskStopHandler> CACHE = new ConcurrentHashMap<>();

    public static void registerTaskInstance(TaskTypeEnum taskInstanceType, JobTaskStopHandler interrupt) {
        CACHE.put(taskInstanceType, interrupt);
    }

    public static JobTaskStopHandler getJobTaskInstanceInterrupt(Integer type) {
        return CACHE.get(TaskTypeEnum.valueOf(type));
    }
}
