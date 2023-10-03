package com.aizuda.easy.retry.server.job.task.handler.interrupt;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 13:04:09
 * @since 2.4.0
 */
public class JobTaskInstanceInterruptFactory {

    private static final ConcurrentHashMap<TaskInstanceTypeEnum, JobTaskInstanceInterrupt> CACHE = new ConcurrentHashMap<>();

    public static void registerTaskInstance(TaskInstanceTypeEnum taskInstanceType, JobTaskInstanceInterrupt interrupt) {
        CACHE.put(taskInstanceType, interrupt);
    }

    public static JobTaskInstanceInterrupt getJobTaskInstanceInterrupt(Integer type) {
        return CACHE.get(TaskInstanceTypeEnum.valueOf(type));
    }
}
