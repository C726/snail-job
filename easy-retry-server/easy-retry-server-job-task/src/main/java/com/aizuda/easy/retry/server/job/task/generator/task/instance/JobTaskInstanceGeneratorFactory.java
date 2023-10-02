package com.aizuda.easy.retry.server.job.task.generator.task.instance;

import com.aizuda.easy.retry.server.job.task.enums.TaskInstanceTypeEnum;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @author www.byteblogs.com
 * @date 2023-10-02 13:04:09
 * @since 2.4.0
 */
public class JobTaskInstanceGeneratorFactory {

    private static final ConcurrentHashMap<TaskInstanceTypeEnum, JobTaskInstanceGenerator> CACHE = new ConcurrentHashMap<>();

    public static void registerTaskInstance(TaskInstanceTypeEnum taskInstanceType, JobTaskInstanceGenerator generator) {
        CACHE.put(taskInstanceType, generator);
    }

    public static JobTaskInstanceGenerator getTaskInstance(Integer type) {
        return CACHE.get(TaskInstanceTypeEnum.valueOf(type));
    }
}
